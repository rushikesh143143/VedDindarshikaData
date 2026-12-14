package com.marathi.vedcalendar.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue
import com.marathi.vedcalendar.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * वेद दिनदर्शिका - पारंपारिक उभा ग्रिड
 * डाव्या बाजूला ७ वार (र, सो, मं, बु, गु, शु, श) आणि आडव्या ओळीत आठवड्यानुसार तारखा.
 * आजची तारीख (Current Date) सतत ब्लिंक (Blink / Pulse Animation) होते.
 */
@Composable
fun KalnirnayVerticalGrid(
    gridMatrix: List<List<CalendarDay?>>,
    selectedDay: CalendarDay?,
    onDayClick: (CalendarDay) -> Unit,
    modifier: Modifier = Modifier
) {
    if (gridMatrix.isEmpty() || gridMatrix.all { it.isEmpty() }) return

    val totalColumns = 5

    // आजची तारीख स्ट्रिंग (उदा. "2026-11-19" किंवा चालू तारीख)
    val todayDateStr = remember {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.format(Date())
    }

    val currentLang = com.marathi.vedcalendar.util.LanguageManager.currentLangState
    val isEnglish = currentLang == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        for (rowIndex in 0 until 7) {
            val shortDayLabel = MonthCalendarData.DAY_SHORT_LABELS.getOrElse(rowIndex) { "" }
            val fullDayName = MonthCalendarData.DAY_RIBBON_LABELS.getOrElse(rowIndex) { "" }
            val isSunday = rowIndex == 0
            val rowDays = gridMatrix.getOrElse(rowIndex) { emptyList() }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // डाव्या बाजूची वारांची रिबन (Sunday Red, Other Maroon)
                WeekdayRibbon(
                    shortLabel = shortDayLabel,
                    fullName = fullDayName,
                    isSunday = isSunday,
                    modifier = Modifier.width(46.dp),
                    isEnglish = isEnglish
                )

                // आठवड्यानुसार दिवसांचे सेल्स (Week Columns)
                for (colIndex in 0 until totalColumns) {
                    val day = rowDays.getOrNull(colIndex)
                    // फक्त आणि फक्त आजची खरी तारीख ब्लिंक होईल
                    val isToday = day != null && day.date == todayDateStr

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        if (day != null) {
                            CalendarDayCell(
                                day = day,
                                isToday = isToday,
                                onClick = { onDayClick(day) },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val hasEmptyAbove = rowIndex > 0 && gridMatrix.getOrNull(rowIndex - 1)?.getOrNull(colIndex) == null
                            val hasEmptyBelow = rowIndex < 6 && gridMatrix.getOrNull(rowIndex + 1)?.getOrNull(colIndex) == null

                            EmptyGridCell(
                                hasEmptyAbove = hasEmptyAbove,
                                hasEmptyBelow = hasEmptyBelow,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * डाव्या बाजूचा वाराचा टॅब / रिबन
 */
@Composable
private fun WeekdayRibbon(
    shortLabel: String,
    fullName: String,
    isSunday: Boolean,
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false
) {
    val bgColor = if (isSunday) WeekdayRibbonSundayRed else WeekdayRibbonWeekday

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        // सर्व वारांच्या (रवि, सोम, मंगळ, बुध...) प्रत्येक बॉक्सच्या वर-खाली ०.७.dp ची नाजूक पांढरी विभाजन रेषा
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 0.7.dp.toPx()
            val halfW = strokeW / 2f

            // १. वरची पांढरी विभाजन रेषा
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(0f, halfW),
                end = Offset(size.width, halfW),
                strokeWidth = strokeW
            )
            // २. खालची पांढरी विभाजन रेषा
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(0f, size.height - halfW),
                end = Offset(size.width, size.height - halfW),
                strokeWidth = strokeW
            )
            // ३. उजवीकडील सूक्ष्म विभाजन रेषा
            drawLine(
                color = Color.White.copy(alpha = 0.40f),
                start = Offset(size.width - halfW, 0f),
                end = Offset(size.width - halfW, size.height),
                strokeWidth = strokeW
            )
        }
        val ribbonHeight = maxHeight
        val shortLabelSize = if (ribbonHeight < 60.dp) 18.sp else 21.sp
        val baseFullNameSize = if (ribbonHeight < 60.dp) 8.5.sp else 10.sp
        val fullNameSize = if (isEnglish) {
            if (ribbonHeight < 60.dp) 8.5.sp else 9.5.sp
        } else {
            baseFullNameSize
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            Text(
                text = shortLabel,
                fontSize = shortLabelSize,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(if (ribbonHeight < 60.dp) 1.dp else 2.dp))
            Text(
                text = fullName,
                fontSize = fullNameSize,
                fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Medium,
                color = Color.White.copy(alpha = 0.95f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private data class CellScalingParams(
    val f1FontSize: androidx.compose.ui.unit.TextUnit,
    val f1LineHeight: androidx.compose.ui.unit.TextUnit,
    val f2FontSize: androidx.compose.ui.unit.TextUnit,
    val f2LineHeight: androidx.compose.ui.unit.TextUnit,
    val dateFontSize: androidx.compose.ui.unit.TextUnit,
    val shubhDivasFontSize: androidx.compose.ui.unit.TextUnit,
    val iconSize: androidx.compose.ui.unit.Dp
)

/**
 * प्रत्येक दिवसाचा पारंपारिक दिनदर्शिका सेल
 */
@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val blinkAlpha = if (isToday) {
        val infiniteTransition = rememberInfiniteTransition(label = "current_date_blink")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "blink_alpha"
        )
        alpha
    } else 1.0f

    val isSunday = day.dayOfWeekIndex == 1
    val isRedNumber = isSunday || day.isHoliday
    val dateColor = if (isRedNumber) VedDateSundayRed else VedDateWeekday

    val isSankashti = day.hasChaturthi
    val isEkadashi = day.hasEkadashi
    val isPournima = day.hasPurnima
    val isAmavasya = day.hasAmavasya
    val isShravan = day.isShravanDay
    val isShravaniSomwar = day.isShravaniSomwar

    val cellBackgroundColor = when {
        isToday -> VedPrimaryMaroon.copy(alpha = 0.08f + (0.16f * blinkAlpha))
        isAmavasya -> KalnirnayAmavasyaCellBg
        isPournima -> KalnirnayPournimaCellBg
        isEkadashi -> KalnirnayEkadashiCellBg
        isSankashti -> KalnirnaySankashtiCellBg
        isShravan -> KalnirnayShravanCellBg
        else -> VedCellBg
    }

    val cellBorderColor = when {
        isToday -> VedPrimaryMaroon.copy(alpha = blinkAlpha)
        isShravan -> Color(0xFF4ADE80)
        else -> VedGridLine
    }
    val cellBorderWidth = if (isToday) 2.dp else if (isShravan) 1.dp else 0.5.dp

    BoxWithConstraints(
        modifier = modifier
            .background(cellBackgroundColor)
            .border(width = cellBorderWidth, color = cellBorderColor)
            .clickable { onClick() }
    ) {
        val cellHeight = maxHeight
        val f1 = day.festival1?.trim()?.replace(Regex("\\s+"), " ") ?: ""
        val f2 = day.festival2?.trim()?.replace(Regex("\\s+"), " ") ?: ""
        var f1LineCount by remember(f1) { mutableIntStateOf(1) }

        // तारीख क्रमांकाचा आकार (dateFontSize) सर्व सेल्ससाठी एकसमान (uniform) राहण्यासाठी केवळ स्क्रीन/सेल उंचीनुसार निश्चित केला जातो
        val uniformDateFontSize = when {
            cellHeight < 56.dp -> 18.sp
            cellHeight in 56.dp..<68.dp -> 20.sp
            cellHeight in 68.dp..88.dp -> 25.sp
            else -> 28.sp
        }

        // F1 (Primary Festival) आणि F2 (Secondary Festival) चे फॉन्ट स्केलिंग
        // जर F1 लहान असेल किंवा 1 ओळीत बसत असेल (उपलब्ध जागा जास्त असेल), तर F2 चा आकार वाढवला जातो (मोठा व स्पष्ट)
        // जर F1 मोठा असेल किंवा 2 ओळींवर गेला असेल (जागा कमी असेल), तर F2 कॉम्पॅक्ट होऊन व्यवस्थित बसतो
        val isF1SingleLine = f1LineCount <= 1 && f1.length <= 18
        val params = remember(cellHeight, f1.length, f2.length, isF1SingleLine) {
            when {
                cellHeight < 56.dp -> {
                    // अतिशय लहान / कॉम्पॅक्ट स्क्रीन (उदा. 360x640dp किंवा 720x1280 @ 320dpi)
                    val f1Size = if (f1.length > 25) 5.4.sp else 6.0.sp
                    val f2Size = when {
                        !isF1SingleLine || f2.length > 24 -> 4.8.sp
                        f2.length > 14 -> 5.4.sp
                        else -> 6.0.sp
                    }
                    CellScalingParams(
                        f1FontSize = f1Size,
                        f1LineHeight = f1Size * 1.10f,
                        f2FontSize = f2Size,
                        f2LineHeight = f2Size * 1.12f,
                        dateFontSize = uniformDateFontSize,
                        shubhDivasFontSize = 6.4.sp,
                        iconSize = 8.5.dp
                    )
                }
                cellHeight in 56.dp..<68.dp -> {
                    // मध्यम कॉम्पॅक्ट स्क्रीन
                    val f1Size = if (f1.length > 25) 5.8.sp else 6.6.sp
                    val f2Size = when {
                        !isF1SingleLine || f2.length > 24 -> 5.4.sp
                        f2.length > 14 -> 6.0.sp
                        else -> 6.6.sp
                    }
                    CellScalingParams(
                        f1FontSize = f1Size,
                        f1LineHeight = f1Size * 1.12f,
                        f2FontSize = f2Size,
                        f2LineHeight = f2Size * 1.12f,
                        dateFontSize = uniformDateFontSize,
                        shubhDivasFontSize = 7.0.sp,
                        iconSize = 9.5.dp
                    )
                }
                cellHeight in 68.dp..88.dp -> {
                    // मध्यम / प्रमाणित स्क्रीन (उदा. 390-411dp)
                    val f1Size = when {
                        f1.length > 30 -> 6.8.sp
                        f1.length > 18 -> 7.4.sp
                        else -> 8.0.sp
                    }
                    val f2Size = when {
                        !isF1SingleLine -> {
                            // F1 ने २ ओळी घेतल्या आहेत -> जागा मर्यादित असल्याने कॉम्पॅक्ट
                            when {
                                f2.length > 24 -> 5.8.sp
                                f2.length > 14 -> 6.2.sp
                                else -> 6.8.sp
                            }
                        }
                        else -> {
                            // F1 फक्त १ ओळीत आहे -> मुबलक जागा उपलब्ध असल्याने F2 स्पष्ट व मोठा
                            when {
                                f2.length > 24 -> 6.4.sp
                                f2.length > 14 -> 7.0.sp
                                else -> 7.5.sp
                            }
                        }
                    }
                    CellScalingParams(
                        f1FontSize = f1Size,
                        f1LineHeight = f1Size * 1.12f,
                        f2FontSize = f2Size,
                        f2LineHeight = f2Size * 1.12f,
                        dateFontSize = uniformDateFontSize,
                        shubhDivasFontSize = 8.0.sp,
                        iconSize = 11.dp
                    )
                }
                else -> {
                    // मोठी / उंच स्क्रीन (Pixel 7a, 8 Pro, Ultra, 890dp+)
                    val f1Size = when {
                        f1.length > 30 -> 7.4.sp
                        f1.length > 18 -> 8.2.sp
                        else -> 8.8.sp
                    }
                    val f2Size = when {
                        !isF1SingleLine -> {
                            // F1 ने २ ओळी घेतल्या आहेत -> जागा मर्यादित
                            when {
                                f2.length > 26 -> 6.4.sp
                                f2.length > 16 -> 7.0.sp
                                else -> 7.6.sp
                            }
                        }
                        else -> {
                            // F1 फक्त १ ओळीत आहे -> मुबलक जागा उपलब्ध असल्याने F2 छान मोठा व स्पष्ट
                            when {
                                f2.length > 26 -> 7.0.sp
                                f2.length > 16 -> 7.6.sp
                                else -> 8.2.sp
                            }
                        }
                    }
                    CellScalingParams(
                        f1FontSize = f1Size,
                        f1LineHeight = f1Size * 1.12f,
                        f2FontSize = f2Size,
                        f2LineHeight = f2Size * 1.12f,
                        dateFontSize = uniformDateFontSize,
                        shubhDivasFontSize = 8.8.sp,
                        iconSize = 12.5.dp
                    )
                }
            }
        }

        CornerFlourishOverlay(modifier = Modifier.fillMaxSize())

        if (cellHeight < 68.dp) {
            // कॉम्पॅक्ट स्क्रीन (उदा. 360x640dp, लहान/जुने फोन): इव्हेंट्स आणि तारीख आकडा यांच्यात टक्कर होऊ नये म्हणून
            // तारीख आकडा BottomEnd ला फ्लोट होतो आणि इव्हेंट्स डाव्या बाजूला पूर्ण उपलब्ध जागेत व्यवस्थित दिसतात
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 1.dp)
            ) {
                // १. वरचा पट्टा: शुभ दिवस + धार्मिक चिन्हे
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopStart)
                        .heightIn(min = params.iconSize),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (day.isShubhDiwas) {
                        Text(
                            text = stringResource(R.string.shubh_divas),
                            fontSize = params.shubhDivasFontSize,
                            lineHeight = params.shubhDivasFontSize * 1.15f,
                            fontWeight = FontWeight.Bold,
                            color = VedShubhDivasRed,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                        modifier = Modifier.padding(top = 1.dp, end = 1.5.dp)
                    ) {
                        if (isEkadashi) {
                            BhagwaEkadashiFlag(modifier = Modifier.size(params.iconSize * 1.1f))
                        }
                        if (isSankashti) {
                            RedModakIcon(modifier = Modifier.size(params.iconSize * 1.1f))
                        }
                        if (day.hasPurnima) {
                            PournimaMoonIcon(modifier = Modifier.size(params.iconSize * 1.05f))
                        }
                        if (day.hasAmavasya) {
                            AmavasyaMoonIcon(modifier = Modifier.size(params.iconSize))
                        }
                        if (isShravaniSomwar && !isEkadashi && !isSankashti && !day.hasPurnima && !day.hasAmavasya) {
                            Text(text = "🌿", fontSize = (params.iconSize.value * 0.85f).sp)
                        }
                    }
                }

                // २. मध्यवर्ती व डावा भाग: इव्हेंट्स (तारीख आकड्यासाठी उजवीकडे २१dp जागा सोडून)
                if (f1.isNotEmpty() || f2.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = params.iconSize + 1.dp, end = 21.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.5.dp)
                    ) {
                        if (f1.isNotEmpty()) {
                            val isWeekdayHoliday = !isSunday && day.isHoliday
                            val f1Color = if (isWeekdayHoliday) VedDateSundayRed else Color(0xFF0F172A)
                            val f1Weight = if (isWeekdayHoliday) FontWeight.Bold else FontWeight.SemiBold
                            Text(
                                text = f1,
                                fontSize = params.f1FontSize,
                                lineHeight = params.f1LineHeight,
                                fontWeight = f1Weight,
                                color = f1Color,
                                softWrap = true,
                                overflow = TextOverflow.Clip,
                                onTextLayout = { textLayoutResult ->
                                    f1LineCount = textLayoutResult.lineCount
                                }
                            )
                        }
                        // जर पहिला इव्हेंट ३ किंवा त्यापेक्षा जास्त ओळींवर गेला, तर दुसरा इव्हेंट लपवला जातो जेणेकरून लेआउट कट होणार नाही
                        if (f2.isNotEmpty() && f1LineCount < 3) {
                            Text(
                                text = f2,
                                fontSize = params.f2FontSize,
                                lineHeight = params.f2LineHeight,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1E293B),
                                softWrap = true,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // ३. उजव्या तळाशी मराठी आकडा
                Text(
                    text = day.dayMarathi,
                    fontSize = params.dateFontSize,
                    lineHeight = params.dateFontSize * 0.95f,
                    fontWeight = FontWeight.Bold,
                    color = if (isToday && !isRedNumber) VedPrimaryMaroon else dateColor,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 1.dp, bottom = 0.5.dp)
                )
            }
        } else {
            // प्रमाणित व उंच स्क्रीन (>= 68dp): पारंपारिक कालनिर्णय व्हर्टिकल कॉलम लेआउट
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.5.dp, vertical = 1.5.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // १. वरचा भाग: डाव्या बाजूला "शुभ दिवस" आणि समोरासमोर उजव्या बाजूला धार्मिक चिन्हे (कॉर्नरपासून योग्य अंतरावर)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = params.iconSize),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // डावीकडे "शुभ दिवस"
                    if (day.isShubhDiwas) {
                        Text(
                            text = stringResource(R.string.shubh_divas),
                            fontSize = params.shubhDivasFontSize,
                            lineHeight = params.shubhDivasFontSize * 1.15f,
                            fontWeight = FontWeight.Bold,
                            color = VedShubhDivasRed,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    // उजवीकडे धार्मिक चिन्हे (कॉर्नरला न चिकटता योग्य स्पेसिंगसह)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(top = 1.5.dp, end = 2.dp)
                    ) {
                        if (isEkadashi) {
                            BhagwaEkadashiFlag(modifier = Modifier.size(params.iconSize * 1.15f))
                        }
                        if (isSankashti) {
                            RedModakIcon(modifier = Modifier.size(params.iconSize * 1.15f))
                        }
                        if (day.hasPurnima) {
                            PournimaMoonIcon(modifier = Modifier.size(params.iconSize * 1.1f))
                        }
                        if (day.hasAmavasya) {
                            AmavasyaMoonIcon(modifier = Modifier.size(params.iconSize * 1.05f))
                        }
                        if (isShravaniSomwar && !isEkadashi && !isSankashti && !day.hasPurnima && !day.hasAmavasya) {
                            Text(text = "🌿", fontSize = (params.iconSize.value * 0.85f).sp)
                        }
                    }
                }

                // २. मध्यवर्ती भाग: जास्तीत जास्त २ इव्हेंट्स (f1 आणि f2) - कालनिर्णय स्टाईल ठळक फॉन्ट व कोणतीही कपात न होता (No ellipsis / wrap to new line)
                if (f1.isNotEmpty() || f2.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.5.dp)
                    ) {
                        if (f1.isNotEmpty()) {
                            val isWeekdayHoliday = !isSunday && day.isHoliday
                            val f1Color = if (isWeekdayHoliday) VedDateSundayRed else Color(0xFF0F172A)
                            val f1Weight = if (isWeekdayHoliday) FontWeight.Bold else FontWeight.SemiBold
                            Text(
                                text = f1,
                                fontSize = params.f1FontSize,
                                lineHeight = params.f1LineHeight,
                                fontWeight = f1Weight,
                                color = f1Color,
                                softWrap = true,
                                overflow = TextOverflow.Clip,
                                onTextLayout = { textLayoutResult ->
                                    f1LineCount = textLayoutResult.lineCount
                                }
                            )
                        }
                        // जर पहिला इव्हेंट ३ किंवा त्यापेक्षा जास्त ओळींवर गेला, तर दुसरा इव्हेंट लपवला जातो जेणेकरून लेआउट कट होणार नाही
                        if (f2.isNotEmpty() && f1LineCount < 3) {
                            Text(
                                text = f2,
                                fontSize = params.f2FontSize,
                                lineHeight = params.f2LineHeight,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1E293B),
                                softWrap = true,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                // ३. खालचा भाग: उजव्या तळाशी मराठी आकडा (पारंपारिक कालनिर्णय स्टाईल, मोठा व ठळक/बोल्ड)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Text(
                        text = day.dayMarathi,
                        fontSize = params.dateFontSize,
                        lineHeight = params.dateFontSize * 0.95f,
                        fontWeight = FontWeight.Bold,
                        color = if (isToday && !isRedNumber) VedPrimaryMaroon else dateColor,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(end = 1.dp, bottom = 0.5.dp)
                    )
                }
            }
        }
    }
}

