package com.marathi.vedcalendar.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon

/**
 * Google Play रेटिंग व अभिप्राय व्यवस्थापक (Rating Preferences)
 */
object RatingPreferenceManager {
    private const val PREFS_NAME = "ved_rating_prefs"
    private const val KEY_HAS_RATED = "has_rated_or_submitted"
    private const val KEY_LAUNCH_COUNT = "app_launch_count"
    private const val KEY_REMIND_TIMESTAMP = "remind_later_timestamp"
    private const val KEY_POSITIVE_ACTIONS = "positive_action_count"

    @Volatile
    private var hasPromptedInSession = false

    fun recordLaunch(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentCount = prefs.getInt(KEY_LAUNCH_COUNT, 0)
        prefs.edit().putInt(KEY_LAUNCH_COUNT, currentCount + 1).apply()
    }

    fun shouldPromptRating(context: Context): Boolean {
        if (hasPromptedInSession) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasRated = prefs.getBoolean(KEY_HAS_RATED, false)
        if (hasRated) return false

        val remindTime = prefs.getLong(KEY_REMIND_TIMESTAMP, 0L)
        val currentTime = System.currentTimeMillis()
        val daysSinceRemind = (currentTime - remindTime) / (1000 * 60 * 60 * 24)
        return remindTime == 0L || daysSinceRemind >= 3
    }

    /**
     * सकारात्मक अनुभवानंतर (उदा. स्टेटस कार्ड शेअर केल्यावर किंवा नोंद जतन केल्यावर)
     * रेटिंग डायलॉग दाखवायचा का ते तपासते (सत्रात जास्तीत जास्त एकदाच).
     */
    fun recordPositiveActionAndShouldPrompt(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val actions = prefs.getInt(KEY_POSITIVE_ACTIONS, 0) + 1
        prefs.edit().putInt(KEY_POSITIVE_ACTIONS, actions).apply()

        if (!shouldPromptRating(context)) return false
        hasPromptedInSession = true
        return true
    }

    fun markRatedOrSubmitted(context: Context) {
        hasPromptedInSession = true
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_HAS_RATED, true).apply()
    }

    fun remindLater(context: Context) {
        hasPromptedInSession = true
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_REMIND_TIMESTAMP, System.currentTimeMillis()).apply()
    }
}

/**
 * Google Play 5-Star Rating & Feedback Dialog
 */
@Composable
fun AppRatingDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedStars by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }
    var isSubmittedLocally by remember { mutableStateOf(false) }

    com.marathi.vedcalendar.util.ProvideLocalizedContext {
        Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // १. वरचे सुंदर आयकॉन बॅज
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF7ED)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⭐",
                        fontSize = 32.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // २. शीर्षक
                Text(
                    text = stringResource(R.string.rating_dialog_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = VedPrimaryMaroon,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // ३. उपशीर्षक
                Text(
                    text = if (selectedStars >= 4) {
                        stringResource(R.string.rating_dialog_subtitle_high)
                    } else {
                        stringResource(R.string.rating_dialog_subtitle_low)
                    },
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // ४. परस्परसंवादी ५ तारे (Interactive 5 Stars)
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (i in 1..5) {
                        val isFilled = i <= selectedStars
                        IconButton(
                            onClick = { selectedStars = i },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isFilled) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(R.string.rating_star_desc, i),
                                tint = if (isFilled) Color(0xFFFFB300) else Color(0xFFCBD5E1),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                // तारेनुसार मजकूर
                Text(
                    text = when (selectedStars) {
                        5 -> stringResource(R.string.rating_star_5)
                        4 -> stringResource(R.string.rating_star_4)
                        3 -> stringResource(R.string.rating_star_3)
                        2 -> stringResource(R.string.rating_star_2)
                        else -> stringResource(R.string.rating_star_1)
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedStars >= 4) Color(0xFFE65100) else Color(0xFF475569)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ५. १-३ तारे असल्यास फीडबॅक बॉक्स
                AnimatedVisibility(visible = selectedStars < 4) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = feedbackText,
                            onValueChange = { feedbackText = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.rating_feedback_hint),
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            },
                            minLines = 3,
                            maxLines = 4,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VedPrimaryMaroon,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        )
                    }
                }

                // ६. बटणे (Buttons)
                if (selectedStars >= 4) {
                    // ४ किंवा ५ स्टार असल्यास: डायरेक्ट Google Play Store सबमिट
                    Button(
                        onClick = {
                            RatingPreferenceManager.markRatedOrSubmitted(context)
                            val packageName = context.packageName
                            try {
                                val marketIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("market://details?id=$packageName")
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                                }
                                context.startActivity(marketIntent)
                            } catch (e: Exception) {
                                val webIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                                )
                                context.startActivity(webIntent)
                            }
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VedPrimaryMaroon),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.rating_btn_play_store),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    val thanksToast = stringResource(R.string.rating_toast_thanks)
                    // १, २ किंवा ३ स्टार असल्यास: अभिप्राय पाठवा
                    Button(
                        onClick = {
                            RatingPreferenceManager.markRatedOrSubmitted(context)
                            Toast.makeText(
                                context,
                                thanksToast,
                                Toast.LENGTH_LONG
                            ).show()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VedPrimaryMaroon),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.rating_btn_send_feedback),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // नंतर आठवण करा / रद्द करा
                TextButton(
                    onClick = {
                        RatingPreferenceManager.remindLater(context)
                        onDismiss()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.rating_btn_remind_later),
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }
    }
}
