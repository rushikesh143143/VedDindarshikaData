package com.marathi.vedcalendar.ui.backpage

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.marathi.vedcalendar.data.remote.CalendarSyncManager
import com.marathi.vedcalendar.data.remote.StatusPhotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import androidx.compose.animation.core.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marathi.vedcalendar.data.datasource.AartiDataSource
import com.marathi.vedcalendar.data.datasource.AartiItem
import com.marathi.vedcalendar.data.datasource.ChaturmasNotice
import com.marathi.vedcalendar.data.datasource.DailyRashiDetail
import com.marathi.vedcalendar.data.datasource.EkadashiItem
import com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource
import com.marathi.vedcalendar.data.datasource.GoldSilverRates
import com.marathi.vedcalendar.data.datasource.GovtHolidayItem
import com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource
import com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource
import com.marathi.vedcalendar.data.datasource.RashiDetail
import com.marathi.vedcalendar.data.datasource.SankashtiTimingItem
import com.marathi.vedcalendar.data.datasource.VivahMuhurtaItem
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.marathi.vedcalendar.ui.components.RashiSymbolIcon
import com.marathi.vedcalendar.ui.theme.*
import kotlinx.coroutines.launch

enum class BackPageSection {
    RASHI_BHAVISHYA,
    VIVAH_MUHURTA,
    CHATURTHI,
    EKADASHI,
    GOVT_HOLIDAYS,
    GOLD_SILVER,
    AARTI_SANGRAH;

    @Composable
    fun getLabel(): String {
        return when (this) {
            RASHI_BHAVISHYA -> stringResource(R.string.backpage_tab_rashibhavishya)
            VIVAH_MUHURTA -> stringResource(R.string.backpage_tab_muhurta)
            CHATURTHI -> stringResource(R.string.backpage_tab_chaturthi)
            EKADASHI -> stringResource(R.string.backpage_tab_ekadashi)
            GOVT_HOLIDAYS -> stringResource(R.string.backpage_tab_holidays)
            GOLD_SILVER -> stringResource(R.string.backpage_tab_gold_silver)
            AARTI_SANGRAH -> stringResource(R.string.backpage_tab_aarti)
        }
    }
}

internal fun visibleBackPageSections(
    isGoldSilverEnabled: Boolean,
    isEnglish: Boolean
): List<BackPageSection> {
    return BackPageSection.entries.filter { section ->
        when (section) {
            BackPageSection.GOLD_SILVER -> isGoldSilverEnabled
            BackPageSection.AARTI_SANGRAH -> !isEnglish
            else -> true
        }
    }
}

/**
 * 'मागील पान / अधिक' स्क्रीन (पारंपारिक पंचांग लेख, राशीभविष्य, विवाह मुहूर्त, चतुर्थी वेळा, एकादशी, सुट्ट्या)
 */
@Composable
fun BackPageScreen(
    currentMonthName: String,
    currentYear: Int = 2026,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extrasVersion = PanchangExtrasDataSource.dataVersion
    val availableYears by produceState(
        initialValue = PanchangExtrasDataSource.getCachedAvailableYears() ?: listOf(2026, 2027),
        extrasVersion
    ) {
        value = PanchangExtrasDataSource.getAvailableYearsSuspend(context)
    }
    val isGoldSilverEnabled = com.marathi.vedcalendar.util.FeatureFlags.isGoldSilverEnabled
    val isEnglish = com.marathi.vedcalendar.util.LanguageManager.currentLangState ==
        com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH
    val sections = remember(isGoldSilverEnabled, isEnglish) {
        visibleBackPageSections(isGoldSilverEnabled = isGoldSilverEnabled, isEnglish = isEnglish)
    }
    val pagerState = rememberPagerState(initialPage = 0) { sections.size }
    LaunchedEffect(sections.size) {
        if (pagerState.currentPage >= sections.size) {
            pagerState.scrollToPage((sections.size - 1).coerceAtLeast(0))
        }
    }
    val coroutineScope = rememberCoroutineScope()
    var selectedYear by rememberSaveable(currentYear, availableYears) {
        val initial = if (currentYear in availableYears) currentYear else (availableYears.lastOrNull() ?: 2026)
        mutableIntStateOf(initial)
    }
    // दैनिक राशीभविष्य बाय डिफॉल्ट निवडलेले असणे
    var isDailyRashiMode by rememberSaveable { mutableStateOf(true) }

    val safeCurrentPage = pagerState.currentPage.coerceIn(0, (sections.size - 1).coerceAtLeast(0))
    val currentSectionForLog = sections.getOrNull(safeCurrentPage)
    LaunchedEffect(currentSectionForLog) {
        currentSectionForLog?.let {
            com.marathi.vedcalendar.util.CrashReporter.log("BackPage active tab=${it.name} year=$selectedYear")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VedScreenBg)
    ) {
        ScrollableTabRow(
            selectedTabIndex = safeCurrentPage,
            containerColor = Color.White,
            contentColor = VedPrimaryMaroon,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                if (safeCurrentPage < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[safeCurrentPage]),
                        color = VedPrimaryMaroon,
                        height = 3.dp
                    )
                }
            }
        ) {
            sections.forEachIndexed { index, section ->
                val isSelected = safeCurrentPage == index
                Tab(
                    selected = isSelected,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(
                            text = section.getLabel(),
                            fontSize = 13.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) VedPrimaryMaroon else Color(0xFF64748B)
                        )
                    }
                )
            }
        }

        // वर्ष निवड बार (केवळ मासिक राशीभविष्य, विवाह मुहूर्त, चतुर्थी, एकादशी, सुट्ट्या यांसाठी - दैनिक राशीभविष्य, सोने-चांदी व आरती संग्रहासाठी लपवणे)
        val currentSection = sections.getOrNull(pagerState.currentPage)
        val showYearPicker = when (currentSection) {
            BackPageSection.RASHI_BHAVISHYA -> !isDailyRashiMode
            BackPageSection.GOLD_SILVER, BackPageSection.AARTI_SANGRAH -> false
            else -> true
        }
        if (showYearPicker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.backpage_select_year),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    availableYears.forEach { yr ->
                        val isSelected = selectedYear == yr
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) VedPrimaryMaroon else Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, if (isSelected) VedPrimaryMaroon else Color(0xFFCBD5E1)),
                            modifier = Modifier.clickable { selectedYear = yr }
                        ) {
                            Text(
                                text = yr.toMarathiDigits(),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF334155),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.8.dp)
        }

        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            key = { page -> sections.getOrNull(page)?.name ?: page },
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) { page ->
            val section = sections.getOrNull(page) ?: return@HorizontalPager
            val isPageVisible = pagerState.currentPage == page && !pagerState.isScrollInProgress
            when (section) {
                BackPageSection.RASHI_BHAVISHYA -> RashiBhavishyaSection(
                    monthName = currentMonthName,
                    year = selectedYear,
                    isVisible = isPageVisible,
                    isDailyMode = isDailyRashiMode,
                    onDailyModeChange = { isDailyRashiMode = it }
                )
                BackPageSection.VIVAH_MUHURTA -> VivahMuhurtaSection(year = selectedYear, isVisible = isPageVisible)
                BackPageSection.CHATURTHI -> ChaturthiTimingsSection(year = selectedYear, isVisible = isPageVisible)
                BackPageSection.EKADASHI -> EkadashiSection(year = selectedYear, isVisible = isPageVisible)
                BackPageSection.GOVT_HOLIDAYS -> GovtHolidaysSection(year = selectedYear, isVisible = isPageVisible)
                BackPageSection.GOLD_SILVER -> GoldSilverSection(isVisible = isPageVisible)
                BackPageSection.AARTI_SANGRAH -> AartiSangrahSection(isVisible = isPageVisible)
            }
        }
    }
}

/**
 * गणपती बाप्पाचे मोहक व पारंपारिक चिन्ह (Ganesha Silhouette Symbol)
 */
@Composable
fun GaneshaSymbol(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") tint: Color = Color.Unspecified,
) {
    Image(
        painter = painterResource(R.drawable.ic_ganesha),
        contentDescription = stringResource(R.string.icon_ganesha_desc),
        modifier = modifier
    )
}

