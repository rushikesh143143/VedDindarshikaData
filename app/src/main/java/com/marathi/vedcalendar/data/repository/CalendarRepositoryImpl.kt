package com.marathi.vedcalendar.data.repository

import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.data.datasource.UserNoteDataSource
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.domain.model.UserNote
import com.marathi.vedcalendar.domain.repository.CalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class CalendarRepositoryImpl(
    private val localDataSource: CalendarLocalDataSource,
    private val userNoteDataSource: UserNoteDataSource
) : CalendarRepository {

    override val dataUpdateFlow: Flow<Unit> get() = localDataSource.dataUpdateFlow

    override fun getAvailableYears(): List<Int> = localDataSource.getAvailableYears()

    override suspend fun getMonthCalendar(year: Int, month: Int): MonthCalendarData =
        withContext(Dispatchers.IO) {
            localDataSource.getMonthData(year, month)
        }

    override suspend fun getDayByDate(dateStr: String): CalendarDay? =
        withContext(Dispatchers.IO) {
            localDataSource.getDayDetail(dateStr)
        }

    override suspend fun getAllDaysForYear(year: Int): List<CalendarDay> =
        withContext(Dispatchers.IO) {
            localDataSource.getAllDays().filter { it.year == year }
        }

    override suspend fun getAllDays(): List<CalendarDay> =
        withContext(Dispatchers.IO) {
            localDataSource.getAllDays()
        }

    override suspend fun searchCalendar(query: String): List<CalendarDay> =
        withContext(Dispatchers.IO) {
            val todayStr = try {
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                    .format(java.util.Calendar.getInstance().time)
            } catch (_: Exception) {
                ""
            }
            com.marathi.vedcalendar.util.FestivalSearchEngine.searchDays(
                rawQuery = query,
                allDays = localDataSource.getAllDays(),
                todayDateStr = todayStr
            )
        }

    override fun getUserNotes(dateStr: String): Flow<List<UserNote>> {
        return userNoteDataSource.getNotesForDate(dateStr)
    }

    override fun getAllUserNotes(): Flow<List<UserNote>> {
        return userNoteDataSource.getAllNotesFlow()
    }

    override suspend fun saveUserNote(note: UserNote) = withContext(Dispatchers.IO) {
        userNoteDataSource.saveNote(note)
    }

    override suspend fun deleteUserNote(noteId: String) = withContext(Dispatchers.IO) {
        userNoteDataSource.deleteNote(noteId)
    }

    override fun getPanchangTable(year: Int): Flow<com.marathi.vedcalendar.domain.model.PanchangDoc?> {
        return localDataSource.getPanchangTable(year).flowOn(Dispatchers.IO)
    }

    override suspend fun getNextLunarMilestoneDates(currentDate: String): Pair<String?, String?> =
        withContext(Dispatchers.IO) {
            localDataSource.getNextLunarMilestoneDates(currentDate)
        }
}
