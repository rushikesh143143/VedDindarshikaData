package com.marathi.vedcalendar.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue

enum class CalendarTab(val icon: ImageVector) {
    HOME(Icons.Default.CalendarMonth),
    BACK_PAGE(Icons.Default.AutoAwesome),
    PANCHANG(Icons.Default.TableChart),
    NOTES(Icons.Default.EditNote),
    SETTINGS(Icons.Default.Settings);

    @Composable
    fun getTitle(): String {
        return when (this) {
            HOME -> stringResource(R.string.tab_home)
            BACK_PAGE -> stringResource(R.string.tab_back_page)
            PANCHANG -> stringResource(R.string.tab_panchang)
            NOTES -> stringResource(R.string.tab_notes)
            SETTINGS -> stringResource(R.string.tab_settings)
        }
    }
}

/**
 * वेद दिनदर्शिका शाही बॉटम नॅव्हिगेशन बार
 */
@Composable
fun KalnirnayBottomBar(
    currentTab: CalendarTab,
    onTabSelect: (CalendarTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RectangleShape,
        color = KalnirnayPrimaryBlue,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // वरची सूक्ष्म प्रकाशमय रेषा (Top Subtle Glow Line)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(Color.White.copy(alpha = 0.20f))
            )

            NavigationBar(
                modifier = Modifier.fillMaxWidth(),
                containerColor = KalnirnayPrimaryBlue,
                tonalElevation = 0.dp
            ) {
                CalendarTab.entries.forEach { tab ->
                    val isSelected = currentTab == tab

                    // आयकॉनसाठी स्मूथ स्केल ॲनिमेशन (Smooth Icon Scale Animation)
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.15f else 1.0f,
                        animationSpec = tween(durationMillis = 220),
                        label = "tab_scale"
                    )

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onTabSelect(tab) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.getTitle(),
                                modifier = Modifier.scale(iconScale),
                                tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.55f)
                            )
                        },
                        label = {
                            Text(
                                text = tab.getTitle(),
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.55f)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.White.copy(alpha = 0.20f),
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            unselectedIconColor = Color.White.copy(alpha = 0.55f),
                            unselectedTextColor = Color.White.copy(alpha = 0.55f)
                        )
                    )
                }
            }
        }
    }
}
