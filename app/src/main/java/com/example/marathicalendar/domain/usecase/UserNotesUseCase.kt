package com.example.marathicalendar.domain.usecase

import com.example.marathicalendar.domain.model.UserNote
import com.example.marathicalendar.domain.repository.CalendarRepository
import kotlinx.coroutines.flow.Flow

class UserNotesUseCase(
    private val repository: CalendarRepository
) {
    fun getNotes(dateStr: String): Flow<List<UserNote>> {
        return repository.getUserNotes(dateStr)
    }

    suspend fun addNote(note: UserNote) {
        repository.saveUserNote(note)
    }

    suspend fun removeNote(noteId: String) {
        repository.deleteUserNote(noteId)
    }
}
