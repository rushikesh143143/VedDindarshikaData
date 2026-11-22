package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "panchang_extras")
data class PanchangExtrasEntity(
    @PrimaryKey
    val year: Int,
    val jsonContent: String
)