/**
 * संकष्टी व विनायक चतुर्थीसाठी पारंपारिक श्री गणेश चिन्ह (Red Ganesha Icon)
 */
@Composable
fun RedModakIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    Image(
        painter = painterResource(R.drawable.ic_ganesha),
        contentDescription = stringResource(R.string.icon_sankashti_moon),
        modifier = modifier
    )
}

/**
 * एकादशीसाठी वारकरी/हिंदू भगवा ध्वज (Bhagwa Ekadashi Flag with Flagpole)
 */
@Composable
fun BhagwaEkadashiFlag(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) {
    Image(
        painter = painterResource(R.drawable.ic_ekadashi_flag),
        contentDescription = stringResource(R.string.icon_ekadashi),
        modifier = modifier
    )
}

/**
 * पौर्णिमा: तेजस्वी सोनेरी चंद्र (Full Moon Icon)
 */
@Composable
fun PournimaMoonIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_pournima_moon),
        contentDescription = stringResource(R.string.icon_purnima),
        modifier = modifier
    )
}

/**
 * अमावस्या: दर्श अमावस्या चंद्र (New Moon Icon)
 */
@Composable
fun AmavasyaMoonIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_amavasya_moon),
        contentDescription = stringResource(R.string.icon_amavasya),
        modifier = modifier
    )
}

