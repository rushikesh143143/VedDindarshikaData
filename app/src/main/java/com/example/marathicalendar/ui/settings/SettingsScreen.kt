package com.example.marathicalendar.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.marathicalendar.R
import com.example.marathicalendar.ui.theme.*

import com.example.marathicalendar.ui.components.AppRatingDialog

/**
 * सेटिंग्ज स्क्रीन (Settings Screen)
 */
@Composable
fun SettingsScreen(
    onShareApp: () -> Unit,
    onReplaySpotlight: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val defaultCity = stringResource(R.string.city_mumbai)
    var selectedCity by remember { mutableStateOf(defaultCity) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }

    val cities = listOf(
        stringResource(R.string.city_mumbai),
        stringResource(R.string.city_pune),
        stringResource(R.string.city_nashik),
        stringResource(R.string.city_nagpur),
        stringResource(R.string.city_chhatrapati_sambhajinagar),
        stringResource(R.string.city_kolhapur),
        stringResource(R.string.city_solapur),
        stringResource(R.string.city_amravati)
    )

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

        // सामान्य सेटिंग्ज
        SettingsSectionHeader(title = stringResource(R.string.settings_general_section))
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column {
                SettingsClickableItem(
                    icon = Icons.Default.LocationOn,
                    title = stringResource(R.string.settings_panchang_city),
                    subtitle = selectedCity,
                    onClick = { showCityDialog = true }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Language,
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(R.string.settings_language_val),
                    onClick = {}
                )
            }
        }

        // ॲप बद्दल व इतर
        SettingsSectionHeader(title = stringResource(R.string.settings_app_info_section))
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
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
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsClickableItem(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.settings_app_version),
                    subtitle = stringResource(R.string.settings_version_val),
                    onClick = {}
                )
            }
        }

        // माहिती कार्ड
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.settings_about_desc),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = Color(0xFF475569)
                )
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text(stringResource(R.string.settings_select_city_dialog), fontWeight = FontWeight.Bold, color = VedPrimaryMaroon) },
            text = {
                Column {
                    cities.forEach { city ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCity = city
                                    showCityDialog = false
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            RadioButton(
                                selected = selectedCity == city,
                                onClick = {
                                    selectedCity = city
                                    showCityDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = VedPrimaryMaroon)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = city, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text(stringResource(R.string.btn_close), color = VedPrimaryMaroon)
                }
            }
        )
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
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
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
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFCBD5E1),
            modifier = Modifier.size(20.dp)
        )
    }
}
