package com.easystudy.app.data

import com.easystudy.app.data.db.WrongQuestionEntity
import com.easystudy.app.domain.QuestionSource
import com.easystudy.app.domain.Subject
import com.easystudy.app.domain.WrongQuestion
import org.json.JSONArray

fun parseTags(raw: String): List<String> = try {
    val arr = JSONArray(raw)
    buildList {
        for (i in 0 until arr.length()) add(arr.getString(i))
    }
} catch (_: Exception) {
    emptyList()
}

fun encodeTags(tags: List<String>): String {
    val arr = JSONArray()
    tags.forEach { arr.put(it) }
    return arr.toString()
}

fun WrongQuestionEntity.toDomain(): WrongQuestion = WrongQuestion(
    id = id,
    subject = Subject.fromKey(subject),
    stem = stem,
    correctAnswer = correctAnswer,
    studentAnswer = studentAnswer,
    mistakeNote = mistakeNote,
    knowledgeTags = parseTags(knowledgeTags),
    imageUri = imageUri,
    source = QuestionSource.fromKey(source),
    mastery = mastery,
    nextReviewAt = nextReviewAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)
