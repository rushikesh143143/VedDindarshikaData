package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.theme.VedAccentGold
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.util.ProvideLocalizedContext

/**
 * वर्ष / महिना निवड डायलॉग (Year & Month Selector Dialog)
 * स्क्रीनशॉट प्रमाणे Material 3 रॉयल डिझाईन
 */
@Composable
fun MonthYearPickerDialog(
    currentYear: Int,
    currentMonth: Int,
    availableYears: List<Int> = listOf(2026, 2027),
    onDismiss: () -> Unit,
    onConfirm: (year: Int, month: Int) -> Unit,
    onSelectToday: () -> Unit
) {
    var selectedYear by remember(currentYear, availableYears) {
        val safeYear = if (currentYear in availableYears) currentYear else (availableYears.firstOrNull() ?: currentYear)
        mutableIntStateOf(safeYear)
    }
    var selectedMonth by remember(currentMonth) { mutableIntStateOf(currentMonth) }

    ProvideLocalizedContext {
        Dialog(onDismissRequest = onDismiss) {
            Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // १. शीर्षक आणि बंद करा बटण (Header)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.select_month_year_dialog_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = VedPrimaryMaroon
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // २. वर्षांची निवड (डायनॅमिक सक्रिय वर्षे)
                val useScrollableYears = availableYears.size > 3
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (useScrollableYears) Modifier.horizontalScroll(rememberScrollState()) else Modifier),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    availableYears.forEach { yr ->
                        val isYearSelected = (yr == selectedYear)
                        val bg = if (isYearSelected) VedPrimaryMaroon else Color.White
                        val textColor = if (isYearSelected) Color.White else Color(0xFF1E293B)
                        val borderColor = if (isYearSelected) VedPrimaryMaroon else Color(0xFFCBD5E1)

                        Box(
                            modifier = Modifier
                                .then(if (useScrollableYears) Modifier.width(88.dp) else Modifier.weight(1f))
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
                                .clickable { selectedYear = yr },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isYearSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = VedAccentGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = yr.toMarathiDigits(),
                                    fontSize = 17.sp,
                                    fontWeight = if (isYearSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = Color(0xFFF1F5F9))

                Spacer(modifier = Modifier.height(12.dp))

                // ३. महिन्यांची यादी (१२ महिने स्क्रोलिंग पिल्स - स्क्रीनशॉट प्रमाणे)
                val activeLang = com.marathi.vedcalendar.util.LanguageManager.currentLangState
                val monthNames = remember(activeLang) {
                    CalendarLocalDataSource.getMonthNamesList()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    (1..12).forEach { mNum ->
                        val mName = monthNames.getOrElse(mNum - 1) { "" }
                        val isMonthSelected = (mNum == selectedMonth)

                        val pillBg = if (isMonthSelected) VedPrimaryMaroon else Color.White
                        val pillTextColor = if (isMonthSelected) Color.White else Color(0xFF1E293B)
                        val pillBorderColor = if (isMonthSelected) VedPrimaryMaroon else Color(0xFFE2E8F0)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(pillBg)
                                .border(width = 1.dp, color = pillBorderColor, shape = RoundedCornerShape(10.dp))
                                .clickable { selectedMonth = mNum },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isMonthSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = VedAccentGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = mName,
                                    fontSize = 15.sp,
                                    fontWeight = if (isMonthSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = pillTextColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // ४. तळातील बटने: "आजची तारीख" आणि "बदल करा"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // "आजची तारीख" बटण
                    OutlinedButton(
                        onClick = {
                            onSelectToday()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = VedPrimaryMaroon),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(VedPrimaryMaroon)
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                    ) {
                        AutoSingleLineText(
                            text = stringResource(R.string.btn_today_date),
                            initialFontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VedPrimaryMaroon
                        )
                    }

                    // "बदल करा" बटण
                    Button(
                        onClick = {
                            onConfirm(selectedYear, selectedMonth)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VedPrimaryMaroon),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                    ) {
                        AutoSingleLineText(
                            text = stringResource(R.string.btn_apply_change),
                            initialFontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun AutoSingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    initialFontSize: TextUnit = 13.5.sp,
    minFontSize: TextUnit = 8.5.sp,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified
) {
    var resizedFontSize by remember(text) { mutableStateOf(initialFontSize) }
    var shouldDraw by remember(text) { mutableStateOf(false) }

    Text(
        text = text,
        color = color,
        fontWeight = fontWeight,
        fontSize = resizedFontSize,
        maxLines = 1,
        softWrap = false,
        textAlign = TextAlign.Center,
        overflow = TextOverflow.Clip,
        modifier = modifier.drawWithContent {
            if (shouldDraw) {
                drawContent()
            }
        },
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.didOverflowWidth) {
                if (resizedFontSize.value > minFontSize.value) {
                    resizedFontSize = (resizedFontSize.value - 0.5f).sp
                } else {
                    shouldDraw = true
                }
            } else {
                shouldDraw = true
            }
        }
    )
}
