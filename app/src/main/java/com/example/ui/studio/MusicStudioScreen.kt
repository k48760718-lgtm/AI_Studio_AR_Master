package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppLanguage
import com.example.media.AudioPlayerManager
import com.example.ui.components.BackendRequiredCard
import com.example.ui.components.StudioErrorBanner
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBlueDeep
import com.example.ui.theme.StudioIce
import com.example.ui.theme.StudioIceBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

private val MUSIC_GENRES = listOf(
    "Pop" to "پاپ",
    "Ambient" to "آرامش‌بخش",
    "Electronic" to "الکترونیک",
    "Traditional Persian" to "سنتی ایرانی",
    "Cinematic" to "سینمایی",
    "Lo-Fi" to "لو-فای",
)

private val VOCAL_MODES = listOf(
    Triple("instrumental", "بی‌کلام", "Instrumental"),
    Triple("female", "وکال زن", "Female Vocal"),
    Triple("male", "وکال مرد", "Male Vocal"),
)

@Composable
fun MusicStudioScreen(
    viewModel: MusicStudioViewModel,
    audioPlayerManager: AudioPlayerManager,
    language: AppLanguage,
    isBackendConfigured: Boolean,
    onOpenBackendSettings: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val playingPath by audioPlayerManager.playingPath.collectAsStateWithLifecycle()
    val isPlaying by audioPlayerManager.isPlaying.collectAsStateWithLifecycle()
    val isPersian = language == AppLanguage.PERSIAN

    BackHandler(onBack = onNavigateBack)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("music_studio_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = InkPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPersian) "موزیک‌ساز هوشمند" else "AI Music Generator",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = StudioBlueDeep,
                    )
                    Text(
                        text = if (isPersian) "ساخت فایل صوتی واقعی از متن (فارسی و انگلیسی)" else "Generate real audio files from prompts",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }

            if (!isBackendConfigured) {
                BackendRequiredCard(
                    title = if (isPersian) "اتصال سرور امن تولید موزیک لازم است" else "Secure Music Backend Required",
                    description = if (isPersian) {
                        "برای تولید فایل صوتی واقعی بدون قرار دادن کلیدهای API داخل اپلیکیشن، آدرس HTTPS سرور بک‌اند (متصل به Lyria، Suno یا سرویس موسیقی) را تنظیم کنید. تا زمان اتصال، برنامه هرگز خروجی جعلی نشان نمی‌دهد."
                    } else {
                        "To generate real audio files without embedding secret API keys inside the APK, configure your HTTPS backend server URL (proxying Lyria/Suno/etc.). No fake audio is ever returned."
                    },
                    buttonLabel = if (isPersian) "تنظیم آدرس سرور" else "Configure Backend",
                    onConfigureBackend = onOpenBackendSettings,
                )
            }

            OutlinedTextField(
                value = state.prompt,
                onValueChange = { viewModel.setPrompt(it) },
                label = { Text(if (isPersian) "توصیف موسیقی (فارسی یا انگلیسی)" else "Music Prompt") },
                placeholder = {
                    Text(
                        if (isPersian) "مثلاً: یک قطعه پاپ آرام با پیانو و ضرباهنگ مدرن برای غروب..."
                        else "Upbeat cinematic synthwave with warm analog bass..."
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudioBlue,
                    unfocusedBorderColor = HairlineBorder,
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("music_prompt_input"),
            )

            // Genre selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPersian) "سبک موسیقی" else "Music Genre",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MUSIC_GENRES.forEach { (en, fa) ->
                        val selected = state.selectedGenre == en
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (selected) StudioBlue else PureWhite,
                            border = BorderStroke(1.dp, if (selected) StudioBlue else HairlineBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { viewModel.selectGenre(en) },
                        ) {
                            Text(
                                text = if (isPersian) fa else en,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) PureWhite else InkSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            // Vocal mode selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPersian) "نوع صدا (در صورت پشتیبانی سرور)" else "Vocal Mode (when supported)",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VOCAL_MODES.forEach { (id, fa, en) ->
                        val selected = state.vocalMode == id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) StudioIce else PureWhite,
                            border = BorderStroke(1.dp, if (selected) StudioBlue else HairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.selectVocalMode(id) },
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isPersian) fa else en,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) StudioBlue else InkSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { viewModel.craftLyricsWithGemini(isPersian) },
                    enabled = state.prompt.isNotBlank() && !state.isWritingLyrics,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.isWritingLyrics) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = StudioBlue)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(17.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "ساخت شعر با Gemini" else "Write Lyrics",
                        color = StudioBlue,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = { viewModel.generateMusic(isPersian) },
                    enabled = state.prompt.isNotBlank() && !state.isGenerating,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("music_generate_button"),
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "تولید موزیک" else "Generate",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (state.isGenerating) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StudioIce,
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (isPersian) "در حال تولید فایل صوتی... ${state.progressPercent}%" else "Generating real audio... ${state.progressPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioBlueDeep,
                        )
                        LinearProgressIndicator(
                            progress = { state.progressPercent / 100f },
                            color = StudioBlue,
                            trackColor = PureWhite,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (state.statusMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SuccessContainer,
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = state.statusMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            if (state.errorMessage != null) {
                StudioErrorBanner(
                    message = state.errorMessage.orEmpty(),
                    isPersian = isPersian,
                    onRetry = if (isBackendConfigured) { { viewModel.generateMusic(isPersian) } } else null,
                    onDismiss = { viewModel.dismissError() },
                )
            }

            if (state.lyricsAssistantText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (isPersian) "شعر و ساختار پیشنهادی Gemini" else "Gemini Lyrics & Arrangement",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioBlueDeep,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.lyricsAssistantText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                        )
                    }
                }
            }

            val created = state.generatedCreation
            if (created != null) {
                val trackPlaying = playingPath == created.filePath && isPlaying
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconButton(
                            onClick = { audioPlayerManager.togglePlay(created.filePath) },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(StudioBlue),
                        ) {
                            Icon(
                                imageVector = if (trackPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = PureWhite,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(created.title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(created.styleOrGenre, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        IconButton(onClick = { viewModel.exportTrack(created, isPersian) }) {
                            Icon(Icons.Outlined.Download, contentDescription = null, tint = StudioBlue)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
