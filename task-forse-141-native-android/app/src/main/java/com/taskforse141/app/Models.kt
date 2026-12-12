package com.taskforse141.app

data class Passenger(
    val name: String = "",
    val id: String = "",
    val dest: String = "",
    val type: String = "Pick"
)

data class TripLog(
    val id: Long,
    val escortName: String = "Security Escort",
    val passengers: List<Passenger> = emptyList(),
    val vehNum: String = "",
    val driverName: String = "",
    val timeOut: String = "",
    val timeIn: String = "",
    val date: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class EscortProfile(
    val name: String = "Security Escort",
    val id: String = ""
)

enum class AppThemeMode(val key: String, val label: String) {
    AMOLED("amoled", "AMOLED"),
    OLD("old", "OLD"),
    BW("bw", "B&W");

    companion object {
        fun fromKey(key: String?): AppThemeMode = entries.find { it.key == key } ?: AMOLED
    }
}

enum class SpacingMode(val key: String, val label: String) {
    COMPACT("compact", "COMPACT"),
    NORMAL("normal", "NORMAL"),
    SPACIOUS("spacious", "SPACIOUS");

    companion object {
        fun fromKey(key: String?): SpacingMode = entries.find { it.key == key } ?: NORMAL
    }
}

enum class NavTab(val headerTitle: String, val label: String) {
    NEW("ENTRY // 01", "NEW"),
    LOGS("RECORDS // LOG", "LOGS"),
    CONFIG("CONFIG // USER", "CONFIG")
}
