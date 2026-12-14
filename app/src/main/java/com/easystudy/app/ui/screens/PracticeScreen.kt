package com.easystudy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.easystudy.app.ai.AiException
import com.easystudy.app.data.PracticeSetDetail
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.theme.Danger
import com.easystudy.app.ui.theme.InkMuted
import com.easystudy.app.ui.theme.MathColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    questionId: Long,
    onBack: () -> Unit,
) {
    val container = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var set by remember { mutableStateOf<PracticeSetDetail?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var correctFlags by remember { mutableStateOf(listOf<Boolean>()) }
    var finished by remember { mutableStateOf(false) }
    var grading by remember { mutableStateOf(false) }

    LaunchedEffect(questionId) {
        loading = true
        error = null
        try {
            val q = container.questionRepository.getQuestion(questionId)
                ?: throw IllegalStateException("题目不存在")
            val similar = container.aiClient.generateSimilarQuestions(q)
            set = container.practiceRepository.createPracticeSet(questionId, similar)
        } catch (e: Exception) {
            error = (e as? AiException)?.message ?: e.message ?: "生成练习失败"
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("举一反三") },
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
            when {
                loading -> CircularProgressIndicator()
                error != null -> {
                    Text(error!!, color = Danger)
                    Button(onClick = onBack) { Text("返回") }
                }
                finished -> {
                    val allCorrect = correctFlags.all { it }
                    Text(
                        if (allCorrect) "全部做对，掌握度提升！" else "有错题，已安排更近复习。",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Button(onClick = onBack) { Text("完成") }
                }
                else -> {
                    val detail = set ?: return@Column
                    val item = detail.items.getOrNull(index)
                    if (item == null) {
                        Text("没有题目")
                        return@Column
                    }
                    Text("${index + 1} / ${detail.items.size}", color = InkMuted)
                    Text(item.stem, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = answer,
                        onValueChange = { answer = it },
                        label = { Text("你的答案") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    feedback?.let {
                        Text(it, color = if (it.contains("正确")) MathColor else Danger)
                    }
                    Button(
                        enabled = !grading && answer.isNotBlank(),
                        onClick = {
                            scope.launch {
                                grading = true
                                try {
                                    val grade = container.aiClient.gradeAnswer(
                                        item.stem,
                                        item.answer,
                                        answer,
                                    )
                                    container.practiceRepository.saveAnswer(
                                        item.id,
                                        answer,
                                        grade.isCorrect,
                                    )
                                    feedback = grade.feedback
                                    val flags = correctFlags + grade.isCorrect
                                    correctFlags = flags
                                    if (index >= detail.items.lastIndex) {
                                        container.practiceRepository.applyPracticeOutcome(
                                            questionId,
                                            flags.all { it },
                                        )
                                        finished = true
                                    } else {
                                        index += 1
                                        answer = ""
                                        feedback = null
                                    }
                                } catch (e: Exception) {
                                    feedback = e.message
                                } finally {
                                    grading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (index >= (set?.items?.lastIndex ?: 0)) "提交并完成" else "提交并下一题")
                    }
                    if (grading) CircularProgressIndicator()
                }
            }
        }
    }
}
