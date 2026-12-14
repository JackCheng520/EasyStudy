package com.easystudy.app.ai

import android.util.Base64
import com.easystudy.app.data.SettingsRepository
import com.easystudy.app.domain.GradeResult
import com.easystudy.app.domain.SimilarQuestion
import com.easystudy.app.domain.VisionExtractResult
import com.easystudy.app.domain.WrongQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class AiException(message: String) : Exception(message)

class AiClient(
    private val settingsRepository: SettingsRepository,
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build(),
) {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun extractQuestionFromImage(imagePath: String): VisionExtractResult =
        withContext(Dispatchers.IO) {
            val settings = settingsRepository.getSettings()
            val dataUrl = imageToDataUrl(imagePath)
            val content = JSONArray().put(
                JSONObject()
                    .put("type", "text")
                    .put("text", "请识别这道五年级错题。")
            ).put(
                JSONObject()
                    .put("type", "image_url")
                    .put("image_url", JSONObject().put("url", dataUrl))
            )
            val messages = JSONArray()
                .put(JSONObject().put("role", "system").put("content", VISION_SYSTEM))
                .put(JSONObject().put("role", "user").put("content", content))
            val text = chatCompletion(settings.apiBase, settings.visionModel, messages, 0.1)
            parseVisionResult(text)
        }

    suspend fun generateSimilarQuestions(question: WrongQuestion): List<SimilarQuestion> =
        withContext(Dispatchers.IO) {
            val settings = settingsRepository.getSettings()
            val messages = JSONArray()
                .put(JSONObject().put("role", "system").put("content", similarSystemPrompt(question)))
                .put(JSONObject().put("role", "user").put("content", similarUserPrompt(question)))
            val text = chatCompletion(settings.apiBase, settings.textModel, messages, 0.6)
            parseSimilarQuestions(text)
        }

    suspend fun gradeAnswer(stem: String, correctAnswer: String, userAnswer: String): GradeResult =
        withContext(Dispatchers.IO) {
            ruleGrade(userAnswer, correctAnswer)?.let { return@withContext it }
            val settings = settingsRepository.getSettings()
            try {
                val messages = JSONArray()
                    .put(JSONObject().put("role", "system").put("content", GRADE_SYSTEM))
                    .put(
                        JSONObject().put("role", "user")
                            .put("content", gradeUserPrompt(stem, correctAnswer, userAnswer))
                    )
                parseGradeResult(chatCompletion(settings.apiBase, settings.textModel, messages, 0.0))
            } catch (_: Exception) {
                GradeResult(false, "暂时无法智能批改。参考答案：$correctAnswer")
            }
        }

    private fun chatCompletion(
        apiBase: String,
        model: String,
        messages: JSONArray,
        temperature: Double,
    ): String {
        val apiKey = settingsRepository.getApiKey()
        if (apiKey.isBlank()) throw AiException("请先在设置里填写 API Key")
        val base = apiBase.trimEnd('/')
        val body = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", temperature)
            .toString()
            .toRequestBody(jsonMedia)

        fun doRequest(): String {
            val request = Request.Builder()
                .url("$base/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()
            http.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw AiException("AI 请求失败 (${response.code}): ${text.take(200)}")
                }
                val json = JSONObject(text)
                val content = json.optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    .orEmpty()
                if (content.isBlank()) throw AiException("AI 返回为空")
                return content
            }
        }

        return try {
            doRequest()
        } catch (first: Exception) {
            try {
                doRequest()
            } catch (_: Exception) {
                throw if (first is AiException) first else AiException(first.message ?: "AI 请求失败")
            }
        }
    }

    private fun imageToDataUrl(path: String): String {
        val file = File(path)
        val bytes = file.readBytes()
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val lower = path.lowercase()
        val mime = when {
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".webp") -> "image/webp"
            else -> "image/jpeg"
        }
        return "data:$mime;base64,$b64"
    }
}
