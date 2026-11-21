package com.example.marathicalendar.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marathicalendar.R
import com.example.marathicalendar.ui.theme.*

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val date: String,
    val isImportant: Boolean = false
)

/**
 * नोटिफिकेशन्स स्क्रीन (Notifications Screen)
 */
@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier
) {
    var notificationsEnabled by remember { mutableStateOf(true) }

    val n1Title = stringResource(R.string.notif_1_title)
    val n1Desc = stringResource(R.string.notif_1_desc)
    val n1Date = stringResource(R.string.notif_1_date)

    val n2Title = stringResource(R.string.notif_2_title)
    val n2Desc = stringResource(R.string.notif_2_desc)
    val n2Date = stringResource(R.string.notif_2_date)

    val n3Title = stringResource(R.string.notif_3_title)
    val n3Desc = stringResource(R.string.notif_3_desc)
    val n3Date = stringResource(R.string.notif_3_date)

    val n4Title = stringResource(R.string.notif_4_title)
    val n4Desc = stringResource(R.string.notif_4_desc)
    val n4Date = stringResource(R.string.notif_4_date)

    val n5Title = stringResource(R.string.notif_5_title)
    val n5Desc = stringResource(R.string.notif_5_desc)
    val n5Date = stringResource(R.string.notif_5_date)

    val notifications = remember(n1Title, n2Title, n3Title, n4Title, n5Title) {
        listOf(
            NotificationItem(
                id = "1",
                title = n1Title,
                message = n1Desc,
                date = n1Date,
                isImportant = true
            ),
            NotificationItem(
                id = "2",
                title = n2Title,
                message = n2Desc,
                date = n2Date,
                isImportant = true
            ),
            NotificationItem(
                id = "3",
                title = n3Title,
                message = n3Desc,
                date = n3Date,
                isImportant = false
            ),
            NotificationItem(
                id = "4",
                title = n4Title,
                message = n4Desc,
                date = n4Date,
                isImportant = true
            ),
            NotificationItem(
                id = "5",
                title = n5Title,
                message = n5Desc,
                date = n5Date,
                isImportant = false
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VedScreenBg)
            .padding(16.dp)
    ) {
        // शीर्षक
        Text(
            text = stringResource(R.string.notifications_title),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = VedPrimaryMaroon,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // टॉगल स्विच कार्ड
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = null,
                        tint = VedPrimaryMaroon,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.notifications_enable_label),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0F172A)
                    )
                }

                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = VedPrimaryMaroon
                    )
                )
            }
        }

        // नोटिफिकेशन्स यादी
        if (!notificationsEnabled) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.NotificationsOff,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.notifications_empty_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notifications) { item ->
                    NotificationCard(item = item)
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(item: NotificationItem) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (item.isImportant) VedPrimaryRed.copy(alpha = 0.12f) else VedPrimaryMaroon.copy(alpha = 0.08f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = if (item.isImportant) VedPrimaryRed else VedPrimaryMaroon,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isImportant) VedPrimaryRed else Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.message,
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.date,
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}
