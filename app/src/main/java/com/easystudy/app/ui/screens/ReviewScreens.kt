package com.easystudy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.easystudy.app.domain.ReviewMode
import com.easystudy.app.domain.ReviewResult
import com.easystudy.app.domain.WrongQuestion
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.components.SubjectChip
import com.easystudy.app.ui.theme.InkMuted
import com.easystudy.app.ui.theme.PrimarySoft
import kotlinx.coroutines.launch

@Composable
fun ReviewHubScreen(onStart: (ReviewMode) -> Unit) {
    val container = LocalAppContainer.current
    var dayCount by remember { mutableIntStateOf(0) }
    var weekCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        dayCount = container.questionRepository.listDayReview().size
        weekCount = container.questionRepository.listWeekReview().size
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("复习", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = PrimarySoft),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("今日复习", fontWeight = FontWeight.SemiBold)
                Text("$dayCount 题待复习（到期 + 今日新题）", color = InkMuted)
                Button(onClick = { onStart(ReviewMode.DAY) }, enabled = dayCount > 0) {
                    Text("开始今日复习")
                }
            }
        }
        Card(
            colors = CardDefaults.cardColors(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("本周复习", fontWeight = FontWeight.SemiBold)
                Text("$weekCount 题（本周录入或未完全掌握）", color = InkMuted)
                OutlinedButton(onClick = { onStart(ReviewMode.WEEK) }, enabled = weekCount > 0) {
                    Text("开始本周复习")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewSessionScreen(
    mode: ReviewMode,
    onDone: () -> Unit,
) {
    val container = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    var queue by remember { mutableStateOf<List<WrongQuestion>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(mode) {
        queue = when (mode) {
            ReviewMode.DAY -> container.questionRepository.listDayReview()
            ReviewMode.WEEK -> container.questionRepository.listWeekReview()
        }
        loading = false
    }

    val current = queue.getOrNull(index)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (mode == ReviewMode.DAY) "今日复习" else "本周复习") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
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
                loading -> Text("加载中…")
                current == null -> {
                    Text("本轮复习完成！", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = onDone) { Text("返回") }
                }
                else -> {
                    Text("${index + 1} / ${queue.size}", color = InkMuted)
                    SubjectChip(current.subject)
                    Text(current.stem, style = MaterialTheme.typography.titleMedium)
                    current.correctAnswer?.let { Text("参考答案：$it", color = InkMuted) }
                    current.mistakeNote?.let { Text("错因：$it", color = InkMuted) }
                    Text("回忆一下，你会了吗？", fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReviewResult.entries.forEach { result ->
                            Button(
                                onClick = {
                                    scope.launch {
                                        container.reviewRepository.submitReview(current.id, result, mode)
                                        index += 1
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            ) { Text(result.label) }
                        }
                    }
                }
            }
        }
    }
}
