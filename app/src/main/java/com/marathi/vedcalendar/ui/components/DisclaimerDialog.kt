package com.marathi.vedcalendar.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon

/**
 * ॲप पहिल्यांदा उघडल्यावर युझरला दाखवला जाणारा
 * डिस्क्लेमर, त्रुटी दुरुस्तीची खात्री व १००% गोपनीयता डायलॉग
 */
@Composable
fun DisclaimerDialog(
    onAccept: () -> Unit
) {
    var isAccepted by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = { /* Non-cancelable: user must accept to proceed */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.86f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // १. शीर्षक हेडर
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(VedPrimaryMaroon.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gavel,
                            contentDescription = null,
                            tint = VedPrimaryMaroon,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "महत्त्वाचे डिस्क्लेमर व गोपनीयता",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                        Text(
                            text = "Important Disclaimer & Privacy Terms",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // २. स्क्रोल करण्याजोगा मुख्य मजकूर
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DisclaimerSection(
                        icon = Icons.Default.Info,
                        title = "१. माहिती संकलन व आमचा हेतू:",
                        content = "वेद दिनदर्शिकेमधील पंचांग, सण, उत्सव, ऐतिहासिक दिनविशेष, संत व महापुरुषांच्या जयंती-पुण्यतिथींची माहिती पारंपारिक संदर्भ, उपलब्ध दिनदर्शिका व विविध अधिकृत स्रोतांवरून अत्यंत आदराने व काळजीपूर्वक संकलित करण्यात आली आहे."
                    )

                    DisclaimerSection(
                        icon = Icons.Default.Gavel,
                        title = "२. अनावधानाने झालेल्या त्रुटींबद्दल दिलगिरी:",
                        content = "सर्व थोर राष्ट्रपुरुष, संत, क्रांतिकारक व देवता यांच्याबद्दल आमच्या मनात सर्वोच्च आदर आहे. माहितीचे संकलन करताना मानवी अनावधानाने किंवा संदर्भातील फरकामुळे नावांमध्ये, तिथींमध्ये अथवा उल्लेखात काही चूक/त्रुटी राहिल्यास आम्ही मनःपूर्वक दिलगिरी व्यक्त करतो."
                    )

                    DisclaimerSection(
                        icon = Icons.Default.Email,
                        title = "३. तात्काळ दुरुस्तीची खात्री (High Priority):",
                        content = "ॲपमधील कोणत्याही माहितीमध्ये त्रुटी किंवा चूक आढळल्यास कृपया आम्हाला तात्काळ कळवावे. आम्ही त्या सूचनेची तात्काळ दखल घेऊन सर्वोच्च प्राधान्याने (High Priority) आवश्यक ती सुधारणा करू."
                    )

                    // ईमेल संपर्क बॉक्स
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                            .clickable {
                                try {
                                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:codesworld24@gmail.com")
                                        putExtra(Intent.EXTRA_SUBJECT, "वेद दिनदर्शिका माहिती दुरुस्ती / त्रुटी सूचना")
                                    }
                                    context.startActivity(emailIntent)
                                } catch (_: Exception) {}
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = VedPrimaryMaroon,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "त्रुटी कळवण्यासाठी संपर्क ईमेल:",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                                Text(
                                    text = "codesworld24@gmail.com",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VedPrimaryMaroon
                                )
                            }
                        }
                    }

                    DisclaimerSection(
                        icon = Icons.Default.Security,
                        title = "४. १००% गोपनीयता व डेटा सुरक्षितता:",
                        content = "आम्ही तुमच्या गोपनीयतेचा पूर्ण आदर करतो. हे ॲप्लिकेशन युझरचा कोणताही वैयक्तिक डेटा, संपर्क (Contacts), स्थान (Location), मीडिया किंवा गोपनीय माहिती गोळा (Collect) करत नाही किंवा कोणत्याही सर्व्हरवर साठवून ठेवत नाही. हे ॲप वापरण्यासाठी १००% सुरक्षित आहे."
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // ३. चेकबॉक्स
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isAccepted = !isAccepted }
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = isAccepted,
                        onCheckedChange = { isAccepted = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = VedPrimaryMaroon,
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "मला वरील सर्व नियम, डिस्क्लेमर आणि गोपनीयता मान्य आहे.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1E293B),
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ४. पुढे जाण्याचे ॲक्शन बटन (चेकबॉक्स टिक केल्याशिवाय ॲक्टिव्ह होणार नाही)
                Button(
                    onClick = onAccept,
                    enabled = isAccepted,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VedPrimaryMaroon,
                        disabledContainerColor = Color(0xFFCBD5E1),
                        contentColor = Color.White,
                        disabledContentColor = Color(0xFF94A3B8)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "सहमती दर्शवा आणि पुढे जा",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DisclaimerSection(
    icon: ImageVector,
    title: String,
    content: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VedPrimaryMaroon,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }
        Text(
            text = content,
            fontSize = 12.sp,
            color = Color(0xFF334155),
            lineHeight = 18.sp
        )
    }
}

/**
 * डिस्क्लेमर सहमती तपासणी व व्यवस्थापन
 */
object DisclaimerPreferenceManager {
    private const val PREFS_NAME = "calendar_sync_prefs"
    private const val PREF_DISCLAIMER_ACCEPTED = "pref_disclaimer_accepted"

    fun hasAcceptedDisclaimer(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(PREF_DISCLAIMER_ACCEPTED, false)
    }

    fun setDisclaimerAccepted(context: Context, accepted: Boolean = true) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_DISCLAIMER_ACCEPTED, accepted).apply()
    }
}
