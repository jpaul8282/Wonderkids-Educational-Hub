package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChildProfile
import com.example.data.model.StoredChatMessage
import com.example.data.repository.KidsRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "KidsChatbotVM"

enum class ChatLearningMode(
    val label: String,
    val emoji: String,
    val hint: String,
    val starterPrompts: List<String>
) {
    ALL_WONDERS(
        label = "All Wonders",
        emoji = "🌟",
        hint = "Ask me anything about school, animals, or space!",
        starterPrompts = listOf(
            "Why do stars twinkle at night? ✨",
            "Tell me 3 cool facts about dolphins! 🐬",
            "How do rainbows form after rain? 🌈"
        )
    ),
    MATH_HELPER(
        label = "Math Helper",
        emoji = "🔢",
        hint = "I can guide you step-by-step with math puzzles!",
        starterPrompts = listOf(
            "Explain fractions using a pizza! 🍕",
            "Help me practice 7 × 8 with a trick! 🚀",
            "Give me a fun math word puzzle! 🧮"
        )
    ),
    WORD_BUDDY(
        label = "Word & Story",
        emoji = "📚",
        hint = "Let's spell words, build stories, or learn new vocabulary!",
        starterPrompts = listOf(
            "Start a short adventure story about a brave fox! 🦊",
            "Give me a fun rhyming game! 🎵",
            "What does the word 'curious' mean? 📖"
        )
    ),
    SCIENCE_LAB(
        label = "Science Lab",
        emoji = "🔬",
        hint = "Explore planets, dinosaurs, plants, and experiments!",
        starterPrompts = listOf(
            "What is the biggest planet in our solar system? 🪐",
            "How do caterpillars turn into butterflies? 🦋",
            "Can we do a safe kitchen science experiment? 🧪"
        )
    ),
    RIDDLE_TIME(
        label = "Riddle Quiz",
        emoji = "🧩",
        hint = "Ready for kid-friendly brain teasers and trivia?",
        starterPrompts = listOf(
            "Give me a funny animal riddle! 🦁",
            "Quiz me on 3 easy science questions! 🎯",
            "Give me a tricky number pattern to solve! 🔍"
        )
    )
}

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val topicEmoji: String = "🤖",
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface ChatbotUiState {
    data object Idle : ChatbotUiState
    data object Loading : ChatbotUiState
    data class Streaming(val partialText: String) : ChatbotUiState
    data object Success : ChatbotUiState
    data class Error(val message: String) : ChatbotUiState
}

class KidsChatbotViewModel : ViewModel() {

