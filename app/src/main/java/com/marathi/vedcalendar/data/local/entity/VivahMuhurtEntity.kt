package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity

@Entity(tableName = "vivah_muhurt", primaryKeys = ["language", "year"])
data class VivahMuhurtEntity(
    val language: String = "mr",
    val year: Int,
    val jsonContent: String
)
