package com.marathi.vedcalendar.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.GoldSilverRates
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue
import com.marathi.vedcalendar.ui.theme.VedPrimaryDark

/**
 * मुख्य कॅलेंडर स्क्रीनवर ब्लिंकिंग डॉटसह थेट सोने-चांदीचे भाव दाखवणारी पट्टी
 */
@Composable
fun GoldSilverLiveTicker(
    rates: GoldSilverRates,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ब्लिंकिंग ॲनिमेशन (Blinking Pulse Effect)
    val infiniteTransition = rememberInfiniteTransition(label = "live_dot_pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color(0xFFFFFBEB),
        shadowElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // डावीकडे: LIVE ब्लिंकिंग डॉट + मजकूर
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // लहान ब्लिंकिंग लाल गोल ठिपका
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(Color(0xFFDC2626))
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = stringResource(R.string.gold_silver_live_badge),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFDC2626)
                )

                Spacer(modifier = Modifier.width(7.dp))

                Text(
                    text = stringResource(R.string.gold_silver_ticker_format, rates.gold24k, rates.silver1kg),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = VedPrimaryDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // उजवीकडे: 'तपशील ❯' बटण (Primary Blue background + White text & arrow)
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                color = KalnirnayPrimaryBlue,
                modifier = Modifier.padding(start = 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.gold_silver_ticker_details),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
