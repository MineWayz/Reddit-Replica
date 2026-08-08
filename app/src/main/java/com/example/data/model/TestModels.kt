package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tests")
data class TestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val sourceName: String, // e.g. "Note: Organic Chemistry", "r/MachineLearning Thread"
    val sourceText: String,
    val difficulty: String = "Medium", // "Easy", "Medium", "Hard"
    val questionCount: Int = 5,
    val timeLimitMinutes: Int = 10,
    val isPublished: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_questions")
data class TestQuestionEntity(
    @PrimaryKey val id: String,
    val testId: String,
    val questionText: String,
    val questionType: String, // "MCQ", "TRUE_FALSE", "FILL_BLANK", "OPEN_ENDED"
    val optionsJson: String = "[]", // List<String>
    val correctAnswer: String,
    val explanation: String
)

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey val id: String,
    val testId: String,
    val scorePercentage: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val timeSpentSeconds: Int,
    val detailedFeedback: String,
    val dateTaken: Long = System.currentTimeMillis()
)
