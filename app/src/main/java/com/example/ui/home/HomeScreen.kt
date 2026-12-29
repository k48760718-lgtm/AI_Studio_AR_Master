package com.example.ui.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.CreationEntity
import com.example.data.local.CreationType
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioLogoBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBlueBright
import com.example.ui.theme.StudioBlueDeep
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.StudioIce
import com.example.ui.theme.StudioIceBorder
import java.io.File

@Composable
fun HomeScreen(
    language: AppLanguage,
    recentCreations: List<CreationEntity>,
    isBackendConfigured: Boolean,
    onToggleLanguage: () -> Unit,
    onOpenMusicStudio: () -> Unit,
    onOpenImageStudio: () -> Unit,
    onOpenVideoStudio: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenCreation: (CreationEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPersian = language == AppLanguage.PERSIAN

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StudioLogoBadge(size = 46.dp)
                        Column {
                            Text(
                                text = "AI Studio AR Master",
                                fontFamily = PlusJakartaSansFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = StudioBlueDeep,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                            Text(
                                text = if (isPersian) "ای‌آی استودیو | ای‌آر مستر" else "Imagine • Create • Inspire",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                maxLines = 1,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = StudioIce,
                        border = BorderStroke(1.dp, StudioIceBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable(onClick = onToggleLanguage)
                            .testTag("home_language_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = StudioBlue,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (isPersian) "FA" else "EN",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StudioBlue,
                            )
                        }
                    }
                }
            }

            item {
                StudioHeroBanner(
                    isPersian = isPersian,
                    onCreateImage = onOpenImageStudio,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isPersian) "ابزارهای خلق با هوش مصنوعی" else "Creative AI Studio",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StudioToolCard(
                            title = if (isPersian) "موزیک‌ساز هوشمند" else "AI Music",
                            subtitle = if (isPersian) "آهنگ‌سازی از متن" else "Text to audio",
                            badge = if (isBackendConfigured) {
                                if (isPersian) "متصل" else "Connected"
                            } else {
                                if (isPersian) "نیاز به سرور" else "Setup API"
                            },
                            isWarningBadge = !isBackendConfigured,
                            icon = Icons.Rounded.MusicNote,
                            accent = Color(0xFF0284C7),
                            onClick = onOpenMusicStudio,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_music_card"),
                        )
                        StudioToolCard(
                            title = if (isPersian) "تصویرساز هوشمند" else "AI Image",
                            subtitle = if (isPersian) "خلق عکس با Gemini" else "Text to image",
                            badge = if (isPersian) "Gemini" else "Gemini",
                            isWarningBadge = false,
                            icon = Icons.Rounded.Image,
                            accent = StudioBlue,
                            isFeatured = true,
                            onClick = onOpenImageStudio,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_image_card"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StudioToolCard(
                            title = if (isPersian) "ویدیوساز هوشمند" else "AI Video",
                            subtitle = if (isPersian) "تولید ویدیو از متن" else "Text to video",
                            badge = if (isBackendConfigured) {
                                if (isPersian) "متصل" else "Connected"
                            } else {
                                if (isPersian) "نیاز به سرور" else "Setup API"
                            },
                            isWarningBadge = !isBackendConfigured,
                            icon = Icons.Rounded.Videocam,
                            accent = Color(0xFF1D4ED8),
                            onClick = onOpenVideoStudio,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_video_card"),
                        )
                        StudioToolCard(
                            title = if (isPersian) "چت با Gemini" else "Gemini Chat",
                            subtitle = if (isPersian) "دستیار فارسی و انگلیسی" else "Text & vision chat",
                            badge = if (isPersian) "آنلاین" else "Live",
                            isWarningBadge = false,
                            icon = Icons.Rounded.ChatBubbleOutline,
                            accent = StudioCyan,
                            onClick = onOpenChat,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_chat_card"),
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isPersian) "آثار اخیر شما" else "Recent Creations",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (recentCreations.isNotEmpty()) {
                        Text(
                            text = if (isPersian) "مشاهده گالری" else "See Gallery",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenGallery)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (recentCreations.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, HairlineBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(StudioIce),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = StudioBlue,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Text(
                                text = if (isPersian) "هنوز اثری در گالری شما نیست" else "No creations yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                            )
                            Text(
                                text = if (isPersian) {
                                    "با تصویرساز، موزیک‌ساز یا ویدیوساز اولین اثر واقعی خود را بسازید."
                                } else {
                                    "Use Image, Music, or Video Studio to create real media saved in your gallery."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            } else {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(recentCreations.take(8), key = { it.id }) { item ->
                            RecentCreationTile(
                                item = item,
                                isPersian = isPersian,
                                onClick = { onOpenCreation(item) },
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun StudioHeroBanner(
    isPersian: Boolean,
    onCreateImage: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero)
    } else null

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, StudioIceBorder),
        shadowElevation = 2.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_studio_hero,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isPersian) {
                                listOf(
                                    PureWhite.copy(alpha = 0.05f),
                                    PureWhite.copy(alpha = 0.78f),
                                    PureWhite.copy(alpha = 0.96f),
                                )
                            } else {
                                listOf(
                                    PureWhite.copy(alpha = 0.96f),
                                    PureWhite.copy(alpha = 0.78f),
                                    PureWhite.copy(alpha = 0.05f),
                                )
                            }
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = if (isPersian) "دنیای خلاقیت، بدون محدودیت!" else "Imagine • Create • Inspire",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioBlue,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isPersian) "فقط تصور کن،\nAI Studio خلقش می‌کنه!" else "Just Imagine,\nAI Studio Creates!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Button(
                    onClick = onCreateImage,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioBlue,
                        contentColor = PureWhite,
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("home_hero_cta"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "شروع خلق تصویر" else "Create Now",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioToolCard(
    title: String,
    subtitle: String,
    badge: String,
    isWarningBadge: Boolean,
    icon: ImageVector,
    accent: Color,
    isFeatured: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(150.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (isFeatured) StudioBlue else PureWhite,
        border = if (isFeatured) null else BorderStroke(1.dp, HairlineBorder),
        shadowElevation = if (isFeatured) 4.dp else 1.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isFeatured) {
                        Modifier.background(
                            Brush.linearGradient(listOf(StudioBlueDeep, StudioBlueBright))
                        )
                    } else Modifier
                )
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (isFeatured) PureWhite.copy(alpha = 0.2f) else accent.copy(alpha = 0.12f)
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isFeatured) PureWhite else accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    if (isFeatured) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = PureWhite.copy(alpha = 0.22f),
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    } else {
                        StudioBadge(
                            text = badge,
                            isActive = !isWarningBadge,
                            isWarning = isWarningBadge,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isFeatured) PureWhite else InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isFeatured) PureWhite.copy(alpha = 0.85f) else InkTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentCreationTile(
    item: CreationEntity,
    isPersian: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .background(StudioIce),
                contentAlignment = Alignment.Center,
            ) {
                if (item.type == CreationType.IMAGE) {
                    AsyncImage(
                        model = File(item.filePath),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = if (item.type == CreationType.MUSIC) Icons.Rounded.MusicNote else Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = StudioBlue,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatRelativeTime(item.createdAt, isPersian),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary,
                )
            }
        }
    }
}
