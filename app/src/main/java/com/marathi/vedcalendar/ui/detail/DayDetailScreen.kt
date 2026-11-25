package com.marathi.vedcalendar.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.UserNote
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import androidx.compose.ui.platform.LocalContext
import com.marathi.vedcalendar.ui.components.AddNoteDialog
import com.marathi.vedcalendar.ui.components.AmavasyaMoonIcon
import com.marathi.vedcalendar.ui.components.BhagwaEkadashiFlag
import com.marathi.vedcalendar.ui.components.PournimaMoonIcon
import com.marathi.vedcalendar.ui.components.RedModakIcon
import com.marathi.vedcalendar.ui.components.StatusMakerDialog
import com.marathi.vedcalendar.ui.components.StatusShareType
import com.marathi.vedcalendar.ui.theme.*
import com.marathi.vedcalendar.util.FeatureFlags
import com.marathi.vedcalendar.util.StatusImageGenerator

/**
 * वेद दिनदर्शिका - तारीख तपशील स्क्रीन (Date Detail Screen)
 */
@Composable
fun DayDetailScreen(
    dateStr: String,
    viewModel: DayDetailViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(dateStr) {
        viewModel.loadDay(dateStr)
    }

    val day = uiState.currentDay
    var totalDragX by remember { mutableFloatStateOf(0f) }
    var showStatusDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val isStatusShareEnabled = remember { FeatureFlags.isStatusShareEnabled(context) }

    val todayStr = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Calendar.getInstance().time)
    }
    val isPastDate = remember(day?.date, todayStr) {
        day != null && day.date < todayStr
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            DayDetailTopBar(
                day = day,
                canGoPrevious = uiState.canGoPrevious,
                canGoNext = uiState.canGoNext,
                onBackClick = onBackClick,
                onPreviousDate = { viewModel.navigateToPreviousDay() },
                onNextDate = { viewModel.navigateToNextDay() }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(VedScreenBg)
        ) {
            if (uiState.isLoading && day == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VedPrimaryMaroon)
                }
            } else if (day != null) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(day.date) {
                            detectHorizontalDragGestures(
                                onDragStart = { totalDragX = 0f },
                                onHorizontalDrag = { _, dragAmount ->
                                    totalDragX += dragAmount
                                },
                                onDragEnd = {
                                    // डावीकडे ओढले (drag < -50px) -> पुढील दिवस
                                    if (totalDragX < -50f && uiState.canGoNext) {
                                        viewModel.navigateToNextDay()
                                    }
                                    // उजवीकडे ओढले (drag > 50px) -> मागील दिवस
                                    else if (totalDragX > 50f && uiState.canGoPrevious) {
                                        viewModel.navigateToPreviousDay()
                                    }
                                    totalDragX = 0f
                                },
                                onDragCancel = { totalDragX = 0f }
                            )
                        }
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // १. मुख्य तारीख कार्ड (Big Date Display Card - मागील तारखेला रिमाइंडर बटन दिसणार नाही)
                    MainDateDisplayCard(
                        day = day,
                        isPastDate = isPastDate,
                        onAddReminderClick = { viewModel.openAddNoteDialog() },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isStatusShareEnabled) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // व्हॉट्सॲप स्टेटस शेअर करा (WhatsApp Status Share Button)
                        val monthName = CalendarLocalDataSource.marathiMonthNames[day.month] ?: ""
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF25D366),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showStatusDialog = true
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.detail_share_status_btn),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // २. संपूर्ण पंचांग तपशील टेबल कार्ड (Panchang Details Table)
                    PanchangDetailsTableCard(
                        day = day,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // पॉलिसी-कम्प्लायंट Native Video/Media Ad (पंचांग तपशील नंतर)
                    com.marathi.vedcalendar.util.NativeAdCardView(
                        modifier = Modifier.fillMaxWidth(),
                        showMedia = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // ३. शुभ मुहूर्त व राहुकाळ कार्ड (Shubh Muhurat & Rahukaal Card)
                    ShubhMuhuratCard(
                        day = day,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // ४. आजचा सुविचार व दिनविशेष कार्ड (Suvichar & Dinvishesh Card)
                    SuvicharAndDinvisheshCard(
                        day = day,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // ५. युझरच्या नोंदी / रिमाइंडर्स (User Notes / Reminders)
                    // मागील तारीख असेल आणि कोणतीही नोंद नसेल तर हे कार्ड न दाखवणे
                    if (!isPastDate || uiState.userNotes.isNotEmpty()) {
                        UserNotesCard(
                            notes = uiState.userNotes,
                            isPastDate = isPastDate,
                            onDeleteNote = { noteId -> viewModel.deleteNote(noteId) },
                            onAddNoteClick = { viewModel.openAddNoteDialog() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }
            }

            // नोंद / रिमाइंडर जोडण्याचा डायलॉग (फक्त आज किंवा पुढील तारखांसाठी)
            if (uiState.showAddNoteDialog && day != null && !isPastDate) {
                val monthName = CalendarLocalDataSource.marathiMonthNames[day.month] ?: ""
                val fullDateMarathi = "${day.dayMarathi} $monthName ${day.yearMarathi}"
                AddNoteDialog(
                    dateStr = day.date,
                    dateDisplayMarathi = fullDateMarathi,
                    onDismiss = { viewModel.closeAddNoteDialog() },
                    onSaveNote = { title, desc, time ->
                        viewModel.saveNote(title, desc, time)
                    }
                )
            }

            if (isStatusShareEnabled && showStatusDialog && day != null) {
                val monthName = CalendarLocalDataSource.marathiMonthNames[day.month] ?: ""
                StatusMakerDialog(
                    day = day,
                    monthName = monthName,
                    onDismiss = { showStatusDialog = false }
                )
            }
        }
    }
}

/**
 * टॉप बार (Back Button + Date e.g. 21 November 2026 + Date Arrows)
 */
@Composable
private fun DayDetailTopBar(
    day: CalendarDay?,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onBackClick: () -> Unit,
    onPreviousDate: () -> Unit,
    onNextDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultYear = stringResource(R.string.app_default_year)
    val titleText = if (day != null) {
        val monthName = CalendarLocalDataSource.marathiMonthNames[day.month] ?: ""
        "${day.dayMarathi} $monthName ${day.yearMarathi}"
    } else {
        defaultYear
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = VedPrimaryMaroon,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.btn_back),
                        tint = Color.White
                    )
                }
                Text(
                    text = titleText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPreviousDate,
                    enabled = canGoPrevious
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = stringResource(R.string.detail_prev_date),
                        tint = if (canGoPrevious) Color.White else Color.White.copy(alpha = 0.35f)
                    )
                }
                IconButton(
                    onClick = onNextDate,
                    enabled = canGoNext
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = stringResource(R.string.detail_next_date),
                        tint = if (canGoNext) Color.White else Color.White.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

/**
 * मुख्य तारीख कार्ड (Big Date Display Card)
 */
@Composable
private fun MainDateDisplayCard(
    day: CalendarDay,
    isPastDate: Boolean,
    onAddReminderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSunday = day.dayOfWeekIndex == 1
    val isRed = isSunday || day.isHoliday
    val dateColor = if (isRed) VedDateSundayRed else VedDateWeekday
    val dayBadgeColor = if (isRed) VedDateSundayRed else DetailHeaderBadge

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = day.formattedPakshaTithiHeader,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayPrimaryBlue
                    )
                    if (day.isShubhDiwas) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(0.8.dp, Color(0xFFFECACA))
                        ) {
                            Text(
                                text = stringResource(R.string.shubh_divas),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayRed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = dayBadgeColor,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = day.dayOfWeek,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val allDisplayFestivals = remember(day) {
                val list = day.safeFestivals.toMutableList()
                if (day.hasEkadashi && list.none { it.contains("एकादशी") }) {
                    list.add(0, "एकादशी")
                }
                if (day.hasChaturthi && list.none { it.contains("चतुर्थी") || it.contains("संकष्ट") }) {
                    list.add(0, "संकष्ट चतुर्थी")
                }
                if (day.hasPurnima && list.none { it.contains("पौर्णिमा") || it.contains("पूर्णिमा") }) {
                    list.add(0, "पौर्णिमा")
                }
                if (day.hasAmavasya && list.none { it.contains("अमावास्या") || it.contains("अमावस्या") }) {
                    list.add(0, "अमावास्या")
                }
                list
            }

            // सण व उत्सव एका खाली एक (सर्व सणांसाठी ॲपचा गडद निळा बॅकग्राउंड, पांढरा ठळक मजकूर, कोणताही कट नाही)
            if (allDisplayFestivals.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allDisplayFestivals.forEach { fest ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KalnirnayPrimaryBlue,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = fest,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isPastDate) {
                    Button(
                        onClick = onAddReminderClick,
                        colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.detail_btn_add),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.detail_add_reminder),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f, fill = false))
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        // कालनिर्णय प्रमाणे तारखेच्या आकड्यासोबत धार्मिक आयकॉन
                        if (day.hasChaturthi) {
                            RedModakIcon(modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        if (day.hasEkadashi) {
                            BhagwaEkadashiFlag(modifier = Modifier.size(width = 32.dp, height = 28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        if (day.hasPurnima) {
                            PournimaMoonIcon(modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        if (day.hasAmavasya) {
                            AmavasyaMoonIcon(modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Text(
                            text = day.dayMarathi,
                            fontSize = 86.sp,
                            fontWeight = FontWeight.Black,
                            color = dateColor,
                            lineHeight = 86.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${CalendarLocalDataSource.marathiMonthNames[day.month] ?: ""} ${day.yearMarathi}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // खालील ३ सिम्बॉल: सूर्योदय, सूर्यास्त व चंद्ररास (समान रुंदीचे ३ मटेरियल कार्ड्स, मोठे आयकॉन्स व ठळक नावे)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // १. सूर्योदय
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFF7ED),
                    border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = stringResource(R.string.detail_sunrise),
                            tint = DetailSunriseOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "सूर्योदय",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF9A3412)
                            )
                            Text(
                                text = day.safeSunrise,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7C2D12)
                            )
                        }
                    }
                }

                // २. सूर्यास्त
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, Color(0xFFDBEAFE))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbTwilight,
                            contentDescription = stringResource(R.string.detail_sunset),
                            tint = DetailSunsetBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "सूर्यास्त",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E40AF)
                            )
                            Text(
                                text = day.safeSunset,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E3A8A)
                            )
                        }
                    }
                }

                // ३. चंद्ररास
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = KalnirnayPrimaryBlue.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, KalnirnayPrimaryBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = day.rashiSymbol,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KalnirnayPrimaryBlue
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "चंद्ररास",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = day.displayRashi,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * पंचांग तपशील टेबल कार्ड (Panchang Details Table Card)
 */
