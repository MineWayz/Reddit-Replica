package com.example.data.local

import androidx.room.*
import com.example.data.model.TestEntity
import com.example.data.model.TestQuestionEntity
import com.example.data.model.TestResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TestDao {
    @Query("SELECT * FROM tests ORDER BY createdAt DESC")
    fun getAllTests(): Flow<List<TestEntity>>

    @Query("SELECT * FROM tests WHERE id = :id")
    fun getTestById(id: String): Flow<TestEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTest(test: TestEntity)

    @Query("SELECT * FROM test_questions WHERE testId = :testId")
    fun getQuestionsForTest(testId: String): Flow<List<TestQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<TestQuestionEntity>)

    @Query("SELECT * FROM test_results WHERE testId = :testId ORDER BY dateTaken DESC")
    fun getResultsForTest(testId: String): Flow<List<TestResultEntity>>

    @Query("SELECT * FROM test_results ORDER BY dateTaken DESC")
    fun getAllResults(): Flow<List<TestResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: TestResultEntity)
}
