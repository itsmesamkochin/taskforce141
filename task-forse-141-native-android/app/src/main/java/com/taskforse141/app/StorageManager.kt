package com.taskforse141.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StorageManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("task_forse_141_prefs", Context.MODE_PRIVATE)
    private val logsFile = File(context.filesDir, "trip_logs.json")

    fun loadLogs(): List<TripLog> {
        if (!logsFile.exists()) return emptyList()
        return try {
            val raw = logsFile.readText(Charsets.UTF_8)
            parseLogsJson(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveLogs(logs: List<TripLog>) {
        val sorted = logs.sortedByDescending { it.timestamp }
        val json = serializeLogsArray(sorted).toString()
        logsFile.writeText(json, Charsets.UTF_8)
    }

    fun loadProfile(): EscortProfile {
        val name = prefs.getString("profile_name", "Security Escort").orEmpty().ifBlank { "Security Escort" }
        val id = prefs.getString("profile_id", "").orEmpty()
        return EscortProfile(name = name, id = id)
    }

    fun saveProfile(profile: EscortProfile) {
        prefs.edit()
            .putString("profile_name", profile.name.trim().ifBlank { "Security Escort" })
            .putString("profile_id", profile.id.trim())
            .apply()
    }

    fun loadTheme(): AppThemeMode = AppThemeMode.fromKey(prefs.getString("theme_mode", "amoled"))

    fun saveTheme(mode: AppThemeMode) {
        prefs.edit().putString("theme_mode", mode.key).apply()
    }

    fun loadSpacing(): SpacingMode = SpacingMode.fromKey(prefs.getString("spacing_mode", "normal"))

    fun saveSpacing(mode: SpacingMode) {
        prefs.edit().putString("spacing_mode", mode.key).apply()
    }
fun loadCustomFontPath(): String? {
    return prefs.getString("custom_font_path", null)
}

fun saveCustomFontPath(path: String) {
    prefs.edit().putString("custom_font_path", path).apply()
}
    fun exportBackupJson(profile: EscortProfile, logs: List<TripLog>): String {
        val root = JSONObject()
        root.put("app", "TASK FORSE 141")
        root.put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()))
        root.put(
            "profile",
            JSONObject().apply {
                put("name", profile.name)
                put("id", profile.id)
            }
        )
        root.put("logs", serializeLogsArray(logs))
        return root.toString(2)
    }

    fun importBackupJson(rawJson: String): Pair<List<TripLog>, EscortProfile?> {
        val trimmed = rawJson.trim()
        return if (trimmed.startsWith("[")) {
            parseLogsJson(trimmed) to null
        } else {
            val obj = JSONObject(trimmed)
            val logsArray = obj.optJSONArray("logs") ?: throw IllegalArgumentException("Missing logs array")
            val parsedLogs = parseLogsFromArray(logsArray)
            val profObj = obj.optJSONObject("profile")
            val parsedProfile = profObj?.let {
                EscortProfile(
                    name = it.optString("name", "Security Escort").trim().ifBlank { "Security Escort" },
                    id = it.optString("id", "").trim()
                )
            }
            parsedLogs to parsedProfile
        }
    }

    private fun serializeLogsArray(logs: List<TripLog>): JSONArray {
        val arr = JSONArray()
        logs.forEach { log ->
            val obj = JSONObject().apply {
                put("id", log.id)
                put("escortName", log.escortName)
                put("vehNum", log.vehNum)
                put("driverName", log.driverName)
                put("timeOut", log.timeOut)
                put("timeIn", log.timeIn)
                put("date", log.date)
                put("timestamp", log.timestamp)
                val paxArr = JSONArray()
                log.passengers.forEach { p ->
                    paxArr.put(
                        JSONObject().apply {
                            put("name", p.name)
                            put("id", p.id)
                            put("dest", p.dest)
                            put("type", p.type)
                        }
                    )
                }
                put("passengers", paxArr)
            }
            arr.put(obj)
        }
        return arr
    }

    private fun parseLogsJson(raw: String): List<TripLog> {
        val arr = JSONArray(raw)
        return parseLogsFromArray(arr)
    }

    private fun parseLogsFromArray(arr: JSONArray): List<TripLog> {
        val result = mutableListOf<TripLog>()
        val dateFmt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val ts = obj.optLong("timestamp", System.currentTimeMillis() - i)
            val id = obj.optLong("id", ts + i)
            val paxArr = obj.optJSONArray("passengers")
            val passengers = mutableListOf<Passenger>()
            if (paxArr != null && paxArr.length() > 0) {
                for (j in 0 until paxArr.length()) {
                    val p = paxArr.optJSONObject(j) ?: continue
                    passengers.add(
                        Passenger(
                            name = p.optString("name", if (j == 0) "Primary Passenger" else "Additional Passenger").trim(),
                            id = p.optString("id", "").trim(),
                            dest = p.optString("dest", "").trim(),
                            type = if (p.optString("type", "Pick") == "Drop") "Drop" else "Pick"
                        )
                    )
                }
            } else {
                passengers.add(Passenger(name = "Primary Passenger", type = "Pick"))
            }
            result.add(
                TripLog(
                    id = id,
                    escortName = obj.optString("escortName", "Security Escort").trim(),
                    passengers = passengers,
                    vehNum = obj.optString("vehNum", "").trim(),
                    driverName = obj.optString("driverName", "").trim(),
                    timeOut = obj.optString("timeOut", "").trim(),
                    timeIn = obj.optString("timeIn", "").trim(),
                    date = obj.optString("date", dateFmt.format(Date(ts))),
                    timestamp = ts
                )
            )
        }
        return result.sortedByDescending { it.timestamp }
    }
}
