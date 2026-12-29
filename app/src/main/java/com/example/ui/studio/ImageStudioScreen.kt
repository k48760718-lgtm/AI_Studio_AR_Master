package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.AppLanguage
import com.example.data.remote.StudioAspectRatio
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
import java.io.File

private val IMAGE_STYLES = listOf(
    "Cinematic" to "سینمایی",
    "Photorealistic" to "واقع‌گرایانه",
    "3D Render" to "سه‌بعدی",
    "Anime" to "انیمه",
    "Minimalist" to "مینیمال",
    "Digital Art" to "هنر دیجیتال",
)

@Composable
fun ImageStudioScreen(
    viewModel: ImageStudioViewModel,
    language: AppLanguage,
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
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("image_studio_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = InkPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPersian) "تصویرساز هوشمند" else "AI Image Generator",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = StudioBlueDeep,
                    )
                    Text(
                        text = if (isPersian) "تولید تصویر واقعی با Gemini Nano Banana" else "Real generation via Gemini Nano Banana",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }

            OutlinedTextField(
                value = state.prompt,
                onValueChange = { viewModel.setPrompt(it) },
                label = { Text(if (isPersian) "توضیح تصویر (فارسی یا انگلیسی)" else "Image Prompt") },
                placeholder = {
                    Text(
                        if (isPersian) "مثلاً: یک شهر مدرن با معماری شیشه‌ای سفید و آبی در کنار دریا..."
                        else "A futuristic white and cobalt glass pavilion floating on calm water..."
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
                    .testTag("image_studio_prompt_input"),
            )

            // Reference image + Enhance prompt row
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
                        text = if (isPersian) "تصویر مرجع" else "Ref Image",
                        color = StudioBlue,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.enhancePromptWithGemini(isPersian) },
                    enabled = state.prompt.isNotBlank() && !state.isEnhancingPrompt,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.isEnhancingPrompt) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = StudioBlue)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(17.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "بهبود با Gemini" else "Enhance",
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

            // Style chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPersian) "سبک تصویر" else "Image Style",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IMAGE_STYLES.forEach { (en, fa) ->
                        val selected = state.selectedStyle == en
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (selected) StudioBlue else PureWhite,
                            border = BorderStroke(1.dp, if (selected) StudioBlue else HairlineBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { viewModel.selectStyle(en) },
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

            // Aspect ratio chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPersian) "نسبت ابعاد" else "Aspect Ratio",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StudioAspectRatio.entries.forEach { ratio ->
                        val selected = state.selectedRatio == ratio
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (selected) StudioIce else PureWhite,
                            border = BorderStroke(1.dp, if (selected) StudioBlue else HairlineBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { viewModel.selectRatio(ratio) },
                        ) {
                            Text(
                                text = if (isPersian) ratio.labelFa else ratio.labelEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) StudioBlue else InkSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.generateImage(isPersian) },
                enabled = state.prompt.isNotBlank() && !state.isGenerating,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("image_studio_generate_button"),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isGenerating) {
                        if (isPersian) "در حال ساخت تصویر واقعی..." else "Generating real image..."
                    } else {
                        if (isPersian) "خلق تصویر با هوش مصنوعی" else "Generate Real Image"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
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
                    onRetry = { viewModel.generateImage(isPersian) },
                    onDismiss = { viewModel.dismissError() },
                )
            }

            if (state.isGenerating) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StudioIce,
                    border = BorderStroke(1.dp, StudioIceBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        CircularProgressIndicator(color = StudioBlue)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isPersian) "ساخت تصویر ممکن است ۳۰ تا ۶۰ ثانیه زمان ببرد..." else "Image synthesis may take 30–60 seconds...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioBlueDeep,
                        )
                    }
                }
            }

            val created = state.generatedCreation
            if (created != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AsyncImage(
                            model = File(created.filePath),
                            contentDescription = created.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp)),
                        )
                        Button(
                            onClick = { viewModel.saveToDeviceGallery(created, isPersian) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioIce, contentColor = StudioBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("image_save_to_device_button"),
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "ذخیره در گالری گوشی" else "Save to Device Gallery",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
