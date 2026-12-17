package com.marathi.vedcalendar.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.*
import com.marathi.vedcalendar.util.InAppUpdateManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * वेद दिनदर्शिका - भव्य आणि पारंपरिक ॲनिमेटेड स्प्लॅश स्क्रीन
 */
@Composable
fun SplashScreen(
    isUpdateBlocked: Boolean = false,
    onStartUpdateFlow: () -> Unit = {},
    onRequestPermission: ((() -> Unit) -> Unit)? = null,
    onLanguageChanged: () -> Unit = {},
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val syncManager = remember { com.marathi.vedcalendar.data.remote.CalendarSyncManager(context) }
    val scope = rememberCoroutineScope()

    val strStatusChecking = stringResource(R.string.splash_status_checking_data)

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var isDbEmptyState by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadStatusText by remember { mutableStateOf(strStatusChecking) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")

    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ray_rotation"
    )

    val sunPulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sun_pulse"
    )

    val initialAlpha = remember { Animatable(0f) }
    val initialScale = remember { Animatable(0.7f) }

    val strLoading1 = stringResource(R.string.splash_loading_initial)
    val strLoading2 = stringResource(R.string.splash_loading_data)
    val strLoading3 = stringResource(R.string.splash_loading_festivals)

    var loaderProgress by remember { mutableFloatStateOf(0f) }
    var loadingStatusText by remember { mutableStateOf(strLoading1) }

    fun activeLang(): String = com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)

    fun startDownloadProcess(targetLang: String = activeLang()) {
        val localizedCtx = com.marathi.vedcalendar.util.LanguageManager.wrapContextForLang(context, targetLang)
        downloadError = null
        isDownloading = true
        downloadProgress = 0.05f
        downloadStatusText = localizedCtx.getString(R.string.splash_status_fetching_server)

        scope.launch {
            val result = syncManager.syncData(forceDownload = true, lang = targetLang) { prog, status ->
                downloadProgress = prog
                downloadStatusText = status
            }

            if (result.isSuccess) {
                delay(400)
                isDownloading = false
                onSplashFinished()
            } else {
                syncManager.clearIncompleteData(lang = targetLang)
                isDownloading = false
                val ex = result.exceptionOrNull()
                downloadError = if (ex is java.io.IOException || ex?.message?.contains("इंटरनेट") == true) {
                    localizedCtx.getString(R.string.splash_error_no_internet)
                } else {
                    ex?.localizedMessage ?: localizedCtx.getString(R.string.error_no_internet_message)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        initialAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(Unit) {
        initialScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    var hasStartedSplashFlow by remember { mutableStateOf(false) }

    suspend fun proceedAfterLanguageChosen(chosenLang: String = activeLang()) {
        val localizedCtx = com.marathi.vedcalendar.util.LanguageManager.wrapContextForLang(context, chosenLang)
        loadingStatusText = localizedCtx.getString(R.string.splash_loading_data)
        isDbEmptyState = syncManager.isDatabaseEmpty(lang = chosenLang)
        val shouldShowNotifPrompt = com.marathi.vedcalendar.ui.sync.NotificationPromptManager.shouldShowPrompt(context)

        if (isDbEmptyState) {
            if (shouldShowNotifPrompt && onRequestPermission != null) {
                showPermissionDialog = true
            } else {
                startDownloadProcess(chosenLang)
            }
        } else {
            if (shouldShowNotifPrompt && onRequestPermission != null) {
                showPermissionDialog = true
            } else {
                loaderProgress = 0.85f
                loadingStatusText = localizedCtx.getString(R.string.splash_loading_ready)

                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try {
                        if (syncManager.hasNewDataVersion(lang = chosenLang)) {
                            syncManager.syncData(forceDownload = false, lang = chosenLang) { _, _ -> }
                        }
                    } catch (_: Exception) {
                        com.marathi.vedcalendar.data.remote.CalendarSyncManager.scheduleBackgroundSync(context)
                    }
                }

                delay(120)
                loaderProgress = 1f
                delay(60)
                onSplashFinished()
            }
        }
    }

    LaunchedEffect(isUpdateBlocked) {
        if (!isUpdateBlocked && !hasStartedSplashFlow) {
            hasStartedSplashFlow = true
            delay(150)
            loaderProgress = 0.25f
            loadingStatusText = strLoading2
            kotlinx.coroutines.withTimeoutOrNull(2500L) {
                syncManager.syncFeatureFlagsOnly()
            }
            delay(100)

            val isEnglishEnabled = com.marathi.vedcalendar.util.FeatureFlags.isEnglishLanguageEnabled
            val isHindiEnabled = com.marathi.vedcalendar.util.FeatureFlags.isHindiLanguageEnabled
            if (!com.marathi.vedcalendar.util.LanguageManager.hasChosenLanguage(context)) {
                if (isEnglishEnabled || isHindiEnabled) {
                    showLanguageDialog = true
                } else {
                    com.marathi.vedcalendar.util.LanguageManager.setSelectedLanguage(
                        context = context,
                        langCode = com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI,
                        markChosen = true
                    )
                    onLanguageChanged()
                    proceedAfterLanguageChosen(com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI)
                }
            } else {
                val active = activeLang()
                val isCurrentDisabled = (!isEnglishEnabled && active == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH) ||
                        (!isHindiEnabled && active == com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI)
                val chosen = if (isCurrentDisabled) {
                    com.marathi.vedcalendar.util.LanguageManager.setSelectedLanguage(
                        context = context,
                        langCode = com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI,
                        markChosen = true
                    )
                    onLanguageChanged()
                    com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI
                } else {
                    active
                }
                proceedAfterLanguageChosen(chosen)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        KalnirnayDarkBlue,
                        KalnirnayPrimaryBlue,
                        Color(0xFF1976D2)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.42f)
            val outerRadius = size.width * 0.85f

            drawCircle(
                color = VedAccentGold.copy(alpha = 0.04f),
                radius = outerRadius,
                center = center
            )
            drawCircle(
                color = VedAccentGold.copy(alpha = 0.07f),
                radius = outerRadius * 0.7f,
                center = center
            )
            drawCircle(
                color = VedAccentGold.copy(alpha = 0.1f),
                radius = outerRadius * 0.45f,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(initialScale.value)
                    .alpha(initialAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .scale(sunPulse),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rayRotation)
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val numRays = 16
                        val rayInnerRadius = size.width * 0.28f
                        val rayOuterRadius = size.width * 0.48f

                        for (i in 0 until numRays) {
                            val angleRad = Math.toRadians((i * (360.0 / numRays)))
                            val startX = center.x + (rayInnerRadius * cos(angleRad)).toFloat()
                            val startY = center.y + (rayInnerRadius * sin(angleRad)).toFloat()
                            val endX = center.x + (rayOuterRadius * cos(angleRad)).toFloat()
                            val endY = center.y + (rayOuterRadius * sin(angleRad)).toFloat()

                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFFEA79),
                                        Color(0xFFEAB308),
                                        Color(0xFFCA8A04)
                                    )
                                ),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = if (i % 2 == 0) 5.dp.toPx() else 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFFBEB),
                                        Color(0xFFFDE047),
                                        Color(0xFFD97706),
                                        Color(0xFFB45309)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.om_symbol),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFFBEB),
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.app_tagline),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VedGoldYellow,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.app_sub_tagline),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 36.dp)
                    .alpha(initialAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    val animatedProgress by animateFloatAsState(
                        targetValue = loaderProgress,
                        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                        label = "progress_bar"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF60A5FA),
                                        KalnirnayPrimaryBlue,
                                        Color(0xFF2563EB)
                                    )
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = loadingStatusText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.copyright_text),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.powered_by_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(R.string.developer_name),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Language Selection Dialog (Always English on fresh install, English default)
        if (showLanguageDialog) {
            val prevLang = com.marathi.vedcalendar.util.LanguageManager.currentLangState
            com.marathi.vedcalendar.ui.sync.LanguageSelectionDialog(
                initialLang = com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH,
                dismissible = false,
                forceEnglishUi = true,
                onLanguageConfirmed = { chosenLang ->
                    showLanguageDialog = false
                    com.marathi.vedcalendar.util.LanguageManager.setSelectedLanguage(
                        context = context,
                        langCode = chosenLang,
                        markChosen = true
                    )
                    if (chosenLang != prevLang) {
                        onLanguageChanged()
                    }
                    scope.launch { proceedAfterLanguageChosen(chosenLang) }
                }
            )
        }

        // Mandatory Notification Permission Dialog
        if (showPermissionDialog) {
            com.marathi.vedcalendar.ui.sync.MandatoryPermissionDialog(
                onGrantPermission = {
                    showPermissionDialog = false
                    onRequestPermission?.invoke {
                        if (isDbEmptyState) {
                            startDownloadProcess()
                        } else {
                            onSplashFinished()
                        }
                    } ?: run {
                        if (isDbEmptyState) {
                            startDownloadProcess()
                        } else {
                            onSplashFinished()
                        }
                    }
                },
                onSkipPermission = {
                    showPermissionDialog = false
                    com.marathi.vedcalendar.ui.sync.NotificationPromptManager.recordPromptDismissed(context)
                    if (isDbEmptyState) {
                        startDownloadProcess()
                    } else {
                        onSplashFinished()
                    }
                }
            )
        }

        // First Time Download Progress Dialog (Non-Dismissible)
        if (isDownloading) {
            com.marathi.vedcalendar.ui.sync.DownloadProgressDialog(
                progress = downloadProgress,
                statusText = downloadStatusText
            )
        }

        // Download Error Screen (Retry Option)
        if (downloadError != null) {
            com.marathi.vedcalendar.ui.sync.DownloadErrorScreen(
                errorMessage = downloadError ?: "",
                onRetry = {
                    startDownloadProcess()
                }
            )
        }
    }
}
