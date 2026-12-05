package com.marathi.vedcalendar.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.domain.repository.CalendarRepository
import com.marathi.vedcalendar.domain.usecase.GetDayDetailUseCase
import com.marathi.vedcalendar.domain.usecase.GetMonthCalendarUseCase
import com.marathi.vedcalendar.domain.usecase.SearchCalendarUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CalendarUiState(
    val currentYear: Int = 2026,
    val currentMonth: Int = 11,
    val availableYears: List<Int> = listOf(2026, 2027),
    val monthData: MonthCalendarData? = null,
    val selectedDay: CalendarDay? = null,
    val todayDay: CalendarDay? = null,
    val allYearDays: List<CalendarDay> = emptyList(),
    val showSearchDialog: Boolean = false,
    val isLoading: Boolean = false
)

class CalendarViewModel(
    private val getMonthCalendarUseCase: GetMonthCalendarUseCase,
    private val getDayDetailUseCase: GetDayDetailUseCase,
    private val searchCalendarUseCase: SearchCalendarUseCase,
    private val calendarRepository: CalendarRepository? = null
) : ViewModel() {

    var availableYears: List<Int> = calendarRepository?.getAvailableYears()
        ?.takeIf { it.isNotEmpty() }
        ?: listOf(2026, 2027)
        private set

    val minYear: Int get() = availableYears.first()
    val maxYear: Int get() = availableYears.last()

    private val _uiState = MutableStateFlow(
        CalendarUiState(
            currentYear = availableYears.first(),
            availableYears = availableYears,
            isLoading = true
        )
    )
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        val cal = Calendar.getInstance()
        val curYear = cal.get(Calendar.YEAR)
        val curMonth = cal.get(Calendar.MONTH) + 1
        val initialYear = if (curYear in availableYears) curYear else if (curYear > maxYear) maxYear else minYear
        val initialMonth = if (curYear in availableYears) curMonth else 1
        // डीफॉल्ट कोणत्याही तारखेला निवडलेली बॉर्डर (selection border) दाखवू नये
        loadMonth(initialYear, initialMonth, selectDay = null)
        loadAllDays()

        viewModelScope.launch {
            calendarRepository?.dataUpdateFlow?.collect {
                val refreshedYears = calendarRepository.getAvailableYears().takeIf { it.isNotEmpty() }
                if (refreshedYears != null) {
                    availableYears = refreshedYears
                }
                val state = _uiState.value
                val safeYear = if (state.currentYear in availableYears) {
                    state.currentYear
                } else {
                    val sysYear = Calendar.getInstance().get(Calendar.YEAR)
                    if (sysYear in availableYears) sysYear else availableYears.first()
                }
                val safeMonth = if (safeYear == state.currentYear) state.currentMonth else 1
                loadMonth(safeYear, safeMonth, if (safeYear == state.currentYear) state.selectedDay?.day else null)
                loadAllDays()
            }
        }
    }

    private fun loadAllDays() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(Calendar.getInstance().time)
            val today = getDayDetailUseCase(todayStr)
            val days = searchCalendarUseCase("")
            _uiState.update { it.copy(allYearDays = days, todayDay = today) }
        }
    }

    fun loadMonth(year: Int, month: Int, selectDay: Int? = null) {
        val targetYear = if (year in availableYears) year else availableYears.first()
        if (month !in 1..12) return

        viewModelScope.launch {
            val monthData = getMonthCalendarUseCase(targetYear, month)
            val selected = if (selectDay != null) {
                monthData.allDays.firstOrNull { it.day == selectDay }
            } else {
                null
            }

            _uiState.update {
                it.copy(
                    currentYear = targetYear,
                    currentMonth = month,
                    availableYears = availableYears,
                    monthData = monthData,
                    selectedDay = selected,
                    isLoading = false
                )
            }
        }
    }

    fun selectDay(day: CalendarDay) {
        val state = _uiState.value
        if (state.currentYear != day.year || state.currentMonth != day.month) {
            loadMonth(day.year, day.month, selectDay = day.day)
        } else {
            _uiState.value = _uiState.value.copy(selectedDay = day)
        }
    }

    fun nextMonth() {
        val state = _uiState.value
        if (state.currentYear >= maxYear && state.currentMonth >= 12) {
            return
        }

        val (newYear, newMonth) = if (state.currentMonth == 12) {
            val nextYr = availableYears.firstOrNull { it > state.currentYear } ?: return
            Pair(nextYr, 1)
        } else {
            Pair(state.currentYear, state.currentMonth + 1)
        }
        if (newYear in availableYears) {
            loadMonth(newYear, newMonth, selectDay = null)
        }
    }

    fun previousMonth() {
        val state = _uiState.value
        if (state.currentYear <= minYear && state.currentMonth <= 1) {
            return
        }

        val (newYear, newMonth) = if (state.currentMonth == 1) {
            val prevYr = availableYears.lastOrNull { it < state.currentYear } ?: return
            Pair(prevYr, 12)
        } else {
            Pair(state.currentYear, state.currentMonth - 1)
        }
        if (newYear in availableYears) {
            loadMonth(newYear, newMonth, selectDay = null)
        }
    }

    fun selectToday() {
        val cal = Calendar.getInstance()
        val curYear = cal.get(Calendar.YEAR)
        val curMonth = cal.get(Calendar.MONTH) + 1
        val year = if (curYear in availableYears) curYear else minYear
        val month = if (curYear in availableYears) curMonth else 1
        loadMonth(year, month, selectDay = null)
    }

    fun openSearch() {
        _uiState.value = _uiState.value.copy(showSearchDialog = true)
    }

    fun closeSearch() {
        _uiState.value = _uiState.value.copy(showSearchDialog = false)
    }
}