@Composable
private fun RashiBhavishyaSection(
    monthName: String,
    year: Int = 2026,
    isVisible: Boolean = true,
    isDailyMode: Boolean = true,
    onDailyModeChange: (Boolean) -> Unit = {}
) {
    val activeLang = com.marathi.vedcalendar.util.LanguageManager.currentLangState
    val defaultMonth = stringResource(R.string.month_november_default)
    var selectedMonth by remember(monthName, defaultMonth, activeLang) {
        val clean = RashiBhavishyaDataSource.allMonths.firstOrNull { monthName.contains(it, ignoreCase = true) } ?: defaultMonth
        mutableStateOf(clean)
    }

    val context = LocalContext.current
    val monthlyRashis by produceState(
        initialValue = emptyList<RashiDetail>(),
        selectedMonth,
        year,
        activeLang
    ) {
        value = RashiBhavishyaDataSource.getRashiBhavishyaSuspend(context, selectedMonth, year)
    }
    val dailyRashis by produceState(
        initialValue = emptyList<DailyRashiDetail>(),
        year,
        activeLang
    ) {
        value = RashiBhavishyaDataSource.getDailyRashiBhavishyaSuspend(context)
    }

    val todayCalendar = remember { Calendar.getInstance() }
    val todayDateFormatted = remember(activeLang) {
        val locale = if (com.marathi.vedcalendar.util.LanguageManager.isEnglish()) Locale.ENGLISH else Locale.forLanguageTag("mr-IN")
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", locale)
        sdf.format(todayCalendar.time).toMarathiDigits()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // १. दैनिक / मासिक स्विच टॉगल कार्ड
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    // दैनिक vs मासिक सब-टॅब स्विच
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDailyMode) KalnirnayPrimaryBlue else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onDailyModeChange(true) }
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_daily_rashi_tab, todayCalendar.get(Calendar.YEAR).toMarathiDigits()),
                                fontSize = 13.sp,
                                fontWeight = if (isDailyMode) FontWeight.Bold else FontWeight.Medium,
                                color = if (isDailyMode) Color.White else Color(0xFF475569),
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (!isDailyMode) KalnirnayPrimaryBlue else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onDailyModeChange(false) }
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_monthly_rashi_tab),
                                fontSize = 13.sp,
                                fontWeight = if (!isDailyMode) FontWeight.Bold else FontWeight.Medium,
                                color = if (!isDailyMode) Color.White else Color(0xFF475569),
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isDailyMode) {
                        // दैनिक मोड हेडिंग
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_daily_rashi_title),
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue,
                                lineHeight = 22.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = KalnirnayPrimaryBlue
                            ) {
                                Text(
                                    text = stringResource(R.string.backpage_daily_rashi_badge, todayCalendar.get(Calendar.YEAR).toMarathiDigits()),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = todayDateFormatted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = Color(0xFF475569)
                        )
                    } else {
                        // मासिक मोड हेडिंग व महिना निवड पट्टी
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_rashi_header, year.toMarathiDigits()),
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue,
                                lineHeight = 22.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = KalnirnayPrimaryBlue
                            ) {
                                Text(
                                    text = "$selectedMonth ${year.toMarathiDigits()}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(RashiBhavishyaDataSource.allMonths) { mName ->
                                val isSelected = (mName == selectedMonth)
                                val bg = if (isSelected) KalnirnayPrimaryBlue else Color.White
                                val txtColor = if (isSelected) Color.White else KalnirnayPrimaryBlue

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) KalnirnayPrimaryBlue else KalnirnayPrimaryBlue.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedMonth = mName }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mName,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = txtColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isDailyMode) {
            itemsIndexed(dailyRashis, key = { idx, r -> "daily_${idx}_${r.id}" }) { index, rashi ->
                if (index == 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        com.marathi.vedcalendar.util.NativeAdCardView(
                            modifier = Modifier.fillMaxWidth(),
                            showMedia = true,
                            slotKey = "rashi_daily_slot",
                            enabled = isVisible
                        )
                        DailyRashiDetailCard(rashi = rashi, todayDate = todayDateFormatted)
                    }
                } else {
                    DailyRashiDetailCard(rashi = rashi, todayDate = todayDateFormatted)
                }
            }
        } else {
            itemsIndexed(monthlyRashis, key = { idx, r -> "monthly_${idx}_${r.id}" }) { index, rashi ->
                if (index == 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        com.marathi.vedcalendar.util.NativeAdCardView(
                            modifier = Modifier.fillMaxWidth(),
                            showMedia = true,
                            slotKey = "rashi_monthly_slot",
                            enabled = isVisible
                        )
                        RashiDetailCard(rashi = rashi, selectedMonth = selectedMonth, year = year)
                    }
                } else {
                    RashiDetailCard(rashi = rashi, selectedMonth = selectedMonth, year = year)
                }
            }
        }
    }
}

