package com.marathi.vedcalendar.ui.backpage

import android.content.Intent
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.marathi.vedcalendar.data.datasource.ChaturmasNotice
import com.marathi.vedcalendar.data.datasource.EkadashiItem
import com.marathi.vedcalendar.data.datasource.GovtHolidayItem
import com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource
import com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource
import com.marathi.vedcalendar.data.datasource.RashiDetail
import com.marathi.vedcalendar.data.datasource.SankashtiTimingItem
import com.marathi.vedcalendar.data.datasource.VivahMuhurtaItem
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.theme.*
import kotlinx.coroutines.launch

enum class BackPageSection {
    RASHI_BHAVISHYA,
    VIVAH_MUHURTA,
    CHATURTHI,
    EKADASHI,
    GOVT_HOLIDAYS;

    @Composable
    fun getLabel(): String {
        return when (this) {
            RASHI_BHAVISHYA -> stringResource(R.string.backpage_tab_rashibhavishya)
            VIVAH_MUHURTA -> stringResource(R.string.backpage_tab_muhurta)
            CHATURTHI -> stringResource(R.string.backpage_tab_chaturthi)
            EKADASHI -> stringResource(R.string.backpage_tab_ekadashi)
            GOVT_HOLIDAYS -> stringResource(R.string.backpage_tab_holidays)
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
    val availableYears = remember { RashiBhavishyaDataSource.getAvailableYears(context) }
    val sections = remember { BackPageSection.entries }
    val pagerState = rememberPagerState(initialPage = 0) { sections.size }
    val coroutineScope = rememberCoroutineScope()
    var selectedYear by remember(currentYear, availableYears) {
        val initial = if (currentYear in availableYears) currentYear else (availableYears.lastOrNull() ?: 2026)
        mutableIntStateOf(initial)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VedScreenBg)
    ) {
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = Color.White,
            contentColor = VedPrimaryMaroon,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                if (pagerState.currentPage < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                        color = VedPrimaryMaroon,
                        height = 3.dp
                    )
                }
            }
        ) {
            sections.forEachIndexed { index, section ->
                val isSelected = pagerState.currentPage == index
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

        // वर्ष निवड बार (उपलब्ध सर्व वर्षांचे डायनॅमिक स्विच पर्याय उदा. २०२६ / २०२७ / २०२८)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "वर्ष निवडा:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

        HorizontalPager(
            state = pagerState,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) { page ->
            val isPageVisible = pagerState.currentPage == page
            when (sections[page]) {
                BackPageSection.RASHI_BHAVISHYA -> RashiBhavishyaSection(monthName = currentMonthName, year = selectedYear, isVisible = isPageVisible)
                BackPageSection.VIVAH_MUHURTA -> VivahMuhurtaSection(year = selectedYear, isVisible = isPageVisible)
                BackPageSection.CHATURTHI -> ChaturthiTimingsSection(year = selectedYear, isVisible = isPageVisible)
                BackPageSection.EKADASHI -> EkadashiSection(year = selectedYear, isVisible = isPageVisible)
                BackPageSection.GOVT_HOLIDAYS -> GovtHolidaysSection(year = selectedYear, isVisible = isPageVisible)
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
private fun RashiBhavishyaSection(monthName: String, year: Int = 2026, isVisible: Boolean = true) {
    val defaultMonth = stringResource(R.string.month_november_default)
    var selectedMonth by remember(monthName, defaultMonth) {
        val clean = RashiBhavishyaDataSource.allMonths.firstOrNull { monthName.contains(it) } ?: defaultMonth
        mutableStateOf(clean)
    }

    val context = LocalContext.current
    val rashis = remember(selectedMonth, year) {
        RashiBhavishyaDataSource.getRashiBhavishya(context, selectedMonth, year)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_rashi_header, year.toMarathiDigits()),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VedMonthYellow,
                            border = BorderStroke(0.8.dp, VedAccentGold)
                        ) {
                            Text(
                                text = "$selectedMonth ${year.toMarathiDigits()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = VedPrimaryDark,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(RashiBhavishyaDataSource.allMonths) { mName ->
                            val isSelected = (mName == selectedMonth)
                            val bg = if (isSelected) VedPrimaryMaroon else Color(0xFFF1F5F9)
                            val txtColor = if (isSelected) Color.White else Color(0xFF334155)

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(
                                        width = 0.8.dp,
                                        color = if (isSelected) VedPrimaryMaroon else Color(0xFFCBD5E1),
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

        itemsIndexed(rashis) { index, rashi ->
            if (index == 2) {
                com.marathi.vedcalendar.util.NativeAdCardView(
                    modifier = Modifier.fillMaxWidth(),
                    slotKey = "rashi_slot",
                    enabled = isVisible
                )
            }
            RashiDetailCard(rashi = rashi, selectedMonth = selectedMonth, year = year)
        }
    }
}

@Composable
private fun RashiDetailCard(rashi: RashiDetail, selectedMonth: String, year: Int) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(KalnirnayPrimaryBlue, VedPrimaryDark)
                                ),
                                shape = CircleShape
                            )
                            .border(1.5.dp, VedAccentGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rashi.symbol,
                            fontSize = 22.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${rashi.nameMarathi} (${rashi.nameEnglish})",
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = VedPrimaryMaroon
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFEFF6FF),
                                border = BorderStroke(0.6.dp, Color(0xFFBFDBFE))
                            ) {
                                Text(
                                    text = rashi.rashiSymbolName,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KalnirnayVibrantBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.backpage_rashi_swami_tatva, rashi.swami, rashi.tatva),
                            fontSize = 11.5.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                val shareChooserTitle = stringResource(R.string.backpage_rashi_share_title)
                val shareTemplate = stringResource(R.string.backpage_share_rashi_template)
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.size(34.dp)
                ) {
                    IconButton(
                        onClick = {
                            val shareText = String.format(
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
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, shareChooserTitle))
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.top_bar_share_desc),
                            tint = VedPrimaryMaroon,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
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
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(0.8.dp, Color(0xFFFDE68A)),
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
                            color = Color(0xFFB45309)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = rashi.shubhAnk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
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
                            color = Color(0xFF475569)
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
private fun VivahMuhurtaSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extras = remember(year) { PanchangExtrasDataSource.getExtrasForYear(context, year) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, Color(0xFFFED7AA)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                color = Color(0xFFFEF3C7),
                                shape = CircleShape
                            )
                            .border(1.5.dp, Color(0xFFF59E0B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_vivah_kalash),
                            contentDescription = stringResource(R.string.backpage_tab_muhurta),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.backpage_muhurta_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                        Text(
                            text = stringResource(R.string.backpage_muhurta_subtitle),
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFEDD5),
                        border = BorderStroke(0.8.dp, Color(0xFFFDBA74))
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_muhurta_months_count, extras.vivahMuhurtas.size),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2410C),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        itemsIndexed(extras.vivahMuhurtas) { index, muhurta ->
            if (index == 2) {
                com.marathi.vedcalendar.util.NativeAdCardView(
                    modifier = Modifier.fillMaxWidth(),
                    slotKey = "vivah_slot",
                    enabled = isVisible
                )
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_vivah_kalash),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = muhurta.month,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = VedPrimaryMaroon
                            )
                        }
                        val muhurtaShareTitle = stringResource(R.string.backpage_muhurta_share_title)
                        val muhurtaTemplate = stringResource(R.string.backpage_share_muhurta_template)
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.size(32.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val text = String.format(
                                        muhurtaTemplate,
                                        muhurta.month,
                                        muhurta.datesDisplay,
                                        muhurta.shubhTime,
                                        muhurta.nakshatras,
                                        muhurta.hinduMonth,
                                        year.toMarathiDigits()
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, text)
                                    }
                                    context.startActivity(Intent.createChooser(intent, muhurtaShareTitle))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.top_bar_share_desc),
                                    tint = VedPrimaryMaroon,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = muhurta.hinduMonth,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(0.8.dp, Color(0xFFFDE68A)),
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
                                color = Color(0xFFB45309)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = muhurta.datesDisplay,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = VedPrimaryRed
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