@Composable
private fun PanchangDetailsTableCard(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = stringResource(R.string.detail_panchang_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = KalnirnayPrimaryBlue,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            PanchangRow(
                icon = Icons.Default.Brightness4,
                iconTint = KalnirnayPrimaryBlue,
                label = stringResource(R.string.detail_tithi),
                value = day.displayTithi
            )
            PanchangRow(
                icon = Icons.Default.Star,
                iconTint = Color(0xFFD97706),
                label = stringResource(R.string.detail_nakshatra),
                value = day.displayNakshatra
            )
            PanchangRow(
                icon = Icons.Default.SelfImprovement,
                iconTint = Color(0xFF059669),
                label = stringResource(R.string.detail_yoga),
                value = day.displayYoga
            )
            PanchangRow(
                icon = Icons.Default.HourglassBottom,
                iconTint = Color(0xFF7C3AED),
                label = stringResource(R.string.detail_karana),
                value = day.displayKarana
            )
            PanchangRow(
                icon = Icons.Default.AutoAwesome,
                iconTint = Color(0xFF4338CA),
                label = "चंद्ररास",
                value = day.displayRashi
            )
            PanchangRow(
                icon = Icons.Default.Flag,
                iconTint = Color(0xFFEA580C),
                label = stringResource(R.string.detail_rashtriya),
                value = day.displayRashtriya
            )

            if (!day.moonrise.isNullOrBlank()) {
                PanchangRow(
                    icon = Icons.Default.Brightness2,
                    iconTint = Color(0xFF0284C7),
                    label = stringResource(R.string.detail_moonrise),
                    value = day.moonrise
                )
            }
        }
    }
}