@Composable
private fun RashiDetailCard(rashi: RashiDetail, selectedMonth: String, year: Int) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(KalnirnayPrimaryBlue, VedPrimaryDark)
                                ),
                                shape = CircleShape
                            )
                            .border(1.5.dp, KalnirnayPrimaryBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        RashiSymbolIcon(
                            rashiKey = rashi.id,
                            contentDescription = "${rashi.nameMarathi} (${rashi.rashiSymbolName})",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rashi.nameMarathi,
                            fontSize = 15.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.backpage_rashi_swami_tatva, rashi.swami, rashi.tatva),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = KalnirnayPrimaryBlue
                    ) {
                        Text(
                            text = rashi.nameEnglish,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                        )
                    }

                    val shareChooserTitle = stringResource(R.string.backpage_rashi_share_title)
                    val shareTemplate = stringResource(R.string.backpage_share_rashi_template)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEFF6FF))
                            .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.45f), CircleShape)
                            .clickable {
                                val shareText = safeFormat(
                                    shareTemplate,
                                    selectedMonth,
                                    year.toMarathiDigits(),
                                    rashi.nameMarathi,
                                    rashi.symbol,
                                    rashi.rashiSymbolName,
                                    rashi.swami,
                                    rashi.tatva,
                                    rashi.shubhAnk,
                                    rashi.shubhRang,
                                    rashi.prediction
                                )
                                safeShareText(context, shareText, shareChooserTitle)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.top_bar_share_desc),
                            tint = KalnirnayPrimaryBlue,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = rashi.prediction,
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_shubh_ank),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KalnirnayPrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = rashi.shubhAnk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayDarkBlue
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_shubh_rang),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KalnirnayPrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = rashi.shubhRang,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyRashiDetailCard(rashi: DailyRashiDetail, todayDate: String) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(KalnirnayPrimaryBlue, VedPrimaryDark)
                                ),
                                shape = CircleShape
                            )
                            .border(1.5.dp, KalnirnayPrimaryBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        RashiSymbolIcon(
                            rashiKey = rashi.id,
                            contentDescription = "${rashi.nameMarathi} (${rashi.rashiSymbolName})",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rashi.nameMarathi,
                            fontSize = 15.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.backpage_rashi_swami_tatva, rashi.swami, rashi.tatva),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = KalnirnayPrimaryBlue
                    ) {
                        Text(
                            text = rashi.nameEnglish,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                        )
                    }

                    val dailyShareTemplate = stringResource(R.string.backpage_daily_share_template)
                    val dailyShareTitle = stringResource(R.string.backpage_daily_rashi_share_title)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEFF6FF))
                            .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.45f), CircleShape)
                            .clickable {
                                val shareText = safeFormat(
                                    dailyShareTemplate,
                                    rashi.nameMarathi,
                                    rashi.symbol,
                                    todayDate,
                                    rashi.prediction,
                                    rashi.career,
                                    rashi.finance,
                                    rashi.family,
                                    rashi.shubhAnk,
                                    rashi.shubhRang,
                                    rashi.shubhDisha
                                )
                                safeShareText(context, shareText, dailyShareTitle)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.top_bar_share_desc),
                            tint = KalnirnayPrimaryBlue,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // आजचे मुख्य भविष्य
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = rashi.prediction,
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // कार्यक्षेत्र, वित्त, कुटुंब माहिती
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DailyMiniRow(icon = "💼", title = stringResource(R.string.backpage_daily_career), desc = rashi.career)
                DailyMiniRow(icon = "💰", title = stringResource(R.string.backpage_daily_finance), desc = rashi.finance)
                DailyMiniRow(icon = "👨‍👩‍👧", title = stringResource(R.string.backpage_daily_family), desc = rashi.family)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // शुभ अंक, शुभ रंग, शुभ दिशा
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = stringResource(R.string.backpage_shubh_ank_label), fontSize = 10.5.sp, color = KalnirnayPrimaryBlue)
                        Text(text = rashi.shubhAnk, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = KalnirnayDarkBlue)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = stringResource(R.string.backpage_shubh_rang_label), fontSize = 10.5.sp, color = KalnirnayPrimaryBlue)
                        Text(text = rashi.shubhRang, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), maxLines = 1)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = stringResource(R.string.backpage_shubh_disha_label), fontSize = 10.5.sp, color = KalnirnayPrimaryBlue)
                        Text(text = rashi.shubhDisha, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = KalnirnayDarkBlue)
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyMiniRow(icon: String, title: String, desc: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, fontSize = 13.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$title: ",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = KalnirnayPrimaryBlue
            )
            Text(
                text = desc,
                fontSize = 11.5.sp,
                color = Color(0xFF475569),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VivahMuhurtaSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extrasVersion = PanchangExtrasDataSource.dataVersion
    val extras by produceState(
        initialValue = PanchangExtrasDataSource.getCachedExtrasForYear(year)
            ?: com.marathi.vedcalendar.data.datasource.PanchangExtrasFile(year),
        year,
        extrasVersion
    ) {
        value = PanchangExtrasDataSource.getExtrasForYearSuspend(context, year)
    }

    val todayCalendar = remember { Calendar.getInstance() }
    val todayInt = remember {
        todayCalendar.get(Calendar.YEAR) * 10000 +
            (todayCalendar.get(Calendar.MONTH) + 1) * 100 +
            todayCalendar.get(Calendar.DAY_OF_MONTH)
    }

    val upcomingMuhurta = remember(extras, year, todayInt) {
        extras.vivahMuhurtas.firstOrNull { getVivahMaxDateInt(it, year) >= todayInt }
    }
    val remainingMuhurtas = remember(extras, upcomingMuhurta) {
        if (upcomingMuhurta != null) {
            extras.vivahMuhurtas.filter { it != upcomingMuhurta }
        } else {
            extras.vivahMuhurtas
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_muhurta_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue,
                            lineHeight = 22.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KalnirnayPrimaryBlue
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_muhurta_months_count, extras.vivahMuhurtas.size),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.backpage_muhurta_subtitle),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        // १. सर्वात वर येणारा आगामी विवाह मुहूर्त (Hero Card)
        if (upcomingMuhurta != null) {
            item(key = "upcoming_vivah_${upcomingMuhurta.month}") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.backpage_vivah_upcoming_title),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )

                    VivahMuhurtaCardView(
                        muhurta = upcomingMuhurta,
                        year = year,
                        isUpcoming = true,
                        isPast = false,
                        nextUpcomingDay = getVivahNextUpcomingDay(upcomingMuhurta, year, todayInt)
                    )
                }
            }
        }

        if (extras.vivahMuhurtas.isEmpty()) {
            item(key = "vivah_empty_$year") {
                EmptyYearSectionCard(
                    emoji = "💍",
                    message = stringResource(R.string.backpage_vivah_empty, year.toMarathiDigits())
                )
            }
        }

        // २. खाली इतर सर्व विवाह मुहूर्तांची यादी (Remaining Months - Past Blurred)
        if (remainingMuhurtas.isNotEmpty()) {
            item(key = "all_vivah_header_$year") {
                Text(
                    text = stringResource(R.string.backpage_vivah_all_list, year.toMarathiDigits()),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                )
            }
        }

        val vivahAdInsertIdx = if (remainingMuhurtas.size > 2) 2 else remainingMuhurtas.lastIndex
        itemsIndexed(remainingMuhurtas, key = { idx, item -> "vivah_${idx}_${item.month}" }) { index, muhurta ->
            val isPast = getVivahMaxDateInt(muhurta, year) < todayInt
            if (index == vivahAdInsertIdx) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    com.marathi.vedcalendar.util.NativeAdCardView(
                        modifier = Modifier.fillMaxWidth(),
                        showMedia = true,
                        slotKey = "vivah_slot",
                        enabled = isVisible
                    )
                    VivahMuhurtaCardView(
                        muhurta = muhurta,
                        year = year,
                        isUpcoming = false,
                        isPast = isPast
                    )
                }
            } else {
                VivahMuhurtaCardView(
                    muhurta = muhurta,
                    year = year,
                    isUpcoming = false,
                    isPast = isPast
                )
            }
        }

        if (remainingMuhurtas.isEmpty() && upcomingMuhurta != null) {
            item(key = "vivah_fallback_ad_$year") {
                com.marathi.vedcalendar.util.NativeAdCardView(
                    modifier = Modifier.fillMaxWidth(),
                    showMedia = true,
                    slotKey = "vivah_slot",
                    enabled = isVisible
                )
            }
        }

        extras.chaturmasNotice?.let { notice ->
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚠️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = notice.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = notice.period,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF991B1B)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = notice.description,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VivahMuhurtaCardView(
    muhurta: VivahMuhurtaItem,
    year: Int,
    isUpcoming: Boolean,
    isPast: Boolean,
    nextUpcomingDay: Int? = null
) {
    val context = LocalContext.current

    val containerColor = when {
        isUpcoming -> Color(0xFFF3F6FC)
        isPast -> Color(0xFFF8FAFC)
        else -> Color.White
    }

    val borderColor = when {
        isUpcoming -> KalnirnayPrimaryBlue
        isPast -> Color(0xFFE2E8F0)
        else -> KalnirnayPrimaryBlue.copy(alpha = 0.5f)
    }

    val borderWidth = if (isUpcoming) 1.5.dp else 1.dp

    val badgeLabel = if (isUpcoming && nextUpcomingDay != null) {
        stringResource(R.string.backpage_next_day_prefix, nextUpcomingDay.toMarathiDigits())
    } else {
        stringResource(R.string.backpage_tab_muhurta)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUpcoming) 5.dp else if (isPast) 1.dp else 3.dp),
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isPast) Modifier.alpha(0.48f) else Modifier)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFEFF6FF),
                                shape = CircleShape
                            )
                            .border(
                                width = 1.dp,
                                color = when {
                                    isPast -> Color(0xFFCBD5E1)
                                    isUpcoming -> KalnirnayPrimaryBlue
                                    else -> KalnirnayPrimaryBlue.copy(alpha = 0.65f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_vivah_kalash),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = muhurta.month,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPast) Color(0xFF64748B) else KalnirnayPrimaryBlue
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = muhurta.hinduMonth,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = if (isUpcoming) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isUpcoming) Color(0xFF1E293B) else Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = if (isPast) Color(0xFFF1F5F9) else KalnirnayPrimaryBlue,
                        border = if (isPast) BorderStroke(0.6.dp, Color(0xFFCBD5E1)) else null
                    ) {
                        Text(
                            text = badgeLabel,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPast) Color(0xFF94A3B8) else Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                        )
                    }

                    if (isPast) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(0.6.dp, Color(0xFFCBD5E1))
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_past_done),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    } else {
                        val muhurtaShareTitle = stringResource(R.string.backpage_muhurta_share_title)
                        val muhurtaTemplate = stringResource(R.string.backpage_share_muhurta_template)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF))
                                .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    val text = safeFormat(
                                        muhurtaTemplate,
                                        muhurta.month,
                                        muhurta.datesDisplay,
                                        muhurta.shubhTime,
                                        muhurta.nakshatras,
                                        muhurta.hinduMonth,
                                        year.toMarathiDigits()
                                    )
                                    safeShareText(context, text, muhurtaShareTitle)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(R.string.top_bar_share_desc),
                                tint = KalnirnayPrimaryBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFEFF6FF),
                border = BorderStroke(
                    0.8.dp,
                    if (isPast) Color(0xFFE2E8F0) else KalnirnayPrimaryBlue.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.backpage_muhurta_dates_label),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPast) Color(0xFF64748B) else KalnirnayPrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = muhurta.datesDisplay,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPast) Color(0xFF475569) else KalnirnayPrimaryBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.backpage_muhurta_time_label, muhurta.shubhTime),
                fontSize = 12.5.sp,
                color = Color(0xFF334155)
            )
            Text(
                text = stringResource(R.string.backpage_muhurta_nakshatra_label, muhurta.nakshatras),
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }
    }
}

