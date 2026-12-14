package com.easystudy.app.data

import com.easystudy.app.data.db.PracticeDao
import com.easystudy.app.data.db.PracticeItemEntity
import com.easystudy.app.data.db.PracticeSetEntity
import com.easystudy.app.domain.ReviewResult
import com.easystudy.app.domain.SimilarQuestion
import com.easystudy.app.domain.degradeMastery
import com.easystudy.app.domain.nextReviewDate
import com.easystudy.app.domain.nowIso
import kotlin.math.min

data class PracticeSetDetail(
    val setId: Long,
    val sourceQuestionId: Long,
    val items: List<PracticeItemEntity>,
)

class PracticeRepository(
    private val practiceDao: PracticeDao,
    private val questionRepository: QuestionRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend fun createPracticeSet(
        sourceQuestionId: Long,
        items: List<SimilarQuestion>,
    ): PracticeSetDetail {
        val now = nowIso()
        val setId = practiceDao.insertSet(
            PracticeSetEntity(sourceQuestionId = sourceQuestionId, createdAt = now)
        )
        val saved = items.map { item ->
            val id = practiceDao.insertItem(
                PracticeItemEntity(
                    setId = setId,
                    stem = item.stem,
                    answer = item.answer,
                    explanation = item.explanation,
                    createdAt = now,
                )
            )
            practiceDao.getItem(id)!!
        }
        return PracticeSetDetail(setId, sourceQuestionId, saved)
    }

    suspend fun getPracticeSet(setId: Long): PracticeSetDetail? {
        val set = practiceDao.getSet(setId) ?: return null
        return PracticeSetDetail(set.id, set.sourceQuestionId, practiceDao.getItems(setId))
    }

    suspend fun saveAnswer(itemId: Long, userAnswer: String, isCorrect: Boolean) {
        val item = practiceDao.getItem(itemId) ?: return
        practiceDao.updateItem(
            item.copy(
                userAnswer = userAnswer,
                isCorrect = if (isCorrect) 1 else 0,
            )
        )
    }

    suspend fun applyPracticeOutcome(sourceQuestionId: Long, allCorrect: Boolean) {
        val question = questionRepository.getQuestion(sourceQuestionId) ?: return
        val settings = settingsRepository.getSettings()
        if (allCorrect) {
            questionRepository.updateQuestion(
                id = sourceQuestionId,
                mastery = min(2, question.mastery + 1),
                nextReviewAt = nextReviewDate(ReviewResult.GOOD, settings),
            )
        } else {
            questionRepository.updateQuestion(
                id = sourceQuestionId,
                mastery = degradeMastery(question.mastery),
                nextReviewAt = nextReviewDate(ReviewResult.AGAIN, settings),
            )
        }
    }
}
