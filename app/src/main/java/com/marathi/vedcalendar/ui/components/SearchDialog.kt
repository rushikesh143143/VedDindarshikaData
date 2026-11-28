package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.theme.*

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Mic
import androidx.compose.ui.platform.LocalContext

/**
 * सण आणि सुट्ट्या शोधण्यासाठी संवाद (Search Modal Dialog with Marathi Voice Search)
 */
@Composable
fun SearchDialog(
    allDays: List<CalendarDay>,
    onDismiss: () -> Unit,
    onDaySelect: (CalendarDay) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val voicePrompt = stringResource(R.string.search_voice_prompt)
    val voiceUnavailable = stringResource(R.string.search_voice_unavailable)
    var searchQuery by remember { mutableStateOf("") }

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
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(java.util.Calendar.getInstance().time)
        } catch (_: Exception) {
            ""
        }
    }

    var filteredDays by remember {
        mutableStateOf(
            com.marathi.vedcalendar.util.FestivalSearchEngine.searchDays(
                rawQuery = "",
                allDays = allDays,
                todayDateStr = todayDateStr
            )
        )
    }

    // सर्च क्वेरी बॅकग्राउंड थ्रेडवर (Dispatchers.Default) चालवणे जेणेकरून टायपिंग करताना UI अडकणार नाही
    LaunchedEffect(searchQuery, allDays) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            filteredDays = com.marathi.vedcalendar.util.FestivalSearchEngine.searchDays(
                rawQuery = searchQuery,
                allDays = allDays,
                todayDateStr = todayDateStr
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // शीर्षक व बंद करा चिन्ह
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.search_dialog_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = VedPrimaryMaroon
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.btn_close))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // शोध इनपुट बॉक्स (मराठी व्हॉइस सर्चसह)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_input_placeholder), fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.top_bar_search_desc), tint = VedPrimaryMaroon)
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                            IconButton(
                                onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN")
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
                                    }
                                    try {
                                        voiceLauncher.launch(intent)
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(context, voiceUnavailable, android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = stringResource(R.string.search_voice_desc),
                                    tint = KalnirnayPrimaryBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VedPrimaryMaroon,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // जलद शोध फिल्टर्स (Quick Search Chips)
                val quickFilterChips = listOf(
                    stringResource(R.string.chip_ekadashi),
                    stringResource(R.string.chip_sankashti),
                    stringResource(R.string.chip_holiday),
                    stringResource(R.string.chip_shubh_divas),
                    stringResource(R.string.chip_purnima),
                    stringResource(R.string.chip_amavasya)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickFilterChips.forEach { chipText ->
                        val isSelected = searchQuery == chipText
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) KalnirnayPrimaryBlue else Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, if (isSelected) KalnirnayPrimaryBlue else Color(0xFFCBD5E1)),
                            modifier = Modifier.clickable {
                                searchQuery = if (isSelected) "" else chipText
                            }
                        ) {
                            Text(
                                text = chipText,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF334155),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // शोध परिणाम यादी
                if (filteredDays.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.search_no_results),
                            color = Color(0xFF64748B),
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredDays, key = { it.date }) { day ->
                            SearchResultItem(
                                day = day,
                                todayDateStr = todayDateStr,
                                onClick = {
                                    onDaySelect(day)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private val gregorianMarathiMonths = listOf(
    "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
    "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
)

@Composable
private fun SearchResultItem(
    day: CalendarDay,
    todayDateStr: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthName = gregorianMarathiMonths.getOrElse(day.month - 1) { "" }
    val isToday = day.date == todayDateStr
    val isUpcoming = day.date >= todayDateStr && todayDateStr.isNotBlank()

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (day.isHoliday || day.isSunday) VedPrimaryRed.copy(alpha = 0.12f) else VedPrimaryMaroon.copy(alpha = 0.08f),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = day.dayMarathi,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (day.isHoliday || day.isSunday) VedDateSundayRed else Color(0xFF0F172A)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${day.dayOfWeek}, ${day.day.toMarathiDigits()} $monthName ${day.year.toMarathiDigits()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (day.isHoliday || day.isSunday) VedDateSundayRed else VedPrimaryMaroon
                    )

                    if (isToday) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = VedAccentGold.copy(alpha = 0.2f),
                            border = BorderStroke(0.5.dp, VedAccentGold)
                        ) {
                            Text(
                                text = stringResource(R.string.search_chip_today),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    } else if (isUpcoming) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(0.5.dp, Color(0xFF93C5FD))
                        ) {
                            Text(
                                text = stringResource(R.string.search_chip_upcoming),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                val notes = day.safeFestivals.joinToString(", ")
                if (notes.isNotBlank()) {
                    Text(
                        text = notes,
                        fontSize = 12.sp,
                        color = Color(0xFF334155),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                } else if (!day.tithi.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.search_tithi_format, day.tithi),
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}
