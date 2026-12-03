package com.marathi.vedcalendar.domain.model

import com.google.gson.annotations.SerializedName

data class UserNote(
    @SerializedName("id") val id: String = System.currentTimeMillis().toString(),
    @SerializedName("date") val date: String = "", // "YYYY-MM-DD"
    @SerializedName("title") val title: String = "",
    @SerializedName("note") val note: String = "",
    @SerializedName("time") val time: String = "",
    @SerializedName("createdAt") val createdAt: Long = System.currentTimeMillis()
)
