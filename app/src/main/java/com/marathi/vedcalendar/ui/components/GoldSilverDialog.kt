package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.GoldSilverRates
import com.marathi.vedcalendar.ui.theme.VedPrimaryDark
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.util.ProvideLocalizedContext

/**
 * आजचे सोने-चांदीचे थेट सराफा भाव दाखवणारा सुंदर डायलॉग
 */
@Composable
fun GoldSilverDialog(
    rates: GoldSilverRates,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null
) {
    ProvideLocalizedContext {
        Dialog(onDismissRequest = onDismiss) {
            Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // हेडर: शीर्षक व क्लोज बटण
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🪙", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.gold_silver_dialog_title),
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = VedPrimaryDark
                            )
                            val localizedCity = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.localizeCityName(
                                city = rates.city,
                                isEnglish = com.marathi.vedcalendar.util.LanguageManager.isEnglish()
                            )
                            val subtitleText = if (rates.lastUpdated.isNotBlank()) {
                                stringResource(R.string.gold_silver_bazaar_update_format, localizedCity, rates.lastUpdated)
                            } else {
                                "$localizedCity ${stringResource(R.string.gold_silver_bazaar_suffix)}"
                            }
                            Text(
                                text = subtitleText,
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onRefresh != null) {
                            IconButton(
                                onClick = onRefresh,
                                enabled = !isRefreshing,
                                modifier = Modifier.size(32.dp)
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = VedPrimaryMaroon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = stringResource(R.string.gold_silver_btn_refresh),
                                        tint = Color(0xFFB45309),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.gold_silver_btn_close),
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // सोने दर कार्ड (Gold Rates Card)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.gold_card_header),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = rates.goldChange,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rates.goldChange.startsWith("+")) Color(0xFF15803D) else Color(0xFFDC2626),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        RateRow(
                            label = stringResource(R.string.gold_rate_24k_label),
                            rate = stringResource(R.string.gold_rate_value_format, rates.gold24k),
                            isHighlight = true
                        )
                        RateRow(
                            label = stringResource(R.string.gold_rate_22k_label),
                            rate = stringResource(R.string.gold_rate_value_format, rates.gold22k)
                        )
                        RateRow(
                            label = stringResource(R.string.gold_rate_18k_label),
                            rate = stringResource(R.string.gold_rate_value_format, rates.gold18k)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // चांदी दर कार्ड (Silver Rates Card)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.silver_card_header),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFF1F5F9)
                            ) {
                                Text(
                                    text = rates.silverChange,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rates.silverChange.startsWith("+")) Color(0xFF15803D) else Color(0xFFDC2626),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        RateRow(
                            label = stringResource(R.string.silver_rate_1kg_label),
                            rate = stringResource(R.string.gold_rate_value_format, rates.silver1kg),
                            isHighlight = true
                        )
                        RateRow(
                            label = stringResource(R.string.silver_rate_10g_label),
                            rate = stringResource(R.string.gold_rate_value_format, rates.silver10g)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // तळटीप
                Text(
                    text = stringResource(R.string.gold_silver_disclaimer),
                    fontSize = 10.5.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VedPrimaryMaroon),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = stringResource(R.string.gold_silver_btn_understood),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun RateRow(label: String, rate: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            color = Color(0xFF475569),
            fontWeight = if (isHighlight) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(
            text = rate,
            fontSize = if (isHighlight) 16.sp else 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isHighlight) VedPrimaryMaroon else Color(0xFF1E293B)
        )
    }
}
