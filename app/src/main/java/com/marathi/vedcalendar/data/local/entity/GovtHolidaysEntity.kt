package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity

@Entity(tableName = "govt_holidays_data", primaryKeys = ["language", "year"])
data class GovtHolidaysEntity(
    val language: String = "mr",
    val year: Int,
    val jsonContent: String
)