internal fun normalizeMarathiDigits(input: String): String {
    val marathiDigits = mapOf(
        '०' to '0', '१' to '1', '२' to '2', '३' to '3', '४' to '4',
        '५' to '5', '६' to '6', '७' to '7', '८' to '8', '९' to '9'
    )
    return input.map { marathiDigits[it] ?: it }.joinToString("")
}

internal fun parseMarathiMonthNumber(text: String): Int {
    return when {
        text.contains("जानेवारी") || text.contains("jan", ignoreCase = true) -> 1
        text.contains("फेब्रुवारी") || text.contains("feb", ignoreCase = true) -> 2
        text.contains("मार्च") || text.contains("mar", ignoreCase = true) -> 3
        text.contains("एप्रिल") || text.contains("apr", ignoreCase = true) -> 4
        text.contains("मे") || text.contains("may", ignoreCase = true) -> 5
        text.contains("जून") || text.contains("jun", ignoreCase = true) -> 6
        text.contains("जुलै") || text.contains("jul", ignoreCase = true) -> 7
        text.contains("ऑगस्ट") || text.contains("aug", ignoreCase = true) -> 8
        text.contains("सप्टेंबर") || text.contains("sep", ignoreCase = true) -> 9
        text.contains("ऑक्टोबर") || text.contains("oct", ignoreCase = true) -> 10
        text.contains("नोव्हेंबर") || text.contains("nov", ignoreCase = true) -> 11
        text.contains("डिसेंबर") || text.contains("dec", ignoreCase = true) -> 12
        else -> 0
    }
}

internal fun parseVivahDateInts(item: VivahMuhurtaItem, fallbackYear: Int): List<Int> {
    val normalizedMonth = normalizeMarathiDigits(item.month)
    val monthNum = parseMarathiMonthNumber(normalizedMonth)
    if (monthNum == 0) return emptyList()
    val parsedYear = Regex("\\b(20\\d{2})\\b").find(normalizedMonth)?.value?.toIntOrNull() ?: fallbackYear
    val normalizedDates = normalizeMarathiDigits(item.datesDisplay)
    val days = Regex("\\d+").findAll(normalizedDates)
        .mapNotNull { it.value.toIntOrNull() }
        .filter { it in 1..31 }
        .toList()
    if (days.isEmpty()) {
        return listOf(parsedYear * 10000 + monthNum * 100 + 31)
    }
    return days.map { d -> parsedYear * 10000 + monthNum * 100 + d }
}

internal fun getVivahMaxDateInt(item: VivahMuhurtaItem, fallbackYear: Int): Int {
    return parseVivahDateInts(item, fallbackYear).maxOrNull() ?: 0
}

internal fun getVivahNextUpcomingDay(item: VivahMuhurtaItem, fallbackYear: Int, todayInt: Int): Int? {
    val nextInt = parseVivahDateInts(item, fallbackYear).firstOrNull { it >= todayInt } ?: return null
    return nextInt % 100
}

private fun parseMarathiDateToInt(dateStr: String): Int {
    val normalized = normalizeMarathiDigits(dateStr)
    val parts = normalized.trim().split(Regex("\\s+"))
    if (parts.size < 3) return 0
    val day = parts[0].toIntOrNull() ?: 1
    val monthName = parts[1]
    val year = parts[2].toIntOrNull() ?: 2026
    val month = parseMarathiMonthNumber(monthName).let { if (it == 0) 1 else it }
    return year * 10000 + month * 100 + day
}

private enum class ChaturthiFilter { ALL, SANKASHTI, VINAYAK }
private enum class EkadashiFilter { ALL, SHUKLA, KRISHNA, MAHA }

/**
 * चतुर्थी विभाग (संकष्टी, अंगारकी व विनायक चतुर्थी)
 * आगामी चतुर्थी सर्वात वर हायलाइट करून दाखवणे व झालेल्या चतुर्थी ब्लर करणे
 */
@Composable
private fun ChaturthiTimingsSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extrasVersion = PanchangExtrasDataSource.dataVersion
    val extras by produceState(
        initialValue = PanchangExtrasDataSource.getCachedExtrasForYear(year)
            ?: com.marathi.vedcalendar.data.datasource.PanchangExtrasFile(year),
        year,
        extrasVersion
    ) {
        value = PanchangExtrasDataSource.getExtrasForYearSuspend(context, year)
    }

    val sankashtiCount = remember(extras) { extras.sankashtiTimings.count { it.isSankashti } }
    val vinayakCount = remember(extras) { extras.sankashtiTimings.count { !it.isSankashti } }

    var selectedFilter by rememberSaveable { mutableStateOf(ChaturthiFilter.ALL) }

    val filteredList = remember(selectedFilter, extras) {
        when (selectedFilter) {
            ChaturthiFilter.SANKASHTI -> extras.sankashtiTimings.filter { it.isSankashti }
            ChaturthiFilter.VINAYAK -> extras.sankashtiTimings.filter { !it.isSankashti }
            ChaturthiFilter.ALL -> extras.sankashtiTimings
        }
    }

    val todayCalendar = remember { Calendar.getInstance() }
    val todayInt = remember {
        todayCalendar.get(Calendar.YEAR) * 10000 +
        (todayCalendar.get(Calendar.MONTH) + 1) * 100 +
        todayCalendar.get(Calendar.DAY_OF_MONTH)
    }

    val upcomingItem = remember(filteredList, todayInt) {
        filteredList.firstOrNull { parseMarathiDateToInt(it.date) >= todayInt }
    }
    val remainingItems = remember(filteredList, upcomingItem) {
        if (upcomingItem != null) {
            filteredList.filter { it != upcomingItem }
        } else {
            filteredList
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_chaturthi_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue,
                            lineHeight = 22.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KalnirnayPrimaryBlue
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_sankashti_count_badge, sankashtiCount),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.backpage_chaturthi_subtitle),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        // फिल्टर चिप्स (सर्व, संकष्टी, विनायक)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ChaturthiFilter.ALL to stringResource(R.string.backpage_filter_all_count, extras.sankashtiTimings.size),
                    ChaturthiFilter.SANKASHTI to stringResource(R.string.backpage_filter_sankashti_count, sankashtiCount),
                    ChaturthiFilter.VINAYAK to stringResource(R.string.backpage_filter_vinayak_count, vinayakCount)
                ).forEach { (key, label) ->
                    val isSelected = selectedFilter == key
                    val bg = if (isSelected) KalnirnayPrimaryBlue else Color.White
                    val txtColor = if (isSelected) Color.White else Color(0xFF475569)
                    val borderColor = if (isSelected) KalnirnayPrimaryBlue else Color(0xFFE2E8F0)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                            .clickable { selectedFilter = key }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = txtColor
                        )
                    }
                }
            }
        }

        // १. सर्वात वर येणारी आगामी चतुर्थी (Hero Card)
        if (upcomingItem != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    val upcomingTitle = when (selectedFilter) {
                        ChaturthiFilter.SANKASHTI -> stringResource(R.string.backpage_chaturthi_upcoming_sankashti)
                        ChaturthiFilter.VINAYAK -> stringResource(R.string.backpage_chaturthi_upcoming_vinayak)
                        ChaturthiFilter.ALL -> stringResource(R.string.backpage_chaturthi_upcoming_all)
                    }
                    Text(
                        text = upcomingTitle,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )

                    ChaturthiCardView(
                        item = upcomingItem,
                        year = year,
                        isUpcoming = true,
                        isPast = false
                    )
                }
            }
        }

        // २. खाली इतर सर्व चतुर्थींची यादी (Remaining Items)
        if (remainingItems.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.backpage_chaturthi_all_list, year.toMarathiDigits()),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                )
            }
        }

        if (filteredList.isEmpty()) {
            item(key = "chaturthi_empty_$year") {
                EmptyYearSectionCard(
                    emoji = "🌙",
                    message = stringResource(R.string.backpage_chaturthi_empty, year.toMarathiDigits())
                )
            }
        }

        itemsIndexed(remainingItems, key = { idx, item -> "chaturthi_${idx}_${item.date}" }) { index, item ->
            val isPast = parseMarathiDateToInt(item.date) < todayInt
            if (index == 3) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.marathi.vedcalendar.util.NativeAdCardView(
                        modifier = Modifier.fillMaxWidth(),
                        showMedia = true,
                        slotKey = "chaturthi_slot",
                        enabled = isVisible
                    )
                    ChaturthiCardView(
                        item = item,
                        year = year,
                        isUpcoming = false,
                        isPast = isPast
                    )
                }
            } else {
                ChaturthiCardView(
                    item = item,
                    year = year,
                    isUpcoming = false,
                    isPast = isPast
                )
            }
        }
    }
}

