package com.poc.appcomponents.calendar.di

import com.poc.appcomponents.calendar.data.CalendarRepository
import com.poc.appcomponents.calendar.data.MockCalendarRepository
import com.poc.appcomponents.calendar.viewmodel.CalendarViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Koin Dependency Injection module for Calendar component.
 */
val calendarModule = module {
    singleOf(::MockCalendarRepository) bind CalendarRepository::class
    viewModelOf(::CalendarViewModel)
}
