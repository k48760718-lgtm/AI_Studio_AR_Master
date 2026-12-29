package com.example.ui.creative

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.remote.CreativeOutput
import com.example.data.remote.CreativeToolType
import com.example.data.remote.ImagePromptPack
import com.example.data.remote.MusicPromptPack
import com.example.data.remote.SceneItem
import com.example.data.remote.ScenePlan
import com.example.data.remote.VideoPromptPack
import com.example.data.remote.WritingResult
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

data class EditRequest(
    val dialogTitle: String,
    val initialText: String,
    val onConfirm: (String) -> Unit,
)

@Composable
fun CreativeOutputRenderer(
    output: CreativeOutput,
    isPersian: Boolean,
    isLoading: Boolean,
    onCopy: (String) -> Unit,
    onSave: (toolType: String, title: String, content: String, targetStudio: String) -> Unit,
    onEditRequest: (EditRequest) -> Unit,
    onUpdateOutput: (CreativeOutput) -> Unit,
    onRegenerate: () -> Unit,
    onSendToStudio: (targetStudio: String, prompt: String) -> Unit,
    onContinueStory: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (output) {
            is CreativeOutput.Music -> MusicPromptPackCard(
                data = output.data,
                isPersian = isPersian,
                onCopy = onCopy,
                onSave = { title, content -> onSave(CreativeToolType.MUSIC_PROMPT.id, title, content, "music") },
                onEditRequest = onEditRequest,
                onUpdate = { onUpdateOutput(CreativeOutput.Music(it)) },
                onSendToMusic = { onSendToStudio("music", it) },
            )

            is CreativeOutput.Image -> ImagePromptPackCard(
                data = output.data,
                isPersian = isPersian,
                onCopy = onCopy,
                onSave = { title, content -> onSave(CreativeToolType.IMAGE_PROMPT.id, title, content, "image") },
                onEditRequest = onEditRequest,
                onUpdate = { onUpdateOutput(CreativeOutput.Image(it)) },
                onSendToImage = { onSendToStudio("image", it) },
            )

            is CreativeOutput.Video -> VideoPromptPackCard(
                data = output.data,
                isPersian = isPersian,
                onCopy = onCopy,
                onSave = { title, content -> onSave(CreativeToolType.VIDEO_PROMPT.id, title, content, "video") },
                onEditRequest = onEditRequest,
                onUpdate = { onUpdateOutput(CreativeOutput.Video(it)) },
                onSendToVideo = { onSendToStudio("video", it) },
            )

            is CreativeOutput.Scenes -> ScenePlanCard(
                plan = output.data,
                isPersian = isPersian,
                onCopy = onCopy,
                onSave = { title, content -> onSave(CreativeToolType.SCENE_BUILDER.id, title, content, "video") },
                onEditRequest = onEditRequest,
                onUpdate = { onUpdateOutput(CreativeOutput.Scenes(it)) },
                onSendToVideo = { onSendToStudio("video", it) },
            )

            is CreativeOutput.Writing -> WritingResultCard(
                tool = output.tool,
                data = output.data,
                isPersian = isPersian,
                onCopy = onCopy,
                onSave = { title, content -> onSave(output.tool.id, title, content, "none") },
                onEditRequest = onEditRequest,
                onUpdate = { onUpdateOutput(CreativeOutput.Writing(output.tool, it)) },
                onSendToVideo = { onSendToStudio("video", it) },
                onContinueStory = onContinueStory,
            )
        }

        // Regenerate footer button
        OutlinedButton(
            onClick = onRegenerate,
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, StudioIceBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("creative_regenerate_button"),
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isPersian) "تولید دوباره با جزئیات جدید" else "Regenerate Result",
                color = StudioBlue,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun MusicPromptPackCard(
    data: MusicPromptPack,
    isPersian: Boolean,
    onCopy: (String) -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onEditRequest: (EditRequest) -> Unit,
    onUpdate: (MusicPromptPack) -> Unit,
    onSendToMusic: (String) -> Unit,
) {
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
            CardHeader(
                icon = Icons.Rounded.GraphicEq,
                title = data.title.ifBlank { if (isPersian) "بسته پرامپت موسیقی" else "Music Prompt Pack" },
                subtitle = if (isPersian) "موسیقی • قابل کپی، ویرایش و ارسال به استودیو" else "Music • Ready to copy, edit & send",
            )

            PromptBlock(
                label = if (isPersian) "پرامپت کوتاه" else "Short Prompt",
                text = data.shortPrompt,
                isPersian = isPersian,
                studioActionLabel = if (isPersian) "ارسال به موسیقی" else "Use in Music",
                onCopy = { onCopy(data.shortPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت کوتاه" else "Edit Short Prompt", data.shortPrompt) {
                        onUpdate(data.copy(shortPrompt = it))
                    })
                },
                onSave = { onSave("${data.title} (${if (isPersian) "کوتاه" else "Short"})", data.shortPrompt) },
                onSendToStudio = { onSendToMusic(data.shortPrompt) },
            )

            PromptBlock(
                label = if (isPersian) "پرامپت کامل و حرفه‌ای" else "Detailed Prompt",
                text = data.detailedPrompt,
                isPersian = isPersian,
                studioActionLabel = if (isPersian) "ارسال به موسیقی" else "Use in Music",
                highlighted = true,
                onCopy = { onCopy(data.detailedPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت کامل" else "Edit Detailed Prompt", data.detailedPrompt) {
                        onUpdate(data.copy(detailedPrompt = it))
                    })
                },
                onSave = { onSave(data.title, data.detailedPrompt) },
                onSendToStudio = { onSendToMusic(data.detailedPrompt) },
            )

            InfoRowChip(if (isPersian) "ژانر و سبک" else "Genre & Style", data.genreAndStyle)
            InfoRowChip(if (isPersian) "حال‌وهوا و فضا" else "Mood & Atmosphere", data.moodAndAtmosphere)
            InfoRowChip(if (isPersian) "سازهای پیشنهادی" else "Instruments", data.instruments)
            InfoRowChip(if (isPersian) "توضیح وکال (آقا/خانم)" else "Vocal Description", data.vocalDescription)

            if (data.lyrics.isNotBlank()) {
                PromptBlock(
                    label = if (isPersian) "ترانه پیشنهادی" else "Original Lyrics",
                    text = data.lyrics,
                    isPersian = isPersian,
                    onCopy = { onCopy(data.lyrics) },
                    onEdit = {
                        onEditRequest(EditRequest(if (isPersian) "ویرایش ترانه" else "Edit Lyrics", data.lyrics) {
                            onUpdate(data.copy(lyrics = it))
                        })
                    },
                    onSave = { onSave("${data.title} (${if (isPersian) "ترانه" else "Lyrics"})", data.lyrics) },
                )
            }
        }
    }
}

