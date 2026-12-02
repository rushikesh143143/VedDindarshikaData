package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vivah_muhurt")
data class VivahMuhurtEntity(
    @PrimaryKey
    val year: Int,
    val jsonContent: String
)
