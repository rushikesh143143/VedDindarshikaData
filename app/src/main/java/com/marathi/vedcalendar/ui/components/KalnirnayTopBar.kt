package com.marathi.vedcalendar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * ॲपचा मुख्य टॉप बार
 * सूर्य लोगो, 'वेद दिनदर्शिका' शीर्षक, सबटायटल, शोध, शेअर व मेन्यू
 */
@Composable
fun KalnirnayTopBar(
    onShareClick: () -> Unit,
    onTodayClick: () -> Unit,
    onAboutClick: () -> Unit,
    onSearchClick: () -> Unit = {},
    onDemoClick: () -> Unit = {},
    currentTab: CalendarTab = CalendarTab.HOME,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = VedPrimaryMaroon,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // डावीकडे: सोनेरी सूर्य चिन्ह + वेद दिनदर्शिका शीर्षक
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            ) {
                TraditionalSunLogo(modifier = Modifier.size(38.dp))

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = VedAccentGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // उजवीकडे: ॲक्शन बटणे
            // होम टॅबवर: [शोध] -> [शेअर] -> [३ ठिपके मेन्यू]
            // अधिक, नोटिफिकेशन व सेटिंग्ज टॅबवर: फक्त [शेअर]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // १. शोध आयकॉन (फक्त होम टॅबवर दिसेल)
                if (currentTab == CalendarTab.HOME) {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.top_bar_search_desc),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // २. शेअर आयकॉन (सर्व टॅब्सवर उपलब्ध)
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.top_bar_share_desc),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // ३. तीन ठिपके मेन्यू (फक्त होम टॅबवर दिसेल)
                if (currentTab == CalendarTab.HOME) {
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.top_bar_more_desc),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_today)) },
                                onClick = {
                                    showMenu = false
                                    onTodayClick()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Today, contentDescription = null, tint = VedPrimaryMaroon)
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_app_demo)) },
                                onClick = {
                                    showMenu = false
                                    onDemoClick()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.HelpOutline, contentDescription = null, tint = VedPrimaryMaroon)
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_about)) },
                                onClick = {
                                    showMenu = false
                                    onAboutClick()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = VedPrimaryMaroon)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * पारंपारिक सोनेरी सूर्य चिन्ह
 */
@Composable
fun TraditionalSunLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.minDimension / 2f
        val coreRadius = outerRadius * 0.44f

        val rayCount = 12
        val rayInner = coreRadius * 1.15f
        val rayOuter = outerRadius * 0.95f

        for (i in 0 until rayCount) {
            val angleDeg = (i * (360f / rayCount))
            val angleRad = Math.toRadians(angleDeg.toDouble())
            val cosA = cos(angleRad).toFloat()
            val sinA = sin(angleRad).toFloat()

            val p1 = Offset(center.x + rayInner * cosA, center.y + rayInner * sinA)
            val p2 = Offset(center.x + rayOuter * cosA, center.y + rayOuter * sinA)

            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(VedAccentGold, Color(0xFFFFB300)),
                    start = p1,
                    end = p2
                ),
                start = p1,
                end = p2,
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF176), VedAccentGold, Color(0xFFF57F17)),
                center = center,
                radius = coreRadius
            ),
            radius = coreRadius,
            center = center
        )

        drawCircle(
            color = Color(0xFFB71C1C),
            radius = coreRadius * 0.22f,
            center = center
        )
    }
}