@Composable
private fun ImagePromptPackCard(
    data: ImagePromptPack,
    isPersian: Boolean,
    onCopy: (String) -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onEditRequest: (EditRequest) -> Unit,
    onUpdate: (ImagePromptPack) -> Unit,
    onSendToImage: (String) -> Unit,
) {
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
            CardHeader(
                icon = Icons.Rounded.Image,
                title = data.title.ifBlank { if (isPersian) "بسته پرامپت تصویر" else "Image Prompt Pack" },
                subtitle = if (isPersian) "واقع‌گرایانه، کارتونی و سینمایی" else "Detailed, Realistic, Cartoon & Cinematic",
            )

            PromptBlock(
                label = if (isPersian) "پرامپت اصلی و کامل" else "Detailed Master Prompt",
                text = data.detailedPrompt,
                isPersian = isPersian,
                highlighted = true,
                studioActionLabel = if (isPersian) "ساخت تصویر" else "Open Image Studio",
                onCopy = { onCopy(data.detailedPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت اصلی" else "Edit Master Prompt", data.detailedPrompt) {
                        onUpdate(data.copy(detailedPrompt = it))
                    })
                },
                onSave = { onSave(data.title, data.detailedPrompt) },
                onSendToStudio = { onSendToImage(data.detailedPrompt) },
            )

            PromptBlock(
                label = if (isPersian) "سبک واقع‌گرایانه (Realistic)" else "Realistic Prompt",
                text = data.realisticPrompt,
                isPersian = isPersian,
                studioActionLabel = if (isPersian) "ساخت تصویر" else "Use in Studio",
                onCopy = { onCopy(data.realisticPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت واقع‌گرایانه" else "Edit Realistic Prompt", data.realisticPrompt) {
                        onUpdate(data.copy(realisticPrompt = it))
                    })
                },
                onSave = { onSave("${data.title} (${if (isPersian) "واقع‌گرایانه" else "Realistic"})", data.realisticPrompt) },
                onSendToStudio = { onSendToImage(data.realisticPrompt) },
            )

            PromptBlock(
                label = if (isPersian) "سبک کارتونی و انیمیشن" else "Cartoon & Animation Prompt",
                text = data.cartoonPrompt,
                isPersian = isPersian,
                studioActionLabel = if (isPersian) "ساخت تصویر" else "Use in Studio",
                onCopy = { onCopy(data.cartoonPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت کارتونی" else "Edit Cartoon Prompt", data.cartoonPrompt) {
                        onUpdate(data.copy(cartoonPrompt = it))
                    })
                },
                onSave = { onSave("${data.title} (${if (isPersian) "کارتونی" else "Cartoon"})", data.cartoonPrompt) },
                onSendToStudio = { onSendToImage(data.cartoonPrompt) },
            )

            PromptBlock(
                label = if (isPersian) "سبک سینمایی" else "Cinematic Prompt",
                text = data.cinematicPrompt,
                isPersian = isPersian,
                studioActionLabel = if (isPersian) "ساخت تصویر" else "Use in Studio",
                onCopy = { onCopy(data.cinematicPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت سینمایی" else "Edit Cinematic Prompt", data.cinematicPrompt) {
                        onUpdate(data.copy(cinematicPrompt = it))
                    })
                },
                onSave = { onSave("${data.title} (${if (isPersian) "سینمایی" else "Cinematic"})", data.cinematicPrompt) },
                onSendToStudio = { onSendToImage(data.cinematicPrompt) },
            )

            InfoRowChip(if (isPersian) "طراحی شخصیت" else "Character Design", data.characterDesign)
            InfoRowChip(if (isPersian) "پس‌زمینه و محیط" else "Background & Environment", data.backgroundEnvironment)
            InfoRowChip(if (isPersian) "نورپردازی و دوربین" else "Lighting & Camera", data.lightingAndCamera)
        }
    }
}

