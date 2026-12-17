package com.marathi.vedcalendar.ui.detail

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.UserNote
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marathi.vedcalendar.ui.components.AddNoteDialog
import com.marathi.vedcalendar.ui.components.AmavasyaMoonIcon
import com.marathi.vedcalendar.ui.components.AppRatingDialog
import com.marathi.vedcalendar.ui.components.BhagwaEkadashiFlag
import com.marathi.vedcalendar.ui.components.PournimaMoonIcon
import com.marathi.vedcalendar.ui.components.RashiSymbolIcon
import com.marathi.vedcalendar.ui.components.RatingPreferenceManager
import com.marathi.vedcalendar.ui.components.RedModakIcon
import com.marathi.vedcalendar.ui.components.RewardedShareUnlockDialog
import com.marathi.vedcalendar.ui.components.StatusMakerDialog
import com.marathi.vedcalendar.ui.components.StatusShareType
import com.marathi.vedcalendar.ui.theme.*
import com.marathi.vedcalendar.util.AdManager
import com.marathi.vedcalendar.util.FeatureFlags
import com.marathi.vedcalendar.util.RewardedAdOutcome
import com.marathi.vedcalendar.util.StatusImageGenerator
import com.marathi.vedcalendar.util.findActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * वेद दिनदर्शिका - तारीख तपशील स्क्रीन (Date Detail Screen)
 */
