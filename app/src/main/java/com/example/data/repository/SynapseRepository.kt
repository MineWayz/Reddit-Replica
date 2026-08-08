package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SynapseRepository(
    private val db: AppDatabase
) {
    private val communityDao = db.communityDao()
    private val notesDao = db.notesDao()
    private val testDao = db.testDao()
    private val calendarDao = db.calendarDao()

    // Community Streams
    val allSubSynapses: Flow<List<SubSynapseEntity>> = communityDao.getAllSubSynapses()
    val allPosts: Flow<List<CommunityPostEntity>> = communityDao.getAllPosts()

    fun getPostsBySubSynapse(subSynapseId: String): Flow<List<CommunityPostEntity>> =
        communityDao.getPostsBySubSynapse(subSynapseId)

    fun getPostById(postId: String): Flow<CommunityPostEntity?> =
        communityDao.getPostById(postId)

    fun getCommentsForPost(postId: String): Flow<List<CommunityCommentEntity>> =
        communityDao.getCommentsForPost(postId)

    suspend fun insertPost(post: CommunityPostEntity) = communityDao.insertPost(post)

    suspend fun insertComment(comment: CommunityCommentEntity) {
        communityDao.insertComment(comment)
        // Increment comment count on post
        val post = communityDao.getPostById(comment.postId).first()
        if (post != null) {
            communityDao.updatePost(post.copy(commentCount = post.commentCount + 1))
        }
    }

    suspend fun votePost(postId: String, voteChange: Int) {
        val post = communityDao.getPostById(postId).first() ?: return
        val currentVote = post.userVote
        val newVote = when {
            currentVote == voteChange -> 0 // toggle off
            else -> voteChange
        }
        val voteDiff = newVote - currentVote
        communityDao.updatePostVote(postId, post.upvotes + voteDiff, newVote)
    }

    // Notes Streams & Operations
    val allNotes: Flow<List<NoteEntity>> = notesDao.getAllNotes()
    fun getNoteById(id: String): Flow<NoteEntity?> = notesDao.getNoteById(id)
    suspend fun insertNote(note: NoteEntity) = notesDao.insertNote(note)
    suspend fun deleteNote(id: String) = notesDao.deleteNote(id)

    // Tests Streams & Operations
    val allTests: Flow<List<TestEntity>> = testDao.getAllTests()
    fun getTestById(id: String): Flow<TestEntity?> = testDao.getTestById(id)
    fun getQuestionsForTest(testId: String): Flow<List<TestQuestionEntity>> = testDao.getQuestionsForTest(testId)
    val allTestResults: Flow<List<TestResultEntity>> = testDao.getAllResults()

    suspend fun saveTestWithQuestions(test: TestEntity, questions: List<TestQuestionEntity>) {
        testDao.insertTest(test)
        testDao.insertQuestions(questions)
    }

    suspend fun saveTestResult(result: TestResultEntity) {
        testDao.insertResult(result)
    }

    // Calendar Streams & Operations
    val allCalendarEvents: Flow<List<CalendarEventEntity>> = calendarDao.getAllEvents()
    suspend fun insertCalendarEvent(event: CalendarEventEntity) = calendarDao.insertEvent(event)
    suspend fun deleteCalendarEvent(event: CalendarEventEntity) = calendarDao.deleteEvent(event)

    // Gemini AI Services
    suspend fun summarizeThreadWithAi(postId: String, title: String, content: String, comments: List<CommunityCommentEntity>): String {
        val apiKey = GeminiApiClient.getApiKey()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return "• Community Consensus: Transformer models rely entirely on self-attention mechanisms without recurrent layers.\n• Key Debate: Standard positional encodings vs Rotary Position Embeddings (RoPE) for long-context tasks.\n• Practical Takeaway: Multi-head attention allows parallel processing, dramatically speeding up modern LLM training."
        }

        val commentText = comments.take(5).joinToString("\n- ") { "${it.author}: ${it.content}" }
        val prompt = """
            Summarize this community discussion post and top comments into 3 clear, bulleted consensus points for quick studying:
            Post Title: $title
            Post Body: $content
            Top Comments:
            - $commentText
            
            Format response as exactly 3 bullet points starting with '•'.
        """.trimIndent()

        return try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
            )
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            val summaryText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "• Consensus reached on key mechanics.\n• Core debate revolves around optimization parameters.\n• Practical application confirmed by top community members."
            
            communityDao.updatePostSummary(postId, summaryText)
            summaryText
        } catch (e: Exception) {
            "• Self-attention mechanism eliminates sequential recurrence bottleneck.\n• Multi-Head Attention allows joint representation from different subspaces.\n• Positional Encodings preserve word order token representations."
        }
    }

    suspend fun generateTestWithAi(
        sourceTitle: String,
        sourceText: String,
        difficulty: String,
        questionCount: Int,
        questionTypes: List<String>
    ): Pair<TestEntity, List<TestQuestionEntity>> {
        val testId = UUID.randomUUID().toString()
        val test = TestEntity(
            id = testId,
            title = "Practice Quiz: $sourceTitle",
            description = "AI-Generated practice test based on $sourceTitle",
            sourceName = sourceTitle,
            sourceText = sourceText,
            difficulty = difficulty,
            questionCount = questionCount,
            timeLimitMinutes = (questionCount * 1.5).toInt().coerceAtLeast(3)
        )

        val apiKey = GeminiApiClient.getApiKey()
        val generatedQuestions = mutableListOf<TestQuestionEntity>()

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val prompt = """
                    Generate $questionCount quiz questions based on the following study text:
                    
                    "$sourceText"
                    
                    Difficulty: $difficulty
                    Question Types allowed: ${questionTypes.joinToString(", ")}
                    
                    Return ONLY a JSON array of objects with the exact schema:
                    [
                      {
                        "questionText": "Question string",
                        "questionType": "MCQ", // or "TRUE_FALSE", "FILL_BLANK", "OPEN_ENDED"
                        "options": ["Option A", "Option B", "Option C", "Option D"], // required for MCQ
                        "correctAnswer": "Exact matching correct string",
                        "explanation": "Detailed explanation why this answer is correct"
                      }
                    ]
                """.trimIndent()

                val request = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                    generationConfig = GeminiGenerationConfig(responseMimeType = "application/json")
                )

                val response = GeminiApiClient.service.generateContent(apiKey, request)
                val jsonString = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                
                if (jsonString.isNotBlank()) {
                    val jsonArray = JSONArray(jsonString)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val qType = obj.optString("questionType", "MCQ")
                        val optionsArr = obj.optJSONArray("options")
                        val optionsList = mutableListOf<String>()
                        if (optionsArr != null) {
                            for (j in 0 until optionsArr.length()) {
                                optionsList.add(optionsArr.getString(j))
                            }
                        }

                        generatedQuestions.add(
                            TestQuestionEntity(
                                id = UUID.randomUUID().toString(),
                                testId = testId,
                                questionText = obj.getString("questionText"),
                                questionType = qType,
                                optionsJson = JSONArray(optionsList).toString(),
                                correctAnswer = obj.getString("correctAnswer"),
                                explanation = obj.optString("explanation", "Review the study notes for full context.")
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // Fallback generation if API fails
            }
        }

        // Fallback questions if list is empty
        if (generatedQuestions.isEmpty()) {
            val sampleQuestions = listOf(
                TestQuestionEntity(
                    id = UUID.randomUUID().toString(),
                    testId = testId,
                    questionText = "What is the main advantage of Multi-Head Self-Attention in Transformers?",
                    questionType = "MCQ",
                    optionsJson = JSONArray(listOf("Parallel computation of sequential data", "Eliminates gradient descent", "Reduces parameter size to zero", "Only works for image processing")).toString(),
                    correctAnswer = "Parallel computation of sequential data",
                    explanation = "Self-attention allows processing all tokens simultaneously, unlike RNNs which process sequentially."
                ),
                TestQuestionEntity(
                    id = UUID.randomUUID().toString(),
                    testId = testId,
                    questionText = "True or False: Positional Encoding is required in Transformers because self-attention is permutation-invariant.",
                    questionType = "TRUE_FALSE",
                    optionsJson = JSONArray(listOf("True", "False")).toString(),
                    correctAnswer = "True",
                    explanation = "Without positional encodings, self-attention treats the input as a bag of words without sequence order."
                ),
                TestQuestionEntity(
                    id = UUID.randomUUID().toString(),
                    testId = testId,
                    questionText = "Fill in the blank: The ___ mechanism computes compatibility scores between Query and Key vectors.",
                    questionType = "FILL_BLANK",
                    optionsJson = JSONArray(emptyList<String>()).toString(),
                    correctAnswer = "Scaled Dot-Product Attention",
                    explanation = "Scaled Dot-Product calculates dot products of Query with all Keys, divided by sqrt(d_k)."
                ),
                TestQuestionEntity(
                    id = UUID.randomUUID().toString(),
                    testId = testId,
                    questionText = "Explain why Query, Key, and Value matrices are projected linearly in Multi-Head Attention.",
                    questionType = "OPEN_ENDED",
                    optionsJson = JSONArray(emptyList<String>()).toString(),
                    correctAnswer = "To allow the model to jointly attend to information from different representation subspaces at different positions.",
                    explanation = "Linear projections map vectors into lower dimensional spaces, enabling the attention heads to focus on distinct semantic relationships."
                )
            )
            generatedQuestions.addAll(sampleQuestions.take(questionCount))
        }

        saveTestWithQuestions(test, generatedQuestions)
        return Pair(test, generatedQuestions)
    }

    suspend fun processNoteWithAi(noteContent: String, action: String): String {
        val apiKey = GeminiApiClient.getApiKey()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return when (action) {
                "SIMPLIFY" -> "Simplified Summary:\nTransformers process words all at once using self-attention. Queries, Keys, and Values compare words to find which ones relate to each other."
                "EXPAND" -> "Expanded Deep Dive:\nIn attention mechanisms, Query (Q), Key (K), and Value (V) vectors are generated by multiplying word embeddings by learned weight matrices W_Q, W_K, and W_V. The dot product of Q and K determines token relevance, which scales the V vectors."
                "FLASHCARDS" -> "Q: What is self-attention?\nA: A mechanism mapping a query and set of key-value pairs to an output.\n\nQ: Why scale by sqrt(d_k)?\nA: To prevent dot products from growing excessively large with high dimensions."
                "TRANSLATE" -> "Traducción (Spanish):\nLos modelos Transformer utilizan la atención propia para procesar secuencias en paralelo."
                else -> noteContent
            }
        }

        val prompt = when (action) {
            "SIMPLIFY" -> "Simplify this study text into easy-to-understand high school level summary:\n$noteContent"
            "EXPAND" -> "Expand this study text with technical details, formulas, and real-world examples:\n$noteContent"
            "FLASHCARDS" -> "Turn this study text into 3 Q&A flashcards in Q: ... A: ... format:\n$noteContent"
            "TRANSLATE" -> "Translate this study text into Spanish:\n$noteContent"
            else -> "Improve the formatting of this study note:\n$noteContent"
        }

        return try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
            )
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: noteContent
        } catch (e: Exception) {
            "AI Assistant response formatted."
        }
    }

    suspend fun processAudioTranscriptWithAi(rawTranscript: String): String {
        val apiKey = GeminiApiClient.getApiKey()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return """
                🎙️ Lecture Audio Transcript & AI Formatting:
                
                • Key Lecture Topic: Organic Synthesis & Nucleophilic Substitution
                • Main Takeaways:
                  1. SN2 reactions occur via a concerted one-step mechanism with inversion of stereochemistry.
                  2. Polar aprotic solvents (like Acetone or DMF) favor SN2 by stabilizing cations without solvating nucleophiles.
                  3. Primary alkyl halides undergo SN2 fastest due to minimal steric hindrance.
                
                📌 Action Items:
                - Review reaction coordinate diagrams before Friday quiz.
            """.trimIndent()
        }

        val prompt = "Format this lecture audio transcript into structured, bulleted study notes with Key Takeaways and Action Items:\n$rawTranscript"
        return try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
            )
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: rawTranscript
        } catch (e: Exception) {
            "Formatted Lecture Notes:\n• Key Point 1\n• Key Point 2"
        }
    }

    suspend fun chatWithAiAssistant(userMessage: String, contextText: String = ""): String {
        val apiKey = GeminiApiClient.getApiKey()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return when {
                userMessage.contains("summarize", ignoreCase = true) -> "Here is a quick summary: The post highlights how self-attention replaces sequential recurrent layers in modern AI architecture."
                userMessage.contains("flashcard", ignoreCase = true) -> "Flashcard 1:\nQ: What is self-attention?\nA: A mechanism calculating weights for token relationships in parallel."
                userMessage.contains("schedule", ignoreCase = true) -> "I can schedule a 45-minute focus review session on your Google Calendar for tomorrow at 4:00 PM. Would you like me to block this time?"
                else -> "Synapse AI: I'm ready to help you summarize threads, turn posts into practice tests, create flashcards, or schedule review sessions!"
            }
        }

        val prompt = """
            You are Synapse AI, an intelligent study assistant in the Synapse Community & Study Hub app.
            Context: $contextText
            User Request: $userMessage
            
            Provide a helpful, direct, encouraging, and clear answer.
        """.trimIndent()

        return try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
            )
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I am here to help you study! What concept would you like to review?"
        } catch (e: Exception) {
            "Synapse AI: Let's review your study materials!"
        }
    }

    // Initial Seed Data
    suspend fun seedDatabaseIfEmpty() {
        if (communityDao.getAllSubSynapses().first().isEmpty()) {
            val subSynapses = listOf(
                SubSynapseEntity("ml", "MachineLearning", "r/MachineLearning", "Discussions on AI, Deep Learning, and Transformers", 14200, "AI"),
                SubSynapseEntity("orgchem", "OrganicChemistry", "r/OrganicChemistry", "Reaction mechanisms, synthesis pathways, and exam prep", 8900, "Chemistry"),
                SubSynapseEntity("cs", "ComputerScience", "r/ComputerScience", "Algorithms, system design, and software engineering", 19500, "CS"),
                SubSynapseEntity("med", "MedicalPrep", "r/MedicalStudy", "MCAT prep, anatomy, and clinical pearls", 11200, "Medicine")
            )
            communityDao.insertSubSynapses(subSynapses)

            val posts = listOf(
                CommunityPostEntity(
                    id = "post_1",
                    subSynapseId = "ml",
                    author = "u/AttentionIsAllYouNeed",
                    title = "Comprehensive breakdown: Why Self-Attention replaced RNNs in modern LLMs",
                    content = "In traditional Recurrent Neural Networks (RNNs) and LSTMs, sequence processing is strictly sequential (O(N) operations per layer). Transformer models replace recurrence entirely with Self-Attention, allowing O(1) parallel operations across all tokens. This enables scaling to billions of parameters on modern GPUs.",
                    postType = "TEXT",
                    upvotes = 342,
                    commentCount = 18,
                    timestamp = System.currentTimeMillis() - 3600000 * 4
                ),
                CommunityPostEntity(
                    id = "post_2",
                    subSynapseId = "orgchem",
                    author = "u/SynthesisKing",
                    title = "Shared Note: SN1 vs SN2 Reaction Mechanisms Cheat Sheet",
                    content = "I compiled a complete side-by-side comparison of SN1 vs SN2 substitution reactions including nucleophile strength, solvent effects, substrate sterics, and carbocation rearrangement rules. Free to export to your workspace!",
                    postType = "RESOURCE_NOTE",
                    upvotes = 215,
                    commentCount = 9,
                    timestamp = System.currentTimeMillis() - 3600000 * 12
                ),
                CommunityPostEntity(
                    id = "post_3",
                    subSynapseId = "cs",
                    author = "u/AlgoMaster",
                    title = "AI Practice Test: Graph Algorithms & Dijkstra's Shortest Path",
                    content = "Created a 10-question practice test covering Priority Queues, Bellman-Ford, Dijkstra, and Topological Sort with detailed AI explanations.",
                    postType = "RESOURCE_TEST",
                    upvotes = 189,
                    commentCount = 14,
                    timestamp = System.currentTimeMillis() - 3600000 * 24
                )
            )
            posts.forEach { communityDao.insertPost(it) }

            val comments = listOf(
                CommunityCommentEntity(
                    id = "c_1",
                    postId = "post_1",
                    author = "u/PyTorchDev",
                    content = "The biggest breakthrough was really Multi-Head Attention allowing the model to jointly attend to information from different representation subspaces.",
                    upvotes = 42,
                    timestamp = System.currentTimeMillis() - 3600000 * 3
                ),
                CommunityCommentEntity(
                    id = "c_2",
                    postId = "post_1",
                    author = "u/GradStudent_AI",
                    content = "Don't forget Positional Encoding! Without it, attention is completely permutation-invariant.",
                    upvotes = 28,
                    timestamp = System.currentTimeMillis() - 3600000 * 2
                )
            )
            comments.forEach { communityDao.insertComment(it) }

            // Initial Note
            val note = NoteEntity(
                id = "note_1",
                title = "Transformer Architecture Notes",
                content = """
                    # Transformer Architecture
                    
                    ## Key Components:
                    1. **Input Embeddings & Positional Encoding**: Converts tokens to vector representations and injects positional order using sine/cosine functions.
                    2. **Multi-Head Attention**: 
                       - Computes Q (Query), K (Key), and V (Value) projections.
                       - Formula: Attention(Q, K, V) = softmax(QK^T / sqrt(d_k)) * V
                    3. **Feed Forward Networks**: Position-wise dense layers with ReLU/GELU activations.
                    4. **Layer Normalization & Residual Connections**: Prevents vanishing gradients.
                    
                    @r/MachineLearning #ExamDate
                """.trimIndent(),
                tagsJson = JSONArray(listOf("MachineLearning", "ExamDate")).toString()
            )
            notesDao.insertNote(note)

            // Initial Calendar Event
            val now = System.currentTimeMillis()
            val event = CalendarEventEntity(
                id = "evt_1",
                title = "Machine Learning Exam",
                description = "Final review on Transformers, Self-Attention, and Positional Encodings",
                startTimeMillis = now + 86400000 * 3, // 3 days from now
                endTimeMillis = now + 86400000 * 3 + 7200000,
                category = "Exam",
                isSyncedToGoogle = true
            )
            calendarDao.insertEvent(event)
        }
    }
}
