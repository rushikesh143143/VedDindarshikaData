package com.marathi.vedcalendar.ui.components

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue
import com.marathi.vedcalendar.ui.theme.VedAccentGold
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.util.StatusImageGenerator

enum class StatusShareType {
    DAILY_PANCHANG,
    FESTIVAL_BANNER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusMakerDialog(
    day: CalendarDay,
    monthName: String,
    initialType: StatusShareType = StatusShareType.DAILY_PANCHANG,
    initialFestival: String? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("status_maker_prefs", Context.MODE_PRIVATE) }
    var senderName by remember { mutableStateOf(prefs.getString("saved_sender_name", "") ?: "") }
    val hasFestivals = day.safeFestivals.isNotEmpty()

    var selectedType by remember {
        mutableStateOf(initialType)
    }

    val defaultFestivalName = stringResource(R.string.status_default_festival_name)
    val defaultWish = stringResource(R.string.status_default_greeting_message)

    var selectedFestival by remember {
        mutableStateOf(initialFestival ?: day.safeFestivals.firstOrNull() ?: defaultFestivalName)
    }

    var customGreeting by remember {
        mutableStateOf(defaultWish)
    }

    fun saveSenderName() {
        if (senderName.isNotBlank()) {
            prefs.edit().putString("saved_sender_name", senderName.trim()).apply()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // १. शीर्षक व क्लोज बटण
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VedAccentGold.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Celebration,
                                    contentDescription = null,
                                    tint = VedPrimaryMaroon,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.status_maker_dialog_title),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // २. स्टेटस टाईप निवड (Tabs / Chips) - सुसंगत व एकसारखा क्रम
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(4.dp)
                ) {
                    // १. पंचांग व सुविचार टॅब
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedType == StatusShareType.DAILY_PANCHANG) KalnirnayPrimaryBlue else Color.Transparent)
                            .clickable { selectedType = StatusShareType.DAILY_PANCHANG }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.status_tab_panchang_suvichar),
                            fontSize = 13.sp,
                            fontWeight = if (selectedType == StatusShareType.DAILY_PANCHANG) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedType == StatusShareType.DAILY_PANCHANG) Color.White else Color(0xFF475569)
                        )
                    }

                    // २. सण शुभेच्छा टॅब
                    val festivalTabLabel = if (hasFestivals) {
                        stringResource(R.string.status_tab_festivals_count, day.safeFestivals.size)
                    } else {
                        stringResource(R.string.status_tab_festivals)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedType == StatusShareType.FESTIVAL_BANNER) VedPrimaryMaroon else Color.Transparent)
                            .clickable { selectedType = StatusShareType.FESTIVAL_BANNER }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = festivalTabLabel,
                            fontSize = 13.sp,
                            fontWeight = if (selectedType == StatusShareType.FESTIVAL_BANNER) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedType == StatusShareType.FESTIVAL_BANNER) Color.White else Color(0xFF475569)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ३. मोडनुसार माहिती
                if (selectedType == StatusShareType.FESTIVAL_BANNER) {
                    Text(
                        text = stringResource(R.string.status_select_festival_label),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = VedPrimaryMaroon
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (hasFestivals) {
                        // सण आणि उत्सव एका खाली एक (Vertical List)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            day.safeFestivals.forEach { fest ->
                                val isSelected = fest == selectedFestival
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) Color(0xFFFEF9C3) else Color(0xFFF8FAFC),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Color(0xFFCA8A04) else Color(0xFFE2E8F0)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedFestival = fest }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedFestival = fest },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = Color(0xFFCA8A04),
                                                unselectedColor = Color(0xFF94A3B8)
                                            ),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = fest,
                                            fontSize = 13.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color(0xFF78350F) else Color(0xFF1E293B),
                                            lineHeight = 19.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = selectedFestival,
                            onValueChange = { selectedFestival = it },
                            label = { Text(stringResource(R.string.status_festival_name_field)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.status_custom_wish_label),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customGreeting,
                        onValueChange = { customGreeting = it },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                } else {
                    // दैनिक पंचांग प्रीव्ह्यू माहिती
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = KalnirnayPrimaryBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${day.dayMarathi} $monthName ${day.yearMarathi} (${day.dayOfWeek})",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = stringResource(R.string.detail_tithi) + ": " + (day.tithi ?: "") + " • " + stringResource(R.string.detail_sunrise) + ": " + day.safeSunrise,
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                                if (hasFestivals) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = stringResource(R.string.status_festival_line, day.safeFestivals.joinToString(", ")),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFB45309),
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ४. शुभेच्छुक (आपले नाव / कुटुंब)
                Text(
                    text = stringResource(R.string.status_sender_name_title),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF334155)
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = senderName,
                    onValueChange = { senderName = it },
                    placeholder = { Text(stringResource(R.string.status_sender_name_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color(0xFF64748B)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ५. शेअर बटणे
                // व्हॉट्सॲप थेट शेअर बटण
                Button(
                    onClick = {
                        saveSenderName()
                        val finalName = senderName.trim().takeIf { it.isNotBlank() }
                        if (selectedType == StatusShareType.FESTIVAL_BANNER) {
                            StatusImageGenerator.generateAndShareFestivalBanner(
                                context = context,
                                day = day,
                                monthName = monthName,
                                festivalTitle = selectedFestival.trim(),
                                customGreeting = customGreeting.trim(),
                                senderName = finalName,
                                isWhatsAppOnly = true
                            )
                        } else {
                            StatusImageGenerator.generateAndShareStatus(
                                context = context,
                                day = day,
                                monthName = monthName,
                                senderName = finalName,
                                isWhatsAppOnly = true
                            )
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.status_btn_share_whatsapp_label),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // इतर ॲप्सवर पाठवा
                OutlinedButton(
                    onClick = {
                        saveSenderName()
                        val finalName = senderName.trim().takeIf { it.isNotBlank() }
                        if (selectedType == StatusShareType.FESTIVAL_BANNER) {
                            StatusImageGenerator.generateAndShareFestivalBanner(
                                context = context,
                                day = day,
                                monthName = monthName,
                                festivalTitle = selectedFestival.trim(),
                                customGreeting = customGreeting.trim(),
                                senderName = finalName,
                                isWhatsAppOnly = false
                            )
                        } else {
                            StatusImageGenerator.generateAndShareStatus(
                                context = context,
                                day = day,
                                monthName = monthName,
                                senderName = finalName,
                                isWhatsAppOnly = false
                            )
                        }
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = stringResource(R.string.status_btn_share_other_label),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155)
                    )
                }
            }
        }
    }
}