@Composable
private fun VideoPromptPackCard(
    data: VideoPromptPack,
    isPersian: Boolean,
    onCopy: (String) -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onEditRequest: (EditRequest) -> Unit,
    onUpdate: (VideoPromptPack) -> Unit,
    onSendToVideo: (String) -> Unit,
) {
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
            CardHeader(
                icon = Icons.Rounded.MovieCreation,
                title = data.title.ifBlank { if (isPersian) "بسته پرامپت ویدیو" else "Video Prompt Pack" },
                subtitle = if (isPersian) "تبدیل متن به ویدیو و تصویر به ویدیو" else "Text-to-Video & Image-to-Video",
            )

            PromptBlock(
                label = if (isPersian) "پرامپت متن به ویدیو" else "Text-to-Video Prompt",
                text = data.textToVideoPrompt,
                isPersian = isPersian,
                highlighted = true,
                studioActionLabel = if (isPersian) "ارسال به ویدیو" else "Open Video Studio",
                onCopy = { onCopy(data.textToVideoPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت ویدیو" else "Edit Text-to-Video", data.textToVideoPrompt) {
                        onUpdate(data.copy(textToVideoPrompt = it))
                    })
                },
                onSave = { onSave(data.title, data.textToVideoPrompt) },
                onSendToStudio = { onSendToVideo(data.textToVideoPrompt) },
            )

            PromptBlock(
                label = if (isPersian) "پرامپت تصویر به ویدیو" else "Image-to-Video Prompt",
                text = data.imageToVideoPrompt,
                isPersian = isPersian,
                studioActionLabel = if (isPersian) "ارسال به ویدیو" else "Use in Video",
                onCopy = { onCopy(data.imageToVideoPrompt) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت تصویر به ویدیو" else "Edit Image-to-Video", data.imageToVideoPrompt) {
                        onUpdate(data.copy(imageToVideoPrompt = it))
                    })
                },
                onSave = { onSave("${data.title} (I2V)", data.imageToVideoPrompt) },
                onSendToStudio = { onSendToVideo(data.imageToVideoPrompt) },
            )

            InfoRowChip(if (isPersian) "مشخصات شخصیت" else "Character Description", data.characterDescription)
            InfoRowChip(if (isPersian) "حرکت دوربین" else "Camera Movement", data.cameraMovement)
            InfoRowChip(if (isPersian) "محیط و نورپردازی" else "Environment & Lighting", data.environmentAndLighting)
            InfoRowChip(if (isPersian) "حرکات و کنش‌ها" else "Actions & Movements", data.actionsAndMovements)
            InfoRowChip(if (isPersian) "مدت زمان پیشنهادی" else "Suggested Duration", data.durationSuggestion)
            InfoRowChip(if (isPersian) "حفظ پیوستگی صحنه‌ها" else "Continuity Instructions", data.continuityInstructions)
        }
    }
}

