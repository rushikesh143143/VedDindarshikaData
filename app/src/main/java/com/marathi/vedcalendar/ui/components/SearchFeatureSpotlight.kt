package com.marathi.vedcalendar.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.KalnirnayDarkBlue
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue
import com.marathi.vedcalendar.ui.theme.VedPrimaryDark
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon

/**
 * Feature Discovery / Spotlight SharedPreferences Manager
 */
object SpotlightPreferenceManager {
    private const val PREFS_NAME = "ved_spotlight_prefs"
    private const val KEY_SEARCH_SPOTLIGHT_SEEN = "has_seen_search_spotlight"

    fun hasSeenSearchSpotlight(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SEARCH_SPOTLIGHT_SEEN, false)
    }

    fun setSeenSearchSpotlight(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SEARCH_SPOTLIGHT_SEEN, true).apply()
    }

    fun resetSearchSpotlight(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SEARCH_SPOTLIGHT_SEEN, false).apply()
    }
}

/**
 * स्पॉटलाइट टार्गेट एरिया प्रकार
 */
enum class SpotlightTargetArea {
    BOTTOM_BAR,
    TOP_BAR_ACTIONS,
    MONTH_HEADER,
    GOLD_SILVER_TICKER,
    GOLD_SILVER_DETAILS
}

/**
 * ११-पायऱ्यांचा स्टेप-बाय-स्टेप संपूर्ण ॲप स्पॉटलाइट डेटा (11-Step Spotlight Sequence)
 */
enum class AppSpotlightStep(
    val stepNumber: Int,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: ImageVector,
    val targetArea: SpotlightTargetArea,
    @StringRes val extraNoteRes: Int? = null
) {
    STEP_HOME(
        stepNumber = 1,
        titleRes = R.string.spotlight_step1_title,
        subtitleRes = R.string.spotlight_step1_subtitle,
        descriptionRes = R.string.spotlight_step1_desc,
        icon = Icons.Default.CalendarMonth,
        targetArea = SpotlightTargetArea.BOTTOM_BAR
    ),
    STEP_ADHIK(
        stepNumber = 2,
        titleRes = R.string.spotlight_step2_title,
        subtitleRes = R.string.spotlight_step2_subtitle,
        descriptionRes = R.string.spotlight_step2_desc,
        icon = Icons.AutoMirrored.Filled.MenuBook,
        targetArea = SpotlightTargetArea.BOTTOM_BAR
    ),
    STEP_PANCHANG(
        stepNumber = 3,
        titleRes = R.string.spotlight_step_panchang_title,
        subtitleRes = R.string.spotlight_step_panchang_subtitle,
        descriptionRes = R.string.spotlight_step_panchang_desc,
        icon = Icons.Default.TableChart,
        targetArea = SpotlightTargetArea.BOTTOM_BAR
    ),
    STEP_NOTIFICATIONS(
        stepNumber = 4,
        titleRes = R.string.spotlight_step3_title,
        subtitleRes = R.string.spotlight_step3_subtitle,
        descriptionRes = R.string.spotlight_step3_desc,
        icon = Icons.AutoMirrored.Filled.EventNote,
        targetArea = SpotlightTargetArea.BOTTOM_BAR
    ),
    STEP_SETTINGS(
        stepNumber = 5,
        titleRes = R.string.spotlight_step4_title,
        subtitleRes = R.string.spotlight_step4_subtitle,
        descriptionRes = R.string.spotlight_step4_desc,
        icon = Icons.Default.Settings,
        targetArea = SpotlightTargetArea.BOTTOM_BAR
    ),
    STEP_THREE_DOTS(
        stepNumber = 6,
        titleRes = R.string.spotlight_step5_title,
        subtitleRes = R.string.spotlight_step5_subtitle,
        descriptionRes = R.string.spotlight_step5_desc,
        icon = Icons.Default.MoreVert,
        targetArea = SpotlightTargetArea.TOP_BAR_ACTIONS
    ),
    STEP_SHARE(
        stepNumber = 7,
        titleRes = R.string.spotlight_step6_title,
        subtitleRes = R.string.spotlight_step6_subtitle,
        descriptionRes = R.string.spotlight_step6_desc,
        icon = Icons.Default.Share,
        targetArea = SpotlightTargetArea.TOP_BAR_ACTIONS
    ),
    STEP_SEARCH(
        stepNumber = 8,
        titleRes = R.string.spotlight_step7_title,
        subtitleRes = R.string.spotlight_step7_subtitle,
        descriptionRes = R.string.spotlight_step7_desc,
        icon = Icons.Default.Search,
        targetArea = SpotlightTargetArea.TOP_BAR_ACTIONS,
        extraNoteRes = R.string.spotlight_step7_extra
    ),
    STEP_MONTH_PICKER(
        stepNumber = 9,
        titleRes = R.string.spotlight_step8_title,
        subtitleRes = R.string.spotlight_step8_subtitle,
        descriptionRes = R.string.spotlight_step8_desc,
        icon = Icons.Default.ArrowDropDownCircle,
        targetArea = SpotlightTargetArea.MONTH_HEADER,
        extraNoteRes = R.string.spotlight_step8_extra
    ),
    STEP_GOLD_SILVER(
        stepNumber = 10,
        titleRes = R.string.spotlight_step_gold_silver_title,
        subtitleRes = R.string.spotlight_step_gold_silver_subtitle,
        descriptionRes = R.string.spotlight_step_gold_silver_desc,
        icon = Icons.Default.CurrencyRupee,
        targetArea = SpotlightTargetArea.GOLD_SILVER_TICKER,
        extraNoteRes = R.string.spotlight_step_gold_silver_extra
    ),
    STEP_GOLD_DETAILS(
        stepNumber = 11,
        titleRes = R.string.spotlight_step_gold_details_title,
        subtitleRes = R.string.spotlight_step_gold_details_subtitle,
        descriptionRes = R.string.spotlight_step_gold_details_desc,
        icon = Icons.Default.Info,
        targetArea = SpotlightTargetArea.GOLD_SILVER_DETAILS,
        extraNoteRes = R.string.spotlight_step_gold_details_extra
    )
}

