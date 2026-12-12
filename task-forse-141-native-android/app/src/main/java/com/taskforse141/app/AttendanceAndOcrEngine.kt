package com.taskforse141.app

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class AttendanceStatus {
    PRESENT, LEAVE, OFF
}

data class AttendanceRecord(
    val dutyDate: String,
    val status: AttendanceStatus,
    val checkInTime: String? = null,
    val checkOutTime: String? = null,
    val autoMarked: Boolean = true
)

data class MonthlyAttendanceSummary(
    val dutyDays: Int,
    val leaveDays: Int,
    val offDays: Int
)

data class VehicleDriverEntry(
    val vehicleNumber: String,
    val driverName: String
)

object PlateOcrHelper {

    private val standardPlateRegex = Regex("([A-Z]{2})([0-9]{1,2})([A-Z]{1,3})([0-9]{4})")
    private val bhPlateRegex = Regex("([0-9]{2})(BH)([0-9]{4})([A-Z]{1,2})")

    fun normalizeKey(plate: String): String =
        plate.uppercase().replace(Regex("[^A-Z0-9]"), "")

    fun extractPlateNumber(rawText: String): String {
        val cleaned = normalizeKey(rawText)

        standardPlateRegex.find(cleaned)?.let { match ->
            val (state, rto, series, number) = match.destructured
            return "$state $rto $series $number"
        }

        bhPlateRegex.find(cleaned)?.let { match ->
            val (year, bh, number, series) = match.destructured
            return "$year $bh $number $series"
        }

        return rawText.uppercase()
            .replace(Regex("[^A-Z0-9 ]"), "")
            .trim()
            .take(13)
    }

    fun findDriverForVehicle(
        scannedPlate: String,
        logs: List<TripLog>
    ): String? {
        val targetKey = normalizeKey(scannedPlate)
        if (targetKey.isBlank()) return null
        return logs.firstOrNull { log ->
            log.driverName.isNotBlank() && normalizeKey(log.vehNum) == targetKey
        }?.driverName
    }

    fun scanPlateFromUri(
        context: Context,
        imageUri: Uri,
        onResult: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        try {
            val image = InputImage.fromFilePath(context, imageUri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    onResult(extractPlateNumber(visionText.text))
                }
                .addOnFailureListener { exception ->
                    onError(exception)
                }
        } catch (e: Exception) {
            onError(e)
        }
    }
}

object NightShiftAttendanceEngine {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val logDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun resolveDutyDate(now: LocalDateTime = LocalDateTime.now()): LocalDate {
        return if (now.hour < 9) {
            now.toLocalDate().minusDays(1)
        } else {
            now.toLocalDate()
        }
    }

    fun recordShiftActivity(
        existingRecords: Map<String, AttendanceRecord>,
        now: LocalDateTime = LocalDateTime.now()
    ): Map<String, AttendanceRecord> {
        val dutyDateKey = resolveDutyDate(now).toString()
        val currentTime24 = now.format(timeFormatter)
        val current = existingRecords[dutyDateKey]

        val updated = if (current == null || current.status != AttendanceStatus.PRESENT) {
            AttendanceRecord(
                dutyDate = dutyDateKey,
                status = AttendanceStatus.PRESENT,
                checkInTime = currentTime24,
                checkOutTime = null,
                autoMarked = true
            )
        } else {
            current.copy(checkOutTime = currentTime24)
        }

        return existingRecords.toMutableMap().apply { put(dutyDateKey, updated) }
    }

    fun syncFromBackupLogs(
        importedLogs: List<TripLog>,
        existingRecords: Map<String, AttendanceRecord>
    ): Map<String, AttendanceRecord> {
        val merged = existingRecords.toMutableMap()

        importedLogs.forEach { log ->
            val shiftDate = resolveDutyDateFromLog(log) ?: return@forEach
            val key = shiftDate.toString()
            val existing = merged[key]

            if (existing != null && !existing.autoMarked) return@forEach

            val checkIn = log.timeOut.ifBlank { existing?.checkInTime ?: "20:00" }
            val checkOut = log.timeIn.ifBlank { existing?.checkOutTime }

            merged[key] = AttendanceRecord(
                dutyDate = key,
                status = AttendanceStatus.PRESENT,
                checkInTime = existing?.checkInTime ?: checkIn,
                checkOutTime = checkOut ?: existing?.checkOutTime,
                autoMarked = true
            )
        }

        return merged
    }

    private fun resolveDutyDateFromLog(log: TripLog): LocalDate? {
        if (log.timestamp > 0L) {
            val ldt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(log.timestamp),
                ZoneId.systemDefault()
            )
            return resolveDutyDate(ldt)
        }
        return try {
            val parsedDate = LocalDate.parse(log.date.trim(), logDateFormatter)
            val hour = log.timeOut.split(":").firstOrNull()?.toIntOrNull()
            if (hour != null && hour < 9) parsedDate.minusDays(1) else parsedDate
        } catch (_: Exception) {
            null
        }
    }

    fun setManualStatus(
        existingRecords: Map<String, AttendanceRecord>,
        date: LocalDate,
        status: AttendanceStatus
    ): Map<String, AttendanceRecord> {
        val key = date.toString()
        val existing = existingRecords[key]
        val updated = AttendanceRecord(
            dutyDate = key,
            status = status,
            checkInTime = if (status == AttendanceStatus.PRESENT) existing?.checkInTime ?: "20:00" else null,
            checkOutTime = if (status == AttendanceStatus.PRESENT) existing?.checkOutTime ?: "06:00" else null,
            autoMarked = false
        )
        return existingRecords.toMutableMap().apply { put(key, updated) }
    }

    fun getMonthlySummary(
        records: Map<String, AttendanceRecord>,
        month: YearMonth
    ): MonthlyAttendanceSummary {
        val prefix = month.toString()
        val monthRecords = records.values.filter { it.dutyDate.startsWith(prefix) }
        return MonthlyAttendanceSummary(
            dutyDays = monthRecords.count { it.status == AttendanceStatus.PRESENT },
            leaveDays = monthRecords.count { it.status == AttendanceStatus.LEAVE },
            offDays = monthRecords.count { it.status == AttendanceStatus.OFF }
        )
    }
}