@Composable
private fun PanchangRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = iconTint.copy(alpha = 0.12f),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = KalnirnayPrimaryBlue,
            modifier = Modifier.width(75.dp)
        )
        Text(
            text = ":  $value",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF1E293B),
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * युझरच्या नोंदी / रिमाइंडर्स कार्ड (User Notes Card - Scrollable)
 */
@Composable
private fun UserNotesCard(
    notes: List<UserNote>,
    isPastDate: Boolean,
    onDeleteNote: (String) -> Unit,
    onAddNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.detail_notes_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )

                if (!isPastDate) {
                    IconButton(onClick = onAddNoteClick, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = stringResource(R.string.detail_btn_add_note),
                            tint = KalnirnayPrimaryBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (notes.isEmpty()) {
                Text(
                    text = stringResource(R.string.detail_no_notes),
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                // १० रिमाइंडर्स असल्यास कार्डमध्ये सहज स्क्रोल करता येईल (Max height 240.dp with vertical scroll)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    notes.forEach { note ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFFBEB),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = note.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A),
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (note.time.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = Color(0xFFFEF3C7),
                                                border = BorderStroke(0.6.dp, Color(0xFFFDE68A))
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AccessTime,
                                                        contentDescription = null,
                                                        tint = Color(0xFFB45309),
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = note.time,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFB45309)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (note.note.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = note.note,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.detail_btn_delete),
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * शुभ मुहूर्त व राहुकाळ कार्ड
 */
@Composable
private fun ShubhMuhuratCard(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = KalnirnayPrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.detail_muhurat_rahukaal_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_amrit_kaal_label),
                time = day.amritKaal,
                badgeColor = Color(0xFF10B981),
                badgeText = stringResource(R.string.detail_amrit_kaal_badge),
                textColor = Color(0xFF065F46)
            )

            Spacer(modifier = Modifier.height(8.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_abhijit_muhurat_label),
                time = day.abhijitMuhurat,
                badgeColor = Color(0xFF3B82F6),
                badgeText = stringResource(R.string.detail_abhijit_muhurat_badge),
                textColor = Color(0xFF1E40AF)
            )

            Spacer(modifier = Modifier.height(8.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_rahukaal_label),
                time = day.rahukaal,
                badgeColor = Color(0xFFEF4444),
                badgeText = stringResource(R.string.detail_rahukaal_badge),
                textColor = Color(0xFF991B1B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            MuhuratRowItem(
                label = stringResource(R.string.detail_gulika_kaal_label),
                time = day.gulikaKaal,
                badgeColor = Color(0xFFF59E0B),
                badgeText = stringResource(R.string.detail_gulika_kaal_badge),
                textColor = Color(0xFF92400E)
            )
        }
    }
}

@Composable
private fun MuhuratRowItem(
    label: String,
    time: String,
    badgeColor: Color,
    badgeText: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF334155)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = time,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = badgeColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * आजचा सुविचार व दिनविशेष कार्ड
 */
@Composable
private fun SuvicharAndDinvisheshCard(
    day: CalendarDay,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.5.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // सुविचार
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "💭", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.detail_suvichar_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF0FDF4),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "\"${day.suvichar}\"",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF166534),
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // दिनविशेष
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "📜", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.detail_dinvishesh_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = day.dinvishesh,
                    fontSize = 13.5.sp,
                    color = Color(0xFF92400E),
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

