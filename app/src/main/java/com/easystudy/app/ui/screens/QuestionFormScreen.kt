package com.easystudy.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.easystudy.app.ai.AiException
import com.easystudy.app.domain.QuestionInput
import com.easystudy.app.domain.QuestionSource
import com.easystudy.app.domain.Subject
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.theme.Danger
import com.easystudy.app.ui.theme.InkMuted
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionFormScreen(
    questionId: Long?,
    onDone: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var subject by remember { mutableStateOf(Subject.MATH) }
    var stem by remember { mutableStateOf("") }
    var correctAnswer by remember { mutableStateOf("") }
    var studentAnswer by remember { mutableStateOf("") }
    var mistakeNote by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var imagePath by remember { mutableStateOf<String?>(null) }
    var source by remember { mutableStateOf(QuestionSource.MANUAL) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var cameraFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(questionId) {
        if (questionId != null) {
            val q = container.questionRepository.getQuestion(questionId) ?: return@LaunchedEffect
            subject = q.subject
            stem = q.stem
            correctAnswer = q.correctAnswer.orEmpty()
            studentAnswer = q.studentAnswer.orEmpty()
            mistakeNote = q.mistakeNote.orEmpty()
            tags = q.knowledgeTags.joinToString(", ")
            imagePath = q.imageUri
            source = q.source
        }
    }

    fun applyImage(path: String) {
        imagePath = path
        source = QuestionSource.PHOTO
        scope.launch {
            val auto = container.settingsRepository.getSettings().autoVision
            if (!auto) return@launch
            busy = true
            error = null
            try {
                val result = container.aiClient.extractQuestionFromImage(path)
                subject = result.subject
                stem = result.stem
                if (!result.correctAnswer.isNullOrBlank()) correctAnswer = result.correctAnswer
                if (result.knowledgeTags.isNotEmpty()) tags = result.knowledgeTags.joinToString(", ")
            } catch (e: Exception) {
                error = e.message ?: "识题失败"
            } finally {
                busy = false
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val path = container.imageStore.persistFromUri(uri)
                applyImage(path)
            } catch (e: Exception) {
                error = e.message
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        val file = cameraFile
        if (ok && file != null) {
            scope.launch {
                try {
                    val path = container.imageStore.persistFromFile(file)
                    applyImage(path)
                } catch (e: Exception) {
                    error = e.message
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            // no-op; user taps again
        } else {
            error = "需要相机/相册权限"
        }
    }

    fun ensurePermissions(then: () -> Unit) {
        val needed = buildList {
            add(Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT >= 33) {
                add(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) then()
        else permissionLauncher.launch(needed.toTypedArray())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (questionId == null) "录入错题" else "编辑错题") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Subject.entries.forEach { s ->
                    FilterChip(
                        selected = subject == s,
                        onClick = { subject = s },
                        label = { Text(s.label) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        ensurePermissions {
                            val file = container.imageStore.cameraCacheFile()
                            cameraFile = file
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file,
                            )
                            cameraLauncher.launch(uri)
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("拍照") }
                OutlinedButton(
                    onClick = {
                        ensurePermissions { galleryLauncher.launch("image/*") }
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("相册") }
            }
            imagePath?.let { path ->
                AsyncImage(
                    model = File(path),
                    contentDescription = "错题图",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop,
                )
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                val result = container.aiClient.extractQuestionFromImage(path)
                                subject = result.subject
                                stem = result.stem
                                if (!result.correctAnswer.isNullOrBlank()) correctAnswer = result.correctAnswer
                                if (result.knowledgeTags.isNotEmpty()) {
                                    tags = result.knowledgeTags.joinToString(", ")
                                }
                            } catch (e: Exception) {
                                error = (e as? AiException)?.message ?: e.message
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                ) { Text("重新识题") }
            }
            if (busy) CircularProgressIndicator()
            OutlinedTextField(
                value = stem,
                onValueChange = { stem = it },
                label = { Text("题干") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            OutlinedTextField(
                value = correctAnswer,
                onValueChange = { correctAnswer = it },
                label = { Text("正确答案") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = studentAnswer,
                onValueChange = { studentAnswer = it },
                label = { Text("学生答案") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = mistakeNote,
                onValueChange = { mistakeNote = it },
                label = { Text("错因备注") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text("知识点（逗号分隔）") },
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let { Text(it, color = Danger) }
            Button(
                onClick = {
                    if (stem.isBlank()) {
                        error = "请填写题干"
                        return@Button
                    }
                    scope.launch {
                        busy = true
                        try {
                            val input = QuestionInput(
                                subject = subject,
                                stem = stem,
                                correctAnswer = correctAnswer.ifBlank { null },
                                studentAnswer = studentAnswer.ifBlank { null },
                                mistakeNote = mistakeNote.ifBlank { null },
                                knowledgeTags = tags.split(",", "，")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() },
                                imageUri = imagePath,
                                source = source,
                            )
                            val id = if (questionId == null) {
                                container.questionRepository.createQuestion(input).id
                            } else {
                                container.questionRepository.updateQuestion(questionId, input)!!.id
                            }
                            onDone(id)
                        } catch (e: Exception) {
                            error = e.message
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("保存") }
            Text("无 API Key 时可手写题干；配置后支持拍照识题。", color = InkMuted)
        }
    }
}
