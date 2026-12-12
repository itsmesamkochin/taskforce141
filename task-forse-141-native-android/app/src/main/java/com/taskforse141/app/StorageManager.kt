package com.taskforse141.app

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StorageManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("task_forse_141_prefs", Context.MODE_PRIVATE)
    private val logsFile = File(context.filesDir, "trip_logs.json")
    private val attendanceFile = File(context.filesDir, "attendance_records.json")

    private var lastOcrUri: Uri? = null

    // ---------------- OCR CAMERA URI ----------------

    fun createTempOcrUri(context: Context = this.context): Uri? {
        return try {
            val ocrDir = File(context.cacheDir, "ocr_temp").apply {
                if (!exists()) mkdirs()
            }
            val photoFile = File(ocrDir, "plate_scan_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            lastOcrUri = uri
            uri
        } catch (_: Exception) {
            null
        }
    }

    fun getLastOcrUri(): Uri? = lastOcrUri

    // ---------------- ATTENDANCE STORAGE ----------------

    fun loadAttendance(): Map<String, String> {
        if (!attendanceFile.exists()) return emptyMap()
        return try {
            val raw = attendanceFile.readText(Charsets.UTF_8)
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val dateKey = keys.next()
                val status = obj.optString(dateKey, "").trim()
                if (dateKey.isNotBlank() && status.isNotBlank()) {
                    result[dateKey] = status
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveAttendance(records: Map<String, String>) {
        val obj = JSONObject()
        records.toSortedMap().forEach { (dateKey, status) ->
            obj.put(dateKey, status)
        }
        attendanceFile.writeText(obj.toString(2), Charsets.UTF_8)
    }

    // ---------------- TRIP LOGS ----------------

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

    // ---------------- PROFILE & PREFERENCES ----------------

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

    // ---------------- BACKUP EXPORT / IMPORT ----------------

    fun exportBackupJson(
        profile: EscortProfile,
        logs: List<TripLog>,
        attendance: Map<String, String> = loadAttendance()
    ): String {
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
        val attObj = JSONObject()
        attendance.toSortedMap().forEach { (k, v) -> attObj.put(k, v) }
        root.put("attendance", attObj)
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
                            name = p.optString("name", if (
