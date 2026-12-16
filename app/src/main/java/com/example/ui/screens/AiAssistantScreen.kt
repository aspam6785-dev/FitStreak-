package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.FitStreakSpeechController
import com.example.ai.VoiceListeningState
import com.example.model.AiGenerationState
import com.example.model.AiKnowledgeCategory
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.ChatSender
import com.example.model.FitStreakAiPrompts
import com.example.model.SuggestedQuestion
import com.example.ui.AiAssistantUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.compatBlur
import com.example.ui.components.rememberInteractionFeedback
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    aiState: AiAssistantUiState,
    onNavigateBack: () -> Unit,
    onSendMessage: (String) -> Boolean,
    onRegenerateLastResponse: () -> Unit,
    onStartNewChat: () -> Unit,
    onSelectConversation: (Long) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onClearAllConversations: () -> Unit,
    onDismissError: () -> Unit,
    onShowFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val palette = MaterialTheme.fitStreakPalette
    val reducedMotion = rememberReducedMotion()
    val feedback = rememberInteractionFeedback()

    var inputText by rememberSaveable { mutableStateOf("") }
    var selectedTopicFilter by rememberSaveable { mutableStateOf<AiKnowledgeCategory?>(null) }
    var showHistorySheet by rememberSaveable { mutableStateOf(false) }
    var showClearConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showClearAllHistoryDialog by rememberSaveable { mutableStateOf(false) }

    var voiceState by remember { mutableStateOf<VoiceListeningState>(VoiceListeningState.Idle) }
    val speechController = remember(context) {
        FitStreakSpeechController(
            context = context,
            onStateChanged = { nextState ->
                voiceState = nextState
                if (nextState is VoiceListeningState.Error) {
                    onShowFeedbackMessage(nextState.message)
                }
            },
            onFinalTranscript = { transcript ->
                inputText = if (inputText.isBlank()) transcript else "${inputText.trimEnd()} $transcript"
            }
        )
    }

    DisposableEffect(speechController) {
        onDispose { speechController.destroy() }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechController.startListening()
        } else {
            onShowFeedbackMessage("Microphone permission denied. You can still type your fitness question.")
        }
    }

    fun triggerVoiceInput() {
        feedback()
        if (!aiState.aiPreferences.voiceInputEnabled) {
            onShowFeedbackMessage("Voice input is turned off in Settings -> AI Assistant & Privacy.")
            return
        }
        val isBusy = voiceState is VoiceListeningState.Starting || voiceState is VoiceListeningState.Listening
        if (isBusy) {
            speechController.cancelListening()
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            speechController.startListening()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun submitCurrentPrompt() {
        val sent = onSendMessage(inputText)
        if (sent) {
            inputText = ""
            focusManager.clearFocus()
        }
    }

    val listState = rememberLazyListState()
    val streamPreview = (aiState.generationState as? AiGenerationState.Streaming)?.partialText
    val isGenerating = aiState.generationState is AiGenerationState.Loading ||
        aiState.generationState is AiGenerationState.Streaming

    LaunchedEffect(aiState.messages.size, streamPreview, aiState.generationState) {
        val totalItems = listState.layoutInfo.totalItemsCount
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Clear this conversation?") },
            text = {
                Text("This removes the active FitStreak AI conversation from your saved chat history.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val activeId = aiState.activeConversationId
                        if (activeId != null) {
                            onDeleteConversation(activeId)
                        } else {
                            onStartNewChat()
                        }
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralAlert,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_clear_current_chat")
                ) {
                    Text("Clear Chat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showClearAllHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllHistoryDialog = false },
            title = { Text("Delete all AI conversations?") },
            text = {
                Text("This permanently clears all ${aiState.conversations.size} saved FitStreak AI conversations from this device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllConversations()
                        showClearAllHistoryDialog = false
                        showHistorySheet = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralAlert,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_clear_all_ai_history")
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllHistoryDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (palette.isDark) Color(0xFF0E162E) else Color(0xFFF6F9FF)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Conversation History",
                            style = MaterialTheme.fitStreakTypography.screenHeading,
                            color = TextPrimary
                        )
                        Text(
                            text = "${aiState.conversations.size} saved on device",
                            style = MaterialTheme.fitStreakTypography.secondaryDescription,
                            color = TextSecondary
                        )
                    }
                    if (aiState.conversations.isNotEmpty()) {
                        TextButton(
                            onClick = { showClearAllHistoryDialog = true },
                            modifier = Modifier.testTag("history_clear_all_button")
                        ) {
                            Text("Clear All", color = CoralAlert, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (aiState.conversations.isEmpty()) {
                    GlassCard {
                        Text(
                            text = "No saved conversations yet",
                            style = MaterialTheme.fitStreakTypography.cardHeading,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ask FitStreak AI about workouts, nutrition, calories, sports, or martial arts to start your first thread.",
                            style = MaterialTheme.fitStreakTypography.secondaryDescription,
                            color = TextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(aiState.conversations, key = { it.id }) { conv ->
                            ConversationHistoryRow(
                                conversation = conv,
                                isSelected = conv.id == aiState.activeConversationId,
                                onSelect = {
                                    onSelectConversation(conv.id)
                                    showHistorySheet = false
                                },
                                onDelete = { onDeleteConversation(conv.id) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val horizontalMargin = if (maxWidth >= 600.dp) 24.dp else 14.dp
        val isCompactScreen = maxWidth < 360.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Glass Header
            AiAssistantHeader(
                conversationCount = aiState.conversations.size,
                hasMessages = aiState.messages.isNotEmpty(),
                personalizedContextEnabled = aiState.aiPreferences.personalizedContextEnabled,
                reducedMotion = reducedMotion,
                isCompact = isCompactScreen,
                onBack = onNavigateBack,
                onNewChat = {
                    feedback()
                    onStartNewChat()
                },
                onOpenHistory = {
                    feedback()
                    showHistorySheet = true
                },
                onClearChat = {
                    feedback()
                    showClearConfirmDialog = true
                },
                modifier = Modifier.padding(horizontal = horizontalMargin, vertical = 10.dp)
            )

            // Main Conversational Feed + Welcome Suggestions
            val lastAssistantId = aiState.messages.lastOrNull { it.sender == ChatSender.ASSISTANT }?.id
            val filteredSuggestions = remember(selectedTopicFilter) {
                if (selectedTopicFilter == null) FitStreakAiPrompts.suggestedQuestions
                else FitStreakAiPrompts.suggestedQuestions.filter { it.category == selectedTopicFilter }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = horizontalMargin,
                    end = horizontalMargin,
                    top = 4.dp,
                    bottom = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (aiState.messages.isEmpty() && aiState.generationState is AiGenerationState.Idle) {
                    item(key = "welcome_hero") {
                        AiWelcomeHeroCard(
                            selectedTopic = selectedTopicFilter,
                            onSelectTopic = { category ->
                                selectedTopicFilter = if (selectedTopicFilter == category) null else category
                            }
                        )
                    }

                    item(key = "suggested_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Suggested Questions",
                                style = MaterialTheme.fitStreakTypography.cardHeading,
                                color = TextPrimary
                            )
                            Text(
                                text = "Tap to ask",
                                style = MaterialTheme.fitStreakTypography.secondaryDescription,
                                color = CyanElectric
                            )
                        }
                    }

                    val chunkSize = if (this@BoxWithConstraints.maxWidth >= 600.dp) 2 else 1
                    val rows = filteredSuggestions.chunked(chunkSize)
                    items(rows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { question ->
                                SuggestedQuestionCard(
                                    question = question,
                                    onClick = {
                                        feedback()
                                        inputText = question.prompt
                                        val sent = onSendMessage(question.prompt)
                                        if (sent) {
                                            inputText = ""
                                            focusManager.clearFocus()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1 && chunkSize == 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    // Quick horizontal suggestions strip when continuing chat
                    item(key = "quick_prompts_strip") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(FitStreakAiPrompts.suggestedQuestions, key = { it.id }) { q ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (palette.isDark) Color(0x1EFFFFFF) else Color(0xCCFFFFFF),
                                    border = BorderStroke(0.75.dp, CyanElectric.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isGenerating) {
                                            feedback()
                                            onSendMessage(q.prompt)
                                        }
                                        .testTag("ai_quick_chip_${q.id}")
                                ) {
                                    Text(
                                        text = q.title,
                                        style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(aiState.messages, key = { "${it.conversationId}_${it.id}" }) { msg ->
                        ChatMessageBubble(
                            message = msg,
                            isLatestAssistant = msg.id == lastAssistantId && !isGenerating,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(msg.text))
                                onShowFeedbackMessage("Copied FitStreak AI response")
                            },
                            onRegenerate = {
                                feedback()
                                onRegenerateLastResponse()
                            }
                        )
                    }

                    when (val gen = aiState.generationState) {
                        AiGenerationState.Loading -> {
                            item(key = "ai_loading_bubble") {
                                AiTypingIndicatorBubble(reducedMotion = reducedMotion)
                            }
                        }

                        is AiGenerationState.Streaming -> {
                            item(key = "ai_streaming_bubble") {
                                StreamingAssistantBubble(partialText = gen.partialText)
                            }
                        }

                        is AiGenerationState.Error -> {
                            item(key = "ai_error_card") {
                                AiErrorCard(
                                    message = gen.message,
                                    onRetry = {
                                        feedback()
                                        onSendMessage(gen.failedPrompt)
                                    },
                                    onDismiss = onDismissError
                                )
                            }
                        }

                        AiGenerationState.Idle -> Unit
                    }
                }
            }

            // Animated Voice Listening Banner
            AnimatedVisibility(
                visible = voiceState is VoiceListeningState.Starting || voiceState is VoiceListeningState.Listening,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                VoiceListeningBanner(
                    voiceState = voiceState,
                    reducedMotion = reducedMotion,
                    onCancel = {
                        feedback()
                        speechController.cancelListening()
                    },
                    modifier = Modifier.padding(horizontal = horizontalMargin, vertical = 4.dp)
                )
            }

            // Bottom Search + Voice + Send Composer Bar
            AiComposerBar(
                inputText = inputText,
                isGenerating = isGenerating,
                isListening = voiceState is VoiceListeningState.Starting || voiceState is VoiceListeningState.Listening,
                voiceEnabled = aiState.aiPreferences.voiceInputEnabled,
                onInputChange = { inputText = it },
                onClearInput = { inputText = "" },
                onMicrophoneClick = ::triggerVoiceInput,
                onSendClick = ::submitCurrentPrompt,
                modifier = Modifier.padding(
                    start = horizontalMargin,
                    end = horizontalMargin,
                    top = 4.dp,
                    bottom = 10.dp
                )
            )
        }
    }
}

@Composable
private fun AiAssistantHeader(
    conversationCount: Int,
    hasMessages: Boolean,
    personalizedContextEnabled: Boolean,
    reducedMotion: Boolean,
    isCompact: Boolean,
    onBack: () -> Unit,
    onNewChat: () -> Unit,
    onOpenHistory: () -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MaterialTheme.fitStreakPalette
    val infiniteTransition = rememberInfiniteTransition(label = "ai_orb_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reducedMotion) 1 else 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    GlassCard(
        modifier = modifier,
        borderColor = palette.accentPrimary.copy(alpha = 0.40f),
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ai_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Dashboard",
                    tint = TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(if (reducedMotion) 1f else pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PurplePrimary, ElectricBlue, CyanElectric)
                        )
                    )
                    .border(1.dp, Color(0x66FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "FitStreak AI logo",
                    tint = TextOnAccent,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Your Fitness Assistant",
                    style = if (isCompact) {
                        MaterialTheme.fitStreakTypography.cardHeading
                    } else {
                        MaterialTheme.fitStreakTypography.goalHeading
                    },
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ask. Learn. Improve.",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = CyanElectric,
                        maxLines = 1
                    )
                    if (personalizedContextEnabled && !isCompact) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EmeraldPulse.copy(alpha = 0.16f),
                            border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "Context On",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = EmeraldPulse,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onNewChat,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ai_new_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddComment,
                    contentDescription = "New Chat",
                    tint = CyanElectric
                )
            }

            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ai_history_button")
            ) {
                if (conversationCount > 0) {
                    BadgedBox(
                        badge = {
                            Badge(containerColor = palette.accentPrimary) {
                                Text(
                                    text = conversationCount.coerceAtMost(99).toString(),
                                    color = TextOnAccent,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Conversation History",
                            tint = TextPrimary
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = "Conversation History",
                        tint = TextPrimary
                    )
                }
            }

            if (hasMessages) {
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear conversation",
                        tint = CoralAlert
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiWelcomeHeroCard(
    selectedTopic: AiKnowledgeCategory?,
    onSelectTopic: (AiKnowledgeCategory) -> Unit
) {
    val palette = MaterialTheme.fitStreakPalette
    GlassCard(borderColor = CyanElectric.copy(alpha = 0.30f)) {
        Text(
            text = "Explore 6 Knowledge Areas",
            style = MaterialTheme.fitStreakTypography.cardHeading,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Powered by Firebase AI Logic. Educational wellness, workout, nutrition, sports, and martial arts guidance.",
            style = MaterialTheme.fitStreakTypography.secondaryDescription,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AiKnowledgeCategory.entries.forEach { cat ->
                val active = selectedTopic == cat
                FilterChip(
                    selected = active,
                    onClick = { onSelectTopic(cat) },
                    label = {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = if (palette.isDark) Color(0x1CFFFFFF) else Color(0xAAFFFFFF),
                        labelColor = TextSecondary,
                        selectedContainerColor = palette.accentPrimary.copy(alpha = 0.28f),
                        selectedLabelColor = TextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = GlassBorder,
                        selectedBorderColor = CyanElectric.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.testTag("ai_topic_chip_${cat.name}")
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Educational guidance only — not medical advice. Calorie counts are estimates.",
                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun SuggestedQuestionCard(
    question: SuggestedQuestion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MaterialTheme.fitStreakPalette
    val shape = RoundedCornerShape(18.dp)
    Surface(
        shape = shape,
        color = if (palette.isDark) Color(0x20152040) else Color(0xDDF4F7FF),
        border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.30f)),
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("ai_suggestion_${question.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyanElectric.copy(alpha = 0.14f)
            ) {
                Text(
                    text = question.category.label,
                    style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = CyanElectric,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = question.title,
                style = MaterialTheme.fitStreakTypography.cardHeading.copy(fontSize = 15.5.sp),
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = question.prompt,
                style = MaterialTheme.fitStreakTypography.secondaryDescription,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isLatestAssistant: Boolean,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit
) {
    val palette = MaterialTheme.fitStreakPalette
    val isUser = message.sender == ChatSender.USER
    val timeLabel = remember(message.timestampMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestampMillis))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = if (isUser) 20.dp else 6.dp,
            bottomEnd = if (isUser) 6.dp else 20.dp
        )

        if (isUser) {
            Box(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .clip(bubbleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(palette.accentPrimary, ElectricBlue)
                        )
                    )
                    .border(0.75.dp, Color(0x45FFFFFF), bubbleShape)
                    .padding(horizontal = 14.dp, vertical = 11.dp)
                    .testTag("ai_user_bubble_${message.id}")
            ) {
                Column {
                    Text(
                        text = message.text,
                        style = MaterialTheme.fitStreakTypography.body,
                        color = TextOnAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(fontSize = 11.sp),
                        color = TextOnAccent.copy(alpha = 0.78f),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .clip(bubbleShape)
                    .background(
                        if (palette.isDark) Color(0xBA111A36) else Color(0xE8FFFFFF)
                    )
                    .border(
                        width = 1.dp,
                        color = CyanElectric.copy(alpha = 0.28f),
                        shape = bubbleShape
                    )
                    .testTag("ai_assistant_bubble_${message.id}")
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .compatBlur(radius = 14.dp)
                        .background(if (palette.isDark) Color(0x10FFFFFF) else Color(0x14FFFFFF))
                )
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = CyanElectric,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "FitStreak AI",
                            style = MaterialTheme.fitStreakTypography.alertHeading,
                            color = CyanElectric
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(fontSize = 11.sp),
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = formatAssistantMarkdown(message.text),
                        style = MaterialTheme.fitStreakTypography.body.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 22.sp
                        ),
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = palette.dividerSubtle, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onCopy,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("ai_copy_msg_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy response",
                                tint = TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Copy",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = TextSecondary
                            )
                        }

                        if (isLatestAssistant) {
                            TextButton(
                                onClick = onRegenerate,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("ai_regenerate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Regenerate response",
                                    tint = CyanElectric,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Regenerate",
                                    style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = CyanElectric
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingAssistantBubble(partialText: String) {
    val palette = MaterialTheme.fitStreakPalette
    val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    Box(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .clip(shape)
            .background(if (palette.isDark) Color(0xBA111A36) else Color(0xE8FFFFFF))
            .border(1.dp, PurpleGlow.copy(alpha = 0.45f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("ai_streaming_bubble")
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = CyanElectric,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "FitStreak AI • Streaming...",
                    style = MaterialTheme.fitStreakTypography.alertHeading,
                    color = CyanElectric
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatAssistantMarkdown(partialText),
                style = MaterialTheme.fitStreakTypography.body.copy(lineHeight = 22.sp),
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun AiTypingIndicatorBubble(reducedMotion: Boolean) {
    val palette = MaterialTheme.fitStreakPalette
    val transition = rememberInfiniteTransition(label = "ai_typing")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reducedMotion) 1 else 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "typing_alpha"
    )
    GlassCard(
        borderColor = PurpleGlow.copy(alpha = 0.38f),
        contentPadding = 12.dp,
        modifier = Modifier.testTag("ai_typing_indicator")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = CyanElectric.copy(alpha = if (reducedMotion) 1f else alpha),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "FitStreak AI is thinking...",
                style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun AiErrorCard(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    GlassCard(
        borderColor = CoralAlert.copy(alpha = 0.55f),
        contentPadding = 14.dp,
        modifier = Modifier.testTag("ai_error_card")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = CoralAlert,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Unable to generate response",
                    style = MaterialTheme.fitStreakTypography.alertHeading,
                    color = CoralAlert
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message,
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralAlert,
                            contentColor = TextOnAccent
                        ),
                        modifier = Modifier.testTag("ai_error_retry_button")
                    ) {
                        Text("Retry")
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceListeningBanner(
    voiceState: VoiceListeningState,
    reducedMotion: Boolean,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "voice_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reducedMotion) 1 else 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_pulse"
    )
    val label = when (voiceState) {
        VoiceListeningState.Starting -> "Opening microphone..."
        is VoiceListeningState.Listening -> {
            if (voiceState.partialTranscript.isNotBlank()) {
                "Listening: \"${voiceState.partialTranscript}\""
            } else {
                "Listening... speak your fitness question"
            }
        }
        else -> ""
    }

    GlassCard(
        modifier = modifier.testTag("ai_voice_listening_banner"),
        borderColor = CyanElectric.copy(alpha = 0.60f),
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = CyanElectric,
                modifier = Modifier
                    .size(22.dp)
                    .scale(if (reducedMotion) 1f else pulse)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.fitStreakTypography.secondaryDescription,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onCancel,
                modifier = Modifier.testTag("ai_voice_cancel_button")
            ) {
                Text("Cancel", color = CoralAlert, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AiComposerBar(
    inputText: String,
    isGenerating: Boolean,
    isListening: Boolean,
    voiceEnabled: Boolean,
    onInputChange: (String) -> Unit,
    onClearInput: () -> Unit,
    onMicrophoneClick: () -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MaterialTheme.fitStreakPalette
    val barShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(if (palette.isDark) Color(0xCC0D152B) else Color(0xF0FFFFFF))
            .border(
                width = 1.dp,
                color = if (isListening) CyanElectric else palette.glassBorder,
                shape = barShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = "Ask anything about fitness, workouts, nutrition...",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = CyanElectric
                    )
                },
                trailingIcon = {
                    if (inputText.isNotEmpty()) {
                        IconButton(
                            onClick = onClearInput,
                            modifier = Modifier.testTag("ai_clear_input_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear input",
                                tint = TextMuted
                            )
                        }
                    }
                },
                singleLine = false,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (!isGenerating) onSendClick() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = CyanElectric
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_message_input")
            )

            IconButton(
                onClick = onMicrophoneClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(
                        if (isListening) CyanElectric.copy(alpha = 0.24f) else Color.Transparent
                    )
                    .testTag("ai_mic_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = if (isListening) "Stop voice input" else "Voice input",
                    tint = when {
                        isListening -> CyanElectric
                        voiceEnabled -> TextPrimary
                        else -> TextMuted
                    }
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (isGenerating) {
                                listOf(TextMuted.copy(alpha = 0.45f), TextMuted.copy(alpha = 0.45f))
                            } else {
                                listOf(palette.accentPrimary, CyanElectric)
                            }
                        )
                    )
                    .clickable(enabled = !isGenerating, onClick = onSendClick)
                    .testTag("ai_send_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send message",
                    tint = TextOnAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ConversationHistoryRow(
    conversation: ChatConversation,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = MaterialTheme.fitStreakPalette
    val dateLabel = remember(conversation.updatedAt) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(conversation.updatedAt))
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) {
            palette.accentPrimary.copy(alpha = 0.22f)
        } else if (palette.isDark) {
            Color(0x1EFFFFFF)
        } else {
            Color(0xFFFFFFFF)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) CyanElectric else GlassBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("history_conversation_${conversation.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = conversation.title,
                    style = MaterialTheme.fitStreakTypography.cardHeading.copy(fontSize = 15.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (conversation.previewText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = conversation.previewText,
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${conversation.messageCount} messages • $dateLabel",
                    style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                    color = TextMuted
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("delete_conversation_${conversation.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete conversation",
                    tint = CoralAlert
                )
            }
        }
    }
}

private fun formatAssistantMarkdown(raw: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = raw.lines()
        lines.forEachIndexed { index, originalLine ->
            val trimmed = originalLine.trimStart()
            val normalizedLine = when {
                trimmed.startsWith("### ") -> "**${trimmed.removePrefix("### ")}**"
                trimmed.startsWith("## ") -> "**${trimmed.removePrefix("## ")}**"
                trimmed.startsWith("# ") -> "**${trimmed.removePrefix("# ")}**"
                trimmed.startsWith("- ") -> "• ${trimmed.removePrefix("- ")}"
                trimmed.startsWith("* ") -> "• ${trimmed.removePrefix("* ")}"
                else -> originalLine
            }

            var cursor = 0
            while (cursor < normalizedLine.length) {
                val boldStart = normalizedLine.indexOf("**", startIndex = cursor)
                if (boldStart < 0) {
                    append(normalizedLine.substring(cursor))
                    break
                }
                val boldEnd = normalizedLine.indexOf("**", startIndex = boldStart + 2)
                if (boldEnd < 0) {
                    append(normalizedLine.substring(cursor))
                    break
                }
                if (boldStart > cursor) {
                    append(normalizedLine.substring(cursor, boldStart))
                }
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = CyanElectric)) {
                    append(normalizedLine.substring(boldStart + 2, boldEnd))
                }
                cursor = boldEnd + 2
            }
            if (index < lines.lastIndex) {
                append('\n')
            }
        }
    }
}