@Composable
private fun ScenePlanCard(
    plan: ScenePlan,
    isPersian: Boolean,
    onCopy: (String) -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onEditRequest: (EditRequest) -> Unit,
    onUpdate: (ScenePlan) -> Unit,
    onSendToVideo: (String) -> Unit,
) {
    val fullPlanText = remember(plan, isPersian) {
        buildString {
            appendLine(plan.title)
            appendLine(plan.summary)
            appendLine()
            appendLine(if (isPersian) "راهنمای ثبات شخصیت و لباس:" else "Character & Clothing Consistency:")
            appendLine(plan.charactersAndClothing)
            appendLine()
            plan.scenes.forEach { s ->
                val label = if (isPersian) "صحنه ${toPersianDigits(s.sceneNumber)}" else "Scene ${s.sceneNumber}"
                appendLine("— $label: ${s.title} (${s.suggestedDuration})")
                appendLine("${if (isPersian) "مکان" else "Location"}: ${s.location}")
                appendLine("${if (isPersian) "شخصیت‌ها" else "Characters"}: ${s.characters}")
                appendLine("${if (isPersian) "دوربین" else "Camera"}: ${s.cameraAngleAndMovement}")
                appendLine("${if (isPersian) "متن صحنه" else "Script"}: ${s.fullSceneScript}")
                appendLine("${if (isPersian) "دیالوگ" else "Dialogue"}: ${s.dialogue}")
                appendLine("${if (isPersian) "پرامپت ویدیو" else "Video Prompt"}: ${s.videoPrompt}")
                appendLine()
            }
            appendLine(if (isPersian) "پایان‌بندی:" else "Final Ending:")
            appendLine(plan.finalEnding)
        }.trim()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Overview & Consistency Guide Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, StudioIceBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CardHeader(
                    icon = Icons.Rounded.MovieCreation,
                    title = plan.title.ifBlank { if (isPersian) "صحنه‌بندی هوشمند" else "AI Scene Builder" },
                    subtitle = if (isPersian) "${toPersianDigits(plan.scenes.size)} صحنه پیوسته با راهنمای ثبات شخصیت"
                    else "${plan.scenes.size} consistent scenes",
                )
                Text(
                    text = plan.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudioIce,
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.PersonOutline, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isPersian) "راهنمای ثبات چهره و لباس شخصیت‌ها" else "Character & Clothing Consistency Guide",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = StudioBlueDeep,
                            )
                        }
                        Text(
                            text = plan.charactersAndClothing,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onCopy(fullPlanText) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StudioIceBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "کپی کل طرح" else "Copy All", color = StudioBlue, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { onSave(plan.title, fullPlanText) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "ذخیره طرح" else "Save Plan", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Individual scene cards
        plan.scenes.forEachIndexed { idx, scene ->
            SceneItemCard(
                scene = scene,
                isPersian = isPersian,
                defaultExpanded = idx == 0,
                onCopy = onCopy,
                onSave = { title, content -> onSave(title, content) },
                onEditVideoPrompt = {
                    onEditRequest(
                        EditRequest(
                            dialogTitle = if (isPersian) "ویرایش پرامپت صحنه ${toPersianDigits(scene.sceneNumber)}"
                            else "Edit Scene ${scene.sceneNumber} Video Prompt",
                            initialText = scene.videoPrompt,
                        ) { edited ->
                            val updatedList = plan.scenes.toMutableList()
                            updatedList[idx] = scene.copy(videoPrompt = edited)
                            onUpdate(plan.copy(scenes = updatedList))
                        }
                    )
                },
                onEditScript = {
                    onEditRequest(
                        EditRequest(
                            dialogTitle = if (isPersian) "ویرایش متن صحنه ${toPersianDigits(scene.sceneNumber)}"
                            else "Edit Scene ${scene.sceneNumber} Script",
                            initialText = scene.fullSceneScript,
                        ) { edited ->
                            val updatedList = plan.scenes.toMutableList()
                            updatedList[idx] = scene.copy(fullSceneScript = edited)
                            onUpdate(plan.copy(scenes = updatedList))
                        }
                    )
                },
                onSendToVideo = { onSendToVideo(scene.videoPrompt) },
            )
        }

        // Final Ending Card
        if (plan.finalEnding.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SuccessContainer,
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isPersian) "صحنه پایانی و جمع‌بندی" else "Final Scene & Ending",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen,
                        )
                    }
                    Text(
                        text = plan.finalEnding,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SceneItemCard(
    scene: SceneItem,
    isPersian: Boolean,
    defaultExpanded: Boolean,
    onCopy: (String) -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onEditVideoPrompt: () -> Unit,
    onEditScript: () -> Unit,
    onSendToVideo: () -> Unit,
) {
    var expanded by remember { mutableStateOf(defaultExpanded) }
    val sceneNumLabel = if (isPersian) "صحنه ${toPersianDigits(scene.sceneNumber)}" else "Scene ${scene.sceneNumber}"

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = StudioBlue,
                    modifier = Modifier.size(30.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isPersian) toPersianDigits(scene.sceneNumber) else scene.sceneNumber.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = scene.title.ifBlank { sceneNumLabel },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (scene.suggestedDuration.isNotBlank()) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(13.dp))
                            Text(scene.suggestedDuration, style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        }
                        if (scene.location.isNotBlank()) {
                            Icon(Icons.Rounded.Place, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(13.dp))
                            Text(scene.location.take(28), style = MaterialTheme.typography.labelSmall, color = InkTertiary, maxLines = 1)
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = InkSecondary,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(color = HairlineBorder)
                    InfoRowChip(if (isPersian) "مکان و فضا" else "Location", scene.location)
                    InfoRowChip(if (isPersian) "شخصیت‌ها و پوشش" else "Characters", scene.characters)
                    InfoRowChip(if (isPersian) "کنش و اتفاقات" else "Actions", scene.actions)
                    InfoRowChip(if (isPersian) "زاویه و حرکت دوربین" else "Camera Angle & Movement", scene.cameraAngleAndMovement)

                    if (scene.fullSceneScript.isNotBlank()) {
                        PromptBlock(
                            label = if (isPersian) "متن کامل صحنه" else "Full Scene Script",
                            text = scene.fullSceneScript,
                            isPersian = isPersian,
                            onCopy = { onCopy(scene.fullSceneScript) },
                            onEdit = onEditScript,
                            onSave = { onSave("$sceneNumLabel: ${scene.title}", scene.fullSceneScript) },
                        )
                    }

                    if (scene.dialogue.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioSurfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isPersian) "دیالوگ شخصیت‌ها" else "Dialogue",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioBlueDeep,
                                )
                                Text(scene.dialogue, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                            }
                        }
                    }

                    PromptBlock(
                        label = if (isPersian) "پرامپت اختصاصی ویدیوی این صحنه" else "Scene AI Video Prompt",
                        text = scene.videoPrompt,
                        isPersian = isPersian,
                        highlighted = true,
                        studioActionLabel = if (isPersian) "ارسال به ویدیو" else "Send to Video",
                        onCopy = { onCopy(scene.videoPrompt) },
                        onEdit = onEditVideoPrompt,
                        onSave = { onSave("$sceneNumLabel Video Prompt", scene.videoPrompt) },
                        onSendToStudio = onSendToVideo,
                    )
                }
            }
        }
    }
}

