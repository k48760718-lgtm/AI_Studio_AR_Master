package com.example.ui.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.AppLanguage
import com.example.data.local.MessageEntity
import com.example.ui.components.StudioErrorBanner
import com.example.ui.components.StudioLogoBadge
import com.example.ui.components.TypingIndicatorDots
import com.example.ui.components.copyTextWithToast
import com.example.ui.components.formatRelativeTime
import com.example.ui.creative.CreativeAssistantPanel
import com.example.ui.creative.CreativeAssistantViewModel
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBlueDeep
import com.example.ui.theme.StudioIce
import com.example.ui.theme.StudioIceBorder
import com.example.ui.theme.StudioSurfaceContainer
import java.io.File

@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    creativeViewModel: CreativeAssistantViewModel,
    language: AppLanguage,
    onSendToStudio: (targetStudio: String, prompt: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val creativeState by creativeViewModel.uiState.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val isPersian = language == AppLanguage.PERSIAN
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showHistoryDialog by remember { mutableStateOf(false) }
    var isCreativeMode by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.selectImage(uri)
    }

    LaunchedEffect(state.messages.size, state.streamingText.length, state.isLoading) {
        val total = state.messages.size + if (state.isLoading) 1 else 0
        if (total > 0) listState.animateScrollToItem(total - 1)
    }

    val starterPrompts = if (isPersian) {
        listOf(
            "یک ایده خلاقانه برای ویدیوی معرفی اپلیکیشن بده",
            "یک پرامپت حرفه‌ای برای ساخت تصویر معماری مدرن بنویس",
            "شعر کوتاه برای یک موزیک پاپ آرام بنویس",
            "یک کپشن اینستاگرامی جذاب پیشنهاد بده",
        )
    } else {
        listOf(
            "Give me a creative prompt for a cinematic AI video",
            "Write a vivid prompt for a modern glass architecture image",
            "Write lyrics for an uplifting ambient pop track",
            "Help me brainstorm a creative campaign tagline",
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            // Header
            Surface(
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StudioLogoBadge(size = 38.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isCreativeMode) {
                                if (isPersian) "دستیار خلاقیت هوشمند" else "AI Creative Assistant"
                            } else {
                                state.conversationTitle.ifBlank {
                                    if (isPersian) "چت با Gemini" else "Gemini AI Chat"
                                }
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = StudioBlueDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isCreativeMode) {
                                if (creativeState.isLoading) {
                                    if (isPersian) "در حال تولید ساختاریافته..." else "Crafting creative pack..."
                                } else {
                                    if (isPersian) "۸ ابزار حرفه‌ای پرامپت و صحنه‌بندی" else "8 prompt & scene tools"
                                }
                            } else if (state.isLoading) {
                                if (isPersian) "در حال پاسخ‌گویی..." else "Generating..."
                            } else {
                                if (isPersian) "متصل به Gemini · فارسی و انگلیسی" else "Live Gemini · Text & Vision"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isLoading || creativeState.isLoading) StudioBlue else InkTertiary,
                        )
                    }
                    IconButton(
                        onClick = { showHistoryDialog = true },
                        modifier = Modifier.testTag("chat_history_button"),
                    ) {
                        Icon(Icons.Outlined.History, contentDescription = if (isPersian) "تاریخچه" else "History", tint = InkSecondary)
                    }
                    IconButton(
                        onClick = {
                            if (isCreativeMode) creativeViewModel.startNewSession() else viewModel.startNewChat()
                        },
                        modifier = Modifier.testTag("chat_new_button"),
                    ) {
                        Icon(Icons.Outlined.AddComment, contentDescription = if (isPersian) "گفت‌وگوی جدید" else "New Chat", tint = StudioBlue)
                    }
                }
            }

            // Segmented mode switcher: Gemini Chat vs Creative Assistant
            Surface(
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChatModePill(
                        label = if (isPersian) "چت با Gemini" else "Gemini Chat",
                        icon = Icons.Rounded.ChatBubbleOutline,
                        selected = !isCreativeMode,
                        onClick = { isCreativeMode = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_mode_gemini"),
                    )
                    ChatModePill(
                        label = if (isPersian) "دستیار خلاقیت" else "Creative Assistant",
                        icon = Icons.Rounded.AutoAwesome,
                        selected = isCreativeMode,
                        onClick = { isCreativeMode = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_mode_creative"),
                    )
                }
            }

            Crossfade(
                targetState = isCreativeMode,
                animationSpec = tween(220),
                label = "chat_mode_crossfade",
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { creative ->
                if (creative) {
                    CreativeAssistantPanel(
                        viewModel = creativeViewModel,
                        isPersian = isPersian,
                        onSendToStudio = onSendToStudio,
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Messages list
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (state.messages.isEmpty() && !state.isLoading) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        StudioLogoBadge(size = 76.dp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isPersian) "با دستیار هوشمند Gemini گفتگو کنید" else "Chat with Gemini AI",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isPersian) "ایده‌پردازی، نوشتن پرامپت و تحلیل تصویر به فارسی و انگلیسی"
                            else "Brainstorm, craft studio prompts, or attach an image for analysis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            starterPrompts.forEach { prompt ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, StudioIceBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { viewModel.sendQuickPrompt(prompt, isPersian) },
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.messages, key = { it.id }) { msg ->
                            if (msg.role == "user") {
                                StudioUserBubble(msg)
                            } else {
                                StudioAiBubble(
                                    text = msg.text,
                                    onCopy = { copyTextWithToast(context, msg.text, isPersian) },
                                )
                            }
                        }
                        if (state.isLoading) {
                            item(key = "streaming_indicator") {
                                StudioStreamingBubble(state.streamingText, isPersian)
                            }
                        }
                    }
                }
            }

            if (state.errorMessage != null) {
                StudioErrorBanner(
                    message = state.errorMessage.orEmpty(),
                    isPersian = isPersian,
                    onRetry = if (state.lastFailedPrompt != null) { { viewModel.retryLastFailed(isPersian) } } else null,
                    onDismiss = { viewModel.dismissError() },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            // Input bar
            Surface(
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.7f)),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.selectedImageUri != null) {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        ) {
                            AsyncImage(
                                model = state.selectedImageUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            IconButton(
                                onClick = { viewModel.selectImage(null) },
                                modifier = Modifier.align(Alignment.TopEnd),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(InkPrimary.copy(alpha = 0.72f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IconButton(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.testTag("chat_attach_button"),
                        ) {
                            Icon(Icons.Outlined.Image, contentDescription = null, tint = StudioBlue)
                        }

                        TextField(
                            value = state.inputText,
                            onValueChange = { viewModel.updateInput(it) },
                            placeholder = {
                                Text(
                                    text = if (isPersian) "پیام خود را بنویسید..." else "Ask Gemini anything...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkTertiary,
                                )
                            },
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { viewModel.sendMessage(isPersian) }),
                            shape = RoundedCornerShape(24.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = StudioSurfaceContainer,
                                unfocusedContainerColor = StudioSurfaceContainer,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = InkPrimary,
                                unfocusedTextColor = InkPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input_field"),
                        )

                        val canSend = !state.isLoading && (state.inputText.isNotBlank() || state.selectedImageUri != null)
                        Surface(
                            shape = CircleShape,
                            color = if (canSend) StudioBlue else HairlineBorder,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(enabled = canSend) { viewModel.sendMessage(isPersian) }
                                .testTag("chat_send_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    tint = if (canSend) PureWhite else InkTertiary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
                    }
                }
            }
        }
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = if (isPersian) "تاریخچه گفت‌وگوها" else "Chat History",
                    style = MaterialTheme.typography.titleLarge,
                    color = StudioBlueDeep,
                )
            },
            text = {
                if (conversations.isEmpty()) {
                    Text(
                        text = if (isPersian) "هنوز گفت‌وگویی ذخیره نشده است." else "No conversations saved yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(280.dp),
                    ) {
                        items(conversations, key = { it.id }) { conv ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = StudioIce.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        isCreativeMode = false
                                        viewModel.openConversation(conv.id)
                                        showHistoryDialog = false
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = conv.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = formatRelativeTime(conv.updatedAt, isPersian),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkTertiary,
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteConversation(conv.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text(if (isPersian) "بستن" else "Close", color = StudioBlue)
                }
            }
        )
    }
}

@Composable
private fun StudioUserBubble(message: MessageEntity) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = StudioBlue,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!message.imagePath.isNullOrBlank()) {
                    AsyncImage(
                        model = File(message.imagePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }
                Text(message.text, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
            }
        }
    }
}

@Composable
private fun StudioAiBubble(text: String, onCopy: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineBorder),
        ) {
            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    StudioLogoBadge(size = 20.dp)
                    Text("Gemini AI", style = MaterialTheme.typography.labelMedium, color = StudioBlue, fontWeight = FontWeight.SemiBold)
                }
                Text(text, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioStreamingBubble(text: String, isPersian: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = StudioIce.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, StudioIceBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (text.isBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TypingIndicatorDots()
                        Text(
                            text = if (isPersian) "در حال نوشتن..." else "Thinking...",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                } else {
                    Text(text, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                }
            }
        }
    }
}

@Composable
private fun ChatModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) StudioBlue else StudioSurfaceContainer,
        border = if (selected) null else BorderStroke(1.dp, HairlineBorder),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PureWhite else StudioBlue,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) PureWhite else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