@Composable
fun DayDetailScreen(
    dateStr: String,
    viewModel: DayDetailViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(dateStr) {
        viewModel.loadDay(dateStr)
    }

    val day = uiState.currentDay
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var totalDragX by remember { mutableFloatStateOf(0f) }
    var showStatusDialog by rememberSaveable { mutableStateOf(false) }
    var showRewardedPromptDialog by rememberSaveable { mutableStateOf(false) }
    var isRewardedAdLoading by remember { mutableStateOf(false) }
    var rewardedPromptCancelled by remember { mutableStateOf(false) }
    var rewardedInlineError by remember { mutableStateOf<String?>(null) }
    var rewardedOfflineError by remember { mutableStateOf(false) }
    var isStatusUnlockedToday by remember { mutableStateOf(AdManager.isStatusShareUnlockedToday(context)) }
    var showRatingDialog by rememberSaveable { mutableStateOf(false) }
    var pendingRatingAfterResume by rememberSaveable { mutableStateOf(false) }

    val handleStatusShareClick: () -> Unit = {
        if (AdManager.isStatusShareUnlockedToday(context)) {
            isStatusUnlockedToday = true
            showStatusDialog = true
        } else {
            rewardedInlineError = null
            rewardedOfflineError = false
            rewardedPromptCancelled = false
            isRewardedAdLoading = false
            AdManager.loadRewardedAd(context.applicationContext)
            showRewardedPromptDialog = true
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isStatusUnlockedToday = AdManager.isStatusShareUnlockedToday(context)
                if (pendingRatingAfterResume) {
                    pendingRatingAfterResume = false
                    if (RatingPreferenceManager.recordPositiveActionAndShouldPrompt(context)) {
                        showRatingDialog = true
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val todayStr = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Calendar.getInstance().time)
    }
    val isPastDate = remember(day?.date, todayStr) {
        day != null && day.date < todayStr
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            DayDetailTopBar(
                day = day,
                canGoPrevious = uiState.canGoPrevious,
                canGoNext = uiState.canGoNext,
                onBackClick = onBackClick,
                onShareStatusClick = handleStatusShareClick,
                onPreviousDate = { viewModel.navigateToPreviousDay() },
                onNextDate = { viewModel.navigateToNextDay() }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(VedScreenBg)
        ) {
            if (uiState.isLoading && day == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VedPrimaryMaroon)
                }
            } else if (day != null) {
                val scrollState = rememberScrollState()
                val coroutineScope = rememberCoroutineScope()

                // तारीख बदलल्यावर (Swipe Left/Right केल्यावर) स्क्रीन व चिप्स पहिल्या पोझिशनवर (आजचा दिवस) रिसेट करणे
                LaunchedEffect(day.date) {
                    scrollState.scrollTo(0)
                }

                var card0Y by remember(day.date) { mutableStateOf(0) }
                var card1Y by remember(day.date) { mutableStateOf(0) }
                var card2Y by remember(day.date) { mutableStateOf(0) }
                var card3Y by remember(day.date) { mutableStateOf(0) }
                var card4Y by remember(day.date) { mutableStateOf(0) }
                var card5Y by remember(day.date) { mutableStateOf(0) }
                var card6Y by remember(day.date) { mutableStateOf(0) }

                val activeChipIndex by remember(day.date) {
                    derivedStateOf {
                        val currentScroll = scrollState.value
                        val isAtBottom = currentScroll > 0 && currentScroll >= scrollState.maxValue - 80
                        val showNotesChip = !isPastDate || uiState.userNotes.isNotEmpty()

                        when {
                            isAtBottom && showNotesChip -> 6
                            isAtBottom && !showNotesChip -> 5
                            card6Y > 0 && currentScroll >= card6Y - 180 -> 6
                            card5Y > 0 && currentScroll >= card5Y - 180 -> 5
                            card4Y > 0 && currentScroll >= card4Y - 180 -> 4
                            card3Y > 0 && currentScroll >= card3Y - 180 -> 3
                            card2Y > 0 && currentScroll >= card2Y - 180 -> 2
                            card1Y > 0 && currentScroll >= card1Y - 180 -> 1
                            else -> 0
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // १. नवीन अँकर चिप्स बार (Detail Navigation Chips Row)
                    DetailNavigationChipsRow(
                        selectedChipIndex = activeChipIndex,
                        showStatusChip = FeatureFlags.isStatusShareEnabled,
                        showNotesChip = !isPastDate || uiState.userNotes.isNotEmpty(),
                        onChipClick = { chipIdx ->
                            coroutineScope.launch {
                                val targetY = when (chipIdx) {
                                    0 -> 0
                                    1 -> card1Y
                                    2 -> card2Y
                                    3 -> card3Y
                                    4 -> card4Y
                                    5 -> card5Y
                                    6 -> card6Y
                                    else -> 0
                                }
                                scrollState.animateScrollTo((targetY - 12).coerceAtLeast(0))
                            }
                        }
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(day.date) {
                                detectHorizontalDragGestures(
                                    onDragStart = { totalDragX = 0f },
                                    onHorizontalDrag = { _, dragAmount ->
                                        totalDragX += dragAmount
                                    },
                                    onDragEnd = {
                                        // डावीकडे ओढले (drag < -50px) -> पुढील दिवस
                                        if (totalDragX < -50f && uiState.canGoNext) {
                                            viewModel.navigateToNextDay()
                                        }
                                        // उजवीकडे ओढले (drag > 50px) -> मागील दिवस
                                        else if (totalDragX > 50f && uiState.canGoPrevious) {
                                            viewModel.navigateToPreviousDay()
                                        }
                                        totalDragX = 0f
                                    },
                                    onDragCancel = { totalDragX = 0f }
                                )
                            }
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // १. मुख्य तारीख कार्ड (Big Date Display Card - मागील तारखेला रिमाइंडर बटन दिसणार नाही)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    card0Y = coordinates.positionInParent().y.toInt()
                                }
                        ) {
                            MainDateDisplayCard(
                                day = day,
                                isPastDate = isPastDate,
                                lunarCountdownLabel = uiState.lunarCountdownLabel,
                                onAddReminderClick = { viewModel.openAddNoteDialog() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // व्हॉट्सॲप स्टेटस शेअर करा (WhatsApp Status Share Button) - जर डॅशबोर्डवर enable_status_share ऑन असेल तरच दिसेल
                        if (FeatureFlags.isStatusShareEnabled) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = KalnirnayPrimaryBlue,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coordinates ->
                                        card1Y = coordinates.positionInParent().y.toInt()
                                    }
                                    .clickable {
                                        handleStatusShareClick()
                                    }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = stringResource(R.string.detail_create_banner_cta),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    if (FeatureFlags.isRewardedAdsEnabled && isStatusUnlockedToday) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(R.string.rewarded_unlocked_today_badge),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFFDCFCE7)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // पॉलिसी-कम्प्लायंट Native Video/Media Ad (शेअर बटणाखाली - डायलॉग उघडा असताना ओव्हरलॅप टाळण्यासाठी लपवणे)
                        if (!showStatusDialog && !showRewardedPromptDialog) {
                            com.marathi.vedcalendar.util.NativeAdCardView(
                                modifier = Modifier.fillMaxWidth(),
                                showMedia = true,
                                slotKey = "day_detail_slot"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // २. संपूर्ण पंचांग तपशील टेबल कार्ड (Panchang Details Table)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    card2Y = coordinates.positionInParent().y.toInt()
                                }
                        ) {
                            PanchangDetailsTableCard(
                                day = day,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // २.१ थेट राहुकाळ व चोघडिया घड्याळ कार्ड (Point 4: Live Tracker)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    card3Y = coordinates.positionInParent().y.toInt()
                                }
                        ) {
                            LiveRahukaalChoghadiyaTrackerCard(
                                day = day,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // ३. शुभ मुहूर्त व राहुकाळ कार्ड (Shubh Muhurat & Rahukaal Card)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    card4Y = coordinates.positionInParent().y.toInt()
                                }
                        ) {
                            ShubhMuhuratCard(
                                day = day,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // ४. आजचा सुविचार व दिनविशेष कार्ड (Suvichar & Dinvishesh Card)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    card5Y = coordinates.positionInParent().y.toInt()
                                }
                        ) {
                            SuvicharAndDinvisheshCard(
                                day = day,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // ४.५ दुसरी सेफ नेटीव्ह जाहिरात (Native Ad #2 - सुविचार व नोंदींच्या मध्ये)
                        if (!showStatusDialog && !showRewardedPromptDialog) {
                            com.marathi.vedcalendar.util.NativeAdCardView(
                                modifier = Modifier.fillMaxWidth(),
                                showMedia = true,
                                slotKey = "day_detail_bottom_slot"
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // ५. युझरच्या नोंदी / रिमाइंडर्स (User Notes / Reminders)
                        // मागील तारीख असेल आणि कोणतीही नोंद नसेल तर हे कार्ड न दाखवणे
                        if (!isPastDate || uiState.userNotes.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coordinates ->
                                        card6Y = coordinates.positionInParent().y.toInt()
                                    }
                            ) {
                                UserNotesCard(
                                    notes = uiState.userNotes,
                                    isPastDate = isPastDate,
                                    onDeleteNote = { noteId -> viewModel.deleteNote(noteId) },
                                    onAddNoteClick = { viewModel.openAddNoteDialog() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(350.dp))
                    }
                }
            }

            // नोंद / रिमाइंडर जोडण्याचा डायलॉग (फक्त आज किंवा पुढील तारखांसाठी)
            if (uiState.showAddNoteDialog && day != null && !isPastDate) {
                val monthName = CalendarLocalDataSource.getMonthName(day.month)
                val fullDateMarathi = "${day.dayMarathi} $monthName ${day.yearMarathi}"
                AddNoteDialog(
                    dateStr = day.date,
                    dateDisplayMarathi = fullDateMarathi,
                    onDismiss = { viewModel.closeAddNoteDialog() },
                    onSaveNote = { title, desc, time ->
                        viewModel.saveNote(title, desc, time)
                        if (RatingPreferenceManager.recordPositiveActionAndShouldPrompt(context)) {
                            showRatingDialog = true
                        }
                    }
                )
            }

            if (showRewardedPromptDialog && day != null) {
                val offlineMsg = stringResource(R.string.rewarded_unlock_offline_error)
                val closedMsg = stringResource(R.string.rewarded_unlock_closed_early_error)
                val noFillMsg = stringResource(R.string.rewarded_unlock_nofill_fallback)

                RewardedShareUnlockDialog(
                    isLoadingAd = isRewardedAdLoading,
                    inlineErrorMessage = rewardedInlineError,
                    isOfflineError = rewardedOfflineError,
                    onWatchAdClick = {
                        rewardedInlineError = null
                        rewardedOfflineError = false
                        rewardedPromptCancelled = false
                        val hostActivity = activity
                        if (hostActivity == null) {
                            if (!FeatureFlags.isRewardedAdsEnabled(context)) {
                                showRewardedPromptDialog = false
                                showStatusDialog = true
                            } else {
                                rewardedInlineError = noFillMsg
                            }
                            return@RewardedShareUnlockDialog
                        }

                        AdManager.showRewardedAdForStatusShare(
                            activity = hostActivity,
                            isCancelled = { rewardedPromptCancelled },
                            onLoadingChanged = { loading -> isRewardedAdLoading = loading },
                            onOutcome = { outcome ->
                                when (outcome) {
                                    RewardedAdOutcome.Unlocked -> {
                                        isStatusUnlockedToday = true
                                        showRewardedPromptDialog = false
                                        showStatusDialog = true
                                    }
                                    RewardedAdOutcome.NoFillFallback -> {
                                        showRewardedPromptDialog = false
                                        android.widget.Toast.makeText(
                                            context,
                                            noFillMsg,
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                        showStatusDialog = true
                                    }
                                    RewardedAdOutcome.ClosedWithoutReward -> {
                                        rewardedOfflineError = false
                                        rewardedInlineError = closedMsg
                                    }
                                    RewardedAdOutcome.Offline -> {
                                        rewardedOfflineError = true
                                        rewardedInlineError = offlineMsg
                                    }
                                }
                            }
                        )
                    },
                    onDismiss = {
                        rewardedPromptCancelled = true
                        isRewardedAdLoading = false
                        showRewardedPromptDialog = false
                    }
                )
            }

            if (showStatusDialog && day != null) {
                val monthName = CalendarLocalDataSource.getMonthName(day.month)
                StatusMakerDialog(
                    day = day,
                    monthName = monthName,
                    onSharedSuccessfully = {
                        pendingRatingAfterResume = true
                    },
                    onDismiss = { showStatusDialog = false }
                )
            }

            if (showRatingDialog) {
                AppRatingDialog(onDismiss = { showRatingDialog = false })
            }
        }
    }
}

/**
 * टॉप बार (Back Button + Date e.g. 21 November 2026 + Share Icon + Date Arrows)
 */
@Composable
private fun DayDetailTopBar(
    day: CalendarDay?,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onBackClick: () -> Unit,
    onShareStatusClick: () -> Unit,
    onPreviousDate: () -> Unit,
    onNextDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultYear = stringResource(R.string.app_default_year)
    val titleText = if (day != null) {
        val monthName = CalendarLocalDataSource.getMonthName(day.month)
        "${day.dayMarathi} $monthName ${day.yearMarathi}"
    } else {
        defaultYear
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = VedPrimaryMaroon,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.btn_back),
                        tint = Color.White
                    )
                }
                Text(
                    text = titleText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onShareStatusClick) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.detail_share_whatsapp_desc),
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onPreviousDate,
                    enabled = canGoPrevious
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = stringResource(R.string.detail_prev_date),
                        tint = if (canGoPrevious) Color.White else Color.White.copy(alpha = 0.35f)
                    )
                }
                IconButton(
                    onClick = onNextDate,
                    enabled = canGoNext
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = stringResource(R.string.detail_next_date),
                        tint = if (canGoNext) Color.White else Color.White.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

/**
 * मुख्य तारीख कार्ड (Big Date Display Card)
 */
@Composable
private fun MainDateDisplayCard(
    day: CalendarDay,
    isPastDate: Boolean,
    lunarCountdownLabel: String,
    onAddReminderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSunday = day.dayOfWeekIndex == 1
    val isRed = isSunday || day.isHoliday
    val dateColor = if (isRed) VedDateSundayRed else VedDateWeekday
    val dayBadgeColor = if (isRed) VedDateSundayRed else DetailHeaderBadge

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = day.formattedPakshaTithiHeader,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (day.isShravanDay) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFDCFCE7),
                            border = BorderStroke(0.8.dp, Color(0xFF86EFAC))
                        ) {
                            Text(
                                text = stringResource(R.string.detail_shravan_maas_badge),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (day.isShravaniSomwar) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF15803D),
                            border = BorderStroke(0.8.dp, Color(0xFFFDE68A))
                        ) {
                            Text(
                                text = stringResource(R.string.detail_shravani_somwar_badge),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = dayBadgeColor,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = day.dayOfWeek,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val ekadashiLabel = stringResource(R.string.icon_ekadashi)
            val sankashtiLabel = if (stringResource(R.string.icon_sankashti_moon).contains("Sankashti", ignoreCase = true)) {
                "Sankashti Chaturthi"
            } else {
                "संकष्ट चतुर्थी"
            }
            val purnimaLabel = stringResource(R.string.icon_purnima)
            val amavasyaLabel = stringResource(R.string.icon_amavasya)
            val allDisplayFestivals = remember(day, ekadashiLabel, sankashtiLabel, purnimaLabel, amavasyaLabel) {
                val list = day.safeFestivals.toMutableList()
                if (day.hasEkadashi && list.none { it.contains("एकादशी") || it.contains("Ekadashi", ignoreCase = true) }) {
                    list.add(0, ekadashiLabel)
                }
                if (day.hasChaturthi && list.none { it.contains("चतुर्थी") || it.contains("संकष्ट") || it.contains("Chaturthi", ignoreCase = true) }) {
                    list.add(0, sankashtiLabel)
                }
                if (day.hasPurnima && list.none { it.contains("पौर्णिमा") || it.contains("पूर्णिमा") || it.contains("Purnima", ignoreCase = true) }) {
                    list.add(0, purnimaLabel)
                }
                if (day.hasAmavasya && list.none { it.contains("अमावास्या") || it.contains("अमावस्या") || it.contains("Amavasya", ignoreCase = true) }) {
                    list.add(0, amavasyaLabel)
                }
                list
            }

            // सण व उत्सव एका खाली एक (सर्व सणांसाठी ॲपचा गडद निळा बॅकग्राउंड, पांढरा ठळक मजकूर, जेवढा मजकूर तेवढाच बॉक्स)
            if (allDisplayFestivals.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allDisplayFestivals.forEach { fest ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = KalnirnayPrimaryBlue,
                            shadowElevation = 1.dp
                        ) {
                            Text(
                                text = fest,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isPastDate) {
                    Button(
                        onClick = onAddReminderClick,
                        colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.detail_btn_add),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.detail_add_reminder),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f, fill = false))
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        // कालनिर्णय प्रमाणे तारखेच्या आकड्यासोबत धार्मिक आयकॉन
                        if (day.hasChaturthi) {
                            RedModakIcon(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (day.hasEkadashi) {
                            BhagwaEkadashiFlag(modifier = Modifier.size(width = 25.dp, height = 22.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (day.hasPurnima) {
                            PournimaMoonIcon(modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (day.hasAmavasya) {
                            AmavasyaMoonIcon(modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Text(
                            text = day.dayMarathi,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = dateColor
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${CalendarLocalDataSource.getMonthName(day.month)} ${day.yearMarathi}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )

                    if (day.isShubhDiwas) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = KalnirnayPrimaryBlue
                        ) {
                            Text(
                                text = stringResource(R.string.shubh_divas),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // खालील ३ सिम्बॉल: सूर्योदय, सूर्यास्त व चंद्ररास (समान रुंदीचे ३ मटेरियल कार्ड्स, मोठे आयकॉन्स व ठळक नावे)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // १. सूर्योदय
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFF7ED),
                    border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = stringResource(R.string.detail_sunrise),
                            tint = DetailSunriseOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.detail_sunrise),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF9A3412)
                            )
                            Text(
                                text = day.safeSunrise,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7C2D12)
                            )
                        }
                    }
                }

                // २. सूर्यास्त
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, Color(0xFFDBEAFE))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbTwilight,
                            contentDescription = stringResource(R.string.detail_sunset),
                            tint = DetailSunsetBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.detail_sunset),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E40AF)
                            )
                            Text(
                                text = day.safeSunset,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E3A8A)
                            )
                        }
                    }
                }

                // ३. चंद्ररास
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = KalnirnayPrimaryBlue.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                RashiSymbolIcon(
                                    rashiKey = day.rashiSymbol,
                                    contentDescription = day.displayRashi,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.detail_chandra_rashi),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = day.displayRashi,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // चंद्राची कला व चंद्रोदय वेळ (Moon Phase Visualizer)
            MoonPhaseVisualizerCard(
                day = day,
                lunarCountdownLabel = lunarCountdownLabel
            )
        }
    }
}

