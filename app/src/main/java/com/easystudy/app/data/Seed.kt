package com.easystudy.app.data

import com.easystudy.app.domain.QuestionInput
import com.easystudy.app.domain.QuestionSource
import com.easystudy.app.domain.Subject
import com.easystudy.app.domain.nextReviewDate
import com.easystudy.app.domain.nowIso
import com.easystudy.app.domain.AppSettings
import com.easystudy.app.domain.ReviewResult
import java.time.Instant

suspend fun seedIfEmpty(questionRepository: QuestionRepository) {
    if (questionRepository.countQuestions() > 0) return
    val now = Instant.now()
    val defaults = AppSettings()

    questionRepository.createQuestion(
        QuestionInput(
            subject = Subject.MATH,
            stem = "小明买了 3 本笔记本，每本 4.5 元，又买了 2 支笔，每支 2 元。他一共花了多少钱？",
            correctAnswer = "17.5 元",
            studentAnswer = "15 元",
            mistakeNote = "漏算了笔的价钱",
            knowledgeTags = listOf("小数乘法", "两步应用题"),
            source = QuestionSource.MANUAL,
            mastery = 0,
            nextReviewAt = nowIso(),
        )
    )
    questionRepository.createQuestion(
        QuestionInput(
            subject = Subject.CHINESE,
            stem = "把下面的词语补充完整：聚精会（  ）",
            correctAnswer = "神",
            studentAnswer = "心",
            mistakeNote = "成语记忆混淆",
            knowledgeTags = listOf("成语"),
            source = QuestionSource.MANUAL,
            mastery = 1,
            nextReviewAt = nextReviewDate(ReviewResult.HARD, defaults, now),
        )
    )
    questionRepository.createQuestion(
        QuestionInput(
            subject = Subject.ENGLISH,
            stem = "Choose the correct word: There _____ many books on the shelf. (is / are)",
            correctAnswer = "are",
            studentAnswer = "is",
            mistakeNote = "主谓一致：复数名词用 are",
            knowledgeTags = listOf("there be", "主谓一致"),
            source = QuestionSource.MANUAL,
            mastery = 0,
            nextReviewAt = nowIso(),
        )
    )
}
