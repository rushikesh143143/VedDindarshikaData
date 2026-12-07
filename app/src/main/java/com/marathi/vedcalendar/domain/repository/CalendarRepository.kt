package com.marathi.vedcalendar.domain.repository

import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.domain.model.UserNote
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {
    val dataUpdateFlow: Flow<Unit>
    fun getAvailableYears(): List<Int>
    suspend fun getMonthCalendar(year: Int, month: Int): MonthCalendarData
    suspend fun getDayByDate(dateStr: String): CalendarDay?
    suspend fun getAllDaysForYear(year: Int): List<CalendarDay>
    suspend fun getAllDays(): List<CalendarDay>
    suspend fun searchCalendar(query: String): List<CalendarDay>
    fun getUserNotes(dateStr: String): Flow<List<UserNote>>
    fun getAllUserNotes(): Flow<List<UserNote>>
    suspend fun saveUserNote(note: UserNote)
    suspend fun deleteUserNote(noteId: String)
    fun getPanchangTable(year: Int): Flow<com.marathi.vedcalendar.domain.model.PanchangDoc?>
    suspend fun getNextLunarMilestoneDates(currentDate: String): Pair<String?, String?> = null to null
}
