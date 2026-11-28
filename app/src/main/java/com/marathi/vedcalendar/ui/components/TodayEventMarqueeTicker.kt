package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.domain.model.CalendarDay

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
    val items = remember(todayDay) {
        val list = mutableListOf<String>()
        if (todayDay != null) {
            // १. प्रमुख सण व उत्सव (Festivals)
            list.addAll(todayDay.safeFestivals)

            // २. संकष्टी / एकादशी / पौर्णिमा / अमावस्या विशेष
            if (todayDay.hasChaturthi && list.none { it.contains("चतुर्थी") }) {
                list.add("संकष्टी चतुर्थी")
            }
            if (todayDay.hasEkadashi && list.none { it.contains("एकादशी") }) {
                list.add("एकादशी")
            }
            if (todayDay.hasPurnima && list.none { it.contains("पौर्णिमा") || it.contains("पूर्णिमा") }) {
                list.add("पौर्णिमा")
            }
            if (todayDay.hasAmavasya && list.none { it.contains("अमावस्या") || it.contains("अमावास्या") }) {
                list.add("अमावस्या")
            }

            // ३. तिथी
            todayDay.tithi?.trim()?.takeIf { it.isNotEmpty() }?.let {
                list.add("तिथी: $it")
            }

            // ४. शुभ दिवस
            if (todayDay.isShubhDiwas && list.none { it.contains("शुभ दिवस") }) {
                list.add("शुभ दिवस")
            }

            // ५. नक्षत्र
            todayDay.nakshatra?.trim()?.takeIf { it.isNotEmpty() }?.let {
                list.add("नक्षत्र: $it")
            }

            // ६. चंद्रोदय (जर उपलब्ध असेल)
            todayDay.moonrise?.trim()?.takeIf { it.isNotEmpty() }?.let {
                list.add("चंद्रोदय: $it")
            }

            // ७. सूर्योदय / सूर्यास्त
            list.add("सूर्योदय: ${todayDay.safeSunrise}")
            list.add("सूर्यास्त: ${todayDay.safeSunset}")
        }
        if (list.isEmpty()) {
            listOf("आज कोणताही विशेष सण नाही", "शुभ दिवस")
        } else {
            list
        }
    }

    // सणांना एकमेकांपासून विलग करण्यासाठी आकर्षक चिन्ह (✦)
    val tickerText = remember(items) {
        items.joinToString("   ✦   ")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color(0xFFFFF7ED), // हलका आकर्षक भगवा/क्रीम रंग (Warm Festive Peach/Cream)
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // वरची सूक्ष्म भगवी विभाजन रेषा (Top Divider)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(Color(0xFFFED7AA))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // डावीकडे: स्थिर/Sticky '🚩 आज :' लेबल (नेहमी डावीकडे स्थिर राहील)
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFC2410C), // गडद भगवा/सिंदूरी रंग (Rich Saffron / Terracotta)
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🚩 आज :",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                // उजवीकडे: सतत स्क्रोल होणारा मजकूर (Continuous Marquee Ticker)
                Text(
                    text = tickerText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF7C2D12), // गडद कथ्था/तपकिरी रंग (High contrast, easy to read)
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

                // अगदी लहान उजवीकडील सूक्ष्म ॲरो/टॅप चिन्ह
                Text(
                    text = "❯",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEA580C).copy(alpha = 0.5f),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}
