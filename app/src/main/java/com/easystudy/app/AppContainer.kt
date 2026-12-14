package com.easystudy.app

import android.content.Context
import com.easystudy.app.ai.AiClient
import com.easystudy.app.data.ImageStore
import com.easystudy.app.data.PracticeRepository
import com.easystudy.app.data.QuestionRepository
import com.easystudy.app.data.ReviewRepository
import com.easystudy.app.data.SecureApiKeyStore
import com.easystudy.app.data.SettingsRepository
import com.easystudy.app.data.db.AppDatabase
import com.easystudy.app.data.seedIfEmpty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val db = AppDatabase.get(appContext)

    val imageStore = ImageStore(appContext)
    val settingsRepository = SettingsRepository(db.settingsDao(), SecureApiKeyStore(appContext))
    val questionRepository = QuestionRepository(db.questionDao())
    val reviewRepository = ReviewRepository(db.reviewDao(), questionRepository, settingsRepository)
    val practiceRepository = PracticeRepository(db.practiceDao(), questionRepository, settingsRepository)
    val aiClient = AiClient(settingsRepository)

    init {
        scope.launch { seedIfEmpty(questionRepository) }
    }
}
