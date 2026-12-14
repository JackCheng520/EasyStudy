package com.easystudy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.easystudy.app.domain.AppSettings
import com.easystudy.app.ui.LocalAppContainer
import com.easystudy.app.ui.theme.InkMuted
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val container = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    var settings by remember { mutableStateOf(AppSettings()) }
    var apiKey by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        settings = container.settingsRepository.getSettings()
        apiKey = container.settingsRepository.getApiKey()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("设置", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = settings.childName,
            onValueChange = { settings = settings.copy(childName = it) },
            label = { Text("孩子昵称") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = settings.apiBase,
            onValueChange = { settings = settings.copy(apiBase = it) },
            label = { Text("API Base URL") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("API Key") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = settings.visionModel,
            onValueChange = { settings = settings.copy(visionModel = it) },
            label = { Text("视觉模型") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = settings.textModel,
            onValueChange = { settings = settings.copy(textModel = it) },
            label = { Text("文本模型") },
            modifier = Modifier.fillMaxWidth(),
        )
        Column {
            Text("拍照后自动识题")
            Switch(
                checked = settings.autoVision,
                onCheckedChange = { settings = settings.copy(autoVision = it) },
            )
        }
        OutlinedTextField(
            value = settings.intervalAgainDays.toString(),
            onValueChange = { v -> v.toIntOrNull()?.let { settings = settings.copy(intervalAgainDays = it) } },
            label = { Text("「忘了」间隔（天）") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = settings.intervalHardDays.toString(),
            onValueChange = { v -> v.toIntOrNull()?.let { settings = settings.copy(intervalHardDays = it) } },
            label = { Text("「模糊」间隔（天）") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = settings.intervalGoodDays.toString(),
            onValueChange = { v -> v.toIntOrNull()?.let { settings = settings.copy(intervalGoodDays = it) } },
            label = { Text("「记得」间隔（天）") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                scope.launch {
                    container.settingsRepository.saveSettings(settings)
                    container.settingsRepository.setApiKey(apiKey)
                    message = "已保存"
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("保存") }
        message?.let { Text(it, color = InkMuted) }
        Text("错题图片只会发往你配置的模型服务；无自建后端。", color = InkMuted)
    }
}
