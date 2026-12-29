package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioIce
import com.example.ui.theme.StudioIceBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudioLogoBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_logo)
    } else null

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = PureWhite,
        border = BorderStroke(1.dp, StudioIceBorder),
        shadowElevation = 2.dp,
    ) {
        AsyncImage(
            model = R.drawable.img_studio_logo,
            contentDescription = "AI Studio AR Master Logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .clip(CircleShape),
        )
    }
}

@Composable
fun TypingIndicatorDots(
    modifier: Modifier = Modifier,
    dotColor: Color = StudioBlue,
) {
    val transition = rememberInfiniteTransition(label = "studio_typing")
    val d1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550, 0, FastOutSlowInEasing), RepeatMode.Reverse),
        label = "d1"
    )
    val d2 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550, 150, FastOutSlowInEasing), RepeatMode.Reverse),
        label = "d2"
    )
    val d3 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550, 300, FastOutSlowInEasing), RepeatMode.Reverse),
        label = "d3"
    )
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(d1, d2, d3).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
fun StudioBadge(
    text: String,
    isActive: Boolean = true,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bg = when {
        isWarning -> WarningContainer
        isActive -> SuccessContainer
        else -> StudioIce
    }
    val fg = when {
        isWarning -> WarningAmber
        isActive -> SuccessGreen
        else -> StudioBlue
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun StudioErrorBanner(
    message: String,
    isPersian: Boolean,
    onRetry: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ErrorContainer,
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ErrorRed,
                    modifier = Modifier.weight(1f),
                )
            }
            if (onRetry != null || onDismiss != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onDismiss != null) {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = if (isPersian) "بستن" else "Dismiss",
                                color = ErrorRed.copy(alpha = 0.85f),
                            )
                        }
                    }
                    if (onRetry != null) {
                        TextButton(onClick = onRetry) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "تلاش مجدد" else "Retry",
                                color = ErrorRed,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BackendRequiredCard(
    title: String,
    description: String,
    buttonLabel: String,
    onConfigureBackend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WarningContainer,
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WarningAmber.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
            Button(
                onClick = onConfigureBackend,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioBlue,
                    contentColor = PureWhite,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = buttonLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

fun copyTextWithToast(context: Context, text: String, isPersian: Boolean) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("AI Studio AR Master", text))
    Toast.makeText(
        context,
        if (isPersian) "در حافظه کپی شد." else "Copied to clipboard.",
        Toast.LENGTH_SHORT
    ).show()
}

fun formatRelativeTime(timestampMillis: Long, isPersian: Boolean): String {
    val diff = System.currentTimeMillis() - timestampMillis
    val min = 60_000L
    val hour = 3_600_000L
    val day = 86_400_000L
    return if (isPersian) {
        when {
            diff < min -> "همین الان"
            diff < hour -> "${toPersianDigits(diff / min)} دقیقه پیش"
            diff < day -> "${toPersianDigits(diff / hour)} ساعت پیش"
            diff < 7 * day -> "${toPersianDigits(diff / day)} روز پیش"
            else -> toPersianDigits(SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR")).format(Date(timestampMillis)))
        }
    } else {
        when {
            diff < min -> "Just now"
            diff < hour -> "${diff / min}m ago"
            diff < day -> "${diff / hour}h ago"
            diff < 7 * day -> "${diff / day}d ago"
            else -> SimpleDateFormat("MMM d", Locale.US).format(Date(timestampMillis))
        }
    }
}

fun toPersianDigits(input: Any): String {
    val raw = input.toString()
    val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch in '0'..'9') sb.append(persian[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
}