@Composable
private fun WritingResultCard(
    tool: CreativeToolType,
    data: WritingResult,
    isPersian: Boolean,
    onCopy: (String) -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onEditRequest: (EditRequest) -> Unit,
    onUpdate: (WritingResult) -> Unit,
    onSendToVideo: (String) -> Unit,
    onContinueStory: (String) -> Unit,
) {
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
            CardHeader(
                icon = Icons.Rounded.AutoAwesome,
                title = data.title.ifBlank { if (isPersian) tool.labelFa else tool.labelEn },
                subtitle = data.subtitle.ifBlank { if (isPersian) tool.labelFa else tool.labelEn },
            )

            PromptBlock(
                label = if (isPersian) "متن تولیدشده" else "Generated Text",
                text = data.body,
                isPersian = isPersian,
                highlighted = true,
                onCopy = { onCopy(data.body) },
                onEdit = {
                    onEditRequest(EditRequest(if (isPersian) "ویرایش متن" else "Edit Text", data.body) {
                        onUpdate(data.copy(body = it))
                    })
                },
                onSave = { onSave(data.title.ifBlank { tool.labelFa }, data.body) },
            )

            if (tool == CreativeToolType.STORY || tool == CreativeToolType.CONTINUE_STORY) {
                Button(
                    onClick = { onContinueStory(data.body) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioIce, contentColor = StudioBlueDeep),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(
                        text = if (isPersian) "ادامه دادن این داستان" else "Continue This Story",
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            if (data.bonusPrompt.isNotBlank()) {
                PromptBlock(
                    label = if (isPersian) "پرامپت تصویری/ویدیویی پیشنهادی" else "Suggested Visual Prompt",
                    text = data.bonusPrompt,
                    isPersian = isPersian,
                    studioActionLabel = if (isPersian) "ارسال به ویدیو" else "Send to Video",
                    onCopy = { onCopy(data.bonusPrompt) },
                    onEdit = {
                        onEditRequest(EditRequest(if (isPersian) "ویرایش پرامپت" else "Edit Visual Prompt", data.bonusPrompt) {
                            onUpdate(data.copy(bonusPrompt = it))
                        })
                    },
                    onSave = { onSave("${data.title} (Prompt)", data.bonusPrompt) },
                    onSendToStudio = { onSendToVideo(data.bonusPrompt) },
                )
            }
        }
    }
}

@Composable
private fun CardHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioIce),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = StudioBlueDeep,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary,
                )
            }
        }
    }
}

