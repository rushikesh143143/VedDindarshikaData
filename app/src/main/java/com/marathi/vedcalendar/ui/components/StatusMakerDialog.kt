package com.marathi.vedcalendar.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.remote.CalendarSyncManager
import com.marathi.vedcalendar.data.remote.StatusPhotoRepository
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

    // २. संपादनयोग्य आदरार्थी मुख्य ओळ व मजकूर (Editable Salutation & Greeting)
    var customSalutation by remember(selectedFestival, userSentimentOverride) {
        mutableStateOf(honorificInfo.mangalacharan)
    }
    var customGreeting by remember(selectedFestival, userSentimentOverride) {
        mutableStateOf(honorificInfo.defaultGreetingText)
    }

    // ३. सर्व्हरवरील स्टेटस फोटो सिंक व कॅश लोडिंग (हटवलेले फोटो आपोआप काढले जातात)
    var portraitBitmap by remember(day.date, selectedFestival) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(day.date, selectedFestival) {
        portraitBitmap = StatusPhotoRepository.getPortraitForEvent(context, day.date, selectedFestival)
        val synced = CalendarSyncManager(context).syncStatusPhotosOnly(force = false)
        if (synced || portraitBitmap == null) {
            portraitBitmap = StatusPhotoRepository.getPortraitForEvent(context, day.date, selectedFestival)
        }
    }

    fun saveSenderName() {
        if (senderName.isNotBlank()) {
            prefs.edit().putString("saved_sender_name", senderName.trim()).apply()
        }
    }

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
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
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
                                text = if (hasFestivals) "आजचे पंचांग व दिनविशेष कार्ड" else "आजचे पंचांग व सुविचार कार्ड",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showTributeStyle) Color(0xFF1E3A8A) else VedPrimaryMaroon
                            )
                            Text(
                                text = if (hasFestivals) {
                                    "आजचे पंचांग, दिनविशेष व सदिच्छा शेअर करा"
                                } else {
                                    "आजचे पंचांग व सुविचार आपल्या नावासह शेअर करा"
                                },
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
                            text = "दैनिक पंचांग व सुविचार",
                            fontSize = 12.5.sp,
                            fontWeight = if (selectedType == StatusShareType.DAILY_PANCHANG) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedType == StatusShareType.DAILY_PANCHANG) Color.White else Color(0xFF475569)
                        )
                    }

                    // २. सण / अभिवादन बॅनर टॅब (फक्त १ किंवा अधिक सण/दिनविशेष असल्यासच दिसेल)
                    if (hasFestivals) {
                        val festivalTabLabel = "सण / उत्सव (${greetableFestivals.size})"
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
                        text = "प्रसंग किंवा सण निवडा:",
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
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (itemIsTribute) Color(0xFFDBEAFE) else Color(0xFFFEF3C7)
                                        ) {
                                            Text(
                                                text = if (itemIsTribute) "अभिवादन" else "शुभेच्छा",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (itemIsTribute) Color(0xFF1D4ED8) else Color(0xFFB45309),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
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
                                text = "आज कॅलेंडरमध्ये विशेष सण नोंदवलेला नाही. आपण खाली कोणताही सण, उत्सव किंवा महापुरुषांचे नाव लिहू शकता:",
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
                            label = { Text("सण / प्रसंग किंवा महापुरुषाचे नाव") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // ४. मुख्य आदरार्थी ओळ (Editable Salutation Line)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "मुख्य शीर्षक (संपादित करा):",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155)
                        )
                        Text(
                            text = "✏️ बदलू शकता",
                            fontSize = 11.sp,
                            color = Color(0xFF2563EB)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customSalutation,
                        onValueChange = { customSalutation = it },
                        singleLine = false,
                        maxLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // ६. सदिच्छा / आदरांजली संदेश मजकूर (Editable Greeting Text)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTribute) "आदरांजली संदेश मजकूर:" else "सदिच्छा व शुभेच्छा संदेश:",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155)
                        )
                        Text(
                            text = "✏️ बदलू शकता",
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

                    Spacer(modifier = Modifier.height(14.dp))

                    // ७. लाइव्ह कार्ड प्रीव्ह्यू (नवीन गोलाकार मेडलियन + मॉडर्न कार्ड प्रीव्ह्यू)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isTribute) Color(0xFF0D1C3A) else if (honorificInfo.sentimentType == EventSentimentType.NATIONAL_DAY) Color(0xFF0D1B3E) else Color(0xFF4A0712),
                        border = BorderStroke(1.5.dp, Color(0xFFD4AF37)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "॥ वेद दिनदर्शिका ॥",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE8C458)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x2AFFFFFF),
                                border = BorderStroke(0.8.dp, Color(0x4DFFFFFF))
                            ) {
                                val tithiSuffix = day.tithi?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                                Text(
                                    text = "${day.dayMarathi} $monthName ${day.yearMarathi} • ${day.dayOfWeek}$tithiSuffix",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF6EFE2))
                                    .border(2.dp, Color(0xFFD4AF37), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val loadedPortrait = portraitBitmap
                                if (loadedPortrait != null) {
                                    Image(
                                        bitmap = loadedPortrait.asImageBitmap(),
                                        contentDescription = selectedFestival,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = when (honorificInfo.sentimentType) {
                                            EventSentimentType.TRIBUTE -> "🪷"
                                            EventSentimentType.NATIONAL_DAY -> "🇮🇳"
                                            EventSentimentType.CELEBRATION -> "🪔"
                                        },
                                        fontSize = 30.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = customSalutation.ifBlank { honorificInfo.mangalacharan },
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE8C458),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = EventHonorificEngine.cleanFestivalNameForBanner(selectedFestival),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = customGreeting,
                                fontSize = 10.5.sp,
                                lineHeight = 15.sp,
                                color = Color(0xFFF1F5F9),
                                textAlign = TextAlign.Center
                            )
                            if (senderName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0x2AFFFFFF),
                                    border = BorderStroke(0.8.dp, Color(0x4DFFFFFF)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (isTribute) "विनम्र अभिवादक" else "शुभेच्छुक",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE8C458)
                                        )
                                        Text(
                                            text = senderName.trim(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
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

                // ८. नाव / शुभेच्छुक
                Text(
                    text = if (isTribute && selectedType == StatusShareType.FESTIVAL_BANNER) "विनम्र अभिवादक (आपले नाव / कुटुंब):" else "शुभेच्छुक (आपले नाव / कुटुंब):",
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

                // ८.१ दैनिक पंचांग व सुविचार टॅबमधील मोकळ्या जागेत पॉलिसी-कम्प्लायंट Native Video/Media Ad
                if (selectedType == StatusShareType.DAILY_PANCHANG) {
                    com.marathi.vedcalendar.util.NativeAdCardView(
                        modifier = Modifier.fillMaxWidth(),
                        showMedia = true,
                        slotKey = "status_maker_slot"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // ९. थेट शेअर बटणे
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
                                isWhatsAppOnly = true,
                                customSalutation = customSalutation.trim(),
                                userSentimentOverride = honorificInfo.sentimentType,
                                portraitBitmap = portraitBitmap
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
                        onSharedSuccessfully()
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
                        text = "व्हॉट्सॲपवर शेअर करा",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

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
                                isWhatsAppOnly = false,
                                customSalutation = customSalutation.trim(),
                                userSentimentOverride = honorificInfo.sentimentType,
                                portraitBitmap = portraitBitmap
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
                        onSharedSuccessfully()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = "इतर ॲप्सवर पाठवा",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155)
                    )
                }
            }
        }
    }
}
