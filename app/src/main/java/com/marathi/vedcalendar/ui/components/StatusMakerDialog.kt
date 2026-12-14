package com.marathi.vedcalendar.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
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
import androidx.compose.ui.window.DialogProperties
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.remote.CalendarSyncManager
import com.marathi.vedcalendar.data.remote.StatusPhotoRepository
import com.marathi.vedcalendar.data.remote.StatusTitleRepository
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue
import com.marathi.vedcalendar.ui.theme.VedAccentGold
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.util.EventHonorificEngine
import com.marathi.vedcalendar.util.EventSentimentType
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
    onSharedSuccessfully: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("status_maker_prefs", Context.MODE_PRIVATE) }
    var senderName by remember { mutableStateOf(prefs.getString("saved_sender_name", "") ?: "") }
    
    // १. जर डॅशबोर्डवरून सण निवडलेले असतील तर तेच, अन्यथा सुरक्षित डिफॉल्ट सण/उत्सव
    val greetableFestivals = remember(day) {
        val candidates = if (day.shareableFestivals != null) {
            day.statusShareFestivals
        } else {
            day.safeFestivals
        }
        EventHonorificEngine.filterGreetableFestivals(candidates)
    }
    val hasFestivals = greetableFestivals.isNotEmpty()

    var selectedType by remember(day, hasFestivals) {
        mutableStateOf(
            if (!hasFestivals) StatusShareType.DAILY_PANCHANG
            else if (initialFestival != null) StatusShareType.FESTIVAL_BANNER
            else initialType
        )
    }

    val defaultFestivalName = stringResource(R.string.status_default_festival_name)
    var selectedFestival by remember {
        mutableStateOf(initialFestival ?: greetableFestivals.firstOrNull() ?: defaultFestivalName)
    }

    // १. आपोआप ओळखलेले किंवा युझरने निवडलेले सेंटिमेंट (Tribute vs Celebration)
    var userSentimentOverride by remember(selectedFestival) {
        mutableStateOf<EventSentimentType?>(null)
    }

    val honorificInfo = remember(selectedFestival, userSentimentOverride) {
        EventHonorificEngine.analyze(selectedFestival, userSentimentOverride)
    }

    val isTribute = honorificInfo.sentimentType == EventSentimentType.TRIBUTE

    // २. डॅशबोर्डवरून सिंक केलेली मुख्य शीर्षक यादी व संपादनयोग्य मजकूर
    var statusTitlesConfig by remember {
        mutableStateOf(StatusTitleRepository.readLocalConfig(context))
    }
    val availableTitles = remember(selectedFestival, statusTitlesConfig, honorificInfo) {
        StatusTitleRepository.resolveTitlesForEvent(
            config = statusTitlesConfig,
            eventName = selectedFestival,
            fallbackDefault = honorificInfo.mangalacharan
        )
    }
    var selectedSalutation by remember(selectedFestival, availableTitles) {
        mutableStateOf(availableTitles.firstOrNull() ?: "")
    }
    var customGreeting by remember(selectedFestival, userSentimentOverride) {
        mutableStateOf(honorificInfo.defaultGreetingText)
    }

    // ३. सर्व्हरवरील स्टेटस फोटो व मुख्य शीर्षक यादी सिंक व कॅश लोडिंग
    var portraitBitmap by remember(day.date, selectedFestival) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(day.date, selectedFestival) {
        portraitBitmap = StatusPhotoRepository.getPortraitForEvent(context, day.date, selectedFestival)
        val synced = CalendarSyncManager(context).syncStatusPhotosOnly(force = false)
        if (synced || portraitBitmap == null) {
            portraitBitmap = StatusPhotoRepository.getPortraitForEvent(context, day.date, selectedFestival)
            statusTitlesConfig = StatusTitleRepository.readLocalConfig(context)
        }
    }

    fun saveSenderName() {
        if (senderName.isNotBlank()) {
            prefs.edit().putString("saved_sender_name", senderName.trim()).apply()
        }
    }

    com.marathi.vedcalendar.util.ProvideLocalizedContext {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight()
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // १. शीर्षक व क्लोज बटण
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val showTributeStyle = isTribute && selectedType == StatusShareType.FESTIVAL_BANNER
                        Surface(
                            shape = CircleShape,
                            color = if (showTributeStyle) Color(0xFFEFF6FF) else VedAccentGold.copy(alpha = 0.2f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (showTributeStyle) "🌸" else "🪔",
                                    fontSize = 20.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(
                                    if (hasFestivals) R.string.status_card_title_festivals
                                    else R.string.status_card_title_daily
                                ),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showTributeStyle) Color(0xFF1E3A8A) else VedPrimaryMaroon
                            )
                            Text(
                                text = stringResource(
                                    if (hasFestivals) R.string.status_card_subtitle_festivals
                                    else R.string.status_card_subtitle_daily
                                ),
                                fontSize = 11.5.sp,
                                color = Color(0xFF64748B)
                            )
                        }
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

                Spacer(modifier = Modifier.height(14.dp))

                // २. स्टेटस टाईप निवड टॅब्स (सण नसल्यास 'सण / उत्सव' टॅब दिसणार नाही, फक्त 'दैनिक पंचांग व सुविचार' दिसेल)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(4.dp)
                ) {
                    // १. पंचांग व सुविचार टॅब
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selectedType == StatusShareType.DAILY_PANCHANG) KalnirnayPrimaryBlue else Color.Transparent)
                            .clickable { selectedType = StatusShareType.DAILY_PANCHANG }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.status_tab_daily_full),
                            fontSize = 12.5.sp,
                            fontWeight = if (selectedType == StatusShareType.DAILY_PANCHANG) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedType == StatusShareType.DAILY_PANCHANG) Color.White else Color(0xFF475569)
                        )
                    }

                    // २. सण / अभिवादन बॅनर टॅब (फक्त १ किंवा अधिक सण/दिनविशेष असल्यासच दिसेल)
                    if (hasFestivals) {
                        val festivalTabLabel = stringResource(R.string.status_tab_festival_full_count, greetableFestivals.size)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selectedType == StatusShareType.FESTIVAL_BANNER) (if (isTribute) Color(0xFF1E3A8A) else VedPrimaryMaroon) else Color.Transparent)
                                .clickable { selectedType = StatusShareType.FESTIVAL_BANNER }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = festivalTabLabel,
                                fontSize = 12.5.sp,
                                fontWeight = if (selectedType == StatusShareType.FESTIVAL_BANNER) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedType == StatusShareType.FESTIVAL_BANNER) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedType == StatusShareType.FESTIVAL_BANNER) {
                    // ३. सण / इव्हेंट निवड
                    Text(
                        text = stringResource(R.string.status_select_occasion),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (hasFestivals) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            greetableFestivals.forEach { fest ->
                                val isSelected = fest == selectedFestival
                                val itemSentiment = EventHonorificEngine.detectSentiment(fest)
                                val itemIsTribute = itemSentiment == EventSentimentType.TRIBUTE

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) (if (itemIsTribute) Color(0xFFEFF6FF) else Color(0xFFFEF9C3)) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) (if (itemIsTribute) Color(0xFF3B82F6) else Color(0xFFCA8A04)) else Color(0xFFE2E8F0)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedFestival = fest
                                            userSentimentOverride = null
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                selectedFestival = fest
                                                userSentimentOverride = null
                                            },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = if (itemIsTribute) Color(0xFF2563EB) else Color(0xFFCA8A04),
                                                unselectedColor = Color(0xFF94A3B8)
                                            ),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = fest,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) (if (itemIsTribute) Color(0xFF1E3A8A) else Color(0xFF78350F)) else Color(0xFF1E293B),
                                            lineHeight = 18.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.status_no_festival_prompt),
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        OutlinedTextField(
                            value = selectedFestival,
                            onValueChange = {
                                selectedFestival = it
                                userSentimentOverride = null
                            },
                            label = { Text(stringResource(R.string.status_custom_event_label)) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // ४. मुख्य शीर्षक निवड (डॅशबोर्डवरून या इव्हेंटसाठी निवडलेली रेडिओ बटण यादी)
                    if (availableTitles.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.status_select_main_title),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            availableTitles.forEach { titleOpt ->
                                val isTitleSelected = titleOpt == selectedSalutation
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isTitleSelected) (if (isTribute) Color(0xFFEFF6FF) else Color(0xFFFEF9C3)) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        width = if (isTitleSelected) 1.5.dp else 1.dp,
                                        color = if (isTitleSelected) (if (isTribute) Color(0xFF3B82F6) else Color(0xFFCA8A04)) else Color(0xFFE2E8F0)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedSalutation = titleOpt }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isTitleSelected,
                                            onClick = { selectedSalutation = titleOpt },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = if (isTribute) Color(0xFF2563EB) else Color(0xFFCA8A04),
                                                unselectedColor = Color(0xFF94A3B8)
                                            ),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = titleOpt,
                                            fontSize = 13.sp,
                                            fontWeight = if (isTitleSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isTitleSelected) (if (isTribute) Color(0xFF1E3A8A) else Color(0xFF78350F)) else Color(0xFF1E293B),
                                            lineHeight = 18.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // ६. सदिच्छा / आदरांजली संदेश मजकूर (Editable Greeting Text)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                if (isTribute) R.string.status_tribute_msg_label
                                else R.string.status_greeting_msg_label
                            ),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155)
                        )
                        Text(
                            text = stringResource(R.string.status_editable_hint),
                            fontSize = 11.sp,
                            color = Color(0xFF2563EB)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customGreeting,
                        onValueChange = { customGreeting = it },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4,
                        shape = RoundedCornerShape(10.dp)
                    )
                } else {
                    // दैनिक पंचांग प्रीव्ह्यू माहिती
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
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
                                if (day.safeFestivals.isNotEmpty()) {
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

                // ८. नाव / शुभेच्छुक (फक्त सण / उत्सव कार्डसाठी; दैनिक पंचांगसाठी नाही)
                if (selectedType == StatusShareType.FESTIVAL_BANNER) {
                    Text(
                        text = stringResource(
                            if (isTribute) R.string.status_sender_tribute_label
                            else R.string.status_sender_wish_label
                        ),
                        fontSize = 12.5.sp,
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
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // ९. थेट शेअर बटणे
                Button(
                    onClick = {
                        if (selectedType == StatusShareType.FESTIVAL_BANNER) {
                            saveSenderName()
                            val finalName = senderName.trim().takeIf { it.isNotBlank() }
                            StatusImageGenerator.generateAndShareFestivalBanner(
                                context = context,
                                day = day,
                                monthName = monthName,
                                festivalTitle = selectedFestival.trim(),
                                customGreeting = customGreeting.trim(),
                                senderName = finalName,
                                isWhatsAppOnly = true,
                                customSalutation = selectedSalutation.trim(),
                                userSentimentOverride = honorificInfo.sentimentType,
                                portraitBitmap = portraitBitmap
                            )
                        } else {
                            StatusImageGenerator.generateAndShareStatus(
                                context = context,
                                day = day,
                                monthName = monthName,
                                senderName = null,
                                isWhatsAppOnly = true
                            )
                        }
                        onSharedSuccessfully()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue),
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
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        if (selectedType == StatusShareType.FESTIVAL_BANNER) {
                            saveSenderName()
                            val finalName = senderName.trim().takeIf { it.isNotBlank() }
                            StatusImageGenerator.generateAndShareFestivalBanner(
                                context = context,
                                day = day,
                                monthName = monthName,
                                festivalTitle = selectedFestival.trim(),
                                customGreeting = customGreeting.trim(),
                                senderName = finalName,
                                isWhatsAppOnly = false,
                                customSalutation = selectedSalutation.trim(),
                                userSentimentOverride = honorificInfo.sentimentType,
                                portraitBitmap = portraitBitmap
                            )
                        } else {
                            StatusImageGenerator.generateAndShareStatus(
                                context = context,
                                day = day,
                                monthName = monthName,
                                senderName = null,
                                isWhatsAppOnly = false
                            )
                        }
                        onSharedSuccessfully()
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
}
