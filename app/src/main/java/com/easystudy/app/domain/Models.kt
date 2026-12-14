package com.easystudy.app.domain

enum class Subject(val key: String, val label: String) {
    CHINESE("chinese", "语文"),
    MATH("math", "数学"),
    ENGLISH("english", "英语");

    companion object {
        fun fromKey(value: String): Subject =
            entries.find { it.key == value } ?: MATH
    }
}

enum class QuestionSource(val key: String) {
    PHOTO("photo"),
    MANUAL("manual");

    companion object {
        fun fromKey(value: String): QuestionSource =
            entries.find { it.key == value } ?: MANUAL
    }
}

/** 0 未掌握 | 1 半掌握 | 2 已掌握 */
typealias Mastery = Int

enum class ReviewResult(val key: String, val label: String) {
    AGAIN("again", "忘了"),
    HARD("hard", "模糊"),
    GOOD("good", "记得");

    companion object {
        fun fromKey(value: String): ReviewResult =
            entries.find { it.key == value } ?: AGAIN
    }
}

enum class ReviewMode(val key: String) {
    DAY("day"),
    WEEK("week");

    companion object {
        fun fromKey(value: String): ReviewMode =
            entries.find { it.key == value } ?: DAY
    }
}

data class WrongQuestion(
    val id: Long,
    val subject: Subject,
    val stem: String,
    val correctAnswer: String?,
    val studentAnswer: String?,
    val mistakeNote: String?,
    val knowledgeTags: List<String>,
    val imageUri: String?,
    val source: QuestionSource,
    val mastery: Mastery,
    val nextReviewAt: String,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
)

data class AppSettings(
    val apiBase: String = "https://api.openai.com/v1",
    val visionModel: String = "gpt-4o",
    val textModel: String = "gpt-4o-mini",
    val childName: String = "同学",
    val autoVision: Boolean = true,
    val intervalAgainDays: Int = 1,
    val intervalHardDays: Int = 3,
    val intervalGoodDays: Int = 7,
)

data class VisionExtractResult(
    val subject: Subject,
    val stem: String,
    val correctAnswer: String? = null,
    val knowledgeTags: List<String> = emptyList(),
    val questionType: String? = null,
)

data class SimilarQuestion(
    val stem: String,
    val answer: String,
    val explanation: String,
)

data class GradeResult(
    val isCorrect: Boolean,
    val feedback: String,
)

data class QuestionInput(
    val subject: Subject,
    val stem: String,
    val correctAnswer: String? = null,
    val studentAnswer: String? = null,
    val mistakeNote: String? = null,
    val knowledgeTags: List<String> = emptyList(),
    val imageUri: String? = null,
    val source: QuestionSource = QuestionSource.MANUAL,
    val mastery: Mastery = 0,
    val nextReviewAt: String? = null,
)

fun masteryLabel(mastery: Mastery): String = when (mastery) {
    0 -> "未掌握"
    1 -> "半掌握"
    else -> "已掌握"
}