private enum class ChaturthiFilter { ALL, SANKASHTI, VINAYAK }
private enum class EkadashiFilter { ALL, SHUKLA, KRISHNA, MAHA }

/**
 * चतुर्थी विभाग (संकष्टी, अंगारकी व विनायक चतुर्थी)
 * गणपती चिन्ह + चंद्रोदय वेळेसमोर लहान चंद्र चिन्ह
 */
@Composable
private fun ChaturthiTimingsSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extras = remember(year) { PanchangExtrasDataSource.getExtrasForYear(context, year) }

    val sankashtiCount = remember(extras) { extras.sankashtiTimings.count { it.isSankashti } }
    val angarkiCount = remember(extras) { extras.sankashtiTimings.count { it.isAngarki } }
    val vinayakCount = remember(extras) { extras.sankashtiTimings.count { !it.isSankashti } }

    var selectedFilter by remember { mutableStateOf(ChaturthiFilter.ALL) }

    val filteredList = remember(selectedFilter, extras) {
        when (selectedFilter) {
            ChaturthiFilter.SANKASHTI -> extras.sankashtiTimings.filter { it.isSankashti }
            ChaturthiFilter.VINAYAK -> extras.sankashtiTimings.filter { !it.isSankashti }
            ChaturthiFilter.ALL -> extras.sankashtiTimings
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                color = Color.White,
                                shape = CircleShape
                            )
                            .border(1.5.dp, Color(0xFFFDBA74), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        GaneshaSymbol(modifier = Modifier.size(32.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.backpage_chaturthi_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                        Text(
                            text = stringResource(R.string.backpage_chaturthi_subtitle),
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    // संकष्टी संख्येचा फिक्स बॅज
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFDBEAFE),
                        border = BorderStroke(0.8.dp, Color(0xFF93C5FD))
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_sankashti_count_badge, sankashtiCount),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E40AF),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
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
                    val bg = if (isSelected) VedPrimaryMaroon else Color.White
                    val txtColor = if (isSelected) Color.White else Color(0xFF475569)
                    val borderColor = if (isSelected) VedPrimaryMaroon else Color(0xFFE2E8F0)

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

        itemsIndexed(filteredList) { index, item ->
            if (index == 3) {
                com.marathi.vedcalendar.util.NativeAdCardView(
                    modifier = Modifier.fillMaxWidth(),
                    slotKey = "chaturthi_slot",
                    enabled = isVisible
                )
            }
            val isAngarki = item.isAngarki || item.hinduMonth.contains("अंगारकी")
            val isVinayak = !item.isSankashti
            val chaturthiShareTitle = stringResource(R.string.backpage_chaturthi_share_title)
            val chaturthiTemplate = stringResource(R.string.backpage_share_chaturthi_template)
            val timeLabel = if (item.isSankashti) {
                stringResource(R.string.backpage_moonrise_time_label)
            } else {
                stringResource(R.string.backpage_pooja_time_label)
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isAngarki) Color(0xFFFFFBEB) else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, if (isAngarki) Color(0xFFFDE68A) else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(15.dp)
                ) {
                    // १. वरचा भाग: डावीकडे गणपती चिन्ह + चतुर्थी प्रकार आणि उजवीकडे बॅज व शेअर बटण
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // गणपती चिन्ह (Ganesha Icon Badge)
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(
                                        color = if (isAngarki) Color(0xFFFEF3C7) else if (isVinayak) Color(0xFFFFF7ED) else Color(0xFFEFF6FF),
                                        shape = CircleShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isAngarki) Color(0xFFF59E0B) else if (isVinayak) Color(0xFFFDBA74) else Color(0xFFBFDBFE),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                GaneshaSymbol(
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = item.type,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAngarki) VedPrimaryRed else if (isVinayak) Color(0xFFC2410C) else KalnirnayDarkBlue,
                                        maxLines = 2,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )

                                    if (isAngarki) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFDC2626)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.backpage_badge_mahaparva),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else if (isVinayak) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFF97316)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.backpage_badge_vinayak),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "${item.date} (${item.day}) • ${item.hinduMonth}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    maxLines = 2,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // शेअर बटण
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.size(32.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val shareText = String.format(
                                        chaturthiTemplate,
                                        item.type,
                                        item.date,
                                        item.day,
                                        item.hinduMonth,
                                        timeLabel,
                                        item.moonriseTime,
                                        year.toMarathiDigits()
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, chaturthiShareTitle))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.top_bar_share_desc),
                                    tint = if (isAngarki) Color(0xFFDC2626) else if (isVinayak) Color(0xFFEA580C) else KalnirnayPrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // २. खालचा भाग: चंद्रोदय किंवा पूजा वेळ स्पष्ट व सुटसुटीत पट्टी (Timing Pill)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isAngarki) Color(0xFFFEE2E2) else if (isVinayak) Color(0xFFFFF7ED) else Color(0xFFEFF6FF),
                        border = BorderStroke(
                            0.8.dp,
                            if (isAngarki) Color(0xFFFECACA) else if (isVinayak) Color(0xFFFED7AA) else Color(0xFFBFDBFE)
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
                                    color = if (isAngarki) Color(0xFF991B1B) else if (isVinayak) Color(0xFF9A3412) else Color(0xFF1E40AF)
                                )
                            }

                            Text(
                                text = item.moonriseTime,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isAngarki) VedPrimaryRed else if (isVinayak) Color(0xFFC2410C) else KalnirnayDarkBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * नवीन 'एकादशी' विभाग (सर्व २४ एकादशी, आषाढी व कार्तिकी महाएकादशी)
 */
