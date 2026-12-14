package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity

@Entity(tableName = "ekadashi_data", primaryKeys = ["language", "year"])
data class EkadashiEntity(
    val language: String = "mr",
    val year: Int,
    val jsonContent: String
)