@Composable
private fun ChaturthiCardView(
    item: SankashtiTimingItem,
    year: Int,
    isUpcoming: Boolean,
    isPast: Boolean
) {
    val context = LocalContext.current
    val isAngarki = item.isAngarki || item.hinduMonth.contains("अंगारकी") || item.hinduMonth.contains("Angarki", ignoreCase = true)
    val isVinayak = !item.isSankashti
    val chaturthiShareTitle = stringResource(R.string.backpage_chaturthi_share_title)
    val chaturthiTemplate = stringResource(R.string.backpage_share_chaturthi_template)
    val timeLabel = if (item.isSankashti) {
        stringResource(R.string.backpage_moonrise_time_label)
    } else {
        stringResource(R.string.backpage_pooja_time_label)
    }

    val containerColor = when {
        isUpcoming -> Color(0xFFF3F6FC)
        isPast -> Color(0xFFF8FAFC)
        else -> Color.White
    }

    val borderColor = when {
        isUpcoming -> KalnirnayPrimaryBlue
        isPast -> Color(0xFFE2E8F0)
        else -> KalnirnayPrimaryBlue.copy(alpha = 0.5f)
    }

    val borderWidth = if (isUpcoming) 1.5.dp else 1.dp

    val badgeLabel = when {
        isAngarki -> stringResource(R.string.backpage_badge_mahaparva)
        isVinayak -> stringResource(R.string.backpage_badge_vinayak)
        else -> stringResource(R.string.backpage_filter_sankashti)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUpcoming) 5.dp else if (isPast) 1.dp else 3.dp),
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isPast) Modifier.alpha(0.48f) else Modifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // १. वरचा भाग: डावीकडे गणपती चिन्ह + चतुर्थी प्रकार आणि उजवीकडे Top-right बॅज व त्याखाली कॉम्पॅक्ट शेअर बटण
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFEFF6FF),
                                shape = CircleShape
                            )
                            .border(
                                width = 1.dp,
                                color = when {
                                    isPast -> Color(0xFFCBD5E1)
                                    isUpcoming -> KalnirnayPrimaryBlue
                                    else -> KalnirnayPrimaryBlue.copy(alpha = 0.65f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        GaneshaSymbol(modifier = Modifier.size(28.dp))
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.type,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPast) Color(0xFF64748B) else KalnirnayPrimaryBlue,
                            maxLines = 2,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = "${item.date} (${item.day}) • ${item.hinduMonth}",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = if (isUpcoming) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isUpcoming) Color(0xFF1E293B) else Color(0xFF64748B),
                            maxLines = 2
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = if (isPast) Color(0xFFF1F5F9) else KalnirnayPrimaryBlue,
                        border = if (isPast) BorderStroke(0.6.dp, Color(0xFFCBD5E1)) else null
                    ) {
                        Text(
                            text = badgeLabel,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPast) Color(0xFF94A3B8) else Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                        )
                    }

                    if (isPast) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(0.6.dp, Color(0xFFCBD5E1))
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_past_done_fem),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF))
                                .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    val shareText = safeFormat(
                                        chaturthiTemplate,
                                        item.type,
                                        item.date,
                                        item.day,
                                        item.hinduMonth,
                                        timeLabel,
                                        item.moonriseTime,
                                        year.toMarathiDigits()
                                    )
                                    safeShareText(context, shareText, chaturthiShareTitle)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(R.string.top_bar_share_desc),
                                tint = KalnirnayPrimaryBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // २. खालचा भाग: चंद्रोदय किंवा पूजा वेळ स्पष्ट व सुटसुटीत पट्टी (Timing Pill)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFEFF6FF),
                border = BorderStroke(
                    0.8.dp,
                    if (isPast) Color(0xFFE2E8F0) else KalnirnayPrimaryBlue.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (item.isSankashti) "🌙" else "☀️",
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = timeLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPast) Color(0xFF64748B) else KalnirnayPrimaryBlue
                        )
                    }

                    Text(
                        text = item.moonriseTime,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPast) Color(0xFF64748B) else KalnirnayPrimaryBlue
                    )
                }
            }
        }
    }
}

/**
 * नवीन 'एकादशी' विभाग (सर्व २४ एकादशी, आषाढी व कार्तिकी महाएकादशी)
 * आगामी एकादशी सर्वात वर हायलाइट करून दाखवणे व झालेल्या एकादशी ब्लर करणे
 */
