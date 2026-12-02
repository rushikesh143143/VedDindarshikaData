package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chaturthi_data")
data class ChaturthiEntity(
    @PrimaryKey
    val year: Int,
    val jsonContent: String
)