@Composable
private fun EkadashiSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extras = remember(year) { PanchangExtrasDataSource.getExtrasForYear(context, year) }
    val ekadashis = remember(extras) { extras.ekadashiList ?: emptyList() }

    var selectedFilter by remember { mutableStateOf(EkadashiFilter.ALL) }

    val filteredList = remember(selectedFilter, ekadashis) {
        when (selectedFilter) {
            EkadashiFilter.SHUKLA -> ekadashis.filter { it.paksha.contains("शुक्ल") }
            EkadashiFilter.KRISHNA -> ekadashis.filter { it.paksha.contains("कृष्ण") }
            EkadashiFilter.MAHA -> ekadashis.filter { it.isMahaEkadashi }
            EkadashiFilter.ALL -> ekadashis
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
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFEA580C), Color(0xFFC2410C))
                                ),
                                shape = CircleShape
                            )
                            .border(1.5.dp, VedAccentGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🚩", fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.backpage_ekadashi_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9A3412)
                        )
                        Text(
                            text = stringResource(R.string.backpage_ekadashi_subtitle),
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(0.8.dp, Color(0xFFFDE68A))
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_ekadashi_count_badge, ekadashis.size),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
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
                    val bg = if (isSelected) Color(0xFFEA580C) else Color.White
                    val txtColor = if (isSelected) Color.White else Color(0xFF475569)
                    val borderColor = if (isSelected) Color(0xFFEA580C) else Color(0xFFE2E8F0)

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

        itemsIndexed(filteredList) { index, item ->
            if (index == 3) {
                com.marathi.vedcalendar.util.NativeAdCardView(
                    modifier = Modifier.fillMaxWidth(),
                    slotKey = "ekadashi_slot",
                    enabled = isVisible
                )
            }
            val isMaha = item.isMahaEkadashi
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isMaha) Color(0xFFFFF7ED) else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, if (isMaha) Color(0xFFFED7AA) else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        color = if (isMaha) Color(0xFFFFEDD5) else Color(0xFFFFFBEB),
                                        shape = CircleShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isMaha) Color(0xFFF97316) else Color(0xFFFDE68A),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_ekadashi_flag),
                                    contentDescription = "एकादशी",
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = item.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMaha) Color(0xFFC2410C) else KalnirnayDarkBlue,
                                        maxLines = 2,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isMaha) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFDC2626)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.backpage_badge_maha_ekadashi),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "${item.date} (${item.day}) • ${item.hinduMonth}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    maxLines = 2,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        val ekadashiShareTitle = stringResource(R.string.backpage_ekadashi_share_title)
                        val ekadashiTemplate = stringResource(R.string.backpage_share_ekadashi_template)
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.size(32.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val shareText = String.format(
                                        ekadashiTemplate,
                                        item.name,
                                        item.date,
                                        item.day,
                                        item.hinduMonth,
                                        item.significance,
                                        year.toMarathiDigits()
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, ekadashiShareTitle))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.top_bar_share_desc),
                                    tint = if (isMaha) Color(0xFFEA580C) else Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (item.significance.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isMaha) Color(0xFFFFEDD5) else Color(0xFFF8FAFC),
                            border = BorderStroke(0.8.dp, if (isMaha) Color(0xFFFED7AA) else Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.significance,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = if (isMaha) Color(0xFF9A3412) else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedFilter == EkadashiFilter.MAHA) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp),
                    border = BorderStroke(1.dp, Color(0xFFFED7AA)),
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
                                color = Color(0xFF9A3412)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.backpage_maha_ekadashi_info_desc),
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFF78350F)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GovtHolidaysSection(year: Int = 2026, isVisible: Boolean = true) {
    val context = LocalContext.current
    val extras = remember(year) { PanchangExtrasDataSource.getExtrasForYear(context, year) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(KalnirnayPrimaryBlue, VedPrimaryDark)
                                ),
                                shape = CircleShape
                            )
                            .border(1.5.dp, VedAccentGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🇮🇳", fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.backpage_holidays_header, year.toMarathiDigits()),
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                        Text(
                            text = stringResource(R.string.backpage_holidays_subtitle),
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(0.8.dp, Color(0xFF86EFAC))
                    ) {
                        Text(
                            text = stringResource(R.string.backpage_holidays_count_badge, extras.govtHolidays.size),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        itemsIndexed(extras.govtHolidays) { index, item ->
            if (index == 4) {
                com.marathi.vedcalendar.util.NativeAdCardView(
                    modifier = Modifier.fillMaxWidth(),
                    slotKey = "holiday_slot",
                    enabled = isVisible
                )
            }
            val nationalLabel = stringResource(R.string.backpage_holiday_national)
            val isNational = item.type == "राष्ट्रीय सुट्टी" || item.type == nationalLabel
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNational) Color(0xFF15803D) else VedDateSundayRed
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${item.date} (${item.day})",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isNational) Color(0xFFDCFCE7) else VedPrimaryRed.copy(alpha = 0.1f),
                        border = BorderStroke(0.6.dp, if (isNational) Color(0xFF86EFAC) else VedPrimaryRed.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = item.type,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNational) Color(0xFF15803D) else VedDateSundayRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

