package com.marathi.vedcalendar.data.datasource

import android.content.Context
import com.marathi.vedcalendar.domain.model.UserNote
import com.marathi.vedcalendar.util.ReminderNotificationManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class UserNoteDataSource(private val context: Context) {
    private val prefs = context.getSharedPreferences("calendar_user_notes", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val _notesFlow = MutableStateFlow<List<UserNote>>(loadFromPrefs())
    private val reminderManager by lazy { ReminderNotificationManager(context) }

    private fun loadFromPrefs(): List<UserNote> {
        val json = prefs.getString("notes_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<UserNote>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveToPrefs(notes: List<UserNote>) {
        val json = gson.toJson(notes)
        prefs.edit().putString("notes_json", json).apply()
        _notesFlow.value = notes
    }

    fun getAllNotes(): List<UserNote> = _notesFlow.value

    fun getAllNotesFlow(): Flow<List<UserNote>> = _notesFlow

    fun getNotesForDate(dateStr: String): Flow<List<UserNote>> {
        return _notesFlow.map { list -> list.filter { it.date == dateStr } }
    }

    fun saveNote(note: UserNote) {
        val current = _notesFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == note.id }
        if (index != -1) {
            current[index] = note
        } else {
            current.add(0, note)
        }
        saveToPrefs(current)
        reminderManager.scheduleReminder(note)
    }

    fun deleteNote(noteId: String) {
        val current = _notesFlow.value.filterNot { it.id == noteId }
        saveToPrefs(current)
        reminderManager.cancelReminder(noteId)
    }
}