/**
 * पंचांग तपशील टेबल कार्ड (Panchang Details Table Card)
 */
@Composable
private fun PanchangDetailsTableCard(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = stringResource(R.string.detail_panchang_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = KalnirnayPrimaryBlue,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            PanchangRow(
                icon = Icons.Default.Brightness4,
                iconTint = KalnirnayPrimaryBlue,
                label = stringResource(R.string.detail_tithi),
                value = day.displayTithi
            )
            PanchangRow(
                icon = Icons.Default.Star,
                iconTint = Color(0xFFD97706),
                label = stringResource(R.string.detail_nakshatra),
                value = day.displayNakshatra
            )
            PanchangRow(
                icon = Icons.Default.SelfImprovement,
                iconTint = Color(0xFF059669),
                label = stringResource(R.string.detail_yoga),
                value = day.displayYoga
            )
            PanchangRow(
                icon = Icons.Default.HourglassBottom,
                iconTint = Color(0xFF7C3AED),
                label = stringResource(R.string.detail_karana),
                value = day.displayKarana
            )
            PanchangRow(
                icon = Icons.Default.Star,
                iconTint = Color(0xFF4338CA),
                label = stringResource(R.string.detail_chandra_rashi),
                value = day.displayRashi,
                customIcon = {
                    RashiSymbolIcon(
                        rashiKey = day.rashiSymbol,
                        contentDescription = day.displayRashi,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            PanchangRow(
                icon = Icons.Default.Flag,
                iconTint = Color(0xFFEA580C),
                label = stringResource(R.string.detail_rashtriya),
                value = day.displayRashtriya
            )

            if (!day.moonrise.isNullOrBlank()) {
                PanchangRow(
                    icon = Icons.Default.Brightness2,
                    iconTint = Color(0xFF0284C7),
                    label = stringResource(R.string.detail_moonrise),
                    value = day.moonrise
                )
            }
        }
    }
}

@Composable
private fun PanchangRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    customIcon: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = iconTint.copy(alpha = 0.12f),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (customIcon != null) {
                    customIcon()
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = KalnirnayPrimaryBlue,
            modifier = Modifier.width(75.dp)
        )
        Text(
            text = ":  $value",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF1E293B),
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * युझरच्या नोंदी / रिमाइंडर्स कार्ड (User Notes Card - Scrollable)
 */
@Composable
private fun UserNotesCard(
    notes: List<UserNote>,
    isPastDate: Boolean,
    onDeleteNote: (String) -> Unit,
    onAddNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.detail_notes_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )

                if (!isPastDate) {
                    IconButton(onClick = onAddNoteClick, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = stringResource(R.string.detail_btn_add_note),
                            tint = KalnirnayPrimaryBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (notes.isEmpty()) {
                Text(
                    text = stringResource(R.string.detail_no_notes),
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                // १० रिमाइंडर्स असल्यास कार्डमध्ये सहज स्क्रोल करता येईल (Max height 240.dp with vertical scroll)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    notes.forEach { note ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFFBEB),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = note.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A),
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (note.time.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = Color(0xFFFEF3C7),
                                                border = BorderStroke(0.6.dp, Color(0xFFFDE68A))
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AccessTime,
                                                        contentDescription = null,
                                                        tint = Color(0xFFB45309),
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = note.time,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFB45309)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (note.note.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = note.note,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.detail_btn_delete),
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * शुभ मुहूर्त व राहुकाळ कार्ड
 */
@Composable
private fun ShubhMuhuratCard(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = KalnirnayPrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.detail_muhurat_rahukaal_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_amrit_kaal_label),
                time = day.amritKaal,
                badgeColor = Color(0xFF10B981),
                badgeText = stringResource(R.string.detail_amrit_kaal_badge),
                textColor = Color(0xFF065F46)
            )

            Spacer(modifier = Modifier.height(8.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_abhijit_muhurat_label),
                time = day.abhijitMuhurat,
                badgeColor = Color(0xFF3B82F6),
                badgeText = stringResource(R.string.detail_abhijit_muhurat_badge),
                textColor = Color(0xFF1E40AF)
            )

            Spacer(modifier = Modifier.height(8.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_rahukaal_label),
                time = day.rahukaal,
                badgeColor = Color(0xFFEF4444),
                badgeText = stringResource(R.string.detail_rahukaal_badge),
                textColor = Color(0xFF991B1B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_gulika_kaal_label),
                time = day.gulikaKaal,
                badgeColor = Color(0xFFF59E0B),
                badgeText = stringResource(R.string.detail_gulika_kaal_badge),
                textColor = Color(0xFF92400E)
            )
        }
    }
}

@Composable
private fun MuhuratRowItem(
    label: String,
    time: String,
    badgeColor: Color,
    badgeText: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF334155),
                modifier = Modifier.weight(1f, fill = false)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = time,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = badgeColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * आजचा सुविचार व दिनविशेष कार्ड
 */
@Composable
private fun SuvicharAndDinvisheshCard(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    val suvicharText = day.suvichar.trim()
    val dinvisheshText = day.dinvishesh.trim()

    val showSuvichar = suvicharText.isNotBlank()
    val showDinvishesh = dinvisheshText.isNotBlank()

    // जर दोन्ही माहिती नसेल तर कार्ड पूर्णपणे लपवा (Do not render empty block)
    if (!showSuvichar && !showDinvishesh) return

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // १. सुविचार (जर उपलब्ध असेल तरच दाखवा)
            if (showSuvichar) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "💭", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.detail_suvichar_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF0FDF4),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"$suvicharText\"",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF166534),
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (showSuvichar && showDinvishesh) {
                Spacer(modifier = Modifier.height(14.dp))
            }

            // २. दिनविशेष (जर उपलब्ध असेल तरच दाखवा)
            if (showDinvishesh) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "📜", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.detail_dinvishesh_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = dinvisheshText,
                        fontSize = 13.5.sp,
                        color = Color(0xFF92400E),
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

/**
 * थेट राहुकाळ व चोघडिया घड्याळ कार्ड (Point 4: Live Rahukaal & Choghadiya Clock)
 */
@Composable
private fun LiveRahukaalChoghadiyaTrackerCard(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    val now = remember { Calendar.getInstance() }
    val todayDateStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val isToday = day.date == todayDateStr

    val currentHour = now.get(Calendar.HOUR_OF_DAY)
    val currentMinute = now.get(Calendar.MINUTE)
    val currentMinutesOfDay = currentHour * 60 + currentMinute

    // राहुकाळ मिनिटे (DayOfWeekIndex: 1=Sun, 2=Mon, ..., 7=Sat)
    val (rahukaalStartMin, rahukaalEndMin) = when (day.dayOfWeekIndex) {
        1 -> 16 * 60 + 30 to 18 * 60 // 16:30 - 18:00
        2 -> 7 * 60 + 30 to 9 * 60  // 07:30 - 09:00
        3 -> 15 * 60 to 16 * 60 + 30 // 15:00 - 16:30
        4 -> 12 * 60 to 13 * 60 + 30 // 12:00 - 13:30
        5 -> 13 * 60 + 30 to 15 * 60 // 13:30 - 15:00
        6 -> 10 * 60 + 30 to 12 * 60 // 10:30 - 12:00
        7 -> 9 * 60 to 10 * 60 + 30  // 09:00 - 10:30
        else -> 12 * 60 to 13 * 60 + 30
    }

    val isRahukaalNow = isToday && (currentMinutesOfDay in rahukaalStartMin until rahukaalEndMin)

    // दिवस चोघडिया (सकाळी ६ ते संध्याकाळी ६, दीड तासांचे ८ भाग)
    val cUdveg = stringResource(R.string.detail_choghadiya_udveg)
    val cChar = stringResource(R.string.detail_choghadiya_char)
    val cLabh = stringResource(R.string.detail_choghadiya_labh)
    val cAmrit = stringResource(R.string.detail_choghadiya_amrit)
    val cKaal = stringResource(R.string.detail_choghadiya_kaal)
    val cShubh = stringResource(R.string.detail_choghadiya_shubh)
    val cRog = stringResource(R.string.detail_choghadiya_rog)

    val dayChoghadiyaOrder = when (day.dayOfWeekIndex) {
        1 -> listOf(cUdveg, cChar, cLabh, cAmrit, cKaal, cShubh, cRog, cUdveg)
        2 -> listOf(cAmrit, cKaal, cShubh, cRog, cUdveg, cChar, cLabh, cAmrit)
        3 -> listOf(cRog, cUdveg, cChar, cLabh, cAmrit, cKaal, cShubh, cRog)
        4 -> listOf(cLabh, cAmrit, cKaal, cShubh, cRog, cUdveg, cChar, cLabh)
        5 -> listOf(cShubh, cRog, cUdveg, cChar, cLabh, cAmrit, cKaal, cShubh)
        6 -> listOf(cChar, cLabh, cAmrit, cKaal, cShubh, cRog, cUdveg, cChar)
        7 -> listOf(cKaal, cShubh, cRog, cUdveg, cChar, cLabh, cAmrit, cKaal)
        else -> listOf(cShubh, cRog, cUdveg, cChar, cLabh, cAmrit, cKaal, cShubh)
    }

    val slotTimes = remember {
        listOf(
            "06:00 - 07:30", "07:30 - 09:00", "09:00 - 10:30", "10:30 - 12:00",
            "12:00 - 13:30", "13:30 - 15:00", "15:00 - 16:30", "16:30 - 18:00"
        ).map { it.toMarathiDigits() }
    }

    val activeSlotIndex = if (currentMinutesOfDay in 360 until 1080) {
        (currentMinutesOfDay - 360) / 90
    } else -1

    val currentChoghadiyaName = if (activeSlotIndex in dayChoghadiyaOrder.indices) {
        dayChoghadiyaOrder[activeSlotIndex]
    } else stringResource(R.string.detail_choghadiya_night)

    val isShubhChoghadiya = currentChoghadiyaName == cAmrit || currentChoghadiyaName == cShubh || currentChoghadiyaName == cLabh
    val isNeutralChoghadiya = currentChoghadiyaName == cChar

    // Live blinking pulse transition
    val infiniteTransition = rememberInfiniteTransition(label = "rahukaal_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    var showAllChoghadiya by rememberSaveable { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRahukaalNow) Color(0xFFFEF2F2)
            else if (isToday && isShubhChoghadiya) Color(0xFFF0FDF4)
            else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(
            1.2.dp,
            if (isRahukaalNow) Color(0xFFFCA5A5)
            else if (isToday && isShubhChoghadiya) Color(0xFF86EFAC)
            else Color(0xFFE2E8F0)
        ),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (isRahukaalNow) Color(0xFFDC2626) else if (isShubhChoghadiya) Color(0xFF16A34A) else KalnirnayPrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.detail_choghadiya_clock_title),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isRahukaalNow) Color(0xFF991B1B) else if (isShubhChoghadiya) Color(0xFF166534) else KalnirnayDarkBlue
                    )
                }

                if (isToday) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isRahukaalNow) Color(0xFFDC2626) else if (isShubhChoghadiya) Color(0xFF16A34A) else Color(0xFF0284C7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = pulseAlpha))
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.gold_silver_live_badge),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // मुख्य स्थिती बॅनर
            if (isRahukaalNow) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDC2626),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚠️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.detail_choghadiya_rahukaal_now),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.detail_choghadiya_rahukaal_desc, day.rahukaal),
                            fontSize = 12.sp,
                            color = Color(0xFFFEE2E2),
                            lineHeight = 17.sp
                        )
                    }
                }
            } else if (isToday && isShubhChoghadiya) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF15803D),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "✨", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.detail_choghadiya_shubh_now, currentChoghadiyaName),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.detail_choghadiya_shubh_desc),
                            fontSize = 12.sp,
                            color = Color(0xFFDCFCE7),
                            lineHeight = 17.sp
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isNeutralChoghadiya) Color(0xFFEFF6FF) else Color(0xFFFFFBEB),
                    border = BorderStroke(1.dp, if (isNeutralChoghadiya) Color(0xFFBFDBFE) else Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isToday) {
                                    stringResource(R.string.detail_choghadiya_current, currentChoghadiyaName)
                                } else {
                                    stringResource(R.string.detail_choghadiya_weekday, day.dayOfWeek)
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNeutralChoghadiya) Color(0xFF1E40AF) else Color(0xFF92400E)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.detail_choghadiya_today_rahukaal, day.rahukaal),
                                fontSize = 12.sp,
                                color = Color(0xFFDC2626),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            border = BorderStroke(0.8.dp, Color(0xFFE2E8F0))
                        ) {
                            Text(
                                text = stringResource(
                                    if (isNeutralChoghadiya) R.string.detail_choghadiya_char_medium
                                    else R.string.detail_choghadiya_normal
                                ),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // चोघडिया सारणी उघडणे / लपवणे
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAllChoghadiya = !showAllChoghadiya }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (showAllChoghadiya) R.string.detail_choghadiya_hide
                        else R.string.detail_choghadiya_show
                    ),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )
                Text(
                    text = stringResource(R.string.detail_choghadiya_count),
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }

            if (showAllChoghadiya) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    dayChoghadiyaOrder.forEachIndexed { idx, chName ->
                        val isCurrent = isToday && idx == activeSlotIndex
                        val isGood = chName == cAmrit || chName == cShubh || chName == cLabh
                        val isNeutral = chName == cChar

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCurrent) (if (isGood) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                if (isCurrent) 1.5.dp else 0.6.dp,
                                if (isCurrent) (if (isGood) Color(0xFF16A34A) else Color(0xFFF59E0B)) else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (isGood) "🟢" else if (isNeutral) "🔵" else "🔴",
                                        fontSize = 10.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = chName,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isGood) Color(0xFF166534) else if (isNeutral) Color(0xFF1E40AF) else Color(0xFF991B1B)
                                    )
                                    if (isCurrent) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (isGood) Color(0xFF16A34A) else Color(0xFFF59E0B)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.detail_choghadiya_active_now),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = slotTimes.getOrElse(idx) { "" },
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrent) Color(0xFF1E293B) else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * चंद्राची कला व चंद्रोदय वेळ कार्ड (Moon Phase Visualizer)
 */
