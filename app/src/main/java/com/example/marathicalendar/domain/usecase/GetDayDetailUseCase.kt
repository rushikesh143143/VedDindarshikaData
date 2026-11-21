package com.example.marathicalendar.domain.usecase

import com.example.marathicalendar.domain.model.CalendarDay
import com.example.marathicalendar.domain.repository.CalendarRepository

class GetDayDetailUseCase(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(dateStr: String): CalendarDay? {
        return repository.getDayByDate(dateStr)
    }
}
