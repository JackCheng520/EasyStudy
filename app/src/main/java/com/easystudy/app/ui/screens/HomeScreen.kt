package com.easystudy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.theme.InkMuted
import com.easystudy.app.ui.theme.PrimarySoft

@Composable
fun HomeScreen(
    onAddQuestion: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenQuestions: () -> Unit,
) {
    val container = LocalAppContainer.current
    var childName by remember { mutableStateOf("同学") }
    var dayCount by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        childName = container.settingsRepository.getSettings().childName
        dayCount = container.questionRepository.listDayReview().size
        total = container.questionRepository.countQuestions()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("EasyStudy", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("你好，$childName", color = InkMuted)

        Card(
            colors = CardDefaults.cardColors(containerColor = PrimarySoft),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("今日待复习", style = MaterialTheme.typography.titleMedium)
                Text("$dayCount 题", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text("错题本共 $total 题", color = InkMuted)
            }
        }

        Button(onClick = onAddQuestion, modifier = Modifier.fillMaxWidth()) {
            Text("录入错题")
        }
        OutlinedButton(onClick = onOpenReview, modifier = Modifier.fillMaxWidth()) {
            Text("开始今日复习")
        }
        OutlinedButton(onClick = onOpenQuestions, modifier = Modifier.fillMaxWidth()) {
            Text("查看错题本")
        }
        Spacer(Modifier.height(8.dp))
    }
}
