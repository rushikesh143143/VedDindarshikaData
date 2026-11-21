package com.marathi.vedcalendar.domain.usecase

import com.marathi.vedcalendar.domain.model.UserNote
import com.marathi.vedcalendar.domain.repository.CalendarRepository
import kotlinx.coroutines.flow.Flow

class UserNotesUseCase(
    private val repository: CalendarRepository
) {
    fun getNotes(dateStr: String): Flow<List<UserNote>> {
        return repository.getUserNotes(dateStr)
    }

    fun getAllNotes(): Flow<List<UserNote>> {
        return repository.getAllUserNotes()
    }

    suspend fun addNote(note: UserNote) {
        repository.saveUserNote(note)
    }

    suspend fun removeNote(noteId: String) {
        repository.deleteUserNote(noteId)
    }
}
