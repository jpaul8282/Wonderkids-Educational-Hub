package com.example.ui.kids

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ChildProfile
import com.example.data.repository.KidsRepository
import com.example.ui.components.AvatarHelper
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.PlayfulCoral
import com.example.ui.theme.PlayfulGreen
import com.example.ui.theme.PlayfulPurple
import com.example.ui.theme.PlayfulSky
import com.example.ui.theme.PrimaryKids
import com.example.ui.viewmodel.ChatLearningMode
import com.example.ui.viewmodel.ChatMessage
import com.example.ui.viewmodel.ChatbotUiState
import com.example.ui.viewmodel.KidsChatbotViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KidsChatbotScreen(
    activeChild: ChildProfile?,
    onBack: () -> Unit,
    repository: KidsRepository? = null,
    initialPrompt: String? = null,
    onInitialPromptConsumed: () -> Unit = {},
    chatbotViewModel: KidsChatbotViewModel = viewModel()
) {
    val context = LocalContext.current
    val messages by chatbotViewModel.messages.collectAsStateWithLifecycle()
    val uiState by chatbotViewModel.uiState.collectAsStateWithLifecycle()
    val selectedMode by chatbotViewModel.selectedMode.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var ttsEnabled by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                engine?.setPitch(1.08f)
                engine?.setSpeechRate(0.95f)
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(repository) {
        if (repository != null) {
            chatbotViewModel.attachRepository(repository)
        }
    }

    LaunchedEffect(activeChild?.id) {
        chatbotViewModel.updateActiveChild(activeChild)
    }

    LaunchedEffect(initialPrompt) {
        val prompt = initialPrompt?.trim()
        if (!prompt.isNullOrEmpty()) {
            chatbotViewModel.sendMessage(prompt)
            onInitialPromptConsumed()
        }
    }

    // Auto-scroll when messages update or streaming progresses
    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Read aloud new AI replies if auto-voice is enabled
    LaunchedEffect(messages.size) {
        val last = messages.lastOrNull()
        if (ttsEnabled && ttsReady && last != null && !last.isFromUser) {
            val cleanText = last.text.replace(Regex("[^\\p{L}\\p{N}\\p{P}\\p{Z}]"), "")
            tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, last.id)
        }
    }

    val isGenerating = uiState is ChatbotUiState.Loading || uiState is ChatbotUiState.Streaming

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(PrimaryKids, PlayfulPurple))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "WonderBuddy AI",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = ParentNavy
                                )
                            )
                            Text(
                                text = if (activeChild != null) {
                                    "Learning Buddy for ${activeChild.name} • Age ${activeChild.age}"
                                } else {
                                    "Safe Kids Learning Companion"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF386B3B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            tts.stop()
                            onBack()
                        },
                        modifier = Modifier.testTag("chatbot_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ParentNavy
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            ttsEnabled = !ttsEnabled
                            if (!ttsEnabled) tts.stop()
                        },
                        modifier = Modifier.testTag("chatbot_tts_toggle")
                    ) {
                        Icon(
                            imageVector = if (ttsEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (ttsEnabled) "Mute Read Aloud" else "Enable Read Aloud",
                            tint = if (ttsEnabled) PrimaryKids else Color(0xFF64748B)
                        )
                    }
                    IconButton(
                        onClick = {
                            tts.stop()
                            chatbotViewModel.clearConversation()
                        },
                        modifier = Modifier.testTag("chatbot_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New Chat",
                            tint = ParentNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = "Ask WonderBuddy a question...",
                                    fontSize = 14.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryKids,
                                unfocusedBorderColor = Color(0xFFDCE5DB),
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC)
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (!isGenerating && inputText.isNotBlank()) {
                                        chatbotViewModel.sendMessage(inputText)
                                        inputText = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chatbot_input_field")
                        )

                        Button(
                            onClick = {
                                if (!isGenerating && inputText.isNotBlank()) {
                                    chatbotViewModel.sendMessage(inputText)
                                    inputText = ""
                                }
                            },
                            enabled = !isGenerating && inputText.isNotBlank(),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryKids,
                                disabledContainerColor = Color(0xFFCBD5E1)
                            ),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("chatbot_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send Question",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF7FAF6)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Safe Mode & Learning Topic Modes Bar
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(bottom = 10.dp)) {
                    // Child-safe guardrail indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEDF3EB))
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = Color(0xFF386B3B),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kid-Safe AI Mode • Step-by-Step Study Support",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF386B3B),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                        Text(
                            text = selectedMode.emoji,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Mode Selector Chips
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ChatLearningMode.values()) { mode ->
                            val isSelected = selectedMode == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = { chatbotViewModel.selectMode(mode) },
                                label = {
                                    Text(
                                        text = "${mode.emoji} ${mode.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryKids,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFFF8FAFC),
                                    labelColor = ParentNavy
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("chat_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Messages + Quick Prompts List
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("chatbot_messages_list")
            ) {
                items(messages, key = { it.id }) { message ->
                    ChatMessageBubble(
                        message = message,
                        childAvatarEmoji = activeChild?.let { AvatarHelper.getAvatar(it.avatarId).emoji } ?: "🦊",
                        onSpeakMessage = { textToSpeak ->
                            if (ttsReady) {
                                val clean = textToSpeak.replace(Regex("[^\\p{L}\\p{N}\\p{P}\\p{Z}]"), "")
                                tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, message.id)
                            }
                        }
                    )
                }

                // Quick Starter Prompts (shown when chat just started or idle)
                if (messages.size <= 2 && !isGenerating) {
                    item {
                        StarterPromptsCard(
                            mode = selectedMode,
                            onPromptTap = { starter ->
                                chatbotViewModel.sendMessage(starter)
                            }
                        )
                    }
                }

                // Loading / Streaming indicator bubble
                if (uiState is ChatbotUiState.Loading) {
                    item {
                        WonderBuddyThinkingBubble()
                    }
                } else if (uiState is ChatbotUiState.Streaming) {
                    val streamingState = uiState as ChatbotUiState.Streaming
                    item {
                        ChatMessageBubble(
                            message = ChatMessage(
                                id = "streaming_bubble",
                                text = streamingState.partialText,
                                isFromUser = false,
                                topicEmoji = selectedMode.emoji
                            ),
                            childAvatarEmoji = "🦊",
                            isStreaming = true,
                            onSpeakMessage = {}
                        )
                    }
                }

                // Transparent Error Card with Retry
                if (uiState is ChatbotUiState.Error) {
                    val errorState = uiState as ChatbotUiState.Error
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, PlayfulCoral.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                .testTag("chatbot_error_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = PlayfulCoral,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Oops! WonderBuddy couldn't reach Gemini",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF991B1B)
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = errorState.message,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF7F1D1D))
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { chatbotViewModel.retryLastMessage() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PlayfulCoral),
                                    modifier = Modifier.testTag("chatbot_retry_button")
                                ) {
                                    Text("Try Again 🔄", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    childAvatarEmoji: String,
    isStreaming: Boolean = false,
    onSpeakMessage: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!message.isFromUser) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(PrimaryKids, PlayfulSky))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = message.topicEmoji, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.isFromUser) 20.dp else 4.dp,
                bottomEnd = if (message.isFromUser) 4.dp else 20.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isFromUser) PrimaryKids else Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .widthIn(max = 310.dp)
                .then(
                    if (!message.isFromUser) {
                        Modifier.border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp))
                    } else Modifier
                )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = message.text + if (isStreaming) " ▌" else "",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (message.isFromUser) Color.White else ParentNavy,
                        lineHeight = 21.sp
                    )
                )

                if (!message.isFromUser && !isStreaming) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFEDF3EB))
                                .clickable { onSpeakMessage(message.text) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Read aloud",
                                tint = Color(0xFF386B3B),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Listen",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF386B3B),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        if (message.isFromUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEF3C7))
                    .border(1.dp, Color(0xFFF59E0B), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = childAvatarEmoji, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun StarterPromptsCard(
    mode: ChatLearningMode,
    onPromptTap: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(20.dp))
            .testTag("chatbot_starter_prompts")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PlayfulPurple,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tap a fun idea for ${mode.label}:",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = ParentNavy
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                mode.starterPrompts.forEach { prompt ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF1F5F9))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                            .clickable { onPromptTap(prompt) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ParentNavy,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WonderBuddyThinkingBubble() {
    val transition = rememberInfiniteTransition(label = "thinking")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .scale(pulse)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(PrimaryKids, PlayfulPurple))),
            contentAlignment = Alignment.Center
        ) {
            Text("🤖", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(18.dp))
        ) {
            Text(
                text = "WonderBuddy is thinking... ✨",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = PlayfulPurple,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}
