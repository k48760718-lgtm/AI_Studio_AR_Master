package com.example.ui.creative

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SavedPromptEntity
import com.example.data.remote.CreativeToolType
import com.example.ui.components.StudioErrorBanner
import com.example.ui.components.TypingIndicatorDots
import com.example.ui.components.copyTextWithToast
import com.example.ui.components.toPersianDigits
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
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun CreativeAssistantPanel(
    viewModel: CreativeAssistantViewModel,
    isPersian: Boolean,
    onSendToStudio: (targetStudio: String, prompt: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val savedPrompts by viewModel.savedPrompts.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showSavedDialog by remember { mutableStateOf(false) }
    var activeEditRequest by remember { mutableStateOf<EditRequest?>(null) }

    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2500)
            viewModel.clearStatus()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top utility row: New session + Saved prompts
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { showSavedDialog = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StudioIceBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("creative_saved_prompts_button"),
            ) {
                Icon(Icons.Outlined.Bookmarks, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                val countLabel = if (isPersian) toPersianDigits(savedPrompts.size) else savedPrompts.size.toString()
                Text(
                    text = if (isPersian) "ذخیره‌شده‌ها ($countLabel)" else "Saved ($countLabel)",
                    color = StudioBlueDeep,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
            OutlinedButton(
                onClick = { viewModel.startNewSession() },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("creative_new_session_button"),
            ) {
                Icon(Icons.Outlined.AddComment, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPersian) "گفت‌وگوی جدید" else "New Session",
                    color = InkPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }

        // Creative Tools Menu Header
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isPersian) "ابزارهای خلاقیت هوشمند" else "Creative Tools Menu",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = StudioBlueDeep,
            )

            // 8 Creative Tool Cards in a clean 2-column grid
            val tools = CreativeToolType.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tools.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { tool ->
                            CreativeToolMenuCard(
                                tool = tool,
                                selected = state.selectedTool == tool,
                                isPersian = isPersian,
                                onClick = { viewModel.selectTool(tool) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Input card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = toolIcon(state.selectedTool),
                        contentDescription = null,
                        tint = StudioBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (isPersian) state.selectedTool.labelFa else state.selectedTool.labelEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StudioBlueDeep,
                    )
                }

                // Scene count selector for AI Scene Builder
                AnimatedVisibility(visible = state.selectedTool == CreativeToolType.SCENE_BUILDER) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isPersian) "تعداد صحنه‌ها" else "Number of Scenes",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(3, 5, 7, 10)) { count ->
                                val selected = !state.isCustomSceneCount && state.sceneCount == count
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.selectSceneCount(count) },
                                    label = {
                                        Text(
                                            if (isPersian) "${toPersianDigits(count)} صحنه" else "$count scenes",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = StudioIce,
                                        selectedLabelColor = StudioBlueDeep,
                                    ),
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.isCustomSceneCount,
                                    onClick = { viewModel.selectCustomSceneCount() },
                                    label = {
                                        Text(
                                            if (isPersian) "دلخواه" else "Custom",
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = StudioIce,
                                        selectedLabelColor = StudioBlueDeep,
                                    ),
                                )
                            }
                        }

                        if (state.isCustomSceneCount) {
                            OutlinedTextField(
                                value = state.customSceneCountText,
                                onValueChange = { viewModel.updateCustomSceneCount(it) },
                                label = { Text(if (isPersian) "تعداد دلخواه (۱ تا ۲۰)" else "Custom count (1–20)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.inputPrompt,
                    onValueChange = { viewModel.updateInput(it) },
                    placeholder = {
                        Text(
                            text = if (isPersian) state.selectedTool.hintFa else state.selectedTool.hintEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkTertiary,
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StudioBlue,
                        unfocusedBorderColor = HairlineBorder,
                        focusedContainerColor = StudioSurfaceContainer.copy(alpha = 0.55f),
                        unfocusedContainerColor = StudioSurfaceContainer.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("creative_prompt_input"),
                )

                Button(
                    onClick = { viewModel.generate(isPersian) },
                    enabled = !state.isLoading && state.inputPrompt.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("creative_generate_button"),
                ) {
                    if (state.isLoading) {
                        TypingIndicatorDots(dotColor = PureWhite)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isPersian) "در حال خلق محتوا..." else "Generating...",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "تولید هوشمند" else "Generate with Gemini",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Transient status toast banner
        AnimatedVisibility(visible = state.statusMessage != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessContainer,
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = state.statusMessage.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = SuccessGreen,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        // Error banner
        if (state.errorMessage != null) {
            StudioErrorBanner(
                message = state.errorMessage.orEmpty(),
                isPersian = isPersian,
                onRetry = { viewModel.generate(isPersian) },
                onDismiss = { viewModel.dismissError() },
            )
        }

        // Output card stack
        state.output?.let { result ->
            CreativeOutputRenderer(
                output = result,
                isPersian = isPersian,
                isLoading = state.isLoading,
                onCopy = { copyTextWithToast(context, it, isPersian) },
                onSave = { toolType, title, content, targetStudio ->
                    viewModel.savePrompt(toolType, title, content, targetStudio, isPersian)
                },
                onEditRequest = { activeEditRequest = it },
                onUpdateOutput = { viewModel.applyEditedOutput(it) },
                onRegenerate = { viewModel.regenerate(isPersian) },
                onSendToStudio = onSendToStudio,
                onContinueStory = { viewModel.continueFromWriting(it) },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    activeEditRequest?.let { req ->
        EditTextDialog(
            title = req.dialogTitle,
            initialText = req.initialText,
            isPersian = isPersian,
            onDismiss = { activeEditRequest = null },
            onConfirm = { edited ->
                req.onConfirm(edited)
                activeEditRequest = null
            },
        )
    }

    if (showSavedDialog) {
        SavedPromptsDialog(
            prompts = savedPrompts,
            isPersian = isPersian,
            onDismiss = { showSavedDialog = false },
            onCopy = { copyTextWithToast(context, it, isPersian) },
            onEdit = { item ->
                showSavedDialog = false
                activeEditRequest = EditRequest(
                    dialogTitle = if (isPersian) "ویرایش پرامپت ذخیره‌شده" else "Edit Saved Prompt",
                    initialText = item.content,
                ) { edited ->
                    viewModel.updateSavedPrompt(item.id, item.title, edited, isPersian)
                }
            },
            onDelete = { viewModel.deleteSavedPrompt(it.id, isPersian) },
            onSendToStudio = { target, content ->
                showSavedDialog = false
                onSendToStudio(target, content)
            },
        )
    }
}

@Composable
private fun CreativeToolMenuCard(
    tool: CreativeToolType,
    selected: Boolean,
    isPersian: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) StudioIce else PureWhite,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) StudioBlue else HairlineBorder,
        ),
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("creative_tool_${tool.id}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (selected) StudioBlue else StudioSurfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = toolIcon(tool),
                    contentDescription = null,
                    tint = if (selected) PureWhite else StudioBlue,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = if (isPersian) tool.labelFa else tool.labelEn,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) StudioBlueDeep else InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SavedPromptsDialog(
    prompts: List<SavedPromptEntity>,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit,
    onEdit: (SavedPromptEntity) -> Unit,
    onDelete: (SavedPromptEntity) -> Unit,
    onSendToStudio: (targetStudio: String, prompt: String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = if (isPersian) "پرامپت‌های ذخیره‌شده" else "Saved Prompts",
                style = MaterialTheme.typography.titleLarge,
                color = StudioBlueDeep,
            )
        },
        text = {
            if (prompts.isEmpty()) {
                Text(
                    text = if (isPersian) "هنوز پرامپتی ذخیره نکرده‌اید." else "No saved prompts yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp),
                ) {
                    items(prompts, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioSurfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioBlueDeep,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = item.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row {
                                        IconButton(onClick = { onCopy(item.content) }) {
                                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onEdit(item) }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDelete(item) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (item.targetStudio in listOf("music", "image", "video")) {
                                        val actionText = when (item.targetStudio) {
                                            "music" -> if (isPersian) "موسیقی" else "Music"
                                            "image" -> if (isPersian) "تصویر" else "Image"
                                            else -> if (isPersian) "ویدیو" else "Video"
                                        }
                                        TextButton(onClick = { onSendToStudio(item.targetStudio, item.content) }) {
                                            Text(actionText, color = StudioBlue, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "بستن" else "Close", color = StudioBlue)
            }
        },
    )
}

private fun toolIcon(tool: CreativeToolType): ImageVector = when (tool) {
    CreativeToolType.MUSIC_PROMPT -> Icons.Rounded.GraphicEq
    CreativeToolType.IMAGE_PROMPT -> Icons.Rounded.Image
    CreativeToolType.VIDEO_PROMPT -> Icons.Rounded.VideoLibrary
    CreativeToolType.SCENE_BUILDER -> Icons.Rounded.MovieCreation
    CreativeToolType.SCENE_SCRIPT -> Icons.Outlined.Description
    CreativeToolType.STORY -> Icons.AutoMirrored.Rounded.MenuBook
    CreativeToolType.CONTINUE_STORY -> Icons.Rounded.FastForward
    CreativeToolType.DIALOGUE -> Icons.Outlined.Forum
}
