package com.easystudy.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query(
        """
        SELECT * FROM wrong_questions
        WHERE deleted_at IS NULL
          AND (:subject IS NULL OR subject = :subject)
          AND (:mastery IS NULL OR mastery = :mastery)
        ORDER BY created_at DESC
        """
    )
    fun observeQuestions(subject: String?, mastery: Int?): Flow<List<WrongQuestionEntity>>

    @Query(
        """
        SELECT * FROM wrong_questions
        WHERE deleted_at IS NULL
          AND (:subject IS NULL OR subject = :subject)
          AND (:mastery IS NULL OR mastery = :mastery)
        ORDER BY created_at DESC
        """
    )
    suspend fun listQuestions(subject: String?, mastery: Int?): List<WrongQuestionEntity>

    @Query("SELECT * FROM wrong_questions WHERE id = :id AND deleted_at IS NULL LIMIT 1")
    suspend fun getById(id: Long): WrongQuestionEntity?

    @Query("SELECT COUNT(*) FROM wrong_questions WHERE deleted_at IS NULL")
    suspend fun countActive(): Int

    @Insert
    suspend fun insert(entity: WrongQuestionEntity): Long

    @Update
    suspend fun update(entity: WrongQuestionEntity)

    @Query(
        """
        SELECT * FROM wrong_questions
        WHERE deleted_at IS NULL
          AND (
            next_review_at <= :endOfToday
            OR (created_at >= :startOfToday AND created_at <= :endOfToday)
          )
        ORDER BY next_review_at ASC
        """
    )
    suspend fun listDayReview(startOfToday: String, endOfToday: String): List<WrongQuestionEntity>

    @Query(
        """
        SELECT * FROM wrong_questions
        WHERE deleted_at IS NULL
          AND (created_at >= :monday OR mastery < 2)
        ORDER BY mastery ASC, next_review_at ASC
        """
    )
    suspend fun listWeekReview(monday: String): List<WrongQuestionEntity>
}

@Dao
interface ReviewDao {
    @Insert
    suspend fun insert(entity: ReviewLogEntity): Long
}

@Dao
interface PracticeDao {
    @Insert
    suspend fun insertSet(entity: PracticeSetEntity): Long

    @Insert
    suspend fun insertItem(entity: PracticeItemEntity): Long

    @Query("SELECT * FROM practice_sets WHERE id = :setId LIMIT 1")
    suspend fun getSet(setId: Long): PracticeSetEntity?

    @Query("SELECT * FROM practice_items WHERE set_id = :setId ORDER BY id ASC")
    suspend fun getItems(setId: Long): List<PracticeItemEntity>

    @Query("SELECT * FROM practice_items WHERE id = :itemId LIMIT 1")
    suspend fun getItem(itemId: Long): PracticeItemEntity?

    @Update
    suspend fun updateItem(entity: PracticeItemEntity)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE key = :key LIMIT 1")
    suspend fun get(key: String): AppSettingEntity?

    @Insert
    suspend fun insert(entity: AppSettingEntity): Long

    @Update
    suspend fun update(entity: AppSettingEntity)
}
