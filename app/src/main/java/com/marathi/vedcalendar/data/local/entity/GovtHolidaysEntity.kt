package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "govt_holidays_data")
data class GovtHolidaysEntity(
    @PrimaryKey
    val year: Int,
    val jsonContent: String
)