    private var currentChild: ChildProfile? = null
    private var repository: KidsRepository? = null
    private var loadedChildId: Long? = null

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 600
            },
            systemInstruction = content {
                text(buildSystemInstruction(currentChild))
            }
        )
    }

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<ChatbotUiState>(ChatbotUiState.Idle)
    val uiState: StateFlow<ChatbotUiState> = _uiState.asStateFlow()

    private val _selectedMode = MutableStateFlow(ChatLearningMode.ALL_WONDERS)
    val selectedMode: StateFlow<ChatLearningMode> = _selectedMode.asStateFlow()

    private val _lastUserPrompt = MutableStateFlow<String?>(null)

    init {
        seedGreeting(null)
    }

    fun attachRepository(repo: KidsRepository) {
        if (repository === repo) return
        repository = repo
        currentChild?.let { loadHistoryForChild(it, forceReload = true) }
    }

    fun updateActiveChild(child: ChildProfile?) {
        val previousId = currentChild?.id
        currentChild = child
        if (child != null && (previousId != child.id || loadedChildId != child.id)) {
            if (repository != null) {
                loadHistoryForChild(child, forceReload = false)
            } else if (previousId != child.id && _messages.value.size <= 1) {
                seedGreeting(child)
            }
        } else if (child == null && previousId != null) {
            loadedChildId = null
            seedGreeting(null)
        }
    }

    private fun loadHistoryForChild(child: ChildProfile, forceReload: Boolean) {
        val repo = repository ?: return
        if (!forceReload && loadedChildId == child.id) return
        loadedChildId = child.id
        viewModelScope.launch(Dispatchers.IO) {
            val saved = repo.getChatMessagesForChildDirect(child.id)
            withContext(Dispatchers.Main) {
                if (currentChild?.id != child.id) return@withContext
                if (saved.isEmpty()) {
                    seedGreeting(child)
                } else {
                    val greeting = buildGreetingMessage(child)
                    val restored = saved.map {
                        ChatMessage(
                            id = "db_${it.id}",
                            text = it.text,
                            isFromUser = it.isFromUser,
                            topicEmoji = it.topicEmoji,
                            timestamp = it.timestamp
                        )
                    }
                    _messages.value = listOf(greeting) + restored
                }
            }
        }
    }

    fun selectMode(mode: ChatLearningMode) {
        _selectedMode.value = mode
    }

    fun clearConversation() {
        _uiState.value = ChatbotUiState.Idle
        _lastUserPrompt.value = null
        val childId = currentChild?.id
        val repo = repository
        if (childId != null && repo != null) {
            viewModelScope.launch(Dispatchers.IO) {
                repo.clearChatMessagesForChild(childId)
            }
        }
        seedGreeting(currentChild)
    }

    private fun buildGreetingMessage(child: ChildProfile?): ChatMessage {
        val name = child?.name ?: "Explorer"
        val grade = child?.gradeLevel ?: "School"
        return ChatMessage(
            id = "welcome_${child?.id ?: 0L}",
            text = "Hi $name! 🌟 I'm WonderBuddy, your friendly AI learning companion! Whether you're exploring $grade math, spelling, dinosaurs, or space riddles, ask me anything and we'll discover the answer together! 🚀",
            isFromUser = false,
            topicEmoji = "🤖"
        )
    }

    private fun seedGreeting(child: ChildProfile?) {
        _messages.value = listOf(buildGreetingMessage(child))
    }

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return
        if (_uiState.value is ChatbotUiState.Loading || _uiState.value is ChatbotUiState.Streaming) return

        _lastUserPrompt.value = trimmed
        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            text = trimmed,
            isFromUser = true
        )
        _messages.value = _messages.value + userMsg
        persistMessage(userMsg)
        streamModelReply(trimmed)
    }

    private fun persistMessage(message: ChatMessage) {
        val childId = currentChild?.id ?: return
        val repo = repository ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repo.saveChatMessage(
                StoredChatMessage(
                    childId = childId,
                    text = message.text,
                    isFromUser = message.isFromUser,
                    topicEmoji = message.topicEmoji,
                    timestamp = message.timestamp
                )
            )
        }
    }

    fun retryLastMessage() {
        val prompt = _lastUserPrompt.value ?: return
        if (_uiState.value is ChatbotUiState.Loading || _uiState.value is ChatbotUiState.Streaming) return
        streamModelReply(prompt)
    }

    private fun streamModelReply(latestPrompt: String) {
        viewModelScope.launch {
            _uiState.value = ChatbotUiState.Loading
            val accumulatedText = StringBuilder()

            try {
                // Build multi-turn conversation history excluding the static welcome banner
                val modeContext = _selectedMode.value
                val childContext = currentChild?.let {
                    "Learner: ${it.name}, Age ${it.age}, Grade: ${it.gradeLevel}. Mode: ${modeContext.label}."
                } ?: "Learner Mode: ${modeContext.label}."

                val historyContents = mutableListOf<Content>()
                historyContents.add(
                    content("user") {
                        text("Context for this study session: $childContext Keep replies kid-safe, friendly, clear, and educational.")
                    }
                )
                historyContents.add(
                    content("model") {
                        text("Got it! I'm ready to help with ${modeContext.label} in a fun, encouraging, and age-appropriate way!")
                    }
                )

                // Add prior turns (excluding the initial greeting and the just-appended latest user message)
                val historySlice = _messages.value.drop(1).dropLast(1).takeLast(12)
                for (msg in historySlice) {
                    val role = if (msg.isFromUser) "user" else "model"
                    historyContents.add(content(role) { text(msg.text) })
                }

                // Append the current user question
                historyContents.add(content("user") { text(latestPrompt) })

                withTimeout(60_000L) {
                    model.generateContentStream(historyContents).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulatedText.append(chunkText)
                            _uiState.value = ChatbotUiState.Streaming(accumulatedText.toString())
                        }
                    }
                }

                val finalReply = accumulatedText.toString().trim()
                if (finalReply.isNotBlank()) {
                    val botMsg = ChatMessage(
                        id = "bot_${System.currentTimeMillis()}",
                        text = finalReply,
                        isFromUser = false,
                        topicEmoji = modeContext.emoji
                    )
                    _messages.value = _messages.value + botMsg
                    persistMessage(botMsg)
                    _uiState.value = ChatbotUiState.Success
                } else {
                    _uiState.value = ChatbotUiState.Error(
                        "WonderBuddy didn't get a response back. Please try asking again!"
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chatbot streaming timed out", e)
                _uiState.value = ChatbotUiState.Error(
                    "WonderBuddy took too long to think (60s timeout). Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI chatbot error", e)
                _uiState.value = ChatbotUiState.Error(
                    e.localizedMessage ?: "WonderBuddy hit a snag connecting to Gemini AI. Please try again."
                )
            }
        }
    }

    private fun buildSystemInstruction(child: ChildProfile?): String {
        val childSummary = if (child != null) {
            "You are talking to ${child.name}, who is ${child.age} years old (${child.gradeLevel})."
        } else {
            "You are talking to a curious young student (ages 4-11)."
        }
        return """
            You are WonderBuddy, a warm, cheerful, patient, and safe AI tutor inside the WonderKids educational app.
            $childSummary
            Core rules:
            1. Always be 100% child-safe, wholesome, kind, and encouraging. Never discuss violence, adult topics, scary themes, or unsafe activities.
            2. Match vocabulary and explanation complexity to a child's reading level. Use short paragraphs, clear bullet steps, and friendly emojis (🌟, 🚀, 📚, 🧠, 🎨).
            3. When a child asks a homework or math question, guide them step-by-step so they actually learn the concept—celebrate their curiosity!
            4. Keep responses concise (around 3–6 short sentences unless they ask for a story) and end with an engaging follow-up question or mini-challenge when helpful.
            5. If asked anything inappropriate or unsafe for kids, gently redirect to fun learning topics like space, animals, math puzzles, or stories.
        """.trimIndent()
    }
}
