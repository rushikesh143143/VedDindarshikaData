package com.marathi.vedcalendar.ui.panchang

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marathi.vedcalendar.domain.model.MonthlyPanchangData
import com.marathi.vedcalendar.domain.model.PanchangDoc
import com.marathi.vedcalendar.domain.repository.CalendarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PanchangTableUiState(
    val availableYears: List<Int> = listOf(2026, 2027),
    val selectedYear: Int = 2027,
    val selectedMonth: Int = 1,
    val panchangDoc: PanchangDoc? = null,
    val currentMonthData: MonthlyPanchangData? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class PanchangTableViewModel(
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PanchangTableUiState())
    val uiState: StateFlow<PanchangTableUiState> = _uiState.asStateFlow()

    init {
        val years = calendarRepository.getAvailableYears().ifEmpty { listOf(2026, 2027) }
        val calYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val initialYear = if (calYear in years) calYear else years.last()
        _uiState.update { it.copy(availableYears = years, selectedYear = initialYear) }
        loadPanchangData(initialYear)

        viewModelScope.launch {
            calendarRepository.dataUpdateFlow.collect {
                val updatedYears = calendarRepository.getAvailableYears().ifEmpty { listOf(2026, 2027) }
                val currentSel = _uiState.value.selectedYear
                val nextSel = if (currentSel in updatedYears) currentSel else updatedYears.last()
                _uiState.update { it.copy(availableYears = updatedYears, selectedYear = nextSel) }
                loadPanchangData(nextSel)
            }
        }
    }

    fun selectYear(year: Int) {
        if (_uiState.value.selectedYear == year) return
        _uiState.update { it.copy(selectedYear = year, isLoading = true) }
        loadPanchangData(year)
    }

    fun selectMonth(month: Int) {
        if (_uiState.value.selectedMonth == month) return
        _uiState.update { state ->
            val monthData = state.panchangDoc?.months?.get(month.toString())
            state.copy(selectedMonth = month, currentMonthData = monthData)
        }
    }

    private fun loadPanchangData(year: Int) {
        viewModelScope.launch {
            calendarRepository.getPanchangTable(year).collectLatest { doc ->
                _uiState.update { state ->
                    val monthKey = state.selectedMonth.toString()
                    val monthData = doc?.months?.get(monthKey)
                    state.copy(
                        panchangDoc = doc,
                        currentMonthData = monthData,
                        isLoading = false,
                        errorMessage = if (doc == null) {
                            when (com.marathi.vedcalendar.util.LanguageManager.getCurrentLanguageOrDefault()) {
                                com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH -> "Yearly panchang table unavailable"
                                com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI -> "वार्षिक पंचांग सारणी उपलब्ध नहीं है"
                                else -> "सदर वर्षाचा पंचांग तक्ता उपलब्ध नाही"
                            }
                        } else null
                    )
                }
            }
        }
    }
}
