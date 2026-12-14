package com.easystudy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.easystudy.app.domain.WrongQuestion
import com.easystudy.app.domain.masteryLabel
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.components.SubjectChip
import com.easystudy.app.ui.theme.InkMuted
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionDetailScreen(
    questionId: Long,
    onEdit: () -> Unit,
    onPractice: () -> Unit,
    onBack: () -> Unit,
) {
    val container = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    var question by remember { mutableStateOf<WrongQuestion?>(null) }

    LaunchedEffect(questionId) {
        question = container.questionRepository.getQuestion(questionId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("错题详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        }
    ) { padding ->
        val q = question
        if (q == null) {
            Text("未找到题目", modifier = Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SubjectChip(q.subject)
            Text(q.stem, style = MaterialTheme.typography.titleMedium)
            Text("掌握度：${masteryLabel(q.mastery)}", color = InkMuted)
            q.correctAnswer?.let { Text("正确答案：$it") }
            q.studentAnswer?.let { Text("学生答案：$it", color = InkMuted) }
            q.mistakeNote?.let { Text("错因：$it", color = InkMuted) }
            if (q.knowledgeTags.isNotEmpty()) {
                Text("知识点：${q.knowledgeTags.joinToString("、")}", color = InkMuted)
            }
            q.imageUri?.let { path ->
                AsyncImage(
                    model = File(path),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop,
                )
            }
            Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("编辑") }
            Button(onClick = onPractice, modifier = Modifier.fillMaxWidth()) { Text("举一反三") }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        container.questionRepository.softDelete(questionId)
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("删除") }
        }
    }
}
