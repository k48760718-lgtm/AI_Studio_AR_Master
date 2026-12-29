package com.example.ui.gallery

import android.net.Uri
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.AppLanguage
import com.example.data.local.CreationEntity
import com.example.data.local.CreationType
import com.example.data.local.MediaStorageHelper
import com.example.media.AudioPlayerManager
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBlueDeep
import com.example.ui.theme.StudioIce
import com.example.ui.theme.StudioIceBorder
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun GalleryScreen(
    creations: List<CreationEntity>,
    audioPlayerManager: AudioPlayerManager,
    mediaStorageHelper: MediaStorageHelper,
    language: AppLanguage,
    onDeleteCreation: (CreationEntity) -> Unit,
    onOpenImageStudio: () -> Unit,
    onOpenMusicStudio: () -> Unit,
    onOpenVideoStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPersian = language == AppLanguage.PERSIAN
    val playingPath by audioPlayerManager.playingPath.collectAsStateWithLifecycle()
    val isPlaying by audioPlayerManager.isPlaying.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf("all") }
    var previewCreation by remember { mutableStateOf<CreationEntity?>(null) }

    val filtered = remember(creations, selectedTab) {
        if (selectedTab == "all") creations else creations.filter { it.type == selectedTab }
    }

    val tabs = listOf(
        "all" to if (isPersian) "همه" else "All",
        CreationType.MUSIC to if (isPersian) "موزیک" else "Music",
        CreationType.IMAGE to if (isPersian) "تصاویر" else "Images",
        CreationType.VIDEO to if (isPersian) "ویدیو" else "Videos",
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (isPersian) "گالری آثار من" else "My Gallery",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = StudioBlueDeep,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                tabs.forEach { (id, label) ->
                    val selected = selectedTab == id
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (selected) StudioBlue else PureWhite,
                        border = BorderStroke(1.dp, if (selected) StudioBlue else HairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(99.dp))
                            .clickable { selectedTab = id }
                            .testTag("gallery_tab_$id"),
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

            if (filtered.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(StudioIce),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when (selectedTab) {
                                    CreationType.MUSIC -> Icons.Rounded.MusicNote
                                    CreationType.VIDEO -> Icons.Rounded.Videocam
                                    CreationType.IMAGE -> Icons.Rounded.Image
                                    else -> Icons.Rounded.AutoAwesome
                                },
                                contentDescription = null,
                                tint = StudioBlue,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = if (isPersian) "هنوز فایلی در این بخش ندارید" else "No files here yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Text(
                            text = if (isPersian) "فایل‌های واقعی تولیدشده اینجا نمایش و پخش می‌شوند." else "Generated real images, audio tracks, and videos appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                when (selectedTab) {
                                    CreationType.MUSIC -> onOpenMusicStudio()
                                    CreationType.VIDEO -> onOpenVideoStudio()
                                    else -> onOpenImageStudio()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioBlue, contentColor = PureWhite),
                        ) {
                            Text(
                                text = when (selectedTab) {
                                    CreationType.MUSIC -> if (isPersian) "رفتن به موزیک‌ساز" else "Open Music Studio"
                                    CreationType.VIDEO -> if (isPersian) "رفتن به ویدیوساز" else "Open Video Studio"
                                    else -> if (isPersian) "ساخت تصویر جدید" else "Create Image"
                                }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val isTrackPlaying = item.type == CreationType.MUSIC && playingPath == item.filePath && isPlaying
                        GalleryItemCard(
                            item = item,
                            isPersian = isPersian,
                            isAudioPlaying = isTrackPlaying,
                            onPreviewOrPlay = {
                                if (item.type == CreationType.MUSIC) {
                                    audioPlayerManager.togglePlay(item.filePath)
                                } else {
                                    previewCreation = item
                                }
                            },
                            onExport = {
                                scope.launch {
                                    mediaStorageHelper.exportToDeviceGallery(item)
                                        .onSuccess { name ->
                                            Toast.makeText(
                                                context,
                                                if (isPersian) "ذخیره شد: $name" else "Saved: $name",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .onFailure { err ->
                                            Toast.makeText(
                                                context,
                                                err.localizedMessage ?: "Export failed",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }
                            },
                            onDelete = {
                                if (playingPath == item.filePath) audioPlayerManager.stop()
                                onDeleteCreation(item)
                            },
                        )
                    }
                }
            }
        }
    }

    val activePreview = previewCreation
    if (activePreview != null) {
        AlertDialog(
            onDismissRequest = { previewCreation = null },
            containerColor = PureWhite,
            title = {
                Text(
                    text = activePreview.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioBlueDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (activePreview.type == CreationType.IMAGE) {
                        AsyncImage(
                            model = File(activePreview.filePath),
                            contentDescription = activePreview.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp)),
                        )
                    } else if (activePreview.type == CreationType.VIDEO) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.fromFile(File(activePreview.filePath)))
                                    val mc = MediaController(ctx)
                                    mc.setAnchorView(this)
                                    setMediaController(mc)
                                    start()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(16.dp)),
                        )
                    }
                    Text(
                        text = activePreview.prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { previewCreation = null }) {
                    Text(if (isPersian) "بستن" else "Close", color = StudioBlue)
                }
            }
        )
    }
}

@Composable
private fun GalleryItemCard(
    item: CreationEntity,
    isPersian: Boolean,
    isAudioPlaying: Boolean,
    onPreviewOrPlay: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPreviewOrPlay),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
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
                        imageVector = when {
                            item.type == CreationType.MUSIC && isAudioPlaying -> Icons.Rounded.Pause
                            item.type == CreationType.MUSIC -> Icons.Rounded.PlayArrow
                            else -> Icons.Rounded.Videocam
                        },
                        contentDescription = null,
                        tint = StudioBlue,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.styleOrGenre.ifBlank { item.type },
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioBlue,
                )
                Text(
                    text = formatRelativeTime(item.createdAt, isPersian),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary,
                )
            }

            IconButton(onClick = onExport) {
                Icon(Icons.Outlined.Download, contentDescription = null, tint = StudioBlue, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ErrorRed.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
            }
        }
    }
}