@Composable
private fun PromptBlock(
    label: String,
    text: String,
    isPersian: Boolean,
    highlighted: Boolean = false,
    studioActionLabel: String? = null,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onSave: () -> Unit,
    onSendToStudio: (() -> Unit)? = null,
) {
    if (text.isBlank()) return
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlighted) StudioIce.copy(alpha = 0.7f) else StudioSurfaceContainer,
        border = if (highlighted) BorderStroke(1.dp, StudioIceBorder) else null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) StudioBlue else InkSecondary,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCopy) {
                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = if (isPersian) "کپی" else "Copy",
                            tint = StudioBlue,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = if (isPersian) "ویرایش" else "Edit",
                            tint = InkSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onSave) {
                        Icon(
                            Icons.Outlined.BookmarkAdd,
                            contentDescription = if (isPersian) "ذخیره" else "Save",
                            tint = StudioBlueDeep,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (studioActionLabel != null && onSendToStudio != null) {
                    TextButton(onClick = onSendToStudio) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = studioActionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioBlue,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRowChip(label: String, value: String) {
    if (value.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = StudioBlueDeep,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
        )
    }
}

@Composable
fun EditTextDialog(
    title: String,
    initialText: String,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var draft by remember(initialText) { mutableStateOf(initialText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(title, style = MaterialTheme.typography.titleMedium, color = StudioBlueDeep, fontWeight = FontWeight.Bold)
        },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                minLines = 5,
                maxLines = 10,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draft) },
                colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(if (isPersian) "ذخیره تغییرات" else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "انصراف" else "Cancel", color = InkSecondary)
            }
        },
    )
}
