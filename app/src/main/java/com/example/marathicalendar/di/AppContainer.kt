package com.example.marathicalendar.di

import android.content.Context
import com.example.marathicalendar.data.datasource.CalendarLocalDataSource
import com.example.marathicalendar.data.datasource.UserNoteDataSource
import com.example.marathicalendar.data.repository.CalendarRepositoryImpl
import com.example.marathicalendar.domain.repository.CalendarRepository
import com.example.marathicalendar.domain.usecase.GetDayDetailUseCase
import com.example.marathicalendar.domain.usecase.GetMonthCalendarUseCase
import com.example.marathicalendar.domain.usecase.SearchCalendarUseCase
import com.example.marathicalendar.domain.usecase.UserNotesUseCase

/**
 * Clean Architecture Dependency Injection Container
 */
interface AppContainer {
    val calendarRepository: CalendarRepository
    val getMonthCalendarUseCase: GetMonthCalendarUseCase
    val getDayDetailUseCase: GetDayDetailUseCase
    val searchCalendarUseCase: SearchCalendarUseCase
    val userNotesUseCase: UserNotesUseCase
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val localDataSource by lazy { CalendarLocalDataSource(context) }
    private val userNoteDataSource by lazy { UserNoteDataSource(context) }

    override val calendarRepository: CalendarRepository by lazy {
        CalendarRepositoryImpl(localDataSource, userNoteDataSource)
    }

    override val getMonthCalendarUseCase: GetMonthCalendarUseCase by lazy {
        GetMonthCalendarUseCase(calendarRepository)
    }

    override val getDayDetailUseCase: GetDayDetailUseCase by lazy {
        GetDayDetailUseCase(calendarRepository)
    }

    override val searchCalendarUseCase: SearchCalendarUseCase by lazy {
        SearchCalendarUseCase(calendarRepository)
    }

    override val userNotesUseCase: UserNotesUseCase by lazy {
        UserNotesUseCase(calendarRepository)
    }
}