/**
 * मुख्य स्क्रीन संपूर्ण Feature Discovery Spotlight Showcase (11 Steps)
 */
@Composable
fun SearchFeatureSpotlight(
    onDismiss: () -> Unit,
    monthYearText: String = "",
    rates: com.marathi.vedcalendar.data.datasource.GoldSilverRates? = null,
    modifier: Modifier = Modifier
) {
    val defaultMonthYear = "${stringResource(R.string.month_november_default)} ${stringResource(R.string.app_default_year)}"
    val effectiveMonthYear = if (monthYearText.isNotBlank()) monthYearText else defaultMonthYear
    val context = LocalContext.current
    val isGoldSilverEnabled = com.marathi.vedcalendar.util.FeatureFlags.isGoldSilverEnabled
    val allSteps = remember(isGoldSilverEnabled) {
        AppSpotlightStep.entries.filter { step ->
            isGoldSilverEnabled || (step != AppSpotlightStep.STEP_GOLD_SILVER && step != AppSpotlightStep.STEP_GOLD_DETAILS)
        }
    }
    var currentStepIndex by remember(allSteps.size) { mutableIntStateOf(0) }
    val currentStep = allSteps[currentStepIndex]
    val totalSteps = allSteps.size
    val currentStepDisplayNumber = currentStepIndex + 1

    // स्पंदित प्रकाश झोत (Pulse Animation)
    val infiniteTransition = rememberInfiniteTransition(label = "spotlight_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    fun finishDemo() {
        SpotlightPreferenceManager.setSeenSearchSpotlight(context)
        onDismiss()
    }

    fun nextStep() {
        if (currentStepIndex < totalSteps - 1) {
            currentStepIndex++
        } else {
            finishDemo()
        }
    }

    fun prevStep() {
        if (currentStepIndex > 0) {
            currentStepIndex--
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.74f))
            .pointerInput(Unit) {
                // सर्व टच व स्वाइप इव्हेंट्स पूर्णपणे अडवा जेणेकरून बॅकग्राउंड कॅलेंडर हलू नये
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        val step = currentStep
        Box(modifier = Modifier.fillMaxSize()) {
                when (step.targetArea) {
                    SpotlightTargetArea.BOTTOM_BAR -> {
                        // ==========================================
                        // १ ते ४ स्टेप्स: बॉटम बार टॅब्ज (Bottom Tabs)
                        // ==========================================
                        // माहिती कार्ड आणि खाली दर्शवणारा बाण (बॉटम बारच्या वर)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 86.dp)
                        ) {
                            // १. माहिती कार्ड (१६.dp आडवे पॅडिंग)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                SpotlightInfoCard(
                                    step = step,
                                    displayStepNumber = currentStepDisplayNumber,
                                    totalSteps = totalSteps,
                                    onNext = { nextStep() },
                                    onPrev = { prevStep() },
                                    onSkip = { finishDemo() }
                                )
                            }

                            // २. खाली दर्शवणारा बाण (तंतोतंत ५ टॅब्जच्या समान स्लॉट्समध्ये)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            ) {
                                val tabs = listOf(
                                    AppSpotlightStep.STEP_HOME,
                                    AppSpotlightStep.STEP_ADHIK,
                                    AppSpotlightStep.STEP_PANCHANG,
                                    AppSpotlightStep.STEP_NOTIFICATIONS,
                                    AppSpotlightStep.STEP_SETTINGS
                                )
                                for (tabStep in tabs) {
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (step == tabStep) {
                                            Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
                                                val path = Path().apply {
                                                    moveTo(0f, 0f)
                                                    lineTo(size.width, 0f)
                                                    lineTo(size.width / 2f, size.height)
                                                    close()
                                                }
                                                drawPath(path = path, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // बॉटम बार टॅबवर अ‍ॅनिमेटेड प्रकाश झोत (Spotlight Pulse)
                        // NavigationBar च्या ८०.dp उंची व ५ समान स्लॉट्सशी तंतोतंत जुळणारे
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .height(80.dp)
                        ) {
                            val tabs = listOf(
                                AppSpotlightStep.STEP_HOME,
                                AppSpotlightStep.STEP_ADHIK,
                                AppSpotlightStep.STEP_PANCHANG,
                                AppSpotlightStep.STEP_NOTIFICATIONS,
                                AppSpotlightStep.STEP_SETTINGS
                            )
                            for (tabStep in tabs) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable(
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() }
                                        ) { nextStep() },
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    if (step == tabStep) {
                                        Box(
                                            modifier = Modifier.padding(top = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            // प्रकाश झोत (Pulsing Halo)
                                            Canvas(modifier = Modifier.size(66.dp * pulseScale)) {
                                                drawCircle(
                                                    color = Color(0xFFFFD54F).copy(alpha = pulseAlpha),
                                                    style = Stroke(width = 3.dp.toPx())
                                                )
                                                drawCircle(
                                                    color = Color(0xFFFFE082).copy(alpha = pulseAlpha * 0.4f)
                                                )
                                            }
                                            // हायलाइट केलेले आयकॉन
                                            Box(
                                                modifier = Modifier
                                                    .size(50.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = step.icon,
                                                    contentDescription = stringResource(step.titleRes),
                                                    tint = VedPrimaryMaroon,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SpotlightTargetArea.TOP_BAR_ACTIONS -> {
                        // ==========================================
                        // ५ ते ७ स्टेप्स: टॉप बार आयकॉन्स (Top Bar Icons)
                        // ==========================================
                        Box(modifier = Modifier.fillMaxSize()) {
                            // १. टॉप बार आयकॉनवर अ‍ॅनिमेटेड प्रकाश झोत (Spotlight Pulse)
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .statusBarsPadding()
                                    .height(58.dp)
                                    .padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val topActions = listOf(
                                    AppSpotlightStep.STEP_SEARCH,
                                    AppSpotlightStep.STEP_SHARE,
                                    AppSpotlightStep.STEP_THREE_DOTS
                                )
                                for (actionStep in topActions) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clickable(
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            ) { nextStep() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (step == actionStep) {
                                            // प्रकाश झोत (Pulsing Halo)
                                            Canvas(modifier = Modifier.size(54.dp * pulseScale)) {
                                                drawCircle(
                                                    color = Color(0xFFFFD54F).copy(alpha = pulseAlpha),
                                                    style = Stroke(width = 3.dp.toPx())
                                                )
                                                drawCircle(
                                                    color = Color(0xFFFFE082).copy(alpha = pulseAlpha * 0.4f)
                                                )
                                            }

                                            // हायलाइट केलेले आयकॉन
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = step.icon,
                                                    contentDescription = stringResource(step.titleRes),
                                                    tint = VedPrimaryMaroon,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // २. वर दर्शवणारा बाण आणि माहिती कार्ड (टॉप बारच्या खाली)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(top = 58.dp)
                            ) {
                                // वर दर्शवणारा बाण (तंतोतंत आयकॉन्सच्या खाली)
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(end = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val topActions = listOf(
                                        AppSpotlightStep.STEP_SEARCH,
                                        AppSpotlightStep.STEP_SHARE,
                                        AppSpotlightStep.STEP_THREE_DOTS
                                    )
                                    for (actionStep in topActions) {
                                        Box(
                                            modifier = Modifier.size(width = 38.dp, height = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (step == actionStep) {
                                                Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
                                                    val path = Path().apply {
                                                        moveTo(size.width / 2f, 0f)
                                                        lineTo(size.width, size.height)
                                                        lineTo(0f, size.height)
                                                        close()
                                                    }
                                                    drawPath(path = path, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }

                                // माहिती कार्ड
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    SpotlightInfoCard(
                                        step = step,
                                        displayStepNumber = currentStepDisplayNumber,
                                        totalSteps = totalSteps,
                                        onNext = { nextStep() },
                                        onPrev = { prevStep() },
                                        onSkip = { finishDemo() }
                                    )
                                }
                            }
                        }
                    }

                    SpotlightTargetArea.MONTH_HEADER -> {
                        // ==========================================
                        // ८ वी स्टेप: महिना व वर्ष निवड (Month Header Dropdown)
                        // १००% स्थिर (Rock-Solid & Fixed) - कोणताही हालचाल किंवा मूव्हमेंट नाही!
                        // ==========================================
                        Box(modifier = Modifier.fillMaxSize()) {
                            // १. प्रत्यक्ष महिना हेडर बॅनरच्या तंतोतंत जागेवर स्थिर हायलाइट
                            Row(
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(top = 63.dp, start = 52.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    shadowElevation = 8.dp,
                                    border = BorderStroke(2.dp, Color(0xFFFFD54F))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clickable(
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() }
                                            ) { nextStep() }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = effectiveMonthYear,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KalnirnayDarkBlue
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = stringResource(R.string.select_month_year_dialog_title),
                                            tint = KalnirnayPrimaryBlue,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            // २. वर दर्शवणारा स्थिर बाण (Upward Arrow) - ड्रॉपडाऊन चिन्हाकडे रोखलेला
                            Row(
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(top = 106.dp, start = 140.dp)
                            ) {
                                Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
                                    val path = Path().apply {
                                        moveTo(size.width / 2f, 0f)
                                        lineTo(size.width, size.height)
                                        lineTo(0f, size.height)
                                        close()
                                    }
                                    drawPath(path = path, color = Color.White)
                                }
                            }

                            // ३. माहिती कार्ड (Info Card directly below)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(top = 122.dp, start = 16.dp, end = 16.dp)
                            ) {
                                SpotlightInfoCard(
                                    step = step,
                                    displayStepNumber = currentStepDisplayNumber,
                                    totalSteps = totalSteps,
                                    onNext = { nextStep() },
                                    onPrev = { prevStep() },
                                    onSkip = { finishDemo() }
                                )
                            }
                        }
                    }

                    SpotlightTargetArea.GOLD_SILVER_TICKER -> {
                        // ==========================================
                        // १० वी स्टेप: थेट सोने-चांदीचे भाव (Gold & Silver Ticker)
                        // ==========================================
                        Box(modifier = Modifier.fillMaxSize()) {
                            // १. सोने-चांदी पट्टीवर अ‍ॅनिमेटेड प्रकाश झोत (Spotlight Pulse)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(top = 108.dp, start = 12.dp, end = 12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFFFBEB),
                                    shadowElevation = 8.dp,
                                    border = BorderStroke(2.dp, Color(0xFFFFD54F)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() }
                                        ) { nextStep() }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFDC2626))
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.gold_silver_live_badge),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFDC2626)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(
                                                    R.string.gold_silver_ticker_format,
                                                    rates?.gold24k ?: "1,25,400".toMarathiDigits(),
                                                    rates?.silver1kg ?: "1,53,400".toMarathiDigits()
                                                ),
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VedPrimaryDark
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.gold_silver_ticker_details),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFB45309),
                                            modifier = Modifier.padding(start = 6.dp)
                                        )
                                    }
                                }
                            }

                            // २. वर दर्शवणारा बाण (Upward Arrow)
                            Row(
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(top = 152.dp, start = 40.dp)
                            ) {
                                Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
                                    val path = Path().apply {
                                        moveTo(size.width / 2f, 0f)
                                        lineTo(size.width, size.height)
                                        lineTo(0f, size.height)
                                        close()
                                    }
                                    drawPath(path = path, color = Color.White)
                                }
                            }

                            // ३. माहिती कार्ड (Info Card below)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(top = 168.dp, start = 16.dp, end = 16.dp)
                            ) {
                                SpotlightInfoCard(
                                    step = step,
                                    displayStepNumber = currentStepDisplayNumber,
                                    totalSteps = totalSteps,
                                    onNext = { nextStep() },
                                    onPrev = { prevStep() },
                                    onSkip = { finishDemo() }
                                )
                            }
                        }
                    }

                    SpotlightTargetArea.GOLD_SILVER_DETAILS -> {
                        // ==========================================
                        // ११ वी स्टेप: सोने-चांदी सविस्तर तपशील (Gold & Silver Details)
                        // ==========================================
                        Box(modifier = Modifier.fillMaxSize()) {
                            // १. फक्त उजवीकडील "तपशील ❯" बटणावर पल्सिंग प्रकाश झोत (Spotlight Pulse)
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .statusBarsPadding()
                                    .padding(top = 106.dp, end = 16.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) { nextStep() }
                                ) {
                                    // प्रकाश झोत (Pulsing Halo)
                                    Canvas(modifier = Modifier.size(width = 86.dp * pulseScale, height = 40.dp * pulseScale)) {
                                        drawRoundRect(
                                            color = Color(0xFFFFD54F).copy(alpha = pulseAlpha),
                                            style = Stroke(width = 3.dp.toPx())
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFEF3C7),
                                        border = BorderStroke(2.dp, Color(0xFFD97706)),
                                        shadowElevation = 8.dp
                                    ) {
                                        Text(
                                            text = stringResource(R.string.gold_silver_ticker_details),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFB45309),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // २. वर दर्शवणारा बाण (तपशील बटणाकडे)
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .statusBarsPadding()
                                    .padding(top = 152.dp, end = 40.dp)
                            ) {
                                Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
                                    val path = Path().apply {
                                        moveTo(size.width / 2f, 0f)
                                        lineTo(size.width, size.height)
                                        lineTo(0f, size.height)
                                        close()
                                    }
                                    drawPath(path = path, color = Color.White)
                                }
                            }

                            // ३. माहिती कार्ड (Info Card directly below)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(top = 168.dp, start = 16.dp, end = 16.dp)
                            ) {
                                SpotlightInfoCard(
                                    step = step,
                                    displayStepNumber = currentStepDisplayNumber,
                                    totalSteps = totalSteps,
                                    onNext = { finishDemo() },
                                    onPrev = { prevStep() },
                                    onSkip = { finishDemo() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

/**
 * स्पॉटलाइट माहिती कार्ड (Coach Mark Info Card)
 */
@Composable
private fun SpotlightInfoCard(
    step: AppSpotlightStep,
    displayStepNumber: Int = step.stepNumber,
    totalSteps: Int,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* कार्डवर टॅप केल्याने काही होणार नाही */ }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // वरचे हेडर: पायरी क्रमांक व शीर्षक
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF3E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = VedPrimaryMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = stringResource(step.titleRes),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                        Text(
                            text = stringResource(step.subtitleRes),
                            fontSize = 11.sp,
                            color = Color(0xFFE65100),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // पायरी बॅज (उदा. ८/८)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF1F5F9)
                ) {
                    Text(
                        text = "$displayStepNumber/$totalSteps",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // मुख्य माहिती
            Text(
                text = stringResource(step.descriptionRes),
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = Color(0xFF334155)
            )

            // अतिरिक्त टीप (उदा. व्हॉइस सर्च किंवा स्वाइप)
            if (step.extraNoteRes != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (step == AppSpotlightStep.STEP_SEARCH) Icons.Default.Mic else Icons.Default.Lightbulb,
                        contentDescription = stringResource(R.string.spotlight_tip_label),
                        tint = if (step == AppSpotlightStep.STEP_SEARCH) Color(0xFF1E88E5) else Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(step.extraNoteRes),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // कृती बटणे (Buttons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (displayStepNumber > 1) {
                        TextButton(onClick = onPrev) {
                            Text(
                                text = stringResource(R.string.spotlight_btn_prev),
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                    TextButton(onClick = onSkip) {
                        Text(
                            text = stringResource(R.string.spotlight_btn_skip),
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                // पुढील किंवा सुरू करा बटण
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VedPrimaryMaroon),
                    modifier = Modifier.height(42.dp)
                ) {
                    Text(
                        text = if (displayStepNumber < totalSteps) stringResource(R.string.spotlight_btn_next) else stringResource(R.string.spotlight_btn_done),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
