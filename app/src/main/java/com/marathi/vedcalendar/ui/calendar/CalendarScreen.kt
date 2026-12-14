package com.marathi.vedcalendar.ui.calendar

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.components.*
import com.marathi.vedcalendar.ui.theme.*
import com.marathi.vedcalendar.util.LanguageManager
import com.marathi.vedcalendar.util.findActivity

private enum class SwipeDirection {
    HORIZONTAL_NEXT,
    HORIZONTAL_PREV,
    VERTICAL_NEXT,
    VERTICAL_PREV
}

/**
 * वेद दिनदर्शिका मुख्य कॅलेंडर स्क्रीन
 * बोटाने डावीकडे किंवा उजवीकडे स्वाइप (Horizontal Drag / Swipe) करून सहज महिना बदलता येतो.
 */
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    userNotesUseCase: com.marathi.vedcalendar.domain.usecase.UserNotesUseCase? = null,
    calendarRepository: com.marathi.vedcalendar.domain.repository.CalendarRepository? = null,
    onDayClick: (CalendarDay) -> Unit,
    onNavigateToDate: (String) -> Unit = {},
    onSearchClick: (() -> Unit)? = null,
    requestedTab: CalendarTab? = null,
    onRequestedTabHandled: () -> Unit = {},
    onLanguageChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context.findActivity()
    var currentTab by rememberSaveable { mutableStateOf(CalendarTab.HOME) }
    var swipeDirection by remember { mutableStateOf(SwipeDirection.HORIZONTAL_NEXT) }
    var showMonthYearPicker by rememberSaveable { mutableStateOf(false) }
    var showSpotlight by rememberSaveable { mutableStateOf(false) }
    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    var showDisclaimerDialog by remember {
        mutableStateOf(!com.marathi.vedcalendar.ui.components.DisclaimerPreferenceManager.hasAcceptedDisclaimer(context))
    }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            currentTab = requestedTab
            onRequestedTabHandled()
        }
    }

    // डिव्हाइस बॅक प्रेस हाताळणी:
    // जर आपण अधिक, नोटिफिकेशन किंवा सेटिंग्जवर असू तर पहिले होम टॅबवर येईल.
    // जर आधीच होम टॅबवर असू तर मटेरियल ३ एक्झिट डायलॉग उघडेल.
    BackHandler {
        if (showDisclaimerDialog) {
            // डिस्क्लेमर स्वीकारल्याशिवाय बॅक प्रेसने बंद होऊ नये
        } else if (showSpotlight) {
            showSpotlight = false
        } else if (showMonthYearPicker) {
            showMonthYearPicker = false
        } else if (uiState.showSearchDialog) {
            viewModel.closeSearch()
        } else if (currentTab != CalendarTab.HOME) {
            currentTab = CalendarTab.HOME
        } else {
            showExitDialog = true
        }
    }

    LaunchedEffect(showDisclaimerDialog) {
        if (!showDisclaimerDialog && !SpotlightPreferenceManager.hasSeenSearchSpotlight(context)) {
            showSpotlight = true
        }
    }

    val monthData = uiState.monthData

    // आजचा दिवस शोधणे (नेहमी आजच्या चालू तारखेचाच दिवस — महिना स्वाइप केल्यावर बदलू नये)
    val todayCalendarDay = remember(uiState.todayDay, uiState.allYearDays, monthData) {
        val cal = java.util.Calendar.getInstance()
        val curYear = cal.get(java.util.Calendar.YEAR)
        val curMonth = cal.get(java.util.Calendar.MONTH) + 1
        val curDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
        uiState.todayDay
            ?: uiState.allYearDays.firstOrNull { it.year == curYear && it.month == curMonth && it.day == curDay }
            ?: monthData?.allDays?.firstOrNull { it.year == curYear && it.month == curMonth && it.day == curDay }
    }

    val shareText = stringResource(R.string.app_share_text)
    val shareChooserTitle = stringResource(R.string.app_share_chooser_title)

    val isTodayMarqueeEnabled = com.marathi.vedcalendar.util.FeatureFlags.isTodayMarqueeEnabled
    val isGoldSilverEnabled = com.marathi.vedcalendar.util.FeatureFlags.isGoldSilverEnabled

    var showGoldSilverDialog by rememberSaveable { mutableStateOf(false) }
    var showTopBarShareDialog by rememberSaveable { mutableStateOf(false) }
    val activeLang = LanguageManager.currentLangState
    var goldSilverRates by remember(activeLang) {
        mutableStateOf(com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.getRates(context))
    }

    LaunchedEffect(isGoldSilverEnabled, activeLang) {
        if (isGoldSilverEnabled) {
            val live = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.fetchLatestRates(context)
            goldSilverRates = live
        }
    }

    // बोटाने डावीकडे/उजवीकडे व वर/खाली स्वाइप डिटेक्शन (Horizontal + Vertical Drag Gestures)
    var totalDragX by remember { mutableFloatStateOf(0f) }
    var totalDragY by remember { mutableFloatStateOf(0f) }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
            KalnirnayTopBar(
                currentTab = currentTab,
                onShareClick = {
                    showTopBarShareDialog = true
                },
                onSearchClick = {
                    if (onSearchClick != null) {
                        onSearchClick()
                    } else {
                        viewModel.openSearch()
                    }
                },
                onTodayClick = { viewModel.selectToday() },
                onDemoClick = {
                    currentTab = CalendarTab.HOME
                    showSpotlight = true
                },
                onAboutClick = { currentTab = CalendarTab.SETTINGS }
            )
        },
        bottomBar = {
            Column {
                com.marathi.vedcalendar.util.BannerAdView()
                KalnirnayBottomBar(
                    currentTab = currentTab,
                    onTabSelect = { tab -> currentTab = tab }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                CalendarTab.HOME -> {
                    if (monthData != null) {
                        val monthTransitionSpec: AnimatedContentTransitionScope<MonthCalendarData>.() -> ContentTransform = {
                            when (swipeDirection) {
                                SwipeDirection.HORIZONTAL_NEXT -> {
                                    // डावीकडे स्वाइप: उजवीकडून डावीकडे आडवे सरकणे (Slide Left)
                                    (slideInHorizontally(animationSpec = tween(300)) { width -> width } + fadeIn(animationSpec = tween(300)))
                                        .togetherWith(slideOutHorizontally(animationSpec = tween(300)) { width -> -width } + fadeOut(animationSpec = tween(300)))
                                }
                                SwipeDirection.HORIZONTAL_PREV -> {
                                    // उजवीकडे स्वाइप: डावीकडून उजवीकडे आडवे सरकणे (Slide Right)
                                    (slideInHorizontally(animationSpec = tween(300)) { width -> -width } + fadeIn(animationSpec = tween(300)))
                                        .togetherWith(slideOutHorizontally(animationSpec = tween(300)) { width -> width } + fadeOut(animationSpec = tween(300)))
                                }
                                SwipeDirection.VERTICAL_NEXT -> {
                                    // वर स्वाइप: खालून वर उभे सरकणे (Slide Up - Reels Style)
                                    (slideInVertically(animationSpec = tween(300)) { height -> height } + fadeIn(animationSpec = tween(300)))
                                        .togetherWith(slideOutVertically(animationSpec = tween(300)) { height -> -height } + fadeOut(animationSpec = tween(300)))
                                }
                                SwipeDirection.VERTICAL_PREV -> {
                                    // खाली स्वाइप: वरून खाली उभे सरकणे (Slide Down)
                                    (slideInVertically(animationSpec = tween(300)) { height -> -height } + fadeIn(animationSpec = tween(300)))
                                        .togetherWith(slideOutVertically(animationSpec = tween(300)) { height -> height } + fadeOut(animationSpec = tween(300)))
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(VedScreenBg)
                                .pointerInput(monthData.monthNumber, monthData.year) {
                                    detectHorizontalDragGestures(
                                        onDragStart = { totalDragX = 0f },
                                        onHorizontalDrag = { _, dragAmount ->
                                            totalDragX += dragAmount
                                        },
                                        onDragEnd = {
                                            // डावीकडे ओढले (drag < -55px) -> पुढील महिना (Horizontal Slide Left)
                                            if (totalDragX < -55f) {
                                                swipeDirection = SwipeDirection.HORIZONTAL_NEXT
                                                viewModel.nextMonth()
                                            }
                                            // उजवीकडे ओढले (drag > 55px) -> मागील महिना (Horizontal Slide Right)
                                            else if (totalDragX > 55f) {
                                                swipeDirection = SwipeDirection.HORIZONTAL_PREV
                                                viewModel.previousMonth()
                                            }
                                            totalDragX = 0f
                                        },
                                        onDragCancel = { totalDragX = 0f }
                                    )
                                }
                                .pointerInput(monthData.monthNumber, monthData.year) {
                                    detectVerticalDragGestures(
                                        onDragStart = { totalDragY = 0f },
                                        onVerticalDrag = { _, dragAmount ->
                                            totalDragY += dragAmount
                                        },
                                        onDragEnd = {
                                            // वर स्वाइप केले (dragY < -55px) -> पुढील महिना (Vertical Slide Up)
                                            if (totalDragY < -55f) {
                                                swipeDirection = SwipeDirection.VERTICAL_NEXT
                                                viewModel.nextMonth()
                                            }
                                            // खाली स्वाइप केले (dragY > 55px) -> मागील महिना (Vertical Slide Down)
                                            else if (totalDragY > 55f) {
                                                swipeDirection = SwipeDirection.VERTICAL_PREV
                                                viewModel.previousMonth()
                                            }
                                            totalDragY = 0f
                                        },
                                        onDragCancel = { totalDragY = 0f }
                                    )
                                }
                        ) {
                            // महिना हेडर पट्टा (क्लिक केल्यावर वर्ष / महिना निवड डायलॉग उघडेल)
                            AnimatedContent(
                                targetState = monthData,
                                transitionSpec = monthTransitionSpec,
                                contentKey = { "${it.year}-${it.monthNumber}" },
                                label = "MonthHeaderSlideAnimation",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                            ) { currentMonthData ->
                                MonthHeaderBanner(
                                    monthNumber = currentMonthData.monthNumber,
                                    year = currentMonthData.year,
                                    monthNameMarathi = currentMonthData.monthNameMarathi,
                                    shakaSamvat = currentMonthData.shakaSamvat,
                                    onHeaderClick = {
                                        showMonthYearPicker = true
                                    }
                                )
                            }

                            // थेट सोने-चांदीचे भाव (LIVE Blinking Dot Ticker) - स्थिर पट्टी (स्वाइप करताना हलणार नाही)
                            if (isGoldSilverEnabled) {
                                com.marathi.vedcalendar.ui.components.GoldSilverLiveTicker(
                                    rates = goldSilverRates,
                                    onClick = { showGoldSilverDialog = true }
                                )
                            }

                            // आजचे सर्व सण, तिथी व उत्सव स्क्रोल करणारी मार्की पट्टी (Today Event Marquee Ticker) - स्थिर पट्टी (नेहमी आजची चालू तारीख दाखवेल)
                            if (isTodayMarqueeEnabled) {
                                TodayEventMarqueeTicker(
                                    todayDay = todayCalendarDay,
                                    onClick = {
                                        todayCalendarDay?.let {
                                            viewModel.selectDay(it)
                                            onDayClick(it)
                                        }
                                    }
                                )
                            }

                            // पारंपारिक उभा ग्रिड (लँडस्केप किंवा छोट्या उंचीवर सहज स्क्रोल करण्यायोग्य)
                            AnimatedContent(
                                targetState = monthData,
                                transitionSpec = monthTransitionSpec,
                                contentKey = { "${it.year}-${it.monthNumber}" },
                                label = "MonthGridSlideAnimation",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clipToBounds()
                            ) { currentMonthData ->
                                BoxWithConstraints(
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    if (maxHeight < 400.dp) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                        ) {
                                            KalnirnayVerticalGrid(
                                                gridMatrix = currentMonthData.gridMatrix,
                                                selectedDay = uiState.selectedDay,
                                                onDayClick = { day ->
                                                    viewModel.selectDay(day)
                                                    onDayClick(day)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(455.dp)
                                            )
                                        }
                                    } else {
                                        KalnirnayVerticalGrid(
                                            gridMatrix = currentMonthData.gridMatrix,
                                            selectedDay = uiState.selectedDay,
                                            onDayClick = { day ->
                                                viewModel.selectDay(day)
                                                onDayClick(day)
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            CircularProgressIndicator(color = VedPrimaryMaroon)
                        }
                    }
                }

                CalendarTab.BACK_PAGE -> {
                    com.marathi.vedcalendar.ui.backpage.BackPageScreen(
                        currentMonthName = monthData?.monthNameMarathi ?: stringResource(R.string.month_november_default),
                        currentYear = monthData?.year ?: uiState.currentYear
                    )
                }

                CalendarTab.PANCHANG -> {
                    if (calendarRepository != null) {
                        val panchangViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                            com.marathi.vedcalendar.ui.panchang.PanchangTableViewModel(calendarRepository)
                        }
                        com.marathi.vedcalendar.ui.panchang.PanchangTableScreen(
                            viewModel = panchangViewModel,
                            onDayClick = { dateStr ->
                                onNavigateToDate(dateStr)
                            }
                        )
                    }
                }

                CalendarTab.NOTES -> {
                    com.marathi.vedcalendar.ui.notes.NotesScreen(
                        userNotesUseCase = userNotesUseCase,
                        onDayClick = { dateStr ->
                            onNavigateToDate(dateStr)
                        }
                    )
                }

                CalendarTab.SETTINGS -> {
                    com.marathi.vedcalendar.ui.settings.SettingsScreen(
                        onShareApp = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, shareChooserTitle))
                        },
                        onReplaySpotlight = {
                            currentTab = CalendarTab.HOME
                            showSpotlight = true
                        },
                        onLanguageChanged = onLanguageChanged
                    )
                }
            }

            if (uiState.showSearchDialog && monthData != null) {
                val daysToSearch = uiState.allYearDays.ifEmpty { monthData.allDays }
                SearchDialog(
                    allDays = daysToSearch,
                    onDismiss = { viewModel.closeSearch() },
                    onDaySelect = { day ->
                        viewModel.selectDay(day)
                        onDayClick(day)
                    }
                )
            }

            // वर्ष / महिना निवड डायलॉग (Year & Month Selector Dialog)
            if (showMonthYearPicker && monthData != null) {
                com.marathi.vedcalendar.ui.components.MonthYearPickerDialog(
                    currentYear = monthData.year,
                    currentMonth = monthData.monthNumber,
                    availableYears = uiState.availableYears,
                    onDismiss = { showMonthYearPicker = false },
                    onConfirm = { selectedYear, selectedMonth ->
                        viewModel.loadMonth(selectedYear, selectedMonth, selectDay = null)
                    },
                    onSelectToday = {
                        viewModel.selectToday()
                    }
                )
            }

            // सोने-चांदीचे थेट भाव डायलॉग
            if (showGoldSilverDialog && isGoldSilverEnabled) {
                val coroutineScope = rememberCoroutineScope()
                var isRefreshingRates by remember { mutableStateOf(false) }

                com.marathi.vedcalendar.ui.components.GoldSilverDialog(
                    rates = goldSilverRates,
                    isRefreshing = isRefreshingRates,
                    onRefresh = {
                        coroutineScope.launch {
                            isRefreshingRates = true
                            val updated = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.fetchLatestRates(context)
                            goldSilverRates = updated
                            isRefreshingRates = false
                        }
                    },
                    onDismiss = { showGoldSilverDialog = false }
                )
            }
        }
    }

        // सर्च व ॲप परिचय स्पॉटलाइट (Feature Discovery / Showcase)
        // संपूर्ण स्क्रीनवर (TopBar आणि BottomBar सह) ओव्हरले होते!
        // डिस्क्लेमर स्वीकारल्यानंतरच सुरू होईल
        if (showSpotlight && !showDisclaimerDialog && currentTab == CalendarTab.HOME) {
            val defaultMonthYear = "${stringResource(R.string.month_november_default)} ${stringResource(R.string.app_default_year)}"
            val currentMonthYear = if (monthData != null) {
                "${monthData.monthNameMarathi} ${monthData.year.toMarathiDigits()}"
            } else {
                defaultMonthYear
            }
            SearchFeatureSpotlight(
                monthYearText = currentMonthYear,
                rates = goldSilverRates,
                onDismiss = { showSpotlight = false }
            )
        }

        // सुंदर Material 3 Exit Dialog
        if (showExitDialog) {
            AppExitDialog(
                onDismiss = { showExitDialog = false },
                onConfirmExit = {
                    showExitDialog = false
                    activity?.finish()
                }
            )
        }

        // ॲप पहिल्यांदा उघडल्यावर येणारा नॉन-कॅन्सेलेबल डिस्क्लेमर व गोपनीयता सहमती डायलॉग
        // युझरने सहमती दिल्यानंतरच स्पॉटलाइट व पुढील ॲप फ्लो सुरू होईल
        if (showDisclaimerDialog) {
            com.marathi.vedcalendar.ui.components.DisclaimerDialog(
                onAccept = {
                    com.marathi.vedcalendar.ui.components.DisclaimerPreferenceManager.setDisclaimerAccepted(context, true)
                    showDisclaimerDialog = false
                    if (!SpotlightPreferenceManager.hasSeenSearchSpotlight(context)) {
                        showSpotlight = true
                    }
                }
            )
        }

        // Top Bar Unsaved WhatsApp Share Dialog
        if (showTopBarShareDialog) {
            com.marathi.vedcalendar.ui.components.TopBarShareDialog(
                shareText = shareText,
                onDismiss = { showTopBarShareDialog = false }
            )
        }
    }
}
