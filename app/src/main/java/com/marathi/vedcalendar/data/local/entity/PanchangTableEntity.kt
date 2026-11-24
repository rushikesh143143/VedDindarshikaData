package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "panchang_tables")
data class PanchangTableEntity(
    @PrimaryKey
    val year: Int,
    val jsonContent: String
)
