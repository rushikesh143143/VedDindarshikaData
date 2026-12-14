package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity

@Entity(tableName = "panchang_tables", primaryKeys = ["language", "year"])
data class PanchangTableEntity(
    val language: String = "mr",
    val year: Int,
    val jsonContent: String
)
