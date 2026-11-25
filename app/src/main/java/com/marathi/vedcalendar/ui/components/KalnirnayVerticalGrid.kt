package com.marathi.vedcalendar.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.MonthCalendarData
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .border(width = 1.dp, color = VedGridLine)
    ) {
        for (rowIndex in 0 until 7) {
            val shortDayLabel = MonthCalendarData.DAY_SHORT_LABELS.getOrElse(rowIndex) { "" }
            val fullDayName = MonthCalendarData.DAY_NAMES.getOrElse(rowIndex) { "" }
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
                    modifier = Modifier.width(42.dp)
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
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSunday) WeekdayRibbonSundayRed else WeekdayRibbonWeekday

    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(bgColor)
            .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            Text(
                text = shortLabel,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = fullName,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.95f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

private data class CellScalingParams(
    val festivalFontSize: androidx.compose.ui.unit.TextUnit,
    val festivalLineHeight: androidx.compose.ui.unit.TextUnit,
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

    val cellBackgroundColor = when {
        isToday -> VedPrimaryMaroon.copy(alpha = 0.08f + (0.16f * blinkAlpha))
        isAmavasya -> KalnirnayAmavasyaCellBg
        isPournima -> KalnirnayPournimaCellBg
        isEkadashi -> KalnirnayEkadashiCellBg
        isSankashti -> KalnirnaySankashtiCellBg
        else -> VedCellBg
    }

    val cellBorderColor = when {
        isToday -> VedPrimaryMaroon.copy(alpha = blinkAlpha)
        else -> VedGridLine
    }
    val cellBorderWidth = if (isToday) 2.dp else 0.5.dp

    BoxWithConstraints(
        modifier = modifier
            .background(cellBackgroundColor)
            .border(width = cellBorderWidth, color = cellBorderColor)
            .clickable { onClick() }
    ) {
        val cellHeight = maxHeight
        val f1 = day.festival1?.trim()?.replace(Regex("\\s+"), " ") ?: ""
        val f2 = day.festival2?.trim()?.replace(Regex("\\s+"), " ") ?: ""
        val totalChars = f1.length + f2.length

        // तारीख क्रमांकाचा आकार (dateFontSize) सर्व सेल्ससाठी एकसमान (uniform) राहण्यासाठी केवळ स्क्रीन/सेल उंचीनुसार निश्चित केला जातो
        val uniformDateFontSize = when {
            cellHeight < 74.dp -> 20.sp
            cellHeight in 74.dp..88.dp -> 23.sp
            else -> 25.sp
        }

        // स्क्रीन व सेलच्या उंचीनुसार आणि अक्षरांच्या लांबीनुसार इव्हेंट्सचे स्वयंचलित स्केलिंग (Auto-Adaptive Scaling)
        val params = remember(cellHeight, totalChars) {
            when {
                cellHeight < 74.dp -> {
                    // लहान / कॉम्पॅक्ट स्क्रीन (उदा. 360x640dp किंवा छोट्या स्क्रीनचे फोन)
                    val fSize = when {
                        totalChars > 45 -> 4.8.sp
                        totalChars > 25 -> 5.3.sp
                        else -> 6.0.sp
                    }
                    CellScalingParams(
                        festivalFontSize = fSize,
                        festivalLineHeight = fSize * 1.15f,
                        dateFontSize = uniformDateFontSize,
                        shubhDivasFontSize = 6.8.sp,
                        iconSize = 7.5.dp
                    )
                }
                cellHeight in 74.dp..88.dp -> {
                    // मध्यम / प्रमाणित स्क्रीन (उदा. 390-411dp)
                    val fSize = when {
                        totalChars > 50 -> 5.2.sp
                        totalChars > 30 -> 5.8.sp
                        else -> 6.5.sp
                    }
                    CellScalingParams(
                        festivalFontSize = fSize,
                        festivalLineHeight = fSize * 1.16f,
                        dateFontSize = uniformDateFontSize,
                        shubhDivasFontSize = 7.5.sp,
                        iconSize = 8.5.dp
                    )
                }
                else -> {
                    // मोठी / उंच स्क्रीन (Pixel 7a, 8 Pro, Ultra, 890dp+)
                    val fSize = when {
                        totalChars > 55 -> 5.5.sp
                        totalChars > 30 -> 6.2.sp
                        else -> 7.0.sp
                    }
                    CellScalingParams(
                        festivalFontSize = fSize,
                        festivalLineHeight = fSize * 1.16f,
                        dateFontSize = uniformDateFontSize,
                        shubhDivasFontSize = 8.0.sp,
                        iconSize = 9.5.dp
                    )
                }
            }
        }

        CornerFlourishOverlay(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.5.dp, vertical = 1.5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // १. वरचा भाग: डाव्या बाजूला "शुभ दिवस" (छोट्या फॉन्टमध्ये) आणि समोरासमोर उजव्या बाजूला धार्मिक चिन्हे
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

                // उजवीकडे धार्मिक चिन्हे
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                ) {
                    if (isEkadashi) {
                        BhagwaEkadashiFlag(modifier = Modifier.size(width = params.iconSize * 1.2f, height = params.iconSize))
                    }
                    if (isSankashti) {
                        RedModakIcon(modifier = Modifier.size(params.iconSize * 1.1f))
                    }
                    if (day.hasPurnima) {
                        PournimaMoonIcon(modifier = Modifier.size(params.iconSize))
                    }
                    if (day.hasAmavasya) {
                        AmavasyaMoonIcon(modifier = Modifier.size(params.iconSize * 0.95f))
                    }
                }
            }

            // २. मध्यवर्ती भाग: जास्तीत जास्त २ इव्हेंट्स (f1 आणि f2) - पूर्णपणे फिट बसतील, कोणतीही कपात (No ellipsis / cut) नाही
            if (f1.isNotEmpty() || f2.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.5.dp)
                ) {
                    if (f1.isNotEmpty()) {
                        val isWeekdayHoliday = !isSunday && day.isHoliday
                        val f1Color = if (isWeekdayHoliday) VedDateSundayRed else VedDateTextNotes
                        val f1Weight = if (isWeekdayHoliday) FontWeight.Bold else FontWeight.Medium
                        Text(
                            text = f1,
                            fontSize = params.festivalFontSize,
                            lineHeight = params.festivalLineHeight,
                            fontWeight = f1Weight,
                            color = f1Color,
                            softWrap = true
                        )
                    }
                    if (f2.isNotEmpty()) {
                        Text(
                            text = f2,
                            fontSize = params.festivalFontSize,
                            lineHeight = params.festivalLineHeight,
                            fontWeight = FontWeight.Medium,
                            color = VedDateTextNotes,
                            softWrap = true
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // ३. खालचा भाग: उजव्या तळाशी मराठी आकडा (पारंपारिक कालनिर्णय स्टाईल, फक्त तारीख आकडा ठळक/बोल्ड)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = day.dayMarathi,
                    fontSize = params.dateFontSize,
                    lineHeight = params.dateFontSize,
                    fontWeight = FontWeight.Bold,
                    color = if (isToday && !isRedNumber) VedPrimaryMaroon else dateColor,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(end = 1.dp)
                )
            }
        }
    }
}

