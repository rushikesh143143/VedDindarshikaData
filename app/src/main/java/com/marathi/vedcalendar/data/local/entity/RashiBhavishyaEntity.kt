package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity

@Entity(tableName = "rashi_bhavishya", primaryKeys = ["language", "year"])
data class RashiBhavishyaEntity(
    val language: String = "mr",
    val year: Int,
    val jsonContent: String
)
