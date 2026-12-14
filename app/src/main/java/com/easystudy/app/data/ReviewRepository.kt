package com.easystudy.app.data

import com.easystudy.app.data.db.ReviewDao
import com.easystudy.app.data.db.ReviewLogEntity
import com.easystudy.app.domain.ReviewMode
import com.easystudy.app.domain.ReviewResult
import com.easystudy.app.domain.nextReviewDate
import com.easystudy.app.domain.nowIso
import com.easystudy.app.domain.resultToMastery

class ReviewRepository(
    private val reviewDao: ReviewDao,
    private val questionRepository: QuestionRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend fun submitReview(questionId: Long, result: ReviewResult, mode: ReviewMode) {
        val settings = settingsRepository.getSettings()
        val now = nowIso()
        reviewDao.insert(
            ReviewLogEntity(
                questionId = questionId,
                reviewedAt = now,
                result = result.key,
                mode = mode.key,
            )
        )
        questionRepository.updateQuestion(
            id = questionId,
            mastery = resultToMastery(result),
            nextReviewAt = nextReviewDate(result, settings),
        )
    }
}