@Composable
private fun MoonPhaseVisualizerCard(
    day: CalendarDay,
    lunarCountdownLabel: String
) {
    val tithiText = day.tithi ?: ""

    val isPurnima = day.hasPurnima || tithiText.contains("पौर्णिमा") || tithiText.contains("पूर्णिमा") || tithiText.contains("Purnima", ignoreCase = true)
    val isAmavasya = day.hasAmavasya || tithiText.contains("अमावास्या") || tithiText.contains("अमावस्या") || tithiText.contains("Amavasya", ignoreCase = true)
    val isKrishna = tithiText.contains("व.") || tithiText.contains("कृ.") || tithiText.contains("Kr.", ignoreCase = true) || tithiText.contains("कृष्ण") || tithiText.contains("Krishna", ignoreCase = true)
    val isShukla = tithiText.contains("शु.") || tithiText.contains("Sh.", ignoreCase = true) || tithiText.contains("शुक्ल") || tithiText.contains("Shukla", ignoreCase = true) || (!isAmavasya && !isKrishna)
    val tithiNum = remember(tithiText) {
        Regex("\\b(\\d{1,2})\\b").find(tithiText)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    val (moonEmoji, phaseResId) = when {
        isPurnima -> "🌕" to R.string.detail_moon_purnima
        isAmavasya -> "🌑" to R.string.detail_moon_amavasya
        isShukla -> {
            when {
                tithiNum in 1..2 || tithiText.contains("प्रतिपदा") || tithiText.contains("द्वितीया") || tithiText.contains("Pratipada", ignoreCase = true) || tithiText.contains("Dwitiya", ignoreCase = true) -> "🌒" to R.string.detail_moon_shukla_bal
                tithiNum in 3..5 || tithiText.contains("तृतीया") || tithiText.contains("चतुर्थी") || tithiText.contains("पंचमी") || tithiText.contains("Tritiya", ignoreCase = true) || tithiText.contains("Chaturthi", ignoreCase = true) || tithiText.contains("Panchami", ignoreCase = true) -> "🌒" to R.string.detail_moon_shukla_wadh
                tithiNum in 6..8 || tithiText.contains("षष्ठी") || tithiText.contains("सप्तमी") || tithiText.contains("अष्टमी") || tithiText.contains("Shashthi", ignoreCase = true) || tithiText.contains("Saptami", ignoreCase = true) || tithiText.contains("Ashtami", ignoreCase = true) -> "🌓" to R.string.detail_moon_shukla_half
                tithiNum in 9..11 || tithiText.contains("नवमी") || tithiText.contains("दशमी") || tithiText.contains("एकादशी") || tithiText.contains("Navami", ignoreCase = true) || tithiText.contains("Dashami", ignoreCase = true) || tithiText.contains("Ekadashi", ignoreCase = true) -> "🌔" to R.string.detail_moon_shukla_gibbous
                else -> "🌔" to R.string.detail_moon_shukla_late
            }
        }
        else -> {
            when {
                tithiNum in 1..2 || tithiText.contains("प्रतिपदा") || tithiText.contains("द्वितीया") || tithiText.contains("Pratipada", ignoreCase = true) || tithiText.contains("Dwitiya", ignoreCase = true) -> "🌖" to R.string.detail_moon_krishna_early
                tithiNum in 3..5 || tithiText.contains("तृतीया") || tithiText.contains("चतुर्थी") || tithiText.contains("पंचमी") || tithiText.contains("Tritiya", ignoreCase = true) || tithiText.contains("Chaturthi", ignoreCase = true) || tithiText.contains("Panchami", ignoreCase = true) -> "🌖" to R.string.detail_moon_krishna_waning
                tithiNum in 6..8 || tithiText.contains("षष्ठी") || tithiText.contains("सप्तमी") || tithiText.contains("अष्टमी") || tithiText.contains("Shashthi", ignoreCase = true) || tithiText.contains("Saptami", ignoreCase = true) || tithiText.contains("Ashtami", ignoreCase = true) -> "🌗" to R.string.detail_moon_krishna_half
                tithiNum in 9..11 || tithiText.contains("नवमी") || tithiText.contains("दशमी") || tithiText.contains("एकादशी") || tithiText.contains("Navami", ignoreCase = true) || tithiText.contains("Dashami", ignoreCase = true) || tithiText.contains("Ekadashi", ignoreCase = true) -> "🌘" to R.string.detail_moon_krishna_crescent
                else -> "🌘" to R.string.detail_moon_krishna_late
            }
        }
    }
    val phaseName = stringResource(phaseResId)

    val badgeText = lunarCountdownLabel.ifBlank {
        com.marathi.vedcalendar.util.MoonPhaseCountdownHelper.formatCountdown(day, null, null)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF1F5F9),
        border = BorderStroke(0.8.dp, Color(0xFFCBD5E1)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 6.dp)
            ) {
                Text(text = moonEmoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = stringResource(R.string.detail_moon_phase_label, phaseName),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    if (!day.moonrise.isNullOrBlank()) {
                        Text(
                            text = stringResource(R.string.detail_moonrise_time_label, day.moonrise),
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = KalnirnayPrimaryBlue,
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)
                )
            }
        }
    }
}

