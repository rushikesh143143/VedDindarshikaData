package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rashi_bhavishya")
data class RashiBhavishyaEntity(
    @PrimaryKey
    val year: Int,
    val jsonContent: String
)