@Composable
private fun EkadashiSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extrasVersion = PanchangExtrasDataSource.dataVersion
    val extras by produceState(
        initialValue = PanchangExtrasDataSource.getCachedExtrasForYear(year)
            ?: com.marathi.vedcalendar.data.datasource.PanchangExtrasFile(year),
        year,
        extrasVersion
    ) {
        value = PanchangExtrasDataSource.getExtrasForYearSuspend(context, year)
    }
    val ekadashis = remember(extras) { extras.ekadashiList ?: emptyList() }

    var selectedFilter by rememberSaveable { mutableStateOf(EkadashiFilter.ALL) }

    val filteredList = remember(selectedFilter, ekadashis) {
        when (selectedFilter) {
            EkadashiFilter.SHUKLA -> ekadashis.filter { it.paksha.contains("शुक्ल") || it.paksha.contains("Shukla", ignoreCase = true) }
            EkadashiFilter.KRISHNA -> ekadashis.filter { it.paksha.contains("कृष्ण") || it.paksha.contains("Krishna", ignoreCase = true) }
            EkadashiFilter.MAHA -> ekadashis.filter { it.isMahaEkadashi }
            EkadashiFilter.ALL -> ekadashis
        }
    }

    val todayCalendar = remember { Calendar.getInstance() }
    val todayInt = remember {
        todayCalendar.get(Calendar.YEAR) * 10000 +
        (todayCalendar.get(Calendar.MONTH) + 1) * 100 +
        todayCalendar.get(Calendar.DAY_OF_MONTH)
    }

    val upcomingEkadashi = remember(filteredList, todayInt) {
        filteredList.firstOrNull { parseMarathiDateToInt(it.date) >= todayInt }
    }
    val remainingEkadashis = remember(filteredList, upcomingEkadashi) {
        if (upcomingEkadashi != null) {
            filteredList.filter { it != upcomingEkadashi }
        } else {
            filteredList
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_ekadashi_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue,
                            lineHeight = 22.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KalnirnayPrimaryBlue
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_ekadashi_count_badge, ekadashis.size),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.backpage_ekadashi_subtitle),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        // फिल्टर चिप्स (सर्व, शुक्ल पक्ष, कृष्ण पक्ष, महाएकादशी)
        item {
            val filterOptions = listOf(
                EkadashiFilter.ALL to stringResource(R.string.backpage_filter_all_count, ekadashis.size),
                EkadashiFilter.SHUKLA to stringResource(R.string.backpage_filter_shukla_paksha),
                EkadashiFilter.KRISHNA to stringResource(R.string.backpage_filter_krishna_paksha),
                EkadashiFilter.MAHA to stringResource(R.string.backpage_filter_maha_ekadashi_count)
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(filterOptions) { (key, label) ->
                    val isSelected = selectedFilter == key
                    val bg = if (isSelected) KalnirnayPrimaryBlue else Color.White
                    val txtColor = if (isSelected) Color.White else Color(0xFF475569)
                    val borderColor = if (isSelected) KalnirnayPrimaryBlue else Color(0xFFE2E8F0)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                            .clickable { selectedFilter = key }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = txtColor
                        )
                    }
                }
            }
        }

        // १. सर्वात वर येणारी आगामी एकादशी (Upcoming Hero Card)
        if (upcomingEkadashi != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.backpage_ekadashi_upcoming_title),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )

                    EkadashiCardView(
                        item = upcomingEkadashi,
                        year = year,
                        isUpcoming = true,
                        isPast = false
                    )
                }
            }
        }

        // २. खाली इतर सर्व एकादशींची यादी (Remaining Items)
        if (remainingEkadashis.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.backpage_ekadashi_all_list, year.toMarathiDigits()),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                )
            }
        }

        if (filteredList.isEmpty()) {
            item(key = "ekadashi_empty_$year") {
                EmptyYearSectionCard(
                    emoji = "🚩",
                    message = stringResource(R.string.backpage_ekadashi_empty, year.toMarathiDigits())
                )
            }
        }

        itemsIndexed(remainingEkadashis, key = { idx, item -> "ekadashi_${idx}_${item.date}_${item.name}" }) { index, item ->
            val isPast = parseMarathiDateToInt(item.date) < todayInt
            if (index == 3) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    com.marathi.vedcalendar.util.NativeAdCardView(
                        modifier = Modifier.fillMaxWidth(),
                        showMedia = true,
                        slotKey = "ekadashi_slot",
                        enabled = isVisible
                    )
                    EkadashiCardView(
                        item = item,
                        year = year,
                        isUpcoming = false,
                        isPast = isPast
                    )
                }
            } else {
                EkadashiCardView(
                    item = item,
                    year = year,
                    isUpcoming = false,
                    isPast = isPast
                )
            }
        }

        if (selectedFilter == EkadashiFilter.MAHA) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp),
                    border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "🚩", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.backpage_maha_ekadashi_info_title),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.backpage_maha_ekadashi_info_desc),
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFF334155)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EkadashiCardView(
    item: EkadashiItem,
    year: Int,
    isUpcoming: Boolean,
    isPast: Boolean
) {
    val context = LocalContext.current
    val isMaha = item.isMahaEkadashi

    val containerColor = when {
        isUpcoming -> Color(0xFFF3F6FC)
        isPast -> Color(0xFFF8FAFC)
        else -> Color.White
    }

    val borderColor = when {
        isUpcoming -> KalnirnayPrimaryBlue
        isPast -> Color(0xFFE2E8F0)
        else -> KalnirnayPrimaryBlue.copy(alpha = 0.5f)
    }

    val borderWidth = if (isUpcoming) 1.5.dp else 1.dp

    val badgeLabel = if (isMaha) {
        stringResource(R.string.backpage_badge_maha_ekadashi)
    } else {
        item.paksha
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUpcoming) 5.dp else if (isPast) 1.dp else 3.dp),
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isPast) Modifier.alpha(0.48f) else Modifier)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFEFF6FF),
                                shape = CircleShape
                            )
                            .border(
                                width = 1.dp,
                                color = when {
                                    isPast -> Color(0xFFCBD5E1)
                                    isUpcoming -> KalnirnayPrimaryBlue
                                    else -> KalnirnayPrimaryBlue.copy(alpha = 0.65f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_ekadashi_flag),
                            contentDescription = stringResource(R.string.icon_ekadashi),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPast) Color(0xFF64748B) else KalnirnayPrimaryBlue,
                            maxLines = 2,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = "${item.date} (${item.day}) • ${item.hinduMonth}",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = if (isUpcoming) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isUpcoming) Color(0xFF1E293B) else Color(0xFF64748B),
                            maxLines = 2
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (badgeLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = if (isPast) Color(0xFFF1F5F9) else KalnirnayPrimaryBlue,
                            border = if (isPast) BorderStroke(0.6.dp, Color(0xFFCBD5E1)) else null
                        ) {
                            Text(
                                text = badgeLabel,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPast) Color(0xFF94A3B8) else Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                            )
                        }
                    }

                    if (isPast) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(0.6.dp, Color(0xFFCBD5E1))
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_past_done_fem),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    } else {
                        val ekadashiShareTitle = stringResource(R.string.backpage_ekadashi_share_title)
                        val ekadashiTemplate = stringResource(R.string.backpage_share_ekadashi_template)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF))
                                .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    val shareText = safeFormat(
                                        ekadashiTemplate,
                                        item.name,
                                        item.date,
                                        item.day,
                                        item.hinduMonth,
                                        item.significance,
                                        year.toMarathiDigits()
                                    )
                                    safeShareText(context, shareText, ekadashiShareTitle)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(R.string.top_bar_share_desc),
                                tint = KalnirnayPrimaryBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            if (item.significance.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFEFF6FF),
                    border = BorderStroke(
                        0.8.dp,
                        if (isPast) Color(0xFFE2E8F0) else KalnirnayPrimaryBlue.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.significance,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = if (isPast) Color(0xFF64748B) else Color(0xFF334155),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GovtHolidaysSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extrasVersion = PanchangExtrasDataSource.dataVersion
    val extras by produceState(
        initialValue = PanchangExtrasDataSource.getCachedExtrasForYear(year)
            ?: com.marathi.vedcalendar.data.datasource.PanchangExtrasFile(year),
        year,
        extrasVersion
    ) {
        value = PanchangExtrasDataSource.getExtrasForYearSuspend(context, year)
    }

    var photoSyncVersion by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        val synced = CalendarSyncManager(context).syncStatusPhotosOnly(force = false)
        if (synced) {
            photoSyncVersion++
        }
    }

    val todayInt = remember {
        val cal = Calendar.getInstance()
        cal.get(Calendar.YEAR) * 10000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)
    }

    // चालू वर्ष व तारखेनंतर येणारी सर्वात पहिली आगामी सुट्टी
    val upcomingHoliday = remember(extras, todayInt) {
        extras.govtHolidays.firstOrNull { parseMarathiDateToInt(it.date) >= todayInt }
    }
    val remainingHolidays = remember(extras, upcomingHoliday) {
        if (upcomingHoliday != null) extras.govtHolidays.filter { it != upcomingHoliday } else extras.govtHolidays
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_holidays_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue,
                            lineHeight = 22.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KalnirnayPrimaryBlue
                        ) {
                            Text(
                                text = stringResource(R.string.backpage_holidays_count_badge, extras.govtHolidays.size),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.backpage_holidays_subtitle),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        // १. पुढील आगामी शासकीय सुट्टी (Hero Card)
        if (upcomingHoliday != null) {
            item(key = "upcoming_holiday_${upcomingHoliday.date}") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    ) {
                        Text(text = "⭐", fontSize = 14.sp)
                        Text(
                            text = stringResource(R.string.backpage_holidays_upcoming_title),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue
                        )
                    }
                    HolidayCardView(
                        item = upcomingHoliday,
                        photoSyncVersion = photoSyncVersion,
                        isUpcoming = true,
                        isPast = false
                    )
                }
            }
        }

        if (extras.govtHolidays.isEmpty()) {
            item(key = "holidays_empty_$year") {
                EmptyYearSectionCard(
                    emoji = "🇮🇳",
                    message = stringResource(R.string.backpage_holidays_empty, year.toMarathiDigits())
                )
            }
        }

        // २. उर्वरित सर्व सुट्ट्यांची यादी
        if (remainingHolidays.isNotEmpty()) {
            if (upcomingHoliday != null) {
                item(key = "all_holidays_header") {
                    Text(
                        text = stringResource(R.string.backpage_holidays_all_list, year.toMarathiDigits()),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = VedPrimaryMaroon,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                    )
                }
            }

            itemsIndexed(remainingHolidays, key = { idx, h -> "holiday_${idx}_${h.date}_${h.name}" }) { index, item ->
                val isPast = parseMarathiDateToInt(item.date) < todayInt
                if (index == 4) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        com.marathi.vedcalendar.util.NativeAdCardView(
                            modifier = Modifier.fillMaxWidth(),
                            showMedia = true,
                            slotKey = "holiday_slot",
                            enabled = isVisible
                        )
                        HolidayCardView(
                            item = item,
                            photoSyncVersion = photoSyncVersion,
                            isUpcoming = false,
                            isPast = isPast
                        )
                    }
                } else {
                    HolidayCardView(
                        item = item,
                        photoSyncVersion = photoSyncVersion,
                        isUpcoming = false,
                        isPast = isPast
                    )
                }
            }
        }
    }
}