/**
 * डिटेल स्क्रीनसाठी सुटसुटीत ७ अँकर नेव्हिगेशन चिप्स बार
 */
@Composable
private fun DetailNavigationChipsRow(
    selectedChipIndex: Int,
    showStatusChip: Boolean,
    showNotesChip: Boolean,
    onChipClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cToday = stringResource(R.string.detail_chip_today)
    val cShare = stringResource(R.string.detail_chip_share)
    val cPanchang = stringResource(R.string.detail_chip_panchang)
    val cChoghadiya = stringResource(R.string.detail_chip_choghadiya)
    val cMuhurat = stringResource(R.string.detail_chip_muhurat)
    val cSuvichar = stringResource(R.string.detail_chip_suvichar)
    val cNotes = stringResource(R.string.detail_chip_notes)

    val chips = remember(showStatusChip, showNotesChip, cToday, cShare, cPanchang, cChoghadiya, cMuhurat, cSuvichar, cNotes) {
        buildList {
            add(0 to cToday)
            if (showStatusChip) add(1 to cShare)
            add(2 to cPanchang)
            add(3 to cChoghadiya)
            add(4 to cMuhurat)
            add(5 to cSuvichar)
            if (showNotesChip) add(6 to cNotes)
        }
    }

    val lazyListState = rememberLazyListState()

    LaunchedEffect(selectedChipIndex) {
        val targetIndex = chips.indexOfFirst { it.first == selectedChipIndex }
        if (targetIndex >= 0) {
            lazyListState.animateScrollToItem(targetIndex)
        }
    }

    Surface(
        color = Color(0xFFF1F5F9),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        LazyRow(
            state = lazyListState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(chips, key = { it.first }) { (chipIndex, label) ->
                val isSelected = selectedChipIndex == chipIndex
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) KalnirnayPrimaryBlue else Color.White,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) KalnirnayPrimaryBlue else Color(0xFFCBD5E1)
                    ),
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier.clickable { onChipClick(chipIndex) }
                ) {
                    Text(
                        text = label,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Color(0xFF334155),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Small Screen 320dp (English)", widthDp = 320, heightDp = 800)
@Composable
private fun DayDetailSmallScreenPreview() {
    val sampleDay = com.marathi.vedcalendar.domain.model.CalendarDay(
        date = "2026-12-23",
        day = 23,
        month = 12,
        year = 2026,
        dayOfWeek = "Wednesday",
        dayOfWeekIndex = 4,
        isHoliday = false,
        isShubhDiwas = true,
        marathiMonth = "मार्गशीर्ष",
        tithi = "Margashirsha Purnima",
        nakshatra = "Mithuna / Karka",
        yoga = "Shukla",
        karana = "Bava",
        rashi = "Mithuna",
        festival1 = "Shri Datta Jayanti",
        festival2 = "Hazrat Ali Birthday",
        festival3 = "Purnima Begins 10:47 AM",
        sunrise = "06:45",
        sunset = "18:30",
        isPurnima = true
    )
    com.marathi.vedcalendar.ui.theme.MarathiCalendarTheme {
        com.marathi.vedcalendar.util.ProvideLocalizedContext(langCode = com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH) {
            MainDateDisplayCard(
                day = sampleDay,
                isPastDate = false,
                lunarCountdownLabel = "Full Moon Today",
                onAddReminderClick = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Muhurat Card 320dp (English)", widthDp = 320, heightDp = 400)
@Composable
private fun MuhuratCardSmallScreenPreview() {
    val sampleDay = com.marathi.vedcalendar.domain.model.CalendarDay(
        date = "2026-12-23",
        day = 23,
        month = 12,
        year = 2026,
        dayOfWeek = "Wednesday",
        dayOfWeekIndex = 4,
        isHoliday = false,
        isShubhDiwas = true,
        marathiMonth = "मार्गशीर्ष",
        tithi = "Margashirsha Purnima",
        nakshatra = "Mithuna / Karka",
        yoga = "Shukla",
        karana = "Bava",
        rashi = "Mithuna",
        sunrise = "06:45",
        sunset = "18:30"
    )
    com.marathi.vedcalendar.ui.theme.MarathiCalendarTheme {
        com.marathi.vedcalendar.util.ProvideLocalizedContext(langCode = com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH) {
            ShubhMuhuratCard(
                day = sampleDay,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


