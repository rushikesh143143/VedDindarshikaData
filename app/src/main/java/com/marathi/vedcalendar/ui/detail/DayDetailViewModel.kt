package com.marathi.vedcalendar.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.UserNote
import com.marathi.vedcalendar.domain.usecase.GetDayDetailUseCase
import com.marathi.vedcalendar.domain.usecase.UserNotesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayDetailUiState(
    val currentDay: CalendarDay? = null,
    val userNotes: List<UserNote> = emptyList(),
    val lunarCountdownLabel: String = "",
    val isLoading: Boolean = false,
    val showAddNoteDialog: Boolean = false,
    val canGoPrevious: Boolean = true,
    val canGoNext: Boolean = true
)

class DayDetailViewModel(
    private val getDayDetailUseCase: GetDayDetailUseCase,
    private val userNotesUseCase: UserNotesUseCase,
    private val calendarRepository: com.marathi.vedcalendar.domain.repository.CalendarRepository? = null
) : ViewModel() {

    private fun getYearBounds(): Pair<String, String> {
        val years = calendarRepository?.getAvailableYears()
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(2026, 2027)
        return "${years.first()}-01-01" to "${years.last()}-12-31"
    }

    private val minDate: String get() = getYearBounds().first
    private val maxDate: String get() = getYearBounds().second

    private val _uiState = MutableStateFlow(DayDetailUiState(isLoading = true))
    val uiState: StateFlow<DayDetailUiState> = _uiState.asStateFlow()

    fun loadDay(dateStr: String) {
        val (curMin, curMax) = getYearBounds()
        val clampedDate = when {
            dateStr < curMin -> curMin
            dateStr > curMax -> curMax
            else -> dateStr
        }

        viewModelScope.launch {
            val day = getDayDetailUseCase(clampedDate)
            val canPrev = clampedDate > minDate
            val canNext = clampedDate < maxDate
            val countdownLabel = if (day != null) {
                val (nextPurnima, nextAmavasya) = calendarRepository?.getNextLunarMilestoneDates(day.date) ?: (null to null)
                com.marathi.vedcalendar.util.MoonPhaseCountdownHelper.formatCountdown(
                    day = day,
                    nextPurnimaDate = nextPurnima,
                    nextAmavasyaDate = nextAmavasya
                )
            } else {
                ""
            }

            _uiState.value = _uiState.value.copy(
                currentDay = day,
                lunarCountdownLabel = countdownLabel,
                isLoading = false,
                canGoPrevious = canPrev,
                canGoNext = canNext
            )
            observeNotes(clampedDate)
        }
    }

    private fun observeNotes(dateStr: String) {
        viewModelScope.launch {
            userNotesUseCase.getNotes(dateStr).collect { notes ->
                _uiState.value = _uiState.value.copy(userNotes = notes)
            }
        }
    }

    fun openAddNoteDialog() {
        _uiState.value = _uiState.value.copy(showAddNoteDialog = true)
    }

    fun closeAddNoteDialog() {
        _uiState.value = _uiState.value.copy(showAddNoteDialog = false)
    }

    fun saveNote(title: String, description: String, time: String = "") {
        val day = _uiState.value.currentDay ?: return
        viewModelScope.launch {
            val note = UserNote(
                date = day.date,
                title = title,
                note = description,
                time = time
            )
            userNotesUseCase.addNote(note)
            closeAddNoteDialog()
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            userNotesUseCase.removeNote(noteId)
        }
    }

    fun navigateToPreviousDay() {
        val cur = _uiState.value.currentDay ?: return
        if (cur.date <= minDate) return

        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(cur.date) ?: return
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, -1)
            }
            val newDateStr = sdf.format(cal.time)
            if (newDateStr >= minDate) {
                loadDay(newDateStr)
            }
        } catch (_: Exception) {}
    }

    fun navigateToNextDay() {
        val cur = _uiState.value.currentDay ?: return
        if (cur.date >= maxDate) return

        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(cur.date) ?: return
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val newDateStr = sdf.format(cal.time)
            if (newDateStr <= maxDate) {
                loadDay(newDateStr)
            }
        } catch (_: Exception) {}
    }
}
