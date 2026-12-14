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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.util.ProvideLocalizedContext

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

    ProvideLocalizedContext {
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
                            text = stringResource(R.string.disclaimer_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = VedPrimaryMaroon
                        )
                        Text(
                            text = stringResource(R.string.disclaimer_subtitle),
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
                        title = stringResource(R.string.disclaimer_sec1_title),
                        content = stringResource(R.string.disclaimer_sec1_content)
                    )

                    DisclaimerSection(
                        icon = Icons.Default.Gavel,
                        title = stringResource(R.string.disclaimer_sec2_title),
                        content = stringResource(R.string.disclaimer_sec2_content)
                    )

                    DisclaimerSection(
                        icon = Icons.Default.Email,
                        title = stringResource(R.string.disclaimer_sec3_title),
                        content = stringResource(R.string.disclaimer_sec3_content)
                    )

                    // ईमेल संपर्क बॉक्स
                    val emailSubject = stringResource(R.string.disclaimer_email_subject)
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
                                        putExtra(Intent.EXTRA_SUBJECT, emailSubject)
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
                                    text = stringResource(R.string.disclaimer_email_label),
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
                        title = stringResource(R.string.disclaimer_sec4_title),
                        content = stringResource(R.string.disclaimer_sec4_content)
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
                        text = stringResource(R.string.disclaimer_checkbox_text),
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
                        text = stringResource(R.string.disclaimer_btn_accept),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
