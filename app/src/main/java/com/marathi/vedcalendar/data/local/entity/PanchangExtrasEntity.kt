package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity

@Entity(tableName = "panchang_extras", primaryKeys = ["language", "year"])
data class PanchangExtrasEntity(
    val language: String = "mr",
    val year: Int,
    val jsonContent: String
)
