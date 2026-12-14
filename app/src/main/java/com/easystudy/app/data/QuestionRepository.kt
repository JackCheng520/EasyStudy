package com.easystudy.app.data

import com.easystudy.app.data.db.QuestionDao
import com.easystudy.app.data.db.WrongQuestionEntity
import com.easystudy.app.domain.Mastery
import com.easystudy.app.domain.QuestionInput
import com.easystudy.app.domain.Subject
import com.easystudy.app.domain.WrongQuestion
import com.easystudy.app.domain.endOfTodayIso
import com.easystudy.app.domain.nowIso
import com.easystudy.app.domain.startOfTodayIso
import com.easystudy.app.domain.startOfWeekMondayIso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuestionRepository(private val questionDao: QuestionDao) {

    fun observeQuestions(
        subject: Subject? = null,
        mastery: Mastery? = null,
    ): Flow<List<WrongQuestion>> =
        questionDao.observeQuestions(subject?.key, mastery)
            .map { list -> list.map { it.toDomain() } }

    suspend fun listQuestions(
        subject: Subject? = null,
        mastery: Mastery? = null,
    ): List<WrongQuestion> =
        questionDao.listQuestions(subject?.key, mastery).map { it.toDomain() }

    suspend fun getQuestion(id: Long): WrongQuestion? =
        questionDao.getById(id)?.toDomain()

    suspend fun countQuestions(): Int = questionDao.countActive()

    suspend fun createQuestion(input: QuestionInput): WrongQuestion {
        val now = nowIso()
        val id = questionDao.insert(
            WrongQuestionEntity(
                subject = input.subject.key,
                stem = input.stem.trim(),
                correctAnswer = input.correctAnswer?.trim()?.ifBlank { null },
                studentAnswer = input.studentAnswer?.trim()?.ifBlank { null },
                mistakeNote = input.mistakeNote?.trim()?.ifBlank { null },
                knowledgeTags = encodeTags(input.knowledgeTags),
                imageUri = input.imageUri,
                source = input.source.key,
                mastery = input.mastery,
                nextReviewAt = input.nextReviewAt ?: now,
                createdAt = now,
                updatedAt = now,
                deletedAt = null,
            )
        )
        return getQuestion(id)!!
    }

    suspend fun updateQuestion(
        id: Long,
        patch: QuestionInput? = null,
        mastery: Mastery? = null,
        nextReviewAt: String? = null,
        imageUri: String? = null,
        clearImage: Boolean = false,
    ): WrongQuestion? {
        val existing = questionDao.getById(id) ?: return null
        val now = nowIso()
        val updated = existing.copy(
            subject = patch?.subject?.key ?: existing.subject,
            stem = patch?.stem?.trim() ?: existing.stem,
            correctAnswer = when {
                patch == null -> existing.correctAnswer
                else -> patch.correctAnswer?.trim()?.ifBlank { null }
            },
            studentAnswer = when {
                patch == null -> existing.studentAnswer
                else -> patch.studentAnswer?.trim()?.ifBlank { null }
            },
            mistakeNote = when {
                patch == null -> existing.mistakeNote
                else -> patch.mistakeNote?.trim()?.ifBlank { null }
            },
            knowledgeTags = patch?.let { encodeTags(it.knowledgeTags) } ?: existing.knowledgeTags,
            imageUri = when {
                clearImage -> null
                imageUri != null -> imageUri
                patch?.imageUri != null -> patch.imageUri
                else -> existing.imageUri
            },
            source = patch?.source?.key ?: existing.source,
            mastery = mastery ?: patch?.mastery ?: existing.mastery,
            nextReviewAt = nextReviewAt ?: patch?.nextReviewAt ?: existing.nextReviewAt,
            updatedAt = now,
        )
        questionDao.update(updated)
        return updated.toDomain()
    }

    suspend fun softDelete(id: Long) {
        val existing = questionDao.getById(id) ?: return
        val now = nowIso()
        questionDao.update(existing.copy(deletedAt = now, updatedAt = now))
    }

    suspend fun listDayReview(): List<WrongQuestion> {
        val start = startOfTodayIso()
        val end = endOfTodayIso()
        return questionDao.listDayReview(start, end)
            .distinctBy { it.id }
            .map { it.toDomain() }
    }

    suspend fun listWeekReview(): List<WrongQuestion> =
        questionDao.listWeekReview(startOfWeekMondayIso())
            .distinctBy { it.id }
            .map { it.toDomain() }
}