/**
 * संकष्टी चतुर्थीसाठी पारंपारिक लाल मोदक (Red Modak Icon)
 */
@Composable
fun RedModakIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFD32F2F)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // मोदकाचा मुख्य आकार (Path)
        val modakPath = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            cubicTo(
                w * 0.38f, h * 0.28f,
                w * 0.05f, h * 0.52f,
                w * 0.15f, h * 0.85f
            )
            cubicTo(
                w * 0.25f, h * 0.98f,
                w * 0.75f, h * 0.98f,
                w * 0.85f, h * 0.85f
            )
            cubicTo(
                w * 0.95f, h * 0.52f,
                w * 0.62f, h * 0.28f,
                w * 0.5f, h * 0.05f
            )
            close()
        }
        drawPath(path = modakPath, color = tint)

        // मोदकाच्या पारंपारिक घड्या / पाकळ्या (Flutes)
        val foldColor = Color(0xFF8B0000).copy(alpha = 0.8f)
        val strokeW = 0.6.dp.toPx()

        // मध्यवर्ती रेषा
        drawLine(
            color = foldColor,
            start = Offset(w * 0.5f, h * 0.18f),
            end = Offset(w * 0.5f, h * 0.92f),
            strokeWidth = strokeW
        )
        // डावीकडील पाकळी
        val leftFold = Path().apply {
            moveTo(w * 0.5f, h * 0.18f)
            quadraticTo(w * 0.30f, h * 0.55f, w * 0.36f, h * 0.88f)
        }
        drawPath(path = leftFold, color = foldColor, style = Stroke(width = strokeW))

        // उजवीकडील पाकळी
        val rightFold = Path().apply {
            moveTo(w * 0.5f, h * 0.18f)
            quadraticTo(w * 0.70f, h * 0.55f, w * 0.64f, h * 0.88f)
        }
        drawPath(path = rightFold, color = foldColor, style = Stroke(width = strokeW))

        // शेंड्यावर लहान सोनेरी बिंदू (Golden Tip)
        drawCircle(
            color = Color(0xFFFFD54F),
            radius = w * 0.10f,
            center = Offset(w * 0.5f, h * 0.07f)
        )
    }
}

