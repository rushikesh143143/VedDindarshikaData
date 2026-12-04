package com.marathi.vedcalendar.ui.notes

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.domain.model.UserNote
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.marathi.vedcalendar.domain.usecase.UserNotesUseCase
import com.marathi.vedcalendar.ui.components.AddNoteDialog
import com.marathi.vedcalendar.ui.components.AppRatingDialog
import com.marathi.vedcalendar.ui.components.RatingPreferenceManager
import com.marathi.vedcalendar.ui.theme.KalnirnayPrimaryBlue
import com.marathi.vedcalendar.ui.theme.VedAccentGold
import com.marathi.vedcalendar.ui.theme.VedPrimaryMaroon
import com.marathi.vedcalendar.ui.theme.VedScreenBg
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * तारीख मराठीत फॉरमॅट करणारी युटिलिटी (उदा. "२०२६-११-१०" -> "१० नोव्हेंबर २०२६")
 */
fun formatDateToMarathi(dateStr: String): String {
    return try {
        val parts = dateStr.split("-")
        if (parts.size == 3) {
            val year = parts[0].toIntOrNull() ?: 2026
            val month = parts[1].toIntOrNull() ?: 1
            val day = parts[2].toIntOrNull() ?: 1
            val monthNames = listOf(
                "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
                "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
            )
            val monthName = monthNames.getOrElse(month - 1) { "" }
            "${day.toMarathiDigits()} $monthName ${year.toMarathiDigits()}"
        } else {
            dateStr
        }
    } catch (_: Exception) {
        dateStr
    }
}

/**
 * "माझ्या नोंदी व आठवणी" स्क्रीन
 * युझरने नोंदवलेल्या सर्व नोंदी व रिमाइंडर्स एकाच ठिकाणी दर्शविते.
 * नोंदी नसल्यास आकर्षक ब्लँक/एम्प्टी स्क्रीन संदेश दाखवते.
 */
