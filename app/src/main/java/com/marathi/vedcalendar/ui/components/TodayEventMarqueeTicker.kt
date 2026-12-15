package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue

/**
 * थेट सोने-चांदी पट्टीखाली आजचे सर्व सण, तिथी व उत्सव स्क्रोल करणारी मार्की पट्टी (Marquee Ticker)
 * डावीकडील 'आज :' हे लेबल स्थिर (sticky) राहते आणि उजवीकडे सर्व सण सतत स्क्रोल होतात.
 */
@Composable
fun TodayEventMarqueeTicker(
    todayDay: CalendarDay?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sankashtiStr = stringResource(R.string.backpage_filter_sankashti)
    val sankashtiFullStr = stringResource(R.string.icon_sankashti_moon).let {
        if (it.contains("Sankashti", ignoreCase = true)) "Sankashti Chaturthi" else "संकष्टी चतुर्थी"
    }
    val ekadashiStr = stringResource(R.string.icon_ekadashi)
    val purnimaStr = stringResource(R.string.icon_purnima)
    val amavasyaStr = stringResource(R.string.icon_amavasya)
    val shubhDivasStr = stringResource(R.string.shubh_divas)
    val noSpecialStr = stringResource(R.string.ticker_no_special_festival)
    val tithiPrefix = stringResource(R.string.detail_tithi)
    val nakshatraFmt = stringResource(R.string.ticker_nakshatra_format)
    val moonriseFmt = stringResource(R.string.ticker_moonrise_format)
    val sunriseFmt = stringResource(R.string.ticker_sunrise_format)
    val sunsetFmt = stringResource(R.string.ticker_sunset_format)

    val items = remember(todayDay, sankashtiStr, ekadashiStr, purnimaStr, amavasyaStr, shubhDivasStr, noSpecialStr) {
        val list = mutableListOf<String>()
        if (todayDay != null) {
            list.addAll(todayDay.safeFestivals)

            if (todayDay.hasChaturthi && list.none { it.contains("चतुर्थी") || it.contains("Chaturthi", ignoreCase = true) }) {
                list.add(sankashtiFullStr)
            }
            if (todayDay.hasEkadashi && list.none { it.contains("एकादशी") || it.contains("Ekadashi", ignoreCase = true) }) {
                list.add(ekadashiStr)
            }
            if (todayDay.hasPurnima && list.none { it.contains("पौर्णिमा") || it.contains("पूर्णिमा") || it.contains("Purnima", ignoreCase = true) }) {
                list.add(purnimaStr)
            }
            if (todayDay.hasAmavasya && list.none { it.contains("अमावस्या") || it.contains("अमावास्या") || it.contains("Amavasya", ignoreCase = true) }) {
                list.add(amavasyaStr)
            }

            todayDay.tithi?.trim()?.takeIf { it.isNotEmpty() }?.let {
                list.add("$tithiPrefix: $it")
            }

            if (todayDay.isShubhDiwas && list.none { it.contains("शुभ दिवस") || it.contains("Auspicious", ignoreCase = true) }) {
                list.add(shubhDivasStr)
            }

            todayDay.nakshatra?.trim()?.takeIf { it.isNotEmpty() }?.let {
                list.add(String.format(nakshatraFmt, it))
            }

            todayDay.moonrise?.trim()?.takeIf { it.isNotEmpty() }?.let {
                list.add(String.format(moonriseFmt, it))
            }

            list.add(String.format(sunriseFmt, todayDay.safeSunrise))
            list.add(String.format(sunsetFmt, todayDay.safeSunset))
        }
        if (list.isEmpty()) {
            listOf(noSpecialStr, shubhDivasStr)
        } else {
            list
        }
    }

    val tickerText = remember(items) {
        items.joinToString("   ✦   ")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color(0xFFF8FAFC),
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(Color(0xFFE2E8F0))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(28.dp)
                        .background(KalnirnayPrimaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.ticker_today_label),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // उजवीकडे: सतत स्क्रोल होणारा मजकूर (Primary Blue Color)
                Text(
                    text = tickerText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(
                            iterations = Int.MAX_VALUE,
                            animationMode = MarqueeAnimationMode.Immediately,
                            initialDelayMillis = 500,
                            spacing = MarqueeSpacing(36.dp),
                            velocity = 35.dp
                        )
                )

                // उजवीकडील सूक्ष्म ॲरो चिन्ह
                Text(
                    text = "❯",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue.copy(alpha = 0.6f),
                    modifier = Modifier.padding(start = 4.dp, end = 6.dp)
                )
            }
        }
    }
}
