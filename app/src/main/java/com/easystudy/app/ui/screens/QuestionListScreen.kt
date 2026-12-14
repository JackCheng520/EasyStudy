package com.easystudy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.easystudy.app.domain.Subject
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.components.QuestionListItem
import com.easystudy.app.ui.theme.InkMuted

@Composable
fun QuestionListScreen(
    onOpenQuestion: (Long) -> Unit,
    onAddQuestion: () -> Unit,
) {
    val container = LocalAppContainer.current
    var subjectFilter by remember { mutableStateOf<Subject?>(null) }
    var masteryFilter by remember { mutableStateOf<Int?>(null) }
    val questions by container.questionRepository
        .observeQuestions(subjectFilter, masteryFilter)
        .collectAsState(initial = emptyList())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddQuestion) {
                Icon(Icons.Default.Add, contentDescription = "录入")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Text("错题本", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = subjectFilter == null,
                    onClick = { subjectFilter = null },
                    label = { Text("全部") },
                )
                Subject.entries.forEach { s ->
                    FilterChip(
                        selected = subjectFilter == s,
                        onClick = { subjectFilter = s },
                        label = { Text(s.label) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = masteryFilter == null, onClick = { masteryFilter = null }, label = { Text("掌握度") })
                listOf(0 to "未掌握", 1 to "半掌握", 2 to "已掌握").forEach { (m, label) ->
                    FilterChip(
                        selected = masteryFilter == m,
                        onClick = { masteryFilter = m },
                        label = { Text(label) },
                    )
                }
            }
            if (questions.isEmpty()) {
                Text("还没有错题，点右下角添加。", color = InkMuted, modifier = Modifier.padding(24.dp))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(questions, key = { it.id }) { q ->
                        QuestionListItem(q) { onOpenQuestion(q.id) }
                    }
                }
            }
        }
    }
}
