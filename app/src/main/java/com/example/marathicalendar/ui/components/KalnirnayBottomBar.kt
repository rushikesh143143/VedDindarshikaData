package com.example.marathicalendar.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marathicalendar.R
import com.example.marathicalendar.ui.theme.*

enum class CalendarTab(val icon: ImageVector) {
    HOME(Icons.Default.CalendarMonth),
    BACK_PAGE(Icons.Default.MenuBook),
    NOTIFICATIONS(Icons.Default.Notifications),
    SETTINGS(Icons.Default.Settings);

    @Composable
    fun getTitle(): String {
        return when (this) {
            HOME -> stringResource(R.string.tab_home)
            BACK_PAGE -> stringResource(R.string.tab_back_page)
            NOTIFICATIONS -> stringResource(R.string.tab_notifications)
            SETTINGS -> stringResource(R.string.tab_settings)
        }
    }
}

/**
 * वेद दिनदर्शिका बॉटम नॅव्हिगेशन बार
 */
@Composable
fun KalnirnayBottomBar(
    currentTab: CalendarTab,
    onTabSelect: (CalendarTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = BottomBarBg,
        tonalElevation = 8.dp
    ) {
        CalendarTab.entries.forEach { tab ->
            val isSelected = currentTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelect(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.getTitle(),
                        tint = if (isSelected) BottomBarActive else BottomBarInactive
                    )
                },
                label = {
                    Text(
                        text = tab.getTitle(),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) BottomBarActive else BottomBarInactive
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.White.copy(alpha = 0.15f),
                    selectedIconColor = BottomBarActive,
                    selectedTextColor = BottomBarActive,
                    unselectedIconColor = BottomBarInactive,
                    unselectedTextColor = BottomBarInactive
                )
            )
        }
    }
}
