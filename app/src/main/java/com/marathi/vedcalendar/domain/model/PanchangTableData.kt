package com.marathi.vedcalendar.domain.model

import com.google.gson.annotations.SerializedName

data class PanchangDoc(
    @SerializedName("year") val year: Int = 2027,
    @SerializedName("mumbaiTimeNotice") val mumbaiTimeNotice: String = "ही दिनदर्शिका मुंबई वेळेप्रमाणे आहे",
    @SerializedName("months") val months: Map<String, MonthlyPanchangData> = emptyMap()
)

data class MonthlyPanchangData(
    @SerializedName("month") val month: Int = 1,
    @SerializedName("monthName") val monthName: String = "",
    @SerializedName("shakaInfo") val shakaInfo: String = "",
    @SerializedName("notes") val notes: List<String> = emptyList(),
    @SerializedName("grahasthiti") val grahasthiti: List<String> = emptyList(),
    @SerializedName("grahaBadal") val grahaBadal: List<String> = emptyList(),
    @SerializedName("days") val days: List<PanchangDayRow> = emptyList()
)

data class PanchangDayRow(
    @SerializedName("date") val date: String = "",
    @SerializedName("day") val day: Int = 1,
    @SerializedName("dayMarathi") val dayMarathi: String = "०१",
    @SerializedName("dayOfWeek") val dayOfWeek: String = "",
    @SerializedName("tithi") val tithi: String = "",
    @SerializedName("tithiTime") val tithiTime: String = "",
    @SerializedName("nakshatra") val nakshatra: String = "",
    @SerializedName("nakshatraTime") val nakshatraTime: String = "",
    @SerializedName("yoga") val yoga: String = "",
    @SerializedName("yogaTime") val yogaTime: String = "",
    @SerializedName("karana") val karana: String = "",
    @SerializedName("karanaTime") val karanaTime: String = "",
    @SerializedName("rashi") val rashi: String = "",
    @SerializedName("sunrise") val sunrise: String = "",
    @SerializedName("sunset") val sunset: String = "",
    @SerializedName("saurDate") val saurDate: String = "",
    @SerializedName("moonrise") val moonrise: String? = "",
    @SerializedName("moonset") val moonset: String? = "",
    @SerializedName("festivals") val festivals: List<String> = emptyList(),
    @SerializedName("isSunday") val isSunday: Boolean = false,
    @SerializedName("isShubh") val isShubh: Boolean = false,
    @SerializedName("isAmavasya") val isAmavasya: Boolean = false,
    @SerializedName("isPurnima") val isPurnima: Boolean = false,
    @SerializedName("isEkadashi") val isEkadashi: Boolean = false,
    @SerializedName("isSankashti") val isSankashti: Boolean = false
)
