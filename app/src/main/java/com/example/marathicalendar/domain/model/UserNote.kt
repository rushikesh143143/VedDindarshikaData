package com.example.marathicalendar.domain.model

data class UserNote(
    val id: String = System.currentTimeMillis().toString(),
    val date: String, // "YYYY-MM-DD"
    val title: String,
    val note: String = "",
    val time: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
