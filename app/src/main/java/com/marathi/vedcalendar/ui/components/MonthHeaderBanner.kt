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
import com.marathi.vedcalendar.util.LanguageManager

internal fun formatShakaSamvatForBanner(shakaSamvat: String, isEnglish: Boolean): String {
    if (!isEnglish) return shakaSamvat
    val trimmed = shakaSamvat.trim()
    if (trimmed.contains("\n")) return trimmed
    val shakaIdx = trimmed.indexOf("Shaka ", ignoreCase = true)
    return if (shakaIdx > 0) {
        val monthsPart = trimmed.substring(0, shakaIdx).trim()
        val shakaPart = trimmed.substring(shakaIdx).trim()
        "$monthsPart\n$shakaPart"
    } else {
        trimmed
    }
}

/**
 * महिना हेडर पट्टा
 * (क्लिक केल्यावर वर्ष / महिना निवड डायलॉग उघडतो)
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
    val isEnglish = LanguageManager.currentLangState == LanguageManager.LANG_ENGLISH
    val displayShaka = remember(shakaSamvat, isEnglish) {
        formatShakaSamvatForBanner(shakaSamvat, isEnglish)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(width = 1.dp, color = Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (isEnglish) 5.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // १. डावीकडे: महिना क्रमांक बॅज (रॉयल प्रायमरी ब्लू + पांढरी बॉर्डर व मोठा पांढरा आकडा)
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onHeaderClick() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .width(42.dp)
                        .background(
                            color = KalnirnayPrimaryBlue,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = monthNumber.toMarathiDigits(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // २. महिना व वर्ष नाव (क्लिक केल्यावर डायलॉग उघडेल)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onHeaderClick() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$monthNameMarathi ${year.toMarathiDigits()}",
                        fontSize = if (isEnglish && monthNameMarathi.length >= 8) 15.5.sp else 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = KalnirnayDarkBlue,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = stringResource(R.string.select_month_year_dialog_title),
                        tint = KalnirnayPrimaryBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // ३. उजवीकडे: हिंदू चांद्रमास / शके संवत तपशील (रॉयल प्रायमरी ब्लू बॅकग्राउंड + पांढरा टेक्स्ट)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = KalnirnayPrimaryBlue,
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .widthIn(max = if (isEnglish) 165.dp else 175.dp)
            ) {
                Text(
                    text = displayShaka,
                    fontSize = if (isEnglish) 11.sp else 12.5.sp,
                    lineHeight = if (isEnglish) 13.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = if (isEnglish) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(
                        horizontal = 8.dp,
                        vertical = if (isEnglish) 4.dp else 5.dp
                    )
                )
            }
        }
    }
}
