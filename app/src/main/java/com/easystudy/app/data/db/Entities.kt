package com.easystudy.app.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wrong_questions")
data class WrongQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val stem: String,
    @ColumnInfo(name = "correct_answer") val correctAnswer: String? = null,
    @ColumnInfo(name = "student_answer") val studentAnswer: String? = null,
    @ColumnInfo(name = "mistake_note") val mistakeNote: String? = null,
    @ColumnInfo(name = "knowledge_tags") val knowledgeTags: String = "[]",
    @ColumnInfo(name = "image_uri") val imageUri: String? = null,
    val source: String = "manual",
    val mastery: Int = 0,
    @ColumnInfo(name = "next_review_at") val nextReviewAt: String,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "updated_at") val updatedAt: String,
    @ColumnInfo(name = "deleted_at") val deletedAt: String? = null,
)

@Entity(tableName = "review_logs")
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "question_id") val questionId: Long,
    @ColumnInfo(name = "reviewed_at") val reviewedAt: String,
    val result: String,
    val mode: String,
)

@Entity(tableName = "practice_sets")
data class PracticeSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "source_question_id") val sourceQuestionId: Long,
    @ColumnInfo(name = "created_at") val createdAt: String,
)

@Entity(tableName = "practice_items")
data class PracticeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "set_id") val setId: Long,
    val stem: String,
    val answer: String,
    val explanation: String? = null,
    @ColumnInfo(name = "user_answer") val userAnswer: String? = null,
    @ColumnInfo(name = "is_correct") val isCorrect: Int? = null,
    @ColumnInfo(name = "created_at") val createdAt: String,
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val key: String,
    val value: String,
)
