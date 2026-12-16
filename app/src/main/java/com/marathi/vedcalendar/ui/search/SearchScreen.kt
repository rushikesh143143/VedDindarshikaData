package com.marathi.vedcalendar.ui.search

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.theme.*
import com.marathi.vedcalendar.util.FestivalSearchEngine
import com.marathi.vedcalendar.util.FestivalSearchEngine.RelativeDayKind
import com.marathi.vedcalendar.util.FestivalSearchEngine.SearchFilterType
import com.marathi.vedcalendar.util.FestivalSearchEngine.SmartAnswerSummary
import com.marathi.vedcalendar.util.LanguageManager
import com.marathi.vedcalendar.util.NativeAdCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

private val shortMarathiMonths = listOf(
    "जाने", "फेब्रु", "मार्च", "एप्रि", "मे", "जून",
    "जुलै", "ऑग", "सप्टें", "ऑक्टो", "नोव्हें", "डिसें"
)

private val shortEnglishMonths = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

private val shortHindiMonths = listOf(
    "जन", "फ़र", "मार्च", "अप्रे", "मई", "जून",
    "जुलाई", "अग", "सितं", "अक्तू", "नवंबर", "दिसं"
)

@Composable
fun SearchScreen(
    allDays: List<CalendarDay>,
    onBackClick: () -> Unit,
    onDaySelect: (CalendarDay) -> Unit,
    modifier: Modifier = Modifier,
    availableYears: List<Int> = listOf(2026, 2027)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val voicePrompt = stringResource(R.string.search_voice_prompt)
    val voiceUnavailable = stringResource(R.string.search_voice_unavailable)
    val ttsUnavailableMsg = stringResource(R.string.search_tts_unavailable)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilterName by rememberSaveable { mutableStateOf(SearchFilterType.UPCOMING.name) }
    var selectedYear by rememberSaveable { mutableStateOf<Int?>(null) }
    var hasRequestedInitialFocus by rememberSaveable { mutableStateOf(false) }

    val ttsController = rememberSearchTtsController()

    LaunchedEffect(searchQuery) {
        if (ttsController.isSpeaking) {
            ttsController.stop()
        }
    }

    val selectedFilter = remember(selectedFilterName) {
        try {
            SearchFilterType.valueOf(selectedFilterName)
        } catch (_: Exception) {
            SearchFilterType.UPCOMING
        }
    }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        if (!hasRequestedInitialFocus) {
            delay(120.milliseconds)
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {
            }
            hasRequestedInitialFocus = true
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                searchQuery = spokenText
            }
        }
    }

    val todayDateStr = remember {
        try {
            SimpleDateFormatSafe.todayYyyyMmDd()
        } catch (_: Exception) {
            ""
        }
    }

    var analysisResult by remember {
        mutableStateOf(
            FestivalSearchEngine.analyzeAndSearch(
                rawQuery = "",
                allDays = allDays,
                todayDateStr = todayDateStr,
                filterType = SearchFilterType.UPCOMING,
                selectedYear = null
            )
        )
    }

    var lastScrollResetKey by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(searchQuery, selectedFilter, selectedYear, allDays, todayDateStr) {
        val computed = withContext(Dispatchers.Default) {
            FestivalSearchEngine.analyzeAndSearch(
                rawQuery = searchQuery,
                allDays = allDays,
                todayDateStr = todayDateStr,
                filterType = selectedFilter,
                selectedYear = selectedYear
            )
        }
        analysisResult = computed
        val currentKey = "${searchQuery}|${selectedFilter.name}|${selectedYear}"
        if (lastScrollResetKey != currentKey) {
            lastScrollResetKey = currentKey
            if (computed.days.isNotEmpty()) {
                listState.scrollToItem(0)
            }
        }
    }

    val filteredDays = analysisResult.days
    val highlightTargets = analysisResult.highlightTargets

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = VedScreenBg,
        topBar = {
            SearchTopBar(
                query = searchQuery,
                onQueryChange = { newQuery ->
                    if (searchQuery.isBlank() && newQuery.isNotBlank() && selectedFilter == SearchFilterType.UPCOMING) {
                        selectedFilterName = SearchFilterType.ALL.name
                    }
                    searchQuery = newQuery
                },
                selectedFilter = selectedFilter,
                onFilterSelect = { filter ->
                    selectedFilterName = filter.name
                    coroutineScope.launch { listState.scrollToItem(0) }
                },
                availableYears = availableYears,
                selectedYear = selectedYear,
                onYearSelect = { yr ->
                    selectedYear = yr
                    coroutineScope.launch { listState.scrollToItem(0) }
                },
                focusRequester = focusRequester,
                onBackClick = {
                    if (ttsController.isSpeaking) {
                        ttsController.stop()
                    }
                    focusManager.clearFocus()
                    onBackClick()
                },
                onClearQuery = { searchQuery = "" },
                onVoiceClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
                    }
                    try {
                        voiceLauncher.launch(intent)
                    } catch (_: Exception) {
                        Toast.makeText(context, voiceUnavailable, Toast.LENGTH_SHORT).show()
                    }
                },
                onSearchAction = { focusManager.clearFocus() }
            )
        }
    ) { innerPadding ->
        val isBlankQuery = searchQuery.isBlank()

        if (allDays.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = KalnirnayPrimaryBlue)
            }
        } else if (filteredDays.isEmpty()) {
            SearchEmptyState(
                query = searchQuery,
                onResetClick = {
                    searchQuery = ""
                    selectedFilterName = SearchFilterType.ALL.name
                    selectedYear = null
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            val (upcomingDays, pastDays) = remember(filteredDays, todayDateStr) {
                if (todayDateStr.isBlank()) {
                    Pair(filteredDays, emptyList())
                } else {
                    filteredDays.partition { it.date >= todayDateStr }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // १. रिकामा सर्च असताना लोकप्रिय सणांचे व स्मार्ट शोधाचे Quick-Tap Chips
                if (isBlankQuery) {
                    item(key = "popular_tags") {
                        PopularFestivalsSection(
                            onTagClick = { tag ->
                                searchQuery = tag
                                selectedFilterName = SearchFilterType.ALL.name
                                focusManager.clearFocus()
                                coroutineScope.launch { listState.scrollToItem(0) }
                            }
                        )
                    }
                }

                // १.५ स्पेलिंग दुरुस्ती सूचना ("तुम्हाला 'दिवाळी' म्हणायचे होते का?")
                val didYouMean = analysisResult.didYouMeanMarathi
                if (!isBlankQuery && !didYouMean.isNullOrBlank() &&
                    !searchQuery.trim().equals(didYouMean, ignoreCase = true)
                ) {
                    item(key = "did_you_mean") {
                        DidYouMeanBanner(
                            suggestion = didYouMean,
                            onClick = {
                                searchQuery = didYouMean
                                focusManager.clearFocus()
                                coroutineScope.launch { listState.scrollToItem(0) }
                            }
                        )
                    }
                }

                // १.८ स्मार्ट झटपट उत्तर कार्ड + मराठी ऐका (TTS) बटण
                val smartAnswer = analysisResult.smartAnswer
                if (!isBlankQuery && smartAnswer != null) {
                    item(key = "smart_answer_card") {
                        SmartAnswerCard(
                            summary = smartAnswer,
                            isSpeaking = ttsController.isSpeaking,
                            onSpeakToggle = {
                                ttsController.toggleSpeak(
                                    text = smartAnswer.spokenText,
                                    unavailableMessage = ttsUnavailableMsg
                                )
                            },
                            onOpenFeaturedDay = {
                                smartAnswer.featuredDay?.let { day ->
                                    if (ttsController.isSpeaking) {
                                        ttsController.stop()
                                    }
                                    focusManager.clearFocus()
                                    onDaySelect(day)
                                }
                            }
                        )
                    }
                }

                // २. निकाल सारांश पट्टी
                item(key = "summary_bar") {
                    val summaryText = if (isBlankQuery && selectedFilter == SearchFilterType.UPCOMING) {
                        stringResource(R.string.search_upcoming_header, filteredDays.size.toMarathiDigits())
                    } else {
                        stringResource(R.string.search_results_count_format, filteredDays.size.toMarathiDigits())
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = summaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue
                        )
                        if (!isBlankQuery && selectedFilter == SearchFilterType.UPCOMING) {
                            Text(
                                text = stringResource(R.string.search_reset_filters),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = KalnirnayRed,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        selectedFilterName = SearchFilterType.ALL.name
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                var renderedCardsCount = 0

                if (isBlankQuery) {
                    // ३A. ब्राउझिंग मोड: आगामी महिने क्रमाने + नंतर मागील महिने (असल्यास)
                    val upcomingGroups = upcomingDays.groupBy { Pair(it.year, it.month) }
                    upcomingGroups.forEach { (yearMonth, monthDays) ->
                        val groupStartIdx = renderedCardsCount
                        renderedCardsCount += monthDays.size
                        item(key = "header_up_${yearMonth.first}_${yearMonth.second}") {
                            MonthSectionHeader(
                                year = yearMonth.first,
                                month = yearMonth.second,
                                count = monthDays.size
                            )
                        }
                        itemsIndexed(
                            items = monthDays,
                            key = { _, day -> "up_${day.date}" }
                        ) { localIdx, day ->
                            val globalIdx = groupStartIdx + localIdx
                            SearchFestivalCardWithOptionalAd(
                                day = day,
                                todayDateStr = todayDateStr,
                                highlightTargets = emptyList(),
                                isPast = false,
                                globalIdx = globalIdx,
                                onClick = {
                                    focusManager.clearFocus()
                                    onDaySelect(day)
                                }
                            )
                        }
                    }

                    if (pastDays.isNotEmpty()) {
                        item(key = "past_divider") {
                            PastSectionDivider(count = pastDays.size)
                        }
                        val pastGroups = pastDays.groupBy { Pair(it.year, it.month) }
                        pastGroups.forEach { (yearMonth, monthDays) ->
                            val groupStartIdx = renderedCardsCount
                            renderedCardsCount += monthDays.size
                            item(key = "header_past_${yearMonth.first}_${yearMonth.second}") {
                                MonthSectionHeader(
                                    year = yearMonth.first,
                                    month = yearMonth.second,
                                    count = monthDays.size,
                                    isMuted = true
                                )
                            }
                            itemsIndexed(
                                items = monthDays,
                                key = { _, day -> "past_${day.date}" }
                            ) { localIdx, day ->
                                val globalIdx = groupStartIdx + localIdx
                                SearchFestivalCardWithOptionalAd(
                                    day = day,
                                    todayDateStr = todayDateStr,
                                    highlightTargets = emptyList(),
                                    isPast = true,
                                    globalIdx = globalIdx,
                                    onClick = {
                                        focusManager.clearFocus()
                                        onDaySelect(day)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // ३B. सर्च क्वेरी मोड: Relevance क्रमाने आगामी वर आणि मागील खाली
                    val upcomingStartIdx = renderedCardsCount
                    renderedCardsCount += upcomingDays.size
                    itemsIndexed(
                        items = upcomingDays,
                        key = { _, day -> "q_up_${day.date}" }
                    ) { localIdx, day ->
                        val globalIdx = upcomingStartIdx + localIdx
                        SearchFestivalCardWithOptionalAd(
                            day = day,
                            todayDateStr = todayDateStr,
                            highlightTargets = highlightTargets,
                            isPast = false,
                            globalIdx = globalIdx,
                            onClick = {
                                focusManager.clearFocus()
                                onDaySelect(day)
                            }
                        )
                    }

                    if (pastDays.isNotEmpty()) {
                        item(key = "q_past_divider") {
                            PastSectionDivider(count = pastDays.size)
                        }
                        val pastStartIdx = renderedCardsCount
                        itemsIndexed(
                            items = pastDays,
                            key = { _, day -> "q_past_${day.date}" }
                        ) { localIdx, day ->
                            val globalIdx = pastStartIdx + localIdx
                            SearchFestivalCardWithOptionalAd(
                                day = day,
                                todayDateStr = todayDateStr,
                                highlightTargets = highlightTargets,
                                isPast = true,
                                globalIdx = globalIdx,
                                onClick = {
                                    focusManager.clearFocus()
                                    onDaySelect(day)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFestivalCardWithOptionalAd(
    day: CalendarDay,
    todayDateStr: String,
    highlightTargets: List<String>,
    isPast: Boolean,
    globalIdx: Int,
    onClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchFestivalCard(
            day = day,
            todayDateStr = todayDateStr,
            highlightTargets = highlightTargets,
            isPast = isPast,
            onClick = onClick
        )
        if (globalIdx == 2) {
            NativeAdCardView(
                modifier = Modifier.fillMaxWidth(),
                showMedia = true,
                slotKey = "search_list_top"
            )
        } else if (globalIdx == 11) {
            NativeAdCardView(
                modifier = Modifier.fillMaxWidth(),
                showMedia = true,
                slotKey = "search_list_mid"
            )
        }
    }
}

@Composable
private fun SearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedFilter: SearchFilterType,
    onFilterSelect: (SearchFilterType) -> Unit,
    availableYears: List<Int>,
    selectedYear: Int?,
    onYearSelect: (Int?) -> Unit,
    focusRequester: FocusRequester,
    onBackClick: () -> Unit,
    onClearQuery: () -> Unit,
    onVoiceClick: () -> Unit,
    onSearchAction: () -> Unit
) {
    Surface(
        color = KalnirnayPrimaryBlue,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(bottom = 10.dp)
        ) {
            // १. Back + Title + Year Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.btn_back),
                        tint = Color.White
                    )
                }

                Text(
                    text = stringResource(R.string.search_screen_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // वर्ष टॉगल (सर्व / २०२६ / २०२७)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    YearPill(
                        label = stringResource(R.string.search_year_all),
                        selected = selectedYear == null,
                        onClick = { onYearSelect(null) }
                    )
                    availableYears.forEach { yr ->
                        YearPill(
                            label = yr.toMarathiDigits(),
                            selected = selectedYear == yr,
                            onClick = { onYearSelect(if (selectedYear == yr) null else yr) }
                        )
                    }
                }
            }

            // २. स्वच्छ पांढरा Search Pill Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.top_bar_search_desc),
                        tint = KalnirnayPrimaryBlue,
                        modifier = Modifier.size(21.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_screen_placeholder),
                                fontSize = 14.sp,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color(0xFF0F172A),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(KalnirnayPrimaryBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }

                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = onClearQuery,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.btn_close),
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(Color(0xFFE2E8F0))
                    )

                    IconButton(
                        onClick = onVoiceClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = stringResource(R.string.search_voice_desc),
                            tint = KalnirnayRed,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ३. सण-उत्सव फिल्टर चिप्स
            val filterOptions = listOf(
                SearchFilterType.UPCOMING to stringResource(R.string.search_chip_upcoming),
                SearchFilterType.ALL to stringResource(R.string.search_chip_all_festivals),
                SearchFilterType.EKADASHI to stringResource(R.string.chip_ekadashi),
                SearchFilterType.SANKASHTI to stringResource(R.string.chip_sankashti),
                SearchFilterType.POURNIMA to stringResource(R.string.chip_purnima),
                SearchFilterType.AMAVASYA to stringResource(R.string.chip_amavasya),
                SearchFilterType.SHUBH_DIVAS to stringResource(R.string.chip_shubh_divas)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { (filterType, label) ->
                    val isSelected = selectedFilter == filterType
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) KalnirnayAccentGold else Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) KalnirnayAccentGold else Color.White.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onFilterSelect(filterType) }
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isSelected) KalnirnayDarkBlue else Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YearPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) KalnirnayAccentGold else Color.White.copy(alpha = 0.14f),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) KalnirnayDarkBlue else Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun PopularFestivalsSection(
    onTagClick: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, VedCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = "✨ ${stringResource(R.string.search_popular_title)}",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = KalnirnayShakaMaroon
            )
            Spacer(modifier = Modifier.height(8.dp))
            val popularTags = listOf(
                stringResource(R.string.search_tag_diwali),
                stringResource(R.string.search_tag_this_month),
                stringResource(R.string.search_tag_fasting),
                stringResource(R.string.search_tag_buy_gold),
                stringResource(R.string.search_tag_gudhi_padwa),
                stringResource(R.string.search_tag_ganeshotsav),
                stringResource(R.string.search_tag_mahashivratri),
                stringResource(R.string.search_tag_holi),
                stringResource(R.string.search_tag_dasara),
                stringResource(R.string.search_tag_makar_sankranti),
                stringResource(R.string.search_tag_nagpanchami)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                popularTags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onTagClick(tag) }
                    ) {
                        Text(
                            text = tag,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KalnirnayDarkBlue,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthSectionHeader(
    year: Int,
    month: Int,
    count: Int,
    isMuted: Boolean = false
) {
    val monthName = CalendarLocalDataSource.getMonthName(month)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = if (isMuted) Color(0xFF64748B) else KalnirnayRed,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$monthName ${year.toMarathiDigits()}",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isMuted) Color(0xFF475569) else KalnirnayDarkBlue
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isMuted) Color(0xFFE2E8F0) else KalnirnayMonthYellow,
            border = BorderStroke(0.8.dp, if (isMuted) Color(0xFFCBD5E1) else KalnirnayMonthBorderYellow)
        ) {
            Text(
                text = stringResource(R.string.search_month_count_format, count.toMarathiDigits()),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isMuted) Color(0xFF475569) else KalnirnayShakaMaroon,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun PastSectionDivider(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFCBD5E1)
        )
        Text(
            text = "${stringResource(R.string.search_past_section_header)} (${count.toMarathiDigits()})",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFCBD5E1)
        )
    }
}

@Composable
private fun SearchFestivalCard(
    day: CalendarDay,
    todayDateStr: String,
    highlightTargets: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPast: Boolean = false
) {
    val shortMonth = when (LanguageManager.getCurrentLanguageOrDefault()) {
        LanguageManager.LANG_ENGLISH -> shortEnglishMonths
        LanguageManager.LANG_HINDI -> shortHindiMonths
        else -> shortMarathiMonths
    }.getOrElse(day.month - 1) { "" }
    val zeroChar = if (LanguageManager.isEnglish()) '0' else '०'
    val shortYear = (day.year % 100).toMarathiDigits().padStart(2, zeroChar)
    val isRedAccent = day.isHoliday || day.isSunday
    val leafHeaderColor = when {
        isPast -> Color(0xFF64748B)
        isRedAccent -> KalnirnayRed
        else -> KalnirnayPrimaryBlue
    }
    val dateNumberColor = when {
        isPast -> Color(0xFF475569)
        isRedAccent -> KalnirnayDateSundayRed
        else -> KalnirnayDateWeekday
    }

    val relativeInfo = remember(day.date, todayDateStr) {
        FestivalSearchEngine.computeRelativeDayInfo(day.date, todayDateStr)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPast) Color(0xFFF8FAFC) else Color.White
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (relativeInfo?.kind == RelativeDayKind.TODAY) KalnirnayAccentGold else VedCardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPast) 0.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // डावीकडे: Calendar-Leaf तारीख पान
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFFAFCFF),
                border = BorderStroke(1.dp, leafHeaderColor.copy(alpha = 0.25f)),
                modifier = Modifier.width(62.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(leafHeaderColor)
                            .padding(vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$shortMonth $shortYear",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = day.dayMarathi,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = dateNumberColor,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                    Text(
                        text = day.dayOfWeek,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isRedAccent && !isPast) KalnirnayRed else Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 5.dp, start = 2.dp, end = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // मध्यभागी: सण, तिथी व विशेष चिन्ह बॅजेस
            Column(modifier = Modifier.weight(1f)) {
                val festivals = day.safeFestivals
                val primaryText = festivals.firstOrNull()
                    ?: if (day.isShubhDiwas) stringResource(R.string.shubh_divas)
                    else (day.tithi ?: "")

                Text(
                    text = buildHighlightedText(primaryText, highlightTargets),
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPast) Color(0xFF334155) else Color(0xFF0F172A),
                    lineHeight = 21.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (festivals.size > 1) {
                    val extraFestivals = festivals.drop(1).joinToString(" • ")
                    Text(
                        text = buildHighlightedText(extraFestivals, highlightTargets),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // तिथी + मराठी मास
                val panchangLine = listOfNotNull(
                    day.marathiMonth?.takeIf { it.isNotBlank() },
                    day.tithi?.takeIf { it.isNotBlank() }
                ).distinct().joinToString(" • ")

                if (panchangLine.isNotBlank()) {
                    Text(
                        text = buildHighlightedText(panchangLine, highlightTargets),
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }

                val badgeEkadashi = stringResource(R.string.search_badge_ekadashi)
                val badgeSankashti = stringResource(R.string.search_badge_sankashti)
                val badgePurnima = stringResource(R.string.search_badge_purnima)
                val badgeAmavasya = stringResource(R.string.search_badge_amavasya)
                val badgeShubh = stringResource(R.string.search_badge_shubh)
                val eventBadges = buildList {
                    if (day.hasEkadashi) add(Triple(badgeEkadashi, Color(0xFFFFF1F2), Color(0xFFBE123C)))
                    if (day.hasChaturthi) add(Triple(badgeSankashti, Color(0xFFFEF3C7), Color(0xFFB45309)))
                    if (day.hasPurnima) add(Triple(badgePurnima, Color(0xFFF3E8FF), Color(0xFF7E22CE)))
                    if (day.hasAmavasya) add(Triple(badgeAmavasya, Color(0xFFE0F2FE), Color(0xFF0369A1)))
                    if (day.isShubhDiwas) add(Triple(badgeShubh, Color(0xFFECFDF5), Color(0xFF047857)))
                }

                if (eventBadges.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        eventBadges.forEach { (badgeLabel, bgColor, txtColor) ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = bgColor
                            ) {
                                Text(
                                    text = badgeLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = txtColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // उजवीकडे: Smart Countdown Pill + बाण
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (relativeInfo != null) {
                    val (badgeText, badgeBg, badgeFg, badgeBorder) = when (relativeInfo.kind) {
                        RelativeDayKind.TODAY -> Quad(
                            stringResource(R.string.search_chip_today),
                            Color(0xFFFEF3C7),
                            Color(0xFF92400E),
                            KalnirnayAccentGold
                        )
                        RelativeDayKind.TOMORROW -> Quad(
                            stringResource(R.string.search_chip_tomorrow),
                            Color(0xFFDCFCE7),
                            Color(0xFF166534),
                            Color(0xFF86EFAC)
                        )
                        RelativeDayKind.UPCOMING_DAYS -> Quad(
                            stringResource(R.string.search_chip_days_left, relativeInfo.daysDiff.toMarathiDigits()),
                            Color(0xFFEFF6FF),
                            KalnirnayPrimaryBlue,
                            Color(0xFFBFDBFE)
                        )
                        RelativeDayKind.PAST -> Quad(
                            stringResource(R.string.search_chip_past),
                            Color(0xFFF1F5F9),
                            Color(0xFF64748B),
                            Color(0xFFCBD5E1)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg,
                        border = BorderStroke(0.8.dp, badgeBorder)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun buildHighlightedText(text: String, targets: List<String>): AnnotatedString {
    if (targets.isEmpty() || text.isBlank()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        val highlightStyle = SpanStyle(
            background = Color(0xFFFEF08A),
            color = Color(0xFF7F1D1D),
            fontWeight = FontWeight.ExtraBold
        )
        for (target in targets) {
            if (target.length < 2) continue
            var startIndex = 0
            while (startIndex < text.length) {
                val idx = text.indexOf(target, startIndex = startIndex, ignoreCase = true)
                if (idx < 0) break
                addStyle(highlightStyle, idx, idx + target.length)
                startIndex = idx + target.length
            }
        }
    }
}

private object SimpleDateFormatSafe {
    fun todayYyyyMmDd(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .format(java.util.Calendar.getInstance().time)
    }
}

@Composable
private fun DidYouMeanBanner(
    suggestion: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "💡 ${stringResource(R.string.search_did_you_mean_format, suggestion)}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = KalnirnayShakaMaroon,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = KalnirnayAccentGold
            ) {
                Text(
                    text = suggestion,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = KalnirnayDarkBlue,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SmartAnswerCard(
    summary: SmartAnswerSummary,
    isSpeaking: Boolean,
    onSpeakToggle: () -> Unit,
    onOpenFeaturedDay: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F5FF)),
        border = BorderStroke(1.2.dp, KalnirnayPrimaryBlue.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (summary.featuredDay != null) {
                    Modifier.clickable { onOpenFeaturedDay() }
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = KalnirnayPrimaryBlue
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = KalnirnayAccentGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.search_smart_answer_label),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KalnirnayAccentGold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSpeaking) Color(0xFFFEE2E2) else Color.White,
                    border = BorderStroke(
                        1.dp,
                        if (isSpeaking) KalnirnayRed else KalnirnayPrimaryBlue.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSpeakToggle() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (isSpeaking) KalnirnayRed else KalnirnayPrimaryBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(
                                if (isSpeaking) R.string.search_tts_stop else R.string.search_tts_listen
                            ),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSpeaking) KalnirnayRed else KalnirnayPrimaryBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = summary.headline,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KalnirnayDarkBlue,
                lineHeight = 21.sp
            )

            if (summary.subtext.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = summary.subtext,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569),
                    lineHeight = 17.sp
                )
            }

            if (summary.featuredDay != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.search_smart_answer_open_day),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = KalnirnayPrimaryBlue,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchEmptyState(
    query: String,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = KalnirnayPrimaryBlue.copy(alpha = 0.08f),
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.SearchOff,
                    contentDescription = null,
                    tint = KalnirnayPrimaryBlue,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (query.isNotBlank()) stringResource(R.string.search_empty_for_query, query) else stringResource(R.string.search_empty_query_title),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = KalnirnayDarkBlue,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.search_empty_query_desc),
            fontSize = 13.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onResetClick,
            colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = stringResource(R.string.search_reset_filters),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun SearchScreenPreview() {
    val sampleDays = listOf(
        CalendarDay(
            date = "2026-12-04",
            day = 4,
            month = 12,
            year = 2026,
            dayOfWeek = "शुक्रवार",
            dayOfWeekIndex = 6,
            marathiMonth = "मार्गशीर्ष",
            tithi = "मार्गशीर्ष कृ. ११",
            festival1 = "उत्पत्ती एकादशी",
            isEkadashi = true,
            isShubhDiwas = true
        ),
        CalendarDay(
            date = "2026-12-08",
            day = 8,
            month = 12,
            year = 2026,
            dayOfWeek = "मंगळवार",
            dayOfWeekIndex = 3,
            marathiMonth = "मार्गशीर्ष",
            tithi = "मार्गशीर्ष अमावास्या",
            festival1 = "दर्श अमावास्या",
            isAmavasya = true
        ),
        CalendarDay(
            date = "2026-12-23",
            day = 23,
            month = 12,
            year = 2026,
            dayOfWeek = "बुधवार",
            dayOfWeekIndex = 4,
            marathiMonth = "पौष",
            tithi = "पौष शु. १४",
            festival1 = "श्री दत्त जयंती",
            festival2 = "पौर्णिमा प्रारंभ",
            isPournima = true,
            isHoliday = true
        )
    )
    MarathiCalendarTheme {
        SearchScreen(
            allDays = sampleDays,
            availableYears = listOf(2026, 2027),
            onBackClick = {},
            onDaySelect = {}
        )
    }
}
