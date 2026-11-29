package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.ui.theme.*

/**
 * महिना हेडर पट्टा
 * (क्लिक केल्यावर वर्ष / महिना निवड डायलॉग उघडतो)
 * श्रावण महिन्यासाठी विशेष पवित्र बिल्वपत्र हिरवी व सोनेरी थीम
 */
@Composable
fun MonthHeaderBanner(
    monthNumber: Int,
    year: Int,
    monthNameMarathi: String,
    shakaSamvat: String,
    onHeaderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isShravanMonth = shakaSamvat.contains("श्रावण")

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(width = 1.dp, color = if (isShravanMonth) ShravanHeaderBorder else Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // १. डावीकडे: खालील 'वार रिबन'शी (४२.dp) तंतोतंत मध्यभागी अलाईन केलेला महिना क्रमांक बॅज
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onHeaderClick() },
                contentAlignment = Alignment.Center
            ) {
                // ओव्हल / कॅप्सूल आकाराचा महिना क्रमांक बॅज (श्रावणात पवित्र हिरवा, एरवी रॉयल नेव्ही + सोनेरी बॉर्डर व आकडा)
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .width(36.dp)
                        .background(
                            color = if (isShravanMonth) ShravanSacredGreen else KalnirnayPrimaryBlue,
                            shape = RoundedCornerShape(50)
                        )
                        .border(
                            width = 1.5.dp,
                            color = KalnirnayAccentGold,
                            shape = RoundedCornerShape(50)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = monthNumber.toMarathiDigits(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KalnirnayAccentGold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // २. महिना व वर्ष नाव (क्लिक केल्यावर डायलॉग उघडेल)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onHeaderClick() }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$monthNameMarathi ${year.toMarathiDigits()}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isShravanMonth) Color(0xFF14532D) else KalnirnayDarkBlue,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                if (isShravanMonth) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ShravanHeaderBadgeBg,
                        border = BorderStroke(0.8.dp, ShravanHeaderBorder)
                    ) {
                        Text(
                            text = "🌿 श्रावण",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ShravanSacredGreen,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = stringResource(R.string.select_month_year_dialog_title),
                    tint = if (isShravanMonth) ShravanSacredGreen else KalnirnayPrimaryBlue,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))

            // ३. उजवीकडे: हिंदू चांद्रमास / शके संवत तपशील (श्रावणात पवित्र हिरव्या बॅजमध्ये)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isShravanMonth) ShravanHeaderBadgeBg else Color(0xFFFEF2F2),
                border = BorderStroke(0.8.dp, if (isShravanMonth) ShravanHeaderBorder else Color(0xFFFECACA)),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .widthIn(max = 165.dp)
            ) {
                Text(
                    text = shakaSamvat,
                    fontSize = 10.5.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isShravanMonth) ShravanSacredGreen else KalnirnayCrimsonRed,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}
