package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ekadashi_data")
data class EkadashiEntity(
    @PrimaryKey
    val year: Int,
    val jsonContent: String
)
