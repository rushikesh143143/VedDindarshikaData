package com.marathi.vedcalendar.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.ui.theme.VedScreenBg
import com.marathi.vedcalendar.util.LanguageManager
import com.marathi.vedcalendar.util.ProvideLocalizedContext
import kotlinx.coroutines.launch

/**
 * सेटिंग्जमधून भाषा बदलताना आवश्यक असल्यास डेटा डाउनलोड करून
 * नंतरच भाषा स्विच करण्याचा समन्वयक (Unit-testable Coordinator)
 */
object LanguageSwitchCoordinator {
    sealed class SwitchOutcome {
        data class Switched(val downloaded: Boolean) : SwitchOutcome()
        data class Failed(val error: Throwable) : SwitchOutcome()
    }

    suspend fun switchLanguage(
        targetLang: String,
        isDatabaseEmpty: suspend (String) -> Boolean,
        hasNewDataVersion: suspend (String) -> Boolean,
        syncData: suspend (String, (Float, String) -> Unit) -> Result<Unit>,
        clearIncompleteData: suspend (String) -> Unit,
        onProgress: (Float, String) -> Unit,
        onCommit: (String) -> Unit
    ): SwitchOutcome {
        val wasDbEmpty = isDatabaseEmpty(targetLang)
        val needsDownload = wasDbEmpty || try {
            hasNewDataVersion(targetLang)
        } catch (_: Exception) {
            false
        }

        if (!needsDownload) {
            onCommit(targetLang)
            return SwitchOutcome.Switched(downloaded = false)
        }

        val syncResult = syncData(targetLang, onProgress)
        return if (syncResult.isSuccess) {
            onCommit(targetLang)
            SwitchOutcome.Switched(downloaded = true)
        } else {
            if (wasDbEmpty || isDatabaseEmpty(targetLang)) {
                clearIncompleteData(targetLang)
            }
            val ex = syncResult.exceptionOrNull() ?: IllegalStateException("Sync failed")
            SwitchOutcome.Failed(ex)
        }
    }
}

/**
 * सेटिंग्ज स्क्रीन (Settings Screen)
 */
