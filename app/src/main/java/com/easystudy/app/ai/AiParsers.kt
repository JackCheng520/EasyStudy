package com.easystudy.app.ai

import com.easystudy.app.domain.GradeResult
import com.easystudy.app.domain.SimilarQuestion
import com.easystudy.app.domain.Subject
import com.easystudy.app.domain.VisionExtractResult
import org.json.JSONArray
import org.json.JSONObject

private fun extractJson(text: String): String {
    val trimmed = text.trim()
    val fence = Regex("```(?:json)?\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE)
        .find(trimmed)
    val raw = fence?.groupValues?.get(1)?.trim() ?: trimmed
    val startObj = raw.indexOf('{')
    val startArr = raw.indexOf('[')
    val start = when {
        startObj >= 0 && (startArr < 0 || startObj < startArr) -> startObj
        startArr >= 0 -> startArr
        else -> throw IllegalArgumentException("模型未返回 JSON")
    }
    return raw.substring(start)
}

private fun asSubject(value: Any?): Subject = when (value?.toString()) {
    "chinese", "语文" -> Subject.CHINESE
    "english", "英语" -> Subject.ENGLISH
    "math", "数学" -> Subject.MATH
    else -> Subject.MATH
}

fun parseVisionResult(text: String): VisionExtractResult {
    val data = JSONObject(extractJson(text))
    val stem = data.optString("stem").trim()
    if (stem.isEmpty()) throw IllegalArgumentException("未能识别出题干，请手动填写")
    val tags = when {
        data.has("knowledge_tags") -> data.getJSONArray("knowledge_tags")
        data.has("knowledgeTags") -> data.getJSONArray("knowledgeTags")
        else -> JSONArray()
    }
    val tagList = buildList {
        for (i in 0 until tags.length()) add(tags.getString(i))
    }
    val correct = data.optString("correct_answer").ifBlank {
        data.optString("correctAnswer")
    }.ifBlank { null }
    val qType = data.optString("question_type").ifBlank {
        data.optString("questionType")
    }.ifBlank { null }
    return VisionExtractResult(
        subject = asSubject(data.opt("subject")),
        stem = stem,
        correctAnswer = correct,
        knowledgeTags = tagList,
        questionType = qType,
    )
}

fun parseSimilarQuestions(text: String): List<SimilarQuestion> {
    val raw = extractJson(text)
    val list = when {
        raw.trimStart().startsWith("[") -> JSONArray(raw)
        else -> {
            val obj = JSONObject(raw)
            obj.optJSONArray("questions")
                ?: throw IllegalArgumentException("相似题解析失败")
        }
    }
    val items = buildList {
        for (i in 0 until list.length()) {
            val row = list.getJSONObject(i)
            val stem = row.optString("stem").trim()
            val answer = row.optString("answer").ifBlank {
                row.optString("correct_answer")
            }.trim()
            val explanation = row.optString("explanation").ifBlank {
                row.optString("analysis")
            }.trim()
            if (stem.isNotEmpty() && answer.isNotEmpty()) {
                add(SimilarQuestion(stem, answer, explanation))
            }
        }
    }
    if (items.isEmpty()) throw IllegalArgumentException("未生成有效相似题")
    return items.take(3)
}

fun parseGradeResult(text: String): GradeResult {
    val data = JSONObject(extractJson(text))
    val isCorrect = data.optBoolean("is_correct", data.optBoolean("isCorrect", false))
    val feedback = data.optString("feedback").ifBlank {
        if (isCorrect) "回答正确" else "再想一想"
    }.trim()
    return GradeResult(isCorrect, feedback)
}

fun ruleGrade(userAnswer: String, correctAnswer: String): GradeResult? {
    val a = userAnswer.trim().lowercase().replace(Regex("\\s+"), "")
    val b = correctAnswer.trim().lowercase().replace(Regex("\\s+"), "")
    if (a.isEmpty() || b.isEmpty()) return null
    if (a == b) return GradeResult(true, "回答正确！")
    if (b.length <= 20 && !Regex("[。！？\\n]").containsMatchIn(correctAnswer)) {
        return GradeResult(false, "参考答案：$correctAnswer")
    }
    return null
}
