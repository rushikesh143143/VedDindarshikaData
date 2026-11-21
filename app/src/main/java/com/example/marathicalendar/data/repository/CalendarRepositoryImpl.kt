package com.example.marathicalendar.data.repository

import com.example.marathicalendar.data.datasource.CalendarLocalDataSource
import com.example.marathicalendar.data.datasource.UserNoteDataSource
import com.example.marathicalendar.domain.model.CalendarDay
import com.example.marathicalendar.domain.model.MonthCalendarData
import com.example.marathicalendar.domain.model.UserNote
import com.example.marathicalendar.domain.repository.CalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CalendarRepositoryImpl(
    private val localDataSource: CalendarLocalDataSource,
    private val userNoteDataSource: UserNoteDataSource
) : CalendarRepository {

    override fun getAvailableYears(): List<Int> = localDataSource.getAvailableYears()

    override suspend fun getMonthCalendar(year: Int, month: Int): MonthCalendarData =
        withContext(Dispatchers.IO) {
            localDataSource.getMonthData(year, month)
        }

    override suspend fun getDayByDate(dateStr: String): CalendarDay? =
        withContext(Dispatchers.IO) {
            localDataSource.getAllDays().firstOrNull { it.date == dateStr }
        }

    override suspend fun getAllDaysForYear(year: Int): List<CalendarDay> =
        withContext(Dispatchers.IO) {
            localDataSource.getAllDays().filter { it.year == year }
        }

    override suspend fun searchCalendar(query: String): List<CalendarDay> =
        withContext(Dispatchers.IO) {
            val q = query.trim().lowercase()
            localDataSource.getAllDays().filter { day ->
                day.safeFestivals.any { it.contains(q, ignoreCase = true) } ||
                (!day.tithi.isNullOrBlank() && day.tithi.contains(q, ignoreCase = true)) ||
                (!day.marathiMonth.isNullOrBlank() && day.marathiMonth.contains(q, ignoreCase = true)) ||
                day.date.contains(q, ignoreCase = true) ||
                day.day.toString() == q ||
                day.dayMarathi == q
            }
        }

    override fun getUserNotes(dateStr: String): Flow<List<UserNote>> {
        return userNoteDataSource.getNotesForDate(dateStr)
    }

    override suspend fun saveUserNote(note: UserNote) = withContext(Dispatchers.IO) {
        userNoteDataSource.saveNote(note)
    }

    override suspend fun deleteUserNote(noteId: String) = withContext(Dispatchers.IO) {
        userNoteDataSource.deleteNote(noteId)
    }
}
