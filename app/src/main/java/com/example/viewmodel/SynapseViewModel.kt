package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.SynapseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class TestMakerState {
    object Idle : TestMakerState()
    object Configuring : TestMakerState()
    object Generating : TestMakerState()
    data class TakingTest(val test: TestEntity, val questions: List<TestQuestionEntity>, val currentQuestionIndex: Int = 0, val userAnswers: Map<Int, String> = emptyMap(), val elapsedSeconds: Int = 0) : TestMakerState()
    data class TestResult(val result: TestResultEntity, val test: TestEntity, val questions: List<TestQuestionEntity>, val userAnswers: Map<Int, String>) : TestMakerState()
}

class SynapseViewModel(application: Application) : AndroidViewModel(application) {
    val repository: SynapseRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = SynapseRepository(db)
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // Community Feed State
    val subSynapses: StateFlow<List<SubSynapseEntity>> = repository.allSubSynapses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedSubSynapseId = MutableStateFlow<String?>(null)

    val posts: StateFlow<List<CommunityPostEntity>> = combine(
        repository.allPosts,
        selectedSubSynapseId
    ) { posts, subId ->
        if (subId.isNullOrEmpty()) posts else posts.filter { it.subSynapseId == subId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedPostId = MutableStateFlow<String?>(null)

    val selectedPost: StateFlow<CommunityPostEntity?> = combine(
        repository.allPosts,
        selectedPostId
    ) { posts, id ->
        posts.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val postComments: StateFlow<List<CommunityCommentEntity>> = selectedPostId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getCommentsForPost(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isSummarizingThread = MutableStateFlow(false)

    fun selectSubSynapse(subId: String?) {
        selectedSubSynapseId.value = subId
    }

    fun selectPost(postId: String?) {
        selectedPostId.value = postId
    }

    fun votePost(postId: String, vote: Int) {
        viewModelScope.launch {
            repository.votePost(postId, vote)
        }
    }

    fun addComment(postId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val comment = CommunityCommentEntity(
                id = UUID.randomUUID().toString(),
                postId = postId,
                author = "u/StudentPro",
                content = text,
                upvotes = 1,
                userVote = 1,
                timestamp = System.currentTimeMillis()
            )
            repository.insertComment(comment)
        }
    }

    fun createPost(subSynapseId: String, title: String, content: String, postType: String = "TEXT") {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            val post = CommunityPostEntity(
                id = UUID.randomUUID().toString(),
                subSynapseId = subSynapseId,
                author = "u/StudentPro",
                title = title,
                content = content,
                postType = postType,
                upvotes = 1,
                userVote = 1,
                timestamp = System.currentTimeMillis()
            )
            repository.insertPost(post)
        }
    }

    fun summarizeCurrentThread() {
        val post = selectedPost.value ?: return
        val comments = postComments.value
        isSummarizingThread.value = true
        viewModelScope.launch {
            repository.summarizeThreadWithAi(post.id, post.title, post.content, comments)
            isSummarizingThread.value = false
        }
    }

    fun exportPostToNotes(post: CommunityPostEntity) {
        viewModelScope.launch {
            val note = NoteEntity(
                id = UUID.randomUUID().toString(),
                title = "Exported: ${post.title}",
                content = "# ${post.title}\n\n**Source:** ${post.author} in Synapse Feed\n\n${post.content}\n\n@CommunityFeed",
                linkedThreadId = post.id
            )
            repository.insertNote(note)
            showToastMessage("Saved to Notes workspace!")
        }
    }

    fun exportPostToCalendar(post: CommunityPostEntity) {
        viewModelScope.launch {
            val event = CalendarEventEntity(
                id = UUID.randomUUID().toString(),
                title = "Study: ${post.title.take(30)}",
                description = "Review community discussion post: ${post.title}",
                startTimeMillis = System.currentTimeMillis() + 86400000, // Tomorrow
                endTimeMillis = System.currentTimeMillis() + 86400000 + 3600000,
                category = "Study Block",
                linkedNoteOrTestId = post.id
            )
            repository.insertCalendarEvent(event)
            showToastMessage("Scheduled review block in Calendar!")
        }
    }

    // Notes State
    val allNotes: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedNote = MutableStateFlow<NoteEntity?>(null)
    val isProcessingAiNoteAction = MutableStateFlow(false)

    fun saveNote(title: String, content: String, existingNoteId: String? = null) {
        viewModelScope.launch {
            val note = NoteEntity(
                id = existingNoteId ?: UUID.randomUUID().toString(),
                title = title.ifBlank { "Untitled Note" },
                content = content,
                updatedAt = System.currentTimeMillis()
            )
            repository.insertNote(note)
            selectedNote.value = note
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
            showToastMessage("Note deleted")
        }
    }

    fun applyAiNoteAction(action: String, currentContent: String, onResult: (String) -> Unit) {
        isProcessingAiNoteAction.value = true
        viewModelScope.launch {
            val result = repository.processNoteWithAi(currentContent, action)
            isProcessingAiNoteAction.value = false
            onResult(result)
        }
    }

    fun processAudioLectureRecord(rawTranscript: String, onCompleted: (String) -> Unit) {
        isProcessingAiNoteAction.value = true
        viewModelScope.launch {
            val formattedNotes = repository.processAudioTranscriptWithAi(rawTranscript)
            isProcessingAiNoteAction.value = false
            onCompleted(formattedNotes)
        }
    }

    // AI Test Maker State
    val testMakerState = MutableStateFlow<TestMakerState>(TestMakerState.Idle)
    val allTests: StateFlow<List<TestEntity>> = repository.allTests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allTestResults: StateFlow<List<TestResultEntity>> = repository.allTestResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startTestCreation(sourceTitle: String, sourceText: String, difficulty: String, questionCount: Int, questionTypes: List<String>) {
        testMakerState.value = TestMakerState.Generating
        viewModelScope.launch {
            val (test, questions) = repository.generateTestWithAi(
                sourceTitle = sourceTitle,
                sourceText = sourceText,
                difficulty = difficulty,
                questionCount = questionCount,
                questionTypes = questionTypes
            )
            testMakerState.value = TestMakerState.TakingTest(
                test = test,
                questions = questions
            )
        }
    }

    fun submitAnswer(questionIndex: Int, answer: String) {
        val state = testMakerState.value
        if (state is TestMakerState.TakingTest) {
            val newAnswers = state.userAnswers.toMutableMap()
            newAnswers[questionIndex] = answer
            testMakerState.value = state.copy(userAnswers = newAnswers)
        }
    }

    fun finishTest() {
        val state = testMakerState.value
        if (state is TestMakerState.TakingTest) {
            var correctCount = 0
            state.questions.forEachIndexed { index, question ->
                val userAnswer = state.userAnswers[index]?.trim() ?: ""
                if (userAnswer.equals(question.correctAnswer.trim(), ignoreCase = true)) {
                    correctCount++
                }
            }
            val percentage = ((correctCount.toFloat() / state.questions.size.coerceAtLeast(1)) * 100).toInt()
            val result = TestResultEntity(
                id = UUID.randomUUID().toString(),
                testId = state.test.id,
                scorePercentage = percentage,
                correctCount = correctCount,
                totalQuestions = state.questions.size,
                timeSpentSeconds = state.elapsedSeconds,
                detailedFeedback = if (percentage >= 80) "Outstanding job! You demonstrated deep comprehension." else "Good effort! Consider reviewing the concept breakdown in your Notes."
            )
            viewModelScope.launch {
                repository.saveTestResult(result)
                testMakerState.value = TestMakerState.TestResult(
                    result = result,
                    test = state.test,
                    questions = state.questions,
                    userAnswers = state.userAnswers
                )
            }
        }
    }

    fun publishTestToCommunity(test: TestEntity) {
        viewModelScope.launch {
            val post = CommunityPostEntity(
                id = UUID.randomUUID().toString(),
                subSynapseId = "cs",
                author = "u/StudentPro",
                title = "AI Practice Test: ${test.title}",
                content = "I generated a ${test.questionCount}-question practice test on ${test.sourceName} (${test.difficulty} difficulty). Try taking it to test your knowledge!",
                postType = "RESOURCE_TEST",
                resourceRefId = test.id,
                upvotes = 1,
                userVote = 1
            )
            repository.insertPost(post)
            showToastMessage("Published quiz to community feed!")
        }
    }

    // Calendar State
    val allCalendarEvents: StateFlow<List<CalendarEventEntity>> = repository.allCalendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isGoogleCalendarSynced = MutableStateFlow(true)

    fun insertCalendarEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repository.insertCalendarEvent(event)
        }
    }

