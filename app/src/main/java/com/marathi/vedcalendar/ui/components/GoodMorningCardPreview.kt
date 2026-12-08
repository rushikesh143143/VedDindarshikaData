package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.marathi.vedcalendar.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 🌅 'शुभ सकाळ' सुविचार व ग्रीटिंग कार्ड नमुना १ (सुवर्ण सूर्योदय थीम)
 */
@Composable
fun GoodMorningGoldenCardSample() {
    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF800000), // Deep Maroon
            Color(0xFFB30000), // Rich Red
            Color(0xFFD97706), // Warm Amber
            Color(0xFFFFFBEB)  // Soft Cream
        )
    )

    Card(
        modifier = Modifier
            .width(360.dp)
            .height(520.dp)
            .padding(8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgGradient)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. हेडर - शुभ सकाळ
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "☀️ 🌺 ☀️",
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "॥ शुभ सकाळ ॥",
                        color = Color(0xFFFFD700), // Gold
                        fontSize = 32.sp,
                        fontFamily = FontFamily(Font(R.font.rozha_one)),
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "प्रसन्न प्रभात, सुंदर दिवस!",
                        color = Color(0xFFFEF3C7),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // 2. आजची तारीख व पंचांग बॉक्स
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📅 शनिवार, ०६ डिसेंबर २०२६",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "📜 मार्गशीर्ष कृ. ११ (मोक्षदा एकादशी / गीता जयंती)",
                            color = Color(0xFFFEF08A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 3. सुविचार मुख्य बॉक्स (कॅलिग्राफी स्टाईल)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🌺 आजचा सुंदर विचार 🌺",
                            color = Color(0xFF991B1B),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "“जीवनात संघर्ष जितका कठीण असतो,\nयशाचा आनंद तितकाच जास्त गोड असतो!”",
                            color = Color(0xFF1E293B),
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.yatra_one)),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp
                        )
                    }
                }

                // 4. पंचांग वैशिष्ट्ये (सूर्योदय, नक्षत्र)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "🌅 सूर्योदय: ०६:४५ am",
                        color = Color(0xFF1E293B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "✨ नक्षत्र: स्वाती",
                        color = Color(0xFF1E293B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // 5. फुटर - युझर नाव व ब्रँडिंग
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF78350F))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "👤 शुभेच्छुक: रमेश पाटील",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "🚩 वेद दिनदर्शिका २०२६ ॲपवरून निर्मित",
                                color = Color(0xFFFDE68A),
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF59E0B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🚩",
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 540)
@Composable
fun PreviewGoodMorningGoldenCard() {
    GoodMorningGoldenCardSample()
}