internal fun extractHolidayInitialBadge(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "★"

    var startIdx = 0
    while (startIdx < trimmed.length && !trimmed[startIdx].isLetter()) {
        startIdx++
    }
    if (startIdx >= trimmed.length) return trimmed.take(1)

    val firstChar = trimmed[startIdx]
    if (firstChar.code !in 0x0900..0x097F) {
        return firstChar.uppercaseChar().toString()
    }

    val sb = StringBuilder()
    var i = startIdx
    sb.append(trimmed[i])
    i++

    while (i < trimmed.length) {
        val ch = trimmed[i]
        val code = ch.code
        if (code == 0x094D) {
            if (i + 1 < trimmed.length && (trimmed[i + 1].code in 0x0915..0x0939 || trimmed[i + 1].code in 0x0958..0x095F)) {
                sb.append(ch)
                sb.append(trimmed[i + 1])
                i += 2
                continue
            } else {
                break
            }
        } else if (
            code in 0x0901..0x0903 ||
            code == 0x093C ||
            code in 0x093A..0x094C ||
            code in 0x094E..0x094F ||
            code in 0x0955..0x0957 ||
            code in 0x0962..0x0963
        ) {
            sb.append(ch)
            i++
        } else {
            break
        }
    }
    return sb.toString()
}

@Composable
private fun HolidayCardView(
    item: GovtHolidayItem,
    photoSyncVersion: Int,
    isUpcoming: Boolean,
    isPast: Boolean
) {
    val context = LocalContext.current

    val isoDate = remember(item.date) {
        val dateInt = parseMarathiDateToInt(item.date)
        if (dateInt > 0) {
            String.format(Locale.US, "%04d-%02d-%02d", dateInt / 10000, (dateInt / 100) % 100, dateInt % 100)
        } else {
            ""
        }
    }

    val photoBitmap by produceState<Bitmap?>(initialValue = null, key1 = item.name, key2 = isoDate, key3 = photoSyncVersion) {
        withContext(Dispatchers.IO) {
            value = StatusPhotoRepository.getPortraitForHoliday(context, isoDate, item.name)
        }
    }

    val containerColor = when {
        isUpcoming -> Color(0xFFF3F6FC)
        isPast -> Color(0xFFF8FAFC)
        else -> Color.White
    }

    val borderColor = when {
        isUpcoming -> KalnirnayPrimaryBlue
        isPast -> Color(0xFFE2E8F0)
        else -> KalnirnayPrimaryBlue.copy(alpha = 0.5f)
    }

    val borderWidth = if (isUpcoming) 1.5.dp else 1.dp

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUpcoming) 5.dp else if (isPast) 1.dp else 3.dp),
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isPast) Modifier.alpha(0.48f) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // डावीकडे गोल ४२dp स्टेटस फोटो अवतार किंवा अक्षर बॅज + नाव आणि तारीख
            Row(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            color = if (isPast) Color(0xFFF1F5F9) else Color(0xFFEFF6FF),
                            shape = CircleShape
                        )
                        .border(
                            width = if (photoBitmap != null) 1.5.dp else 1.dp,
                            color = when {
                                isPast -> Color(0xFFCBD5E1)
                                photoBitmap != null || isUpcoming -> KalnirnayPrimaryBlue
                                else -> KalnirnayPrimaryBlue.copy(alpha = 0.65f)
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap!!.asImageBitmap(),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        val initialText = remember(item.name) { extractHolidayInitialBadge(item.name) }
                        Text(
                            text = initialText,
                            fontSize = if (initialText.length <= 3) 15.sp else 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            color = if (isPast) Color(0xFF94A3B8) else KalnirnayPrimaryBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPast) Color(0xFF64748B) else KalnirnayPrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${item.date} (${item.day})",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (isUpcoming) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isUpcoming) Color(0xFF1E293B) else Color(0xFF64748B)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // उजवीकडे: Top-right ला सुट्टी प्रकार बॅज आणि त्याखाली कॉम्पॅक्ट शेअर आयकॉन (किंवा Past वर Passed बॅज)
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = if (isPast) Color(0xFFF1F5F9) else KalnirnayPrimaryBlue,
                    border = if (isPast) BorderStroke(0.6.dp, Color(0xFFCBD5E1)) else null
                ) {
                    Text(
                        text = item.type,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPast) Color(0xFF94A3B8) else Color.White,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                    )
                }

                if (isPast) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(0.6.dp, Color(0xFFCBD5E1))
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_past_done_fem),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        )
                    }
                } else {
                    val holidayShareTitle = stringResource(R.string.backpage_holiday_share_title)
                    val holidayShareTemplate = stringResource(R.string.backpage_share_holiday_template)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEFF6FF))
                            .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.45f), CircleShape)
                            .clickable {
                                val shareText = safeFormat(holidayShareTemplate, item.name, item.type, item.date, item.day)
                                safeShareText(context, shareText, holidayShareTitle)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.top_bar_share_desc),
                            tint = KalnirnayPrimaryBlue,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * थेट सराफा बाजार दर विभाग (Gold & Silver Live Section)
 */
@Composable
private fun GoldSilverSection(isVisible: Boolean = true) {
    val context = LocalContext.current
    val activeLang = com.marathi.vedcalendar.util.LanguageManager.currentLangState
    val defaultCity = stringResource(R.string.gold_silver_default_city)
    var selectedCity by remember(defaultCity) { mutableStateOf(defaultCity) }
    var rates by remember(selectedCity, activeLang) { mutableStateOf(GoldSilverRateDataSource.getRates(context, selectedCity)) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(selectedCity, activeLang) {
        if (!GoldSilverRateDataSource.hasValidCache(context)) {
            isLoading = true
        }
        try {
            rates = GoldSilverRateDataSource.fetchLatestRates(context, selectedCity)
        } finally {
            isLoading = false
        }
    }

    // Live blinking dot transition - फक्त टॅब दृश्यमान असतानाच चालवा
    val alphaAnim = if (isVisible) {
        val infiniteTransition = rememberInfiniteTransition(label = "gold_live_pulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(650, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "gold_pulse_alpha"
        ).value
    } else {
        1f
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // १. हेडर कार्ड: थेट सराफा दर व शहरे
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = stringResource(R.string.gold_silver_live_section_title),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue,
                            lineHeight = 22.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        )

                        // LIVE Blinking Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(0.8.dp, Color(0xFFFCA5A5))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFDC2626).copy(alpha = alphaAnim))
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.gold_silver_live_badge),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFDC2626),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.gold_silver_update_label, rates.lastUpdated),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val cities = listOf(
                        stringResource(R.string.gold_city_mumbai_pune),
                        stringResource(R.string.gold_city_nagpur),
                        stringResource(R.string.gold_city_nashik),
                        stringResource(R.string.gold_city_kolhapur)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(cities) { city ->
                            val isSelected = selectedCity == city
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) KalnirnayPrimaryBlue else Color.White)
                                    .border(
                                        1.dp,
                                        if (isSelected) KalnirnayPrimaryBlue else KalnirnayPrimaryBlue.copy(alpha = 0.4f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedCity = city }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = city,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else KalnirnayPrimaryBlue
                                )
                            }
                        }
                    }

                    if (isLoading) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = KalnirnayPrimaryBlue,
                            trackColor = Color(0xFFDBEAFE)
                        )
                    }
                }
            }
        }

        // २. सोने दर कार्ड
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "✨", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.gold_card_header),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = Color(0xFFECFDF5),
                            border = BorderStroke(0.8.dp, Color(0xFFA7F3D0))
                        ) {
                            Text(
                                text = stringResource(R.string.gold_silver_today_badge, rates.goldChange),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GoldPurityRow(
                        title = stringResource(R.string.gold_rate_24k_title),
                        subtitle = stringResource(R.string.gold_rate_24k_sub),
                        rate = stringResource(R.string.gold_rate_value_format, rates.gold24k),
                        highlight = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GoldPurityRow(
                        title = stringResource(R.string.gold_rate_22k_title),
                        subtitle = stringResource(R.string.gold_rate_22k_sub),
                        rate = stringResource(R.string.gold_rate_value_format, rates.gold22k),
                        highlight = false
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GoldPurityRow(
                        title = stringResource(R.string.gold_rate_18k_title),
                        subtitle = stringResource(R.string.gold_rate_18k_sub),
                        rate = stringResource(R.string.gold_rate_value_format, rates.gold18k),
                        highlight = false
                    )
                }
            }
        }

        // ३. चांदी दर कार्ड
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚪", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.silver_card_header_backpage),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(0.8.dp, Color(0xFFFECACA))
                        ) {
                            Text(
                                text = stringResource(R.string.gold_silver_today_badge, rates.silverChange),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GoldPurityRow(
                        title = stringResource(R.string.silver_rate_1kg_title),
                        subtitle = stringResource(R.string.silver_rate_1kg_sub),
                        rate = stringResource(R.string.gold_rate_value_format, rates.silver1kg),
                        highlight = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GoldPurityRow(
                        title = stringResource(R.string.silver_rate_10g_title),
                        subtitle = stringResource(R.string.silver_rate_10g_sub),
                        rate = stringResource(R.string.gold_rate_value_format, rates.silver10g),
                        highlight = false
                    )
                }
            }
        }

        // ४. Native Ad
        item {
            com.marathi.vedcalendar.util.NativeAdCardView(
                modifier = Modifier.fillMaxWidth(),
                showMedia = true,
                slotKey = "gold_silver_slot",
                enabled = isVisible
            )
        }

        // ५. माहिती व शेअर बटन
        item {
            val shareTitle = stringResource(R.string.gold_silver_share_title)
            val shareTemplate = stringResource(
                R.string.gold_silver_share_template,
                rates.city,
                rates.gold24k,
                rates.gold22k,
                rates.gold18k,
                rates.silver1kg,
                rates.silver10g,
                rates.lastUpdated
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "ℹ️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.gold_silver_info_header),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.gold_silver_info_desc),
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareTemplate)
                            }
                            context.startActivity(Intent.createChooser(intent, shareTitle))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.gold_silver_share_btn_text),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoldPurityRow(
    title: String,
    subtitle: String,
    rate: String,
    highlight: Boolean,
    accentColor: Color = KalnirnayPrimaryBlue
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (highlight) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
        border = BorderStroke(
            0.8.dp,
            if (highlight) KalnirnayPrimaryBlue.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
            Text(
                text = rate,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
        }
    }
}

