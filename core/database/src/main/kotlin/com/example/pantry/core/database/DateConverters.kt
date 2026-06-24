package com.example.pantry.core.database

import androidx.room.TypeConverter
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Room type converters for kotlinx-datetime types.
 * LocalDate is stored as epoch days (Long), Instant as epoch milliseconds (Long).
 */
class DateConverters {

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDays()?.toLong()

    @TypeConverter
    fun epochDayToLocalDate(epochDay: Long?): LocalDate? =
        epochDay?.let { LocalDate.fromEpochDays(it.toInt()) }

    @TypeConverter
    fun instantToEpochMillis(instant: Instant?): Long? = instant?.toEpochMilliseconds()

    @TypeConverter
    fun epochMillisToInstant(millis: Long?): Instant? =
        millis?.let { Instant.fromEpochMilliseconds(it) }
}
