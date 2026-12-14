package com.marathi.vedcalendar.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue
import com.marathi.vedcalendar.ui.theme.KalnirnayVibrantBlue
import com.marathi.vedcalendar.util.ProvideLocalizedContext
import java.util.Calendar
import java.util.Locale

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

/**
 * तारखेनुसार नोंद / रिमाइंडर जोडण्याचा डायलॉग (वेळेच्या अलार्मसह)
 */
@Composable
fun AddNoteDialog(
    dateStr: String,
    dateDisplayMarathi: String,
    onDismiss: () -> Unit,
    onSaveNote: (title: String, description: String, time: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    val now = remember { Calendar.getInstance() }
    val todayStr = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now.time)
    }
    val isToday = dateStr == todayStr
    val isPastDate = remember(dateStr, todayStr) {
        dateStr < todayStr
    }

    val defaultCal = remember(isToday) {
        Calendar.getInstance().apply {
            if (isToday) {
                add(Calendar.MINUTE, 15)
                val rem = get(Calendar.MINUTE) % 5
                if (rem != 0) {
                    add(Calendar.MINUTE, 5 - rem)
                }
            } else {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
        }
    }
    val initialHour = defaultCal.get(Calendar.HOUR_OF_DAY)
    val initialMinute = defaultCal.get(Calendar.MINUTE)

    var selectedHour by rememberSaveable { mutableIntStateOf(initialHour) }
    var selectedMinute by rememberSaveable { mutableIntStateOf(initialMinute) }
    var timeText by rememberSaveable {
        val isPm = initialHour >= 12
        val displayHour = when {
            initialHour == 0 -> 12
            initialHour > 12 -> initialHour - 12
            else -> initialHour
        }
        val amPm = if (isPm) "PM" else "AM"
        mutableStateOf(String.format(Locale.US, "%02d:%02d %s", displayHour, initialMinute, amPm))
    }

    val isTimeInPast = remember(dateStr, selectedHour, selectedMinute, isToday) {
        if (isToday) {
            val currentCal = Calendar.getInstance()
            val targetCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, selectedHour)
                set(Calendar.MINUTE, selectedMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            targetCal.timeInMillis <= currentCal.timeInMillis
        } else false
    }

    val timePickerDialog = remember {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                selectedHour = hourOfDay
                selectedMinute = minute
                val isPm = hourOfDay >= 12
                val displayHour = when {
                    hourOfDay == 0 -> 12
                    hourOfDay > 12 -> hourOfDay - 12
                    else -> hourOfDay
                }
                val amPm = if (isPm) "PM" else "AM"
                timeText = String.format(Locale.US, "%02d:%02d %s", displayHour, minute, amPm)
            },
            selectedHour,
            selectedMinute,
            false
        )
    }

    ProvideLocalizedContext {
        Dialog(onDismissRequest = onDismiss) {
            Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "${stringResource(R.string.dialog_add_note_title)} ($dateDisplayMarathi)",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = KalnirnayPrimaryBlue
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.dialog_note_title_hint), fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KalnirnayPrimaryBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.dialog_note_desc_hint), fontSize = 13.sp) },
                    maxLines = 3,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KalnirnayPrimaryBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // वेळ निवडण्याचे कार्ड (Time Picker Selector)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { timePickerDialog.show() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = KalnirnayPrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.reminder_time_label),
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                                Text(
                                    text = timeText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KalnirnayPrimaryBlue
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.reminder_change_time),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = KalnirnayVibrantBlue
                        )
                    }
                }

                if (isPastDate) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.reminder_date_past_warning),
                        fontSize = 12.sp,
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Medium
                    )
                } else if (isTimeInPast) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.reminder_time_past_warning),
                        fontSize = 12.sp,
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.btn_cancel), color = Color(0xFF64748B))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && !isTimeInPast && !isPastDate) {
                                onSaveNote(title.trim(), description.trim(), timeText)
                                onDismiss()
                            }
                        },
                        enabled = title.isNotBlank() && !isTimeInPast && !isPastDate,
                        colors = ButtonDefaults.buttonColors(containerColor = KalnirnayPrimaryBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(stringResource(R.string.btn_save), color = Color.White)
                    }
                }
            }
        }
        }
    }
}