@Composable
fun SettingsScreen(
    onShareApp: () -> Unit,
    onReplaySpotlight: () -> Unit = {},
    onLanguageChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val syncManager = remember { com.marathi.vedcalendar.data.remote.CalendarSyncManager(context) }
    val scope = rememberCoroutineScope()

    var showLanguageDialog by remember { mutableStateOf(false) }
    val currentLang = LanguageManager.currentLangState

    var pendingTargetLang by remember { mutableStateOf<String?>(null) }
    var isDownloadingLanguage by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadStatusText by remember { mutableStateOf("") }
    var downloadError by remember { mutableStateOf<String?>(null) }

    fun startLanguageSwitch(targetLang: String) {
        val targetCtx = LanguageManager.wrapContextForLang(context, targetLang)
        pendingTargetLang = targetLang
        downloadError = null
        isDownloadingLanguage = true
        downloadProgress = 0.05f
        downloadStatusText = targetCtx.getString(R.string.splash_status_checking_data)

        scope.launch {
            val outcome = LanguageSwitchCoordinator.switchLanguage(
                targetLang = targetLang,
                isDatabaseEmpty = { lang -> syncManager.isDatabaseEmpty(lang = lang) },
                hasNewDataVersion = { lang -> syncManager.hasNewDataVersion(lang = lang) },
                syncData = { lang, onProg ->
                    syncManager.syncData(forceDownload = false, lang = lang, onProgress = onProg)
                },
                clearIncompleteData = { lang -> syncManager.clearIncompleteData(lang = lang) },
                onProgress = { prog, status ->
                    downloadProgress = prog
                    downloadStatusText = status
                },
                onCommit = { lang ->
                    LanguageManager.setSelectedLanguage(context, lang, markChosen = true)
                    com.marathi.vedcalendar.widget.CalendarWidgetProvider.updateAllWidgets(context)
                    com.marathi.vedcalendar.widget.UpcomingFestivalsWidgetProvider.updateAllWidgets(context)
                    onLanguageChanged()
                }
            )

            isDownloadingLanguage = false
            when (outcome) {
                is LanguageSwitchCoordinator.SwitchOutcome.Switched -> {
                    pendingTargetLang = null
                    downloadError = null
                }
                is LanguageSwitchCoordinator.SwitchOutcome.Failed -> {
                    val ex = outcome.error
                    downloadError = if (ex is java.io.IOException || ex.message?.contains("इंटरनेट") == true) {
                        targetCtx.getString(R.string.splash_error_no_internet)
                    } else {
                        ex.localizedMessage ?: targetCtx.getString(R.string.error_no_internet_message)
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VedScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = VedPrimaryMaroon,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // ॲप पर्याय व उपयुक्तता
        SettingsSectionHeader(title = stringResource(R.string.settings_app_info_section))
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column {
                val showLanguageOption = com.marathi.vedcalendar.util.FeatureFlags.isEnglishLanguageEnabled ||
                    com.marathi.vedcalendar.util.FeatureFlags.isHindiLanguageEnabled ||
                    currentLang != LanguageManager.LANG_MARATHI
                if (showLanguageOption) {
                    SettingsClickableItem(
                        icon = Icons.Default.Language,
                        title = stringResource(R.string.settings_language_title),
                        subtitle = when (currentLang) {
                            LanguageManager.LANG_ENGLISH -> stringResource(R.string.settings_language_english)
                            LanguageManager.LANG_HINDI -> stringResource(R.string.settings_language_hindi)
                            else -> stringResource(R.string.settings_language_marathi)
                        },
                        onClick = { showLanguageDialog = true }
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                }
                SettingsClickableItem(
                    icon = Icons.Default.Star,
                    title = stringResource(R.string.settings_rate_app_title),
                    subtitle = stringResource(R.string.settings_rate_app_subtitle),
                    onClick = { com.marathi.vedcalendar.util.InAppUpdateManager.openPlayStoreFallback(context) }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Search,
                    title = stringResource(R.string.settings_demo_title),
                    subtitle = stringResource(R.string.settings_demo_subtitle),
                    onClick = onReplaySpotlight
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Share,
                    title = stringResource(R.string.settings_share_app),
                    subtitle = stringResource(R.string.settings_share_subtitle),
                    onClick = onShareApp
                )

                val isAutoStartSupported = remember {
                    com.marathi.vedcalendar.util.AutoStartHelper.isAutoStartSupported()
                }

                if (isAutoStartSupported) {
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    SettingsClickableItem(
                        icon = Icons.Default.Notifications,
                        title = stringResource(R.string.settings_autostart_title),
                        subtitle = stringResource(R.string.settings_autostart_subtitle),
                        onClick = {
                            com.marathi.vedcalendar.util.AutoStartHelper.openAutoStartSettings(context)
                        }
                    )
                }

                val packageInfo = remember(context) {
                    try {
                        context.packageManager.getPackageInfo(context.packageName, 0)
                    } catch (_: Exception) {
                        null
                    }
                }
                val rawVersionName = packageInfo?.versionName ?: com.marathi.vedcalendar.BuildConfig.VERSION_NAME
                val formattedVersionName = remember(rawVersionName, currentLang) {
                    rawVersionName.toMarathiDigits()
                }
                val versionSubtitle = stringResource(R.string.settings_version_format, formattedVersionName)

                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.settings_app_version),
                    subtitle = versionSubtitle,
                    showChevron = false,
                    onClick = {}
                )
            }
        }

        // माहिती कार्ड (About Card)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.settings_about_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = VedPrimaryMaroon
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.settings_about_desc),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = Color(0xFF475569)
                )
            }
        }
    }

    if (showLanguageDialog) {
        com.marathi.vedcalendar.ui.sync.LanguageSelectionDialog(
            initialLang = currentLang,
            dismissible = true,
            forceEnglishUi = false,
            onDismiss = { showLanguageDialog = false },
            onLanguageConfirmed = { newLang ->
                showLanguageDialog = false
                if (newLang != currentLang) {
                    startLanguageSwitch(newLang)
                }
            }
        )
    }

    if (isDownloadingLanguage) {
        val targetLang = pendingTargetLang ?: currentLang
        com.marathi.vedcalendar.ui.sync.DownloadProgressDialog(
            progress = downloadProgress,
            statusText = downloadStatusText,
            overrideLang = targetLang
        )
    }

    val errorMsg = downloadError
    if (errorMsg != null) {
        val targetLang = pendingTargetLang ?: currentLang
        Dialog(
            onDismissRequest = {
                downloadError = null
                pendingTargetLang = null
            },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            ProvideLocalizedContext(langCode = targetLang) {
                com.marathi.vedcalendar.ui.sync.DownloadErrorScreen(
                    errorMessage = errorMsg,
                    onRetry = { startLanguageSwitch(targetLang) },
                    onCancel = {
                        downloadError = null
                        pendingTargetLang = null
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF64748B),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsClickableItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VedPrimaryMaroon,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
            Text(text = subtitle, fontSize = 12.sp, color = Color(0xFF64748B))
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
