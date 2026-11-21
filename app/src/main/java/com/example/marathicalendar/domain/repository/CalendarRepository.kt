package com.example.marathicalendar.domain.repository

import com.example.marathicalendar.domain.model.CalendarDay
import com.example.marathicalendar.domain.model.MonthCalendarData
import com.example.marathicalendar.domain.model.UserNote
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {
    fun getAvailableYears(): List<Int>
    suspend fun getMonthCalendar(year: Int, month: Int): MonthCalendarData
    suspend fun getDayByDate(dateStr: String): CalendarDay?
    suspend fun getAllDaysForYear(year: Int): List<CalendarDay>
    suspend fun searchCalendar(query: String): List<CalendarDay>
    fun getUserNotes(dateStr: String): Flow<List<UserNote>>
    suspend fun saveUserNote(note: UserNote)
    suspend fun deleteUserNote(noteId: String)
}
