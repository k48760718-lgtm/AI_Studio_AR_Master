package com.example.ui.showcase

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.CreationType
import com.example.ui.components.copyTextWithToast
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBlueDeep
import com.example.ui.theme.StudioIce

data class ShowcaseIdea(
    val id: String,
    val type: String,
    val titleFa: String,
    val titleEn: String,
    val promptFa: String,
    val promptEn: String,
    val styleTag: String,
    val imageRes: Int,
)

private val SHOWCASE_IDEAS = listOf(
    ShowcaseIdea(
        id = "img_pavilion",
        type = CreationType.IMAGE,
        titleFa = "پاویون شیشه‌ای مدرن ایرانی",
        titleEn = "Floating Persian Glass Pavilion",
        promptFa = "معماری مینیمال سفید و شیشه‌ای الهام‌گرفته از طاق‌های ایرانی، شناور روی آب آرام آبی فیروزه‌ای در نور روشن روز",
        promptEn = "Minimalist white curved glass pavilion inspired by Persian arches floating above mirror-still cerulean water, bright daylight",
        styleTag = "3D Render",
        imageRes = R.drawable.img_showcase_art,
    ),
    ShowcaseIdea(
        id = "music_wave",
        type = CreationType.MUSIC,
        titleFa = "الکترونیک آرام و سینمایی",
        titleEn = "Ambient Electronic Horizon",
        promptFa = "موسیقی الکترونیک ملایم با پیانو، پدهای فضایی و ضرباهنگ آرام برای تمرکز و خلق ایده",
        promptEn = "Serene ambient electronic music with warm piano chords, airy pads, and soft pulse for deep creative focus",
        styleTag = "Ambient",
        imageRes = R.drawable.img_showcase_music,
    ),
    ShowcaseIdea(
        id = "video_glass",
        type = CreationType.VIDEO,
        titleFa = "حرکت دوربین روی منشورهای آبی",
        titleEn = "Cinematic Cobalt Prism Flythrough",
        promptFa = "حرکت آرام و سینمایی دوربین از میان روبان‌های شیشه‌ای سفید و آبی با بازتاب نور کریستالی",
        promptEn = "Slow cinematic camera gliding through translucent white and cobalt-blue glass ribbons with soft glowing light trails",
        styleTag = "16:9",
        imageRes = R.drawable.img_studio_hero,
    ),
    ShowcaseIdea(
        id = "img_studio_minimal",
        type = CreationType.IMAGE,
        titleFa = "طراحی محصول مینیمال سفید و آبی",
        titleEn = "Minimalist Product Concept",
        promptFa = "عکاسی استودیویی مینیمال از هدفون بی‌سیم سفید مات و شیشه آبی کبالت روی پس‌زمینه یخی روشن",
        promptEn = "Minimalist studio product photography of matte white and translucent cobalt-blue headphones on an airy ice-blue backdrop",
        styleTag = "Photorealistic",
        imageRes = R.drawable.img_showcase_music,
    ),
)

@Composable
fun ShowcaseScreen(
    language: AppLanguage,
    onUsePrompt: (type: String, prompt: String, styleTag: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPersian = language == AppLanguage.PERSIAN
    val context = LocalContext.current
    var filter by remember { mutableStateOf("all") }

    val visibleIdeas = remember(filter) {
        if (filter == "all") SHOWCASE_IDEAS else SHOWCASE_IDEAS.filter { it.type == filter }
    }

    val filters = listOf(
        "all" to if (isPersian) "همه" else "All",
        CreationType.IMAGE to if (isPersian) "تصویر" else "Image",
        CreationType.MUSIC to if (isPersian) "موزیک" else "Music",
        CreationType.VIDEO to if (isPersian) "ویدیو" else "Video",
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isPersian) "ویترین الهام و پرامپت‌ها" else "Creative Showcase",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = StudioBlueDeep,
                    )
                    Text(
                        text = if (isPersian) "ایده‌های آماده برای شروع سریع در استودیو" else "Curated inspiration & ready-to-use prompts",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    filters.forEach { (id, label) ->
                        val selected = filter == id
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (selected) StudioBlue else PureWhite,
                            border = BorderStroke(1.dp, if (selected) StudioBlue else HairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { filter = id },
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) PureWhite else InkSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            items(visibleIdeas, key = { it.id }) { idea ->
                val previewPainter = if (LocalInspectionMode.current) painterResource(idea.imageRes) else null
                val prompt = if (isPersian) idea.promptFa else idea.promptEn
                val title = if (isPersian) idea.titleFa else idea.titleEn

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box {
                            AsyncImage(
                                model = idea.imageRes,
                                contentDescription = title,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f),
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = PureWhite.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = when (idea.type) {
                                        CreationType.MUSIC -> if (isPersian) "الهام موزیک" else "Music Prompt"
                                        CreationType.VIDEO -> if (isPersian) "الهام ویدیو" else "Video Prompt"
                                        else -> if (isPersian) "الهام تصویر" else "Image Prompt"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                            )
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = { onUsePrompt(idea.type, prompt, idea.styleTag) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("showcase_use_${idea.id}"),
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isPersian) "استفاده از پرامپت" else "Use Prompt")
                                }
                                IconButton(
                                    onClick = { copyTextWithToast(context, prompt, isPersian) },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp)),
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = StudioBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