/**
 * एकादशीसाठी पारंपारिक हिंदू भगवा ध्वज (Bhagwa Flag with flagpole)
 */
@Composable
fun BhagwaEkadashiFlag(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFFF5722)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val poleX = 1.dp.toPx()

        // काठी (Flagpole)
        drawLine(
            color = Color(0xFF5D4037),
            start = Offset(poleX, 0f),
            end = Offset(poleX, h),
            strokeWidth = 1.dp.toPx()
        )

        // पारंपारिक दुहेरी टोक असलेला हिंदू भगवा ध्वज (Double Pennant)
        val flagPath = Path().apply {
            moveTo(poleX, 0.5.dp.toPx())
            lineTo(w, h * 0.28f)
            lineTo(poleX + (w - poleX) * 0.35f, h * 0.50f)
            lineTo(w, h * 0.72f)
            lineTo(poleX, h * 0.95f)
            close()
        }
        drawPath(path = flagPath, color = color)
    }
}

/**
 * पौर्णिमा: पांढरा चंद्र डिस्क व गडद बाह्य बॉर्डर (○)
 */
@Composable
fun PournimaMoonIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f - 0.7.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        // पांढरा आतील भाग
        drawCircle(
            color = Color.White,
            radius = radius,
            center = center
        )
        // गडद बाह्य वर्तुळ
        drawCircle(
            color = Color(0xFF1E293B),
            radius = radius,
            center = center,
            style = Stroke(width = 1.3.dp.toPx())
        )
    }
}

/**
 * अमावस्या: काळी भरीव डिस्क (● - दर्श अमावस्या)
 */
@Composable
fun AmavasyaMoonIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = Color(0xFF1E293B),
            radius = radius,
            center = center
        )
    }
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
        val color = VedCornerFlourish.copy(alpha = 0.28f)
        val strokeW = 0.7.dp.toPx()
        val armLen = 5.dp.toPx()
        val curveR = 2.5.dp.toPx()
        val dotR = 0.75.dp.toPx()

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
        drawCircle(color = color, radius = dotR, center = Offset(2.dp.toPx(), 2.dp.toPx()))

        // २. वर-उजवा कोपरा (Top-Right Corner Motif)
        val pathTR = Path().apply {
            moveTo(w - armLen, 0f)
            lineTo(w - curveR, 0f)
            quadraticTo(w, 0f, w, curveR)
            lineTo(w, armLen)
        }
        drawPath(pathTR, color = color, style = Stroke(width = strokeW))
        drawCircle(color = color, radius = dotR, center = Offset(w - 2.dp.toPx(), 2.dp.toPx()))

        // ३. खाली-डावा कोपरा (Bottom-Left Corner Motif)
        val pathBL = Path().apply {
            moveTo(0f, h - armLen)
            lineTo(0f, h - curveR)
            quadraticTo(0f, h, curveR, h)
            lineTo(armLen, h)
        }
        drawPath(pathBL, color = color, style = Stroke(width = strokeW))
        drawCircle(color = color, radius = dotR, center = Offset(2.dp.toPx(), h - 2.dp.toPx()))

        // ४. खाली-उजवा कोपरा (Bottom-Right Corner Motif)
        val pathBR = Path().apply {
            moveTo(w - armLen, h)
            lineTo(w - curveR, h)
            quadraticTo(w, h, w, h - curveR)
            lineTo(w, h - armLen)
        }
        drawPath(pathBR, color = color, style = Stroke(width = strokeW))
        drawCircle(color = color, radius = dotR, center = Offset(w - 2.dp.toPx(), h - 2.dp.toPx()))
    }
}
