package com.example.ui.studio

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.AppLanguage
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
import androidx.compose.runtime.getValue
import java.io.File

@Composable
fun VideoStudioScreen(
    viewModel: VideoStudioViewModel,
    language: AppLanguage,
    isBackendConfigured: Boolean,
    onOpenBackendSettings: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isPersian = language == AppLanguage.PERSIAN

    BackHandler(onBack = onNavigateBack)

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.setReferenceImage(uri)
    }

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
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("video_studio_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = InkPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPersian) "ویدیوساز هوشمند" else "AI Video Generator",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = StudioBlueDeep,
                    )
                    Text(
                        text = if (isPersian) "ساخت ویدیوی واقعی از متن و تصویر مرجع" else "Generate real videos from text & reference image",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }

            if (!isBackendConfigured) {
                BackendRequiredCard(
                    title = if (isPersian) "اتصال سرور امن تولید ویدیو لازم است" else "Secure Video Backend Required",
                    description = if (isPersian) {
                        "برای تولید فایل ویدیویی واقعی (MP4) با سرویس‌هایی مانند Veo، Runway یا Kling، آدرس HTTPS سرور بک‌اند را تنظیم کنید تا هیچ کلید محرمانه‌ای داخل فایل APK قرار نگیرد."
                    } else {
                        "To generate real MP4 videos via providers like Veo, Runway, or Kling, connect your HTTPS backend proxy so API keys remain strictly off the device."
                    },
                    buttonLabel = if (isPersian) "تنظیم آدرس سرور" else "Configure Backend",
                    onConfigureBackend = onOpenBackendSettings,
                )
            }

            OutlinedTextField(
                value = state.prompt,
                onValueChange = { viewModel.setPrompt(it) },
                label = { Text(if (isPersian) "توصیف صحنه ویدیو" else "Video Scene Prompt") },
                placeholder = {
                    Text(
                        if (isPersian) "مثلاً: پرواز آرام دوربین روی یک پاویون شیشه‌ای سفید روی آب آبی در طلوع آفتاب..."
                        else "Slow aerial drone shot over a futuristic white glass dome reflecting sunrise..."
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
                    .testTag("video_prompt_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("16:9", "9:16", "1:1").forEach { ratio ->
                    val selected = state.selectedRatio == ratio
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) StudioBlue else PureWhite,
                        border = BorderStroke(1.dp, if (selected) StudioBlue else HairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.selectRatio(ratio) },
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ratio,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else InkSecondary,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "تصویر مرجع" else "Reference",
                        color = StudioBlue,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.craftStoryboardWithGemini(isPersian) },
                    enabled = state.prompt.isNotBlank() && !state.isWritingStoryboard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.isWritingStoryboard) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = StudioBlue)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(17.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "سناریو با Gemini" else "Storyboard",
                        color = StudioBlue,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            if (state.referenceImageUri != null) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(16.dp)),
                ) {
                    AsyncImage(
                        model = state.referenceImageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    IconButton(
                        onClick = { viewModel.setReferenceImage(null) },
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(InkPrimary.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.generateVideo(isPersian) },
                enabled = state.prompt.isNotBlank() && !state.isGenerating,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_generate_button"),
            ) {
                Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "تولید ویدیو" else "Generate Real Video",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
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
                            text = if (isPersian) "در حال رندر ویدیو... ${state.progressPercent}%" else "Rendering video... ${state.progressPercent}%",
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
                    onRetry = if (isBackendConfigured) { { viewModel.generateVideo(isPersian) } } else null,
                    onDismiss = { viewModel.dismissError() },
                )
            }

            if (state.storyboardText.isNotBlank()) {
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
                            text = if (isPersian) "سناریوی پیشنهادی Gemini" else "Gemini Storyboard",
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioBlueDeep,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.storyboardText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                        )
                    }
                }
            }

            val created = state.generatedCreation
            if (created != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.fromFile(File(created.filePath)))
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setOnPreparedListener { it.isLooping = false }
                                    start()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(16.dp)),
                        )
                        Button(
                            onClick = { viewModel.exportVideo(created, isPersian) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioIce, contentColor = StudioBlue),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isPersian) "ذخیره در گالری ویدیو" else "Save to Movies")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
