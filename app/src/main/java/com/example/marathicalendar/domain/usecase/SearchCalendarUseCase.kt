package com.example.marathicalendar.domain.usecase

import com.example.marathicalendar.domain.model.CalendarDay
import com.example.marathicalendar.domain.repository.CalendarRepository

class SearchCalendarUseCase(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(query: String): List<CalendarDay> {
        if (query.isBlank()) return emptyList()
        return repository.searchCalendar(query.trim())
    }
}