@Composable
fun NotesScreen(
    userNotesUseCase: UserNotesUseCase?,
    onDayClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val notesList by (userNotesUseCase?.getAllNotes() ?: kotlinx.coroutines.flow.emptyFlow())
        .collectAsState(initial = emptyList())

    // तारीख निवड व नोंद जोडणी डायलॉग स्टेट
    var showAddNoteDialog by rememberSaveable { mutableStateOf(false) }
    var selectedDateForNote by rememberSaveable { mutableStateOf("") }
    var selectedDateDisplayMarathi by rememberSaveable { mutableStateOf("") }
    var showRatingDialog by rememberSaveable { mutableStateOf(false) }

    // नोंद हटवण्याचा कन्फर्मेशन डायलॉग स्टेट
    var noteToDelete by remember { mutableStateOf<UserNote?>(null) }

    // नवीन नोंद जोडण्यासाठी तारीख निवडणारा DatePickerDialog (केवळ आज किंवा पुढील तारखा निवडता येतील)
    fun openDatePickerForNewNote() {
        val cal = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val dateStr = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                selectedDateForNote = dateStr
                selectedDateDisplayMarathi = formatDateToMarathi(dateStr)
                showAddNoteDialog = true
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        // मागील तारखा निवडता येऊ नयेत म्हणून minDate सेट करणे (फक्त आज व पुढील तारखा चालू राहतील)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        datePickerDialog.datePicker.minDate = cal.timeInMillis
        datePickerDialog.show()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VedScreenBg)
    ) {
        if (notesList.isEmpty()) {
            // १. नोंदी नसल्यास दाखवायची आकर्षक रिकामी स्क्रीन (Empty State)
            NotesEmptyState(
                onAddNewNoteClick = { openDatePickerForNewNote() },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // २. नोंदी असल्यास दाखवायची संपूर्ण यादी (Notes List)
            val sortedNotes = remember(notesList) {
                notesList.sortedWith(compareByDescending<UserNote> { it.date }.thenByDescending { it.createdAt })
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // हेडर कार्ड
                NotesHeaderCard(notesCount = sortedNotes.size)

                Spacer(modifier = Modifier.height(10.dp))

                // नोंदींची यादी
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(sortedNotes, key = { it.id }) { note ->
                        NoteCardItem(
                            note = note,
                            onCardClick = { onDayClick(note.date) },
                            onDeleteClick = { noteToDelete = note }
                        )
                    }
                }
            }

            // फ्लोटिंग ॲक्शन बटन (नवीन नोंद जोडण्यासाठी)
            FloatingActionButton(
                onClick = { openDatePickerForNewNote() },
                containerColor = VedPrimaryMaroon,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.notes_add_btn),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // नोंद हटवण्याची विचारणा करणारा अलर्ट डायलॉग
        noteToDelete?.let { note ->
            AlertDialog(
                onDismissRequest = { noteToDelete = null },
                title = {
                    Text(
                        text = stringResource(R.string.notes_delete_confirm_title),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                },
                text = {
                    Column {
                        Text(
                            text = stringResource(R.string.notes_delete_confirm_msg),
                            fontSize = 14.sp,
                            color = Color(0xFF475569)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "\"${note.title}\"",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = VedPrimaryMaroon
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                userNotesUseCase?.removeNote(note.id)
                            }
                            noteToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        Text(stringResource(R.string.notes_btn_delete), color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { noteToDelete = null }) {
                        Text(stringResource(R.string.notes_btn_cancel), color = Color(0xFF64748B))
                    }
                },
                shape = RoundedCornerShape(14.dp),
                containerColor = Color.White
            )
        }

        // नोंद / रिमाइंडर जोडण्याचा डायलॉग
        if (showAddNoteDialog && selectedDateForNote.isNotBlank()) {
            AddNoteDialog(
                dateStr = selectedDateForNote,
                dateDisplayMarathi = selectedDateDisplayMarathi,
                onDismiss = { showAddNoteDialog = false },
                onSaveNote = { title, desc, time ->
                    coroutineScope.launch {
                        val newNote = UserNote(
                            date = selectedDateForNote,
                            title = title,
                            note = desc,
                            time = time
                        )
                        userNotesUseCase?.addNote(newNote)
                    }
                    showAddNoteDialog = false
                    if (RatingPreferenceManager.recordPositiveActionAndShouldPrompt(context)) {
                        showRatingDialog = true
                    }
                }
            )
        }

        if (showRatingDialog) {
            AppRatingDialog(onDismiss = { showRatingDialog = false })
        }
    }
}

/**
 * कोणतीही नोंद नसताना दाखवायची सुंदर व सुबक रिकामी स्क्रीन (Empty State)
 */
@Composable
private fun NotesEmptyState(
    onAddNewNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // मध्यभागी वर्तुळाकार बॅकग्राउंडमधील सुंदर आयकॉन
        Surface(
            shape = CircleShape,
            color = VedPrimaryMaroon.copy(alpha = 0.08f),
            border = BorderStroke(1.5.dp, VedAccentGold.copy(alpha = 0.4f)),
            modifier = Modifier.size(110.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.EventNote,
                    contentDescription = null,
                    tint = VedPrimaryMaroon,
                    modifier = Modifier.size(54.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // शीर्षक
        Text(
            text = stringResource(R.string.notes_empty_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = VedPrimaryMaroon,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        // माहिती संदेश
        Text(
            text = stringResource(R.string.notes_empty_desc),
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(26.dp))

        // नवीन नोंद जोडण्याचे प्रमुख बटण
        Button(
            onClick = onAddNewNoteClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VedPrimaryMaroon),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.notes_add_btn),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // उपयुक्त टीप कार्ड (Tip Card)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFEF9C3),
            border = BorderStroke(0.8.dp, Color(0xFFFDE047)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier
                        .size(22.dp)
                        .padding(top = 1.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = stringResource(R.string.notes_tip_label),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.notes_tip_text),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF78350F)
                    )
                }
            }
        }
    }
}

/**
 * नोंदी स्क्रीनवरील वरचे हेडर कार्ड
 */
@Composable
private fun NotesHeaderCard(
    notesCount: Int,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(0.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.notes_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = VedPrimaryMaroon
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.notes_subtitle),
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VedPrimaryMaroon.copy(alpha = 0.1f),
                border = BorderStroke(0.6.dp, VedPrimaryMaroon.copy(alpha = 0.3f))
            ) {
                Text(
                    text = stringResource(R.string.notes_count_format, notesCount.toMarathiDigits()),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VedPrimaryMaroon,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * प्रत्येक वैयक्तिक नोंद कार्ड आयटम
 */
@Composable
private fun NoteCardItem(
    note: UserNote,
    onCardClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(0.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // वरची ओळ: तारीख बॅज + वेळ बॅज + डिलीट आयकॉन
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    // तारीख बॅज
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(0.6.dp, Color(0xFFBFDBFE))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = KalnirnayPrimaryBlue,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatDateToMarathi(note.date),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KalnirnayPrimaryBlue
                            )
                        }
                    }

                    // वेळ बॅज (असल्यास)
                    if (note.time.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(0.6.dp, Color(0xFFFDE68A))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = note.time,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    }
                }

                // नोंद हटवण्याचे आयकॉन बटण
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.notes_btn_delete),
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // नोंद शीर्षक
            Text(
                text = note.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            // नोंद वर्णन/माहिती (असल्यास)
            if (note.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = note.note,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFF475569)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // दिवस तपशील पाहण्यासाठी खालील लिंक
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.notes_view_detail_hint),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KalnirnayPrimaryBlue
                )
            }
        }
    }
}