/**
 * संपूर्ण आरती संग्रह विभाग (Aarti Sangrah Section - Option 1)
 */
@Composable
private fun AartiSangrahSection(isVisible: Boolean = true) {
    val context = LocalContext.current
    val allCat = stringResource(R.string.aarti_category_all)
    var selectedCategory by rememberSaveable(allCat) { mutableStateOf(allCat) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedAartiForReading by remember { mutableStateOf<AartiItem?>(null) }

    val activeLang = com.marathi.vedcalendar.util.LanguageManager.currentLangState
    val allAartis = remember(activeLang) { AartiDataSource.getAartis(context) }
    val categories = remember(activeLang) { AartiDataSource.getCategories(context) }
    val filteredAartis = remember(allAartis, selectedCategory, searchQuery, allCat) {
        allAartis.filter { item ->
            val matchesCategory = if (selectedCategory == allCat || selectedCategory == "सर्व") true else item.category == selectedCategory
            val matchesQuery = if (searchQuery.isBlank()) true else {
                item.title.contains(searchQuery, ignoreCase = true) ||
                        item.deity.contains(searchQuery, ignoreCase = true) ||
                        item.lyrics.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesQuery
        }
    }

    // Reader Dialog
    selectedAartiForReading?.let { aarti ->
        AartiReaderDialog(
            aarti = aarti,
            onDismiss = { selectedAartiForReading = null }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // १. हेडर कार्ड
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F6FC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = stringResource(R.string.aarti_section_title),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue,
                            lineHeight = 22.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KalnirnayPrimaryBlue
                        ) {
                            Text(
                                text = stringResource(R.string.aarti_count_badge, filteredAartis.size),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.aarti_section_subtitle),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        // २. शोध बार (Search Bar)
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.aarti_search_hint),
                        fontSize = 12.5.sp,
                        color = Color(0xFF94A3B8)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = KalnirnayPrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.notes_btn_delete),
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = KalnirnayPrimaryBlue,
                    unfocusedBorderColor = KalnirnayPrimaryBlue.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ३. कॅटेगरी फिल्टर चिप्स (Category Chips)
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    val bg = if (isSelected) KalnirnayPrimaryBlue else Color.White
                    val txtColor = if (isSelected) Color.White else KalnirnayPrimaryBlue
                    val borderColor = if (isSelected) KalnirnayPrimaryBlue else KalnirnayPrimaryBlue.copy(alpha = 0.4f)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = txtColor
                        )
                    }
                }
            }
        }

        // ४. आरत्यांची यादी (List of Aartis)
        if (filteredAartis.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🔍", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.aarti_empty_search),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayPrimaryBlue
                        )
                        Text(
                            text = stringResource(R.string.aarti_empty_desc),
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        } else {
            itemsIndexed(filteredAartis, key = { idx, aarti -> "aarti_${idx}_${aarti.id.ifBlank { aarti.title }}" }) { index, aarti ->
                val aartiShareTemplate = stringResource(R.string.aarti_share_template, aarti.title, aarti.lyrics)
                val aartiShareChooser = stringResource(R.string.aarti_share_chooser_title, aarti.title)

                val cardContent: @Composable () -> Unit = {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = BorderStroke(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAartiForReading = aarti }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .align(Alignment.CenterVertically),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(Color(0xFFEFF6FF), CircleShape)
                                        .border(1.dp, KalnirnayPrimaryBlue.copy(alpha = 0.65f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = aarti.emoji, fontSize = 20.sp)
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = aarti.title,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = KalnirnayPrimaryBlue
                                    )

                                    Spacer(modifier = Modifier.height(3.dp))

                                    Text(
                                        text = aarti.firstLine,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = Color(0xFF64748B),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = KalnirnayPrimaryBlue
                                ) {
                                    Text(
                                        text = aarti.category,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEFF6FF))
                                        .border(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.45f), CircleShape)
                                        .clickable {
                                            safeShareText(context, aartiShareTemplate, aartiShareChooser)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = stringResource(R.string.aarti_btn_share),
                                        tint = KalnirnayPrimaryBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (index == 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        com.marathi.vedcalendar.util.NativeAdCardView(
                            modifier = Modifier.fillMaxWidth(),
                            showMedia = true,
                            slotKey = "aarti_slot",
                            enabled = isVisible
                        )
                        cardContent()
                    }
                } else {
                    cardContent()
                }
            }
        }
    }
}

/**
 * आरती वाचन व स्तोत्र पठण डायलॉग (Font scale controls + Share)
 */
@Composable
private fun AartiReaderDialog(
    aarti: AartiItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var fontSizeSp by remember { mutableFloatStateOf(16f) }
    val scrollState = rememberScrollState()

    com.marathi.vedcalendar.util.ProvideLocalizedContext {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, KalnirnayPrimaryBlue.copy(alpha = 0.65f)),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // डायलॉग टॉप बार
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(KalnirnayPrimaryBlue, KalnirnayDarkBlue)
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = aarti.emoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = aarti.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.aarti_deity_format, aarti.deity),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Font size controls (+ / -)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(36.dp)
                                .clickable {
                                    if (fontSizeSp > 13f) fontSizeSp -= 1.5f
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "A-",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(36.dp)
                                .clickable {
                                    if (fontSizeSp < 24f) fontSizeSp += 1.5f
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "A+",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        val aartiDialogShareTemplate = stringResource(R.string.aarti_share_template, aarti.title, aarti.lyrics)
                        val aartiDialogShareChooser = stringResource(R.string.aarti_share_chooser_title, aarti.title)

                        // Share
                        IconButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, aartiDialogShareTemplate)
                                }
                                context.startActivity(Intent.createChooser(intent, aartiDialogShareChooser))
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = stringResource(R.string.aarti_btn_share),
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Close Button
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.aarti_dialog_close),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // आरतीचे शब्द (Lyrics)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.aarti_ganesh_namah),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = aarti.lyrics,
                        fontSize = fontSizeSp.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = (fontSizeSp * 1.55f).sp,
                        color = Color(0xFF1E293B),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
    }
}

@Composable
private fun EmptyYearSectionCard(
    emoji: String,
    message: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = emoji, fontSize = 32.sp)
            Text(
                text = message,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF475569),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

internal fun safeFormat(template: String, vararg args: Any?): String {
    return try {
        String.format(Locale.getDefault(), template, *args)
    } catch (e: Exception) {
        com.marathi.vedcalendar.util.CrashReporter.recordNonFatal(e, "BackPage safeFormat failed")
        args.filterNotNull().joinToString(" • ")
    }
}

private fun safeShareText(context: android.content.Context, text: String, chooserTitle: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }.onFailure { err ->
        com.marathi.vedcalendar.util.CrashReporter.recordNonFatal(err, "BackPage share failed")
    }
}

