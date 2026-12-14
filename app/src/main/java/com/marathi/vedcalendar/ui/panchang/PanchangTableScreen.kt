package com.marathi.vedcalendar.ui.panchang

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon

private val TableHeaderBg = Color(0xFF6B1D2F)
private val AltRowBg = Color(0xFFF8FAFC)
private val SundayBg = Color(0xFFFFF1F2)
private val SundayText = Color(0xFFBE123C)
private val BorderColor = Color(0xFFCBD5E1)
private val HeaderTextColor = Color.White
private val DarkTextColor = Color(0xFF1E293B)
private val SpecialHighlightBg = Color(0xFFFEF3C7)

@Composable
fun PanchangTableScreen(
    viewModel: PanchangTableViewModel,
    onDayClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // १. हेडर व मुंबई वेळेची सूचना
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.panchang_screen_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = VedPrimaryMaroon
                    )

                    // मुंबई वेळेची सूचना बॅज
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VedPrimaryMaroon.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, VedPrimaryMaroon.copy(alpha = 0.2f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = VedPrimaryMaroon,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.panchang_mumbai_time_badge),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VedPrimaryMaroon
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // २. वर्ष निवडीचे चिप्स (Dynamically loaded from version.json / Room)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.panchang_year_label),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTextColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.availableYears.forEach { yr ->
                            val isSelected = uiState.selectedYear == yr
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) VedPrimaryMaroon else Color(0xFFF1F5F9),
                                modifier = Modifier.clickable { viewModel.selectYear(yr) }
                            ) {
                                Text(
                                    text = yr.toMarathiDigits(),
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else DarkTextColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ३. महिना निवडीचे स्क्रोलिंग चिप्स (जानेवारी ते डिसेंबर)
                val monthScrollState = rememberScrollState()
                val monthNames = CalendarLocalDataSource.getMonthNamesList()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(monthScrollState)
                ) {
                    monthNames.forEachIndexed { idx, mName ->
                        val mNum = idx + 1
                        val isSelected = uiState.selectedMonth == mNum
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) VedPrimaryMaroon else Color.White,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) VedPrimaryMaroon else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .clickable { viewModel.selectMonth(mNum) }
                                .padding(end = 6.dp)
                        ) {
                            Text(
                                text = mName,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else DarkTextColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // ४. डेटा प्रदर्शन किंवा रिक्त संदेश
        val monthData = uiState.currentMonthData
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = VedPrimaryMaroon)
            }
        } else if (monthData == null || monthData.days.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val currentMonthLabel = CalendarLocalDataSource.getMonthName(uiState.selectedMonth)
                        Text(
                            text = if (uiState.panchangDoc == null)
                                stringResource(R.string.panchang_year_unavailable, uiState.selectedYear.toMarathiDigits())
                            else
                                stringResource(R.string.panchang_month_unavailable, currentMonthLabel),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // ५. पंचांग महातक्ता (2D Sync Scroll: Sticky Columns + Horizontal Scroll)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // शके व संवत् माहिती पट्टी
                if (monthData.shakaInfo.isNotBlank()) {
                    Surface(
                        color = Color(0xFFFFFBEB),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = monthData.shakaInfo,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF92400E),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
                        )
                    }
                }

                // एकाच verticalScrollState मुळे डावे फिक्स कॉलम्स आणि उजवे स्क्रोलिंग कॉलम्स तंतोतंत सिंक्रोनाइज राहतात
                val verticalScrollState = rememberScrollState()
                val horizontalScrollState = rememberScrollState()

                // १. स्टिकी हेडर रो (Vertical scroll मध्ये स्थिर राहतो)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(TableHeaderBg)
                ) {
                    // डावे स्थिर हेडर कॉलम्स (तारीख + वार)
                    Row(
                        modifier = Modifier
                            .width(95.dp)
                            .fillMaxHeight()
                    ) {
                        HeaderCell(text = stringResource(R.string.panchang_col_date), width = 45.dp)
                        HeaderCell(text = stringResource(R.string.panchang_col_day), width = 50.dp)
                    }

                    // मधली विभाजक रेष
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF94A3B8))
                    )

                    // उजवे आडवे स्क्रोल होणारे हेडर कॉलम्स (Horizontal sync)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .horizontalScroll(horizontalScrollState)
                    ) {
                        val timeColLabel = stringResource(R.string.panchang_col_time)
                        HeaderCell(stringResource(R.string.panchang_col_tithi), 85.dp)
                        HeaderCell(timeColLabel, 60.dp)
                        HeaderCell(stringResource(R.string.panchang_col_nakshatra), 85.dp)
                        HeaderCell(timeColLabel, 60.dp)
                        HeaderCell(stringResource(R.string.panchang_col_yoga), 80.dp)
                        HeaderCell(timeColLabel, 60.dp)
                        HeaderCell(stringResource(R.string.panchang_col_karana), 80.dp)
                        HeaderCell(timeColLabel, 60.dp)
                        HeaderCell(stringResource(R.string.panchang_col_rashi), 155.dp)
                        HeaderCell(stringResource(R.string.panchang_col_sunrise), 65.dp)
                        HeaderCell(stringResource(R.string.panchang_col_sunset), 65.dp)
                        HeaderCell(stringResource(R.string.panchang_col_bha_saur), 70.dp)
                    }
                }

                // २. स्क्रोल होणारा डेटा (Vertical scroll)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // डावे स्थिर कॉलम्स (तारीख + वार)
                    Column(
                        modifier = Modifier
                            .width(95.dp)
                            .verticalScroll(verticalScrollState)
                    ) {
                        // ३१ दिवसांच्या ओळी
                        monthData.days.forEachIndexed { index, day ->
                            val rowBg = when {
                                day.isSunday -> SundayBg
                                day.isEkadashi || day.isPurnima || day.isAmavasya -> SpecialHighlightBg
                                index % 2 == 1 -> AltRowBg
                                else -> Color.White
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .background(rowBg)
                                    .clickable { onDayClick(day.date) }
                                    .border(0.5.dp, BorderColor)
                            ) {
                                DataCell(
                                    text = day.dayMarathi,
                                    width = 45.dp,
                                    bold = true,
                                    color = if (day.isSunday) SundayText else VedPrimaryMaroon
                                )
                                DataCell(
                                    text = day.dayOfWeek,
                                    width = 50.dp,
                                    bold = day.isSunday,
                                    color = if (day.isSunday) SundayText else DarkTextColor
                                )
                            }
                        }
                    }

                    // मधली विभाजक रेष
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF94A3B8))
                    )

                    // उजवे आडवे स्क्रोल होणारे कॉलम्स (तिथी, नक्षत्र, योग, करण, राशी, सूर्योदय, इ.)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(horizontalScrollState)
                            .verticalScroll(verticalScrollState)
                    ) {
                        // डेटा रो
                        monthData.days.forEachIndexed { index, day ->
                            val rowBg = when {
                                day.isSunday -> SundayBg
                                day.isEkadashi || day.isPurnima || day.isAmavasya -> SpecialHighlightBg
                                index % 2 == 1 -> AltRowBg
                                else -> Color.White
                            }
                            Row(
                                modifier = Modifier
                                    .height(36.dp)
                                    .background(rowBg)
                                    .clickable { onDayClick(day.date) }
                                    .border(0.5.dp, BorderColor)
                            ) {
                                DataCell(day.tithi, 85.dp, bold = day.isEkadashi || day.isPurnima || day.isAmavasya)
                                DataCell(day.tithiTime, 60.dp, color = Color(0xFF64748B))
                                DataCell(day.nakshatra, 85.dp)
                                DataCell(day.nakshatraTime, 60.dp, color = Color(0xFF64748B))
                                DataCell(day.yoga, 80.dp)
                                DataCell(day.yogaTime, 60.dp, color = Color(0xFF64748B))
                                DataCell(day.karana, 80.dp, bold = true)
                                DataCell(day.karanaTime, 60.dp, color = Color(0xFF64748B))
                                DataCell(day.rashi, 155.dp, bold = true, color = Color(0xFF1E40AF))
                                DataCell(day.sunrise, 65.dp)
                                DataCell(day.sunset, 65.dp)
                                DataCell(day.saurDate, 70.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, width: Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .border(0.5.dp, Color.White.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = HeaderTextColor,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun DataCell(
    text: String,
    width: Dp,
    bold: Boolean = false,
    color: Color = DarkTextColor
) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .border(0.5.dp, BorderColor)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
