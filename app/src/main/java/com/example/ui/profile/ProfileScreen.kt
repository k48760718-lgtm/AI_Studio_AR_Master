package com.example.ui.profile

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.local.AppLanguage
import com.example.data.local.CreationType
import com.example.data.local.StudioPreferences
import com.example.data.remote.StudioBackendClient
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioLogoBadge
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBlueDeep
import com.example.ui.theme.StudioIce
import com.example.ui.theme.StudioIceBorder

@Composable
fun ProfileScreen(
    preferences: StudioPreferences,
    backendClient: StudioBackendClient,
    imageCount: Int,
    musicCount: Int,
    videoCount: Int,
    chatCount: Int,
    openBackendDialogOnStart: Boolean,
    onBackendDialogOpened: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val language by preferences.language.collectAsStateWithLifecycle()
    val displayName by preferences.displayName.collectAsStateWithLifecycle()
    val bio by preferences.creatorBio.collectAsStateWithLifecycle()
    val backendUrl by preferences.backendBaseUrl.collectAsStateWithLifecycle()
    val isPersian = language == AppLanguage.PERSIAN
    val context = LocalContext.current

    var showProfileDialog by remember { mutableStateOf(false) }
    var showBackendDialog by remember { mutableStateOf(openBackendDialogOnStart) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    if (openBackendDialogOnStart) {
        onBackendDialogOpened()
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
            Text(
                text = if (isPersian) "پروفایل و تنظیمات" else "Profile & Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = StudioBlueDeep,
            )

            // Creator Profile Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = StudioIce,
                border = BorderStroke(1.dp, StudioIceBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    StudioLogoBadge(size = 58.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = displayName.ifBlank { if (isPersian) "خالق محتوا" else "Creative User" },
                            style = MaterialTheme.typography.titleLarge,
                            color = StudioBlueDeep,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = bio.ifBlank { if (isPersian) "دنیای خلاقیت، بدون محدودیت!" else "Imagine • Create • Inspire" },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    IconButton(onClick = { showProfileDialog = true }, modifier = Modifier.testTag("profile_edit_button")) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = StudioBlue)
                    }
                }
            }

            // Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(if (isPersian) "تصویر" else "Images", imageCount, isPersian, Modifier.weight(1f))
                StatChip(if (isPersian) "موزیک" else "Music", musicCount, isPersian, Modifier.weight(1f))
                StatChip(if (isPersian) "ویدیو" else "Videos", videoCount, isPersian, Modifier.weight(1f))
                StatChip(if (isPersian) "چت" else "Chats", chatCount, isPersian, Modifier.weight(1f))
            }

            // Preferences & AI Backend
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    ProfileActionRow(
                        title = if (isPersian) "زبان برنامه" else "Language",
                        subtitle = if (isPersian) "فارسی (راست‌به‌چپ RTL)" else "English (LTR)",
                        icon = Icons.Outlined.Language,
                        iconTint = StudioBlue,
                        iconBg = StudioIce,
                        onClick = {
                            val next = if (isPersian) AppLanguage.ENGLISH else AppLanguage.PERSIAN
                            preferences.setLanguage(next)
                        },
                        modifier = Modifier.testTag("profile_language_row"),
                    )
                    RowDivider()
                    ProfileActionRow(
                        title = if (isPersian) "سرورهای هوش مصنوعی و بک‌اند" else "AI Providers & Secure Backend",
                        subtitle = if (backendUrl.isNotBlank()) backendUrl else {
                            if (isPersian) "Gemini آماده · موزیک/ویدیو نیازمند HTTPS سرور" else "Gemini live · Music/Video needs HTTPS URL"
                        },
                        icon = Icons.Outlined.Cloud,
                        iconTint = StudioBlue,
                        iconBg = StudioIce,
                        trailingBadge = if (backendUrl.isNotBlank()) (if (isPersian) "متصل" else "Linked") else null,
                        onClick = { showBackendDialog = true },
                        modifier = Modifier.testTag("profile_backend_row"),
                    )
                }
            }

            // Legal, Data & About
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    ProfileActionRow(
                        title = if (isPersian) "حریم خصوصی و امنیت" else "Privacy & Security",
                        subtitle = if (isPersian) "نگهداری امن کلیدها روی سرور و اطلاعات محلی" else "Server-side keys & local storage",
                        icon = Icons.Outlined.PrivacyTip,
                        iconTint = StudioBlue,
                        iconBg = StudioIce,
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.testTag("profile_privacy_row"),
                    )
                    RowDivider()
                    ProfileActionRow(
                        title = if (isPersian) "درباره AI Studio AR Master" else "About AI Studio AR Master",
                        subtitle = "v${BuildConfig.VERSION_NAME}",
                        icon = Icons.Outlined.Info,
                        iconTint = StudioBlue,
                        iconBg = StudioIce,
                        onClick = { showAboutDialog = true },
                        modifier = Modifier.testTag("profile_about_row"),
                    )
                    RowDivider()
                    ProfileActionRow(
                        title = if (isPersian) "پاک کردن داده‌های ذخیره‌شده" else "Clear Local Data",
                        subtitle = if (isPersian) "حذف تاریخچه گفت‌وگوها و فایل‌های گالری" else "Remove all saved chats and media",
                        icon = Icons.Outlined.DeleteOutline,
                        iconTint = ErrorRed,
                        iconBg = ErrorContainer,
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("profile_clear_row"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showProfileDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var bioInput by remember { mutableStateOf(bio) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = PureWhite,
            title = { Text(if (isPersian) "ویرایش پروفایل" else "Edit Profile", color = StudioBlueDeep) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(if (isPersian) "نام نمایشی" else "Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text(if (isPersian) "معرفی کوتاه" else "Bio") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    preferences.updateProfile(nameInput, bioInput)
                    showProfileDialog = false
                }) { Text(if (isPersian) "ذخیره" else "Save", color = StudioBlue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text(if (isPersian) "انصراف" else "Cancel", color = InkSecondary) }
            }
        )
    }

    if (showBackendDialog) {
        var urlInput by remember { mutableStateOf(backendUrl) }
        AlertDialog(
            onDismissRequest = { showBackendDialog = false },
            containerColor = PureWhite,
            title = { Text(if (isPersian) "تنظیم سرور امن (HTTPS)" else "Configure Secure Backend", color = StudioBlueDeep) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPersian) {
                            "برای تولید موزیک و ویدیوی واقعی، کلیدهای API هرگز داخل APK قرار نمی‌گیرند. آدرس HTTPS سرور بک‌اند خود را وارد کنید (یا خالی بگذارید)."
                        } else {
                            "Music and video API keys stay strictly on your backend server. Enter your HTTPS base URL (e.g. https://api.yourdomain.com)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("HTTPS Backend URL") },
                        placeholder = { Text("https://api.example.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = urlInput.trim()
                    if (trimmed.isEmpty() || backendClient.isValidSecureEndpoint(trimmed)) {
                        preferences.setBackendBaseUrl(trimmed)
                        showBackendDialog = false
                        Toast.makeText(
                            context,
                            if (isPersian) "تنظیمات سرور ذخیره شد." else "Backend URL saved.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            if (isPersian) "آدرس باید با https:// شروع شود." else "URL must start with https://",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }) { Text(if (isPersian) "ذخیره" else "Save", color = StudioBlue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showBackendDialog = false }) { Text(if (isPersian) "انصراف" else "Cancel", color = InkSecondary) }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = PureWhite,
            title = { Text(if (isPersian) "حذف همه داده‌ها؟" else "Clear All Local Data?", color = InkPrimary) },
            text = {
                Text(
                    text = if (isPersian) "تمام گفت‌وگوها و فایل‌های گالری روی این دستگاه حذف می‌شوند."
                    else "All saved chats and generated media stored on this device will be permanently deleted.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                        Toast.makeText(
                            context,
                            if (isPersian) "همه داده‌های محلی پاک شدند." else "All local data cleared.",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed),
                ) { Text(if (isPersian) "حذف" else "Clear", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text(if (isPersian) "انصراف" else "Cancel", color = InkSecondary) }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = PureWhite,
            title = { Text(if (isPersian) "حریم خصوصی و امنیت" else "Privacy & Security", color = StudioBlueDeep) },
            text = {
                Text(
                    text = if (isPersian) {
                        "• هیچ کلید محرمانه‌ای داخل فایل اپلیکیشن ذخیره نمی‌شود.\n• چت و تصویرسازی با Firebase AI Logic و محافظت App Check انجام می‌شوند.\n• انتخاب تصاویر از طریق Android Photo Picker بدون دسترسی به کل گالری انجام می‌شود.\n• تولید موزیک و ویدیو فقط از طریق سرور امن HTTPS متصل به ارائه‌دهندگان واقعی انجام می‌شود."
                    } else {
                        "• No secret API keys are embedded inside the Android APK.\n• Gemini chat and image generation run through Firebase AI Logic with App Check.\n• Image attachments use zero-permission Android Photo Picker.\n• Music and video generation only call your secure HTTPS backend server."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(if (isPersian) "متوجه شدم" else "OK", color = StudioBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = PureWhite,
            title = {
                Column {
                    Text(
                        text = "AI Studio AR Master",
                        fontFamily = PlusJakartaSansFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = StudioBlueDeep,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isPersian) "ای‌آی استودیو | ای‌آر مستر" else "Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary,
                    )
                }
            },
            text = {
                Text(
                    text = if (isPersian) {
                        "فقط تصور کن، AI Studio خلقش می‌کنه!\nدنیای خلاقیت، بدون محدودیت!\n\nاستودیوی همه‌کاره هوش مصنوعی برای تولید واقعی موزیک، تصویر، ویدیو و گفت‌وگو با Gemini AI. طراحی‌شده با Kotlin و Jetpack Compose."
                    } else {
                        "Just Imagine, AI Studio Creates!\nImagine • Create • Inspire\n\nAn all-in-one AI creative studio for generating real music, images, videos, and chatting with Gemini AI."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(if (isPersian) "بستن" else "Close", color = StudioBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun StatChip(label: String, count: Int, isPersian: Boolean, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = if (isPersian) toPersianDigits(count) else count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = StudioBlueDeep,
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkTertiary)
        }
    }
}

@Composable
private fun ProfileActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    trailingBadge: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1)
        }
        if (trailingBadge != null) {
            StudioBadge(text = trailingBadge, isActive = true)
        } else {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = InkTertiary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(HairlineBorder.copy(alpha = 0.6f))
    )
}
