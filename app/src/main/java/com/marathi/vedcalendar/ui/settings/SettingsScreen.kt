package com.marathi.vedcalendar.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.components.AppRatingDialog
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.ui.theme.VedScreenBg

/**
 * सेटिंग्ज स्क्रीन (Settings Screen)
 * अनावश्यक भाषा व शहर पर्याय काढून उपयुक्त ॲप पर्याय, डेमो व माहिती समाविष्ट केली आहे.
 */
@Composable
fun SettingsScreen(
    onShareApp: () -> Unit,
    onReplaySpotlight: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showRatingDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VedScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = VedPrimaryMaroon,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // ॲप पर्याय व उपयुक्तता
        SettingsSectionHeader(title = stringResource(R.string.settings_app_info_section))
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column {
                SettingsClickableItem(
                    icon = Icons.Default.Star,
                    title = stringResource(R.string.settings_rate_app_title),
                    subtitle = stringResource(R.string.settings_rate_app_subtitle),
                    onClick = { showRatingDialog = true }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Search,
                    title = stringResource(R.string.settings_demo_title),
                    subtitle = stringResource(R.string.settings_demo_subtitle),
                    onClick = onReplaySpotlight
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Share,
                    title = stringResource(R.string.settings_share_app),
                    subtitle = stringResource(R.string.settings_share_subtitle),
                    onClick = onShareApp
                )

                val context = androidx.compose.ui.platform.LocalContext.current
                val isAutoStartSupported = remember {
                    com.marathi.vedcalendar.util.AutoStartHelper.isAutoStartSupported()
                }

                if (isAutoStartSupported) {
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    SettingsClickableItem(
                        icon = Icons.Default.Notifications,
                        title = "दैनिक नोटिफिकेशन सेटिंग्ज",
                        subtitle = "वेळेवर पंचांग व सुविचार मिळण्यासाठी ऑटोस्टार्ट चालू करा",
                        onClick = {
                            com.marathi.vedcalendar.util.AutoStartHelper.openAutoStartSettings(context)
                        }
                    )
                }

                val packageInfo = remember(context) {
                    try {
                        context.packageManager.getPackageInfo(context.packageName, 0)
                    } catch (_: Exception) {
                        null
                    }
                }
                val rawVersionName = packageInfo?.versionName ?: "3.0"
                val marathiVersionName = remember(rawVersionName) {
                    rawVersionName.map { char ->
                        if (char in '0'..'9') charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')[char - '0'] else char
                    }.joinToString("")
                }
                val versionSubtitle = "आवृत्ती $marathiVersionName (२०२६-२०२७)"

                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.settings_app_version),
                    subtitle = versionSubtitle,
                    showChevron = false,
                    onClick = {}
                )
            }
        }

        // माहिती कार्ड (About Card)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.settings_about_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = VedPrimaryMaroon
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.settings_about_desc),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = Color(0xFF475569)
                )
            }
        }
    }

    if (showRatingDialog) {
        AppRatingDialog(onDismiss = { showRatingDialog = false })
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF64748B),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsClickableItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VedPrimaryMaroon,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
            Text(text = subtitle, fontSize = 12.sp, color = Color(0xFF64748B))
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