@Composable
private fun EmptyGridCell(
    hasEmptyAbove: Boolean,
    hasEmptyBelow: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .background(Color(0xFFFBF4F2))
    ) {
        val strokeWidth = 0.5.dp.toPx()
        val color = VedGridLine

        // डावी बाजू (Left border)
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(0f, size.height),
            strokeWidth = strokeWidth
        )

        // उजवी बाजू (Right border)
        drawLine(
            color = color,
            start = Offset(size.width, 0f),
            end = Offset(size.width, size.height),
            strokeWidth = strokeWidth
        )

        // वरची बाजू (केवळ वर रिकामा बॉक्स नसेल तरच - म्हणजे क्लब केलेल्या बॉक्सच्या वरची बाह्य बॉर्डर)
        if (!hasEmptyAbove) {
            drawLine(
                color = color,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = strokeWidth
            )
        }

        // खालची बाजू (केवळ खाली रिकामा बॉक्स नसेल तरच - म्हणजे क्लब केलेल्या बॉक्सच्या खालची बाह्य बॉर्डर)
        if (!hasEmptyBelow) {
            drawLine(
                color = color,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = strokeWidth
            )
        }
    }
}

@Composable
private fun CornerFlourishOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val color = KalnirnayPrimaryBlue.copy(alpha = 0.55f)
        val strokeW = 1.2.dp.toPx()
        val armLen = 7.5.dp.toPx()
        val curveR = 3.5.dp.toPx()
        val dotR = 1.2.dp.toPx()
        val offset = 2.5.dp.toPx()

        val w = size.width
        val h = size.height

        // १. वर-डावा कोपरा (Top-Left Corner Motif)
        val pathTL = Path().apply {
            moveTo(0f, armLen)
            lineTo(0f, curveR)
            quadraticTo(0f, 0f, curveR, 0f)
            lineTo(armLen, 0f)
        }
        drawPath(pathTL, color = color, style = Stroke(width = strokeW))
        drawCircle(color = color, radius = dotR, center = Offset(offset, offset))

        // २. वर-उजवा कोपरा (Top-Right Corner Motif)
        val pathTR = Path().apply {
            moveTo(w - armLen, 0f)
            lineTo(w - curveR, 0f)
            quadraticTo(w, 0f, w, curveR)
            lineTo(w, armLen)
        }
        drawPath(pathTR, color = color, style = Stroke(width = strokeW))
        drawCircle(color = color, radius = dotR, center = Offset(w - offset, offset))

        // ३. खाली-डावा कोपरा (Bottom-Left Corner Motif)
        val pathBL = Path().apply {
            moveTo(0f, h - armLen)
            lineTo(0f, h - curveR)
            quadraticTo(0f, h, curveR, h)
            lineTo(armLen, h)
        }
        drawPath(pathBL, color = color, style = Stroke(width = strokeW))
        drawCircle(color = color, radius = dotR, center = Offset(offset, h - offset))

        // ४. खाली-उजवा कोपरा (Bottom-Right Corner Motif)
        val pathBR = Path().apply {
            moveTo(w - armLen, h)
            lineTo(w - curveR, h)
            quadraticTo(w, h, w, h - curveR)
            lineTo(w, h - armLen)
        }
        drawPath(pathBR, color = color, style = Stroke(width = strokeW))
        drawCircle(color = color, radius = dotR, center = Offset(w - offset, h - offset))
    }
}