    fun deleteCalendarEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repository.deleteCalendarEvent(event)
            showToastMessage("Event removed from calendar")
        }
    }

    fun toggleGoogleCalendarSync() {
        isGoogleCalendarSynced.value = !isGoogleCalendarSynced.value
        showToastMessage(if (isGoogleCalendarSynced.value) "Google Calendar 2-Way Sync Enabled" else "Google Calendar Sync Paused")
    }

    fun addSmartReviewSession(topicTitle: String, daysFromNow: Int = 1) {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis() + (86400000L * daysFromNow)
            val event = CalendarEventEntity(
                id = UUID.randomUUID().toString(),
                title = "Review: $topicTitle",
                description = "Smart AI Study Session scheduled based on quiz performance",
                startTimeMillis = startTime,
                endTimeMillis = startTime + 3600000L,
                category = "Review Session",
                isSyncedToGoogle = isGoogleCalendarSynced.value,
                colorHex = "#A855F7"
            )
            repository.insertCalendarEvent(event)
            showToastMessage("Smart review session scheduled on calendar!")
        }
    }

    // AI Assistant Floating Sheet State
    val isAssistantOpen = MutableStateFlow(false)
    val assistantMessages = MutableStateFlow<List<Pair<String, Boolean>>>( // Text, isUser
        listOf(
            "Hello! I am Synapse AI. How can I assist your study session today?" to false
        )
    )
    val isAssistantThinking = MutableStateFlow(false)

    fun sendAssistantQuery(userText: String, currentContext: String = "") {
        if (userText.isBlank()) return
        val currentList = assistantMessages.value.toMutableList()
        currentList.add(userText to true)
        assistantMessages.value = currentList
        isAssistantThinking.value = true

        viewModelScope.launch {
            val response = repository.chatWithAiAssistant(userText, currentContext)
            val updatedList = assistantMessages.value.toMutableList()
            updatedList.add(response to false)
            assistantMessages.value = updatedList
            isAssistantThinking.value = false
        }
    }

    // Toast Notification Banner
    val toastMessage = MutableStateFlow<String?>(null)
    fun showToastMessage(msg: String) {
        toastMessage.value = msg
    }
    fun clearToastMessage() {
        toastMessage.value = null
    }
}
