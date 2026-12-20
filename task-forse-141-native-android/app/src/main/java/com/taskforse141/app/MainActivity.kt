package com.taskforse141.app

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val LocalAppFont = staticCompositionLocalOf<FontFamily?> { null }

@Composable
private fun monoFont(): FontFamily = LocalAppFont.current ?: FontFamily.Monospace

@Composable
private fun bodyFont(): FontFamily = LocalAppFont.current ?: FontFamily.SansSerif

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )
        val storage = StorageManager(applicationContext)
        setContent {
            TaskForse141App(storage = storage)
        }
    }
}

private fun currentTime24(): String {
    val cal = Calendar.getInstance()
    return String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
}

private fun currentDateStr(): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
}

private fun open24HourTimePicker(context: Context, initial: String, onPicked: (String) -> Unit) {
    val cal = Calendar.getInstance()
    var h = cal.get(Calendar.HOUR_OF_DAY)
    var m = cal.get(Calendar.MINUTE)
    val parts = initial.split(":")
    if (parts.size == 2) {
        parts[0].toIntOrNull()?.let { if (it in 0..23) h = it }
        parts[1].toIntOrNull()?.let { if (it in 0..59) m = it }
    }
    TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            onPicked(String.format(Locale.US, "%02d:%02d", hourOfDay, minute))
        },
        h,
        m,
        true
    ).show()
}

@Composable
fun TaskForse141App(storage: StorageManager) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(NavTab.NEW) }
    var themeMode by remember { mutableStateOf(storage.loadTheme()) }
    var spacingMode by remember { mutableStateOf(storage.loadSpacing()) }
    var profile by remember { mutableStateOf(storage.loadProfile()) }
    var logs by remember { mutableStateOf(storage.loadLogs()) }
    var attendanceRecords by remember { mutableStateOf(storage.loadAttendance()) }
    var clockText by remember { mutableStateOf(currentTime24()) }
    var toastMessage by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    // Custom Font State
    var customFontPath by remember { mutableStateOf(storage.loadCustomFontPath().orEmpty()) }
    var fontVersion by remember { mutableIntStateOf(0) }
    val customFontFamily = remember(customFontPath, fontVersion) {
        if (customFontPath.isBlank()) {
            null
        } else {
            try {
                val file = File(customFontPath)
                if (file.exists() && file.length() > 0L) {
                    FontFamily(Typeface.createFromFile(file))
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    // New Entry Form State (Crash-proof Auto Draft)
    val initialDraft = remember { storage.loadDraft() }
    var primaryName by remember { mutableStateOf(initialDraft["p_name"].orEmpty()) }
    var primaryDir by remember { mutableStateOf(initialDraft["p_dir"].orEmpty().ifBlank { "Pick" }) }
    var primaryId by remember { mutableStateOf(initialDraft["p_id"].orEmpty()) }
    var primaryDest by remember { mutableStateOf(initialDraft["p_dest"].orEmpty()) }
    val extraPassengers = remember { mutableStateListOf<Passenger>() }
    var vehNum by remember { mutableStateOf(initialDraft["veh"].orEmpty()) }
    var driverName by remember { mutableStateOf(initialDraft["driver"].orEmpty()) }
    var timeOut by remember { mutableStateOf(initialDraft["tout"].orEmpty()) }
    var timeIn by remember { mutableStateOf(initialDraft["tin"].orEmpty()) }

    LaunchedEffect(primaryName, primaryDir, primaryId, primaryDest, vehNum, driverName, timeOut, timeIn) {
        storage.saveDraft(primaryName, primaryDir, primaryId, primaryDest, vehNum, driverName, timeOut, timeIn)
    }

    // Logs Search & Modals State
    var searchQuery by remember { mutableStateOf("") }
    var checkInTarget by remember { mutableStateOf<TripLog?>(null) }
    var editTarget by remember { mutableStateOf<TripLog?>(null) }
    var deleteTarget by remember { mutableStateOf<TripLog?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showPurgeDialog by remember { mutableStateOf(false) }
    var vehicleMatches by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    val palette = remember(themeMode) { paletteFor(themeMode) }
    val density = remember(spacingMode) { densityFor(spacingMode) }

    fun showToast(msg: String, isError: Boolean = false) {
        toastMessage = msg to isError
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2400)
            toastMessage = null
        }
    }

    LaunchedEffect(Unit) {
        delay(420)
        showSplash = false
    }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = currentTime24()
            delay(10_000)
        }
    }

    // ML Kit OCR Camera Launcher
    val ocrLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = storage.getLastOcrUri()
        if (success && uri != null) {
            PlateOcrHelper.scanPlateFromUri(
                context = context,
                imageUri = uri,
                onResult = { detectedPlate ->
                    if (detectedPlate.isNotBlank()) {
                        vehNum = detectedPlate
                        PlateOcrHelper.findDriverForVehicle(detectedPlate, logs)?.let { matchedDriver ->
                            driverName = matchedDriver
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showToast("Plate scanned: $detectedPlate")
                    } else {
                        showToast("Plate could not be read", isError = true)
                    }
                },
                onError = {
                    showToast("OCR scan failed", isError = true)
                }
            )
        }
    }


// Camera Runtime Permission Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val uri = storage.createTempOcrUri(context)
                if (uri != null) {
                    ocrLauncher.launch(uri)
                } else {
                    showToast("Failed to initialize camera", isError = true)
                }
            } catch (e: Exception) {
                showToast("Camera error: ${e.message}", isError = true)
            }
        } else {
            showToast("Camera permission required for OCR", isError = true)
        }
    }

    // Custom Font Picker Launcher
    val fontLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val tempFile = File(context.filesDir, "custom_font_tmp.ttf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: throw IllegalStateException("Empty font file")

                // Validate that the picked file is a valid font
                Typeface.createFromFile(tempFile)

                val targetFile = File(context.filesDir, "custom_font.ttf")
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                storage.saveCustomFontPath(targetFile.absolutePath)
                customFontPath = targetFile.absolutePath
                fontVersion++
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showToast("Custom font applied")
            } catch (_: Exception) {
                showToast("Invalid font file (.ttf / .otf)", isError = true)
            }
        }
    }

    // Export / Import Launchers
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = storage.exportBackupJson(profile, logs)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showToast("Backup exported as JSON")
            } catch (_: Exception) {
                showToast("Export failed", isError = true)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: throw IllegalStateException("Empty file")
                val (importedLogs, importedProfile) = storage.importBackupJson(raw)
                storage.saveLogs(importedLogs)
                logs = importedLogs
                if (importedProfile != null) {
                    storage.saveProfile(importedProfile)
                    profile = importedProfile
                }

                val syncedAttendance = NightShiftAttendanceEngine.syncFromBackupLogs(
                    importedLogs = importedLogs,
                    existingRecords = attendanceRecords
                )
                storage.saveAttendance(syncedAttendance)
                attendanceRecords = syncedAttendance

                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showToast("Imported ${importedLogs.size} record(s) & synced attendance")
            } catch (_: Exception) {
                showToast("Invalid JSON backup file", isError = true)
            }
        }
    }

    val activeTripsCount = logs.count { it.timeIn.isBlank() }

    CompositionLocalProvider(LocalAppFont provides customFontFamily) {
        ProvideTextStyle(value = TextStyle(fontFamily = customFontFamily ?: FontFamily.Default)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.bg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    // Sticky Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.bg)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = activeTab.headerTitle,
                            fontFamily = monoFont(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = 0.8.sp,
                            color = palette.textMain
                        )
                        Surface(
                            shape = CircleShape,
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showToast("OFFLINE STORAGE • $activeTripsCount active trip(s)")
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(palette.success)
                                )
                                Text(
                                    text = clockText,
                                    fontFamily = monoFont(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = palette.textMain
                                )
                                Text(
                                    text = "|",
                                    fontFamily = monoFont(),
                                    fontSize = 11.sp,
                                    color = palette.textMuted
                                )
                                Text(
                                    text = if (activeTripsCount > 0) "$activeTripsCount ACTIVE" else "ONLINE",
                                    fontFamily = monoFont(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = palette.textMain
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.border, thickness = 1.dp)

                    // Active Tab Content
                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            NavTab.NEW -> {
                                NewEntryScreen(
                                    palette = palette,
                                    density = density,
                                    primaryName = primaryName,
                                    onPrimaryNameChange = { primaryName = it },
                                    primaryDir = primaryDir,
                                    onPrimaryDirChange = { primaryDir = it },
                                    primaryId = primaryId,
                                    onPrimaryIdChange = { primaryId = it },
                                    primaryDest = primaryDest,
                                    onPrimaryDestChange = { primaryDest = it },
                                    extraPassengers = extraPassengers,
                                    onAddPassenger = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        extraPassengers.add(Passenger())
                                    },
                                    onUpdateExtra = { idx, p -> extraPassengers[idx] = p },
                                    onRemoveExtra = { idx ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        extraPassengers.removeAt(idx)
                                    },
                                    vehNum = vehNum,
                                    onVehNumChange = { input ->
                                        vehNum = input
                                        val digits = input.filter { it.isDigit() }
                                        if (digits.length == 4) {
                                            val matches = logs
                                                .filter { it.vehNum.endsWith(digits) }
                                                .map { it.vehNum to it.driverName }
                                                .distinct()
                                            if (matches.isNotEmpty()) {
                                                vehicleMatches = matches
                                            }
                                        }
                                    },
                                    onScanOcr = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val hasPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPerm) {
                                            try {
                                                val uri = storage.createTempOcrUri(context)
                                                if (uri != null) {
                                                    ocrLauncher.launch(uri)
                                                } else {
                                                    showToast("Failed to initialize camera", isError = true)
                                                }
                                            } catch (e: Exception) {
                                                showToast("Camera error: ${e.message}", isError = true)
                                            }
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    },
                                    driverName = driverName,
                                    onDriverNameChange = { driverName = it },
                                    timeOut = timeOut,
                                    onPickTimeOut = { open24HourTimePicker(context, timeOut) { timeOut = it } },
                                    onClearTimeOut = { timeOut = "" },
                                    timeIn = timeIn,
                                    onPickTimeIn = { open24HourTimePicker(context, timeIn) { timeIn = it } },
                                    onClearTimeIn = { timeIn = "" },
                                    onSave = {
                                        val paxList = mutableListOf(
                                            Passenger(
                                                name = primaryName.trim().ifBlank { "Primary Passenger" },
                                                id = primaryId.trim(),
                                                dest = primaryDest.trim(),
                                                type = primaryDir
                                            )
                                        )
                                        extraPassengers.forEach { p ->
                                            if (p.name.isNotBlank() || p.id.isNotBlank() || p.dest.isNotBlank()) {
                                                paxList.add(
                                                    Passenger(
                                                        name = p.name.trim().ifBlank { "Additional Passenger" },
                                                        id = p.id.trim(),
                                                        dest = p.dest.trim(),
                                                        type = primaryDir
                                                    )
                                                )
                                            }
                                        }
                                        val now = System.currentTimeMillis()
                                        val entry = TripLog(
                                            id = now,
                                            escortName = profile.name,
                                            passengers = paxList,
                                            vehNum = vehNum.trim(),
                                            driverName = driverName.trim(),
                                            timeOut = timeOut.trim(),
                                            timeIn = timeIn.trim(),
                                            date = currentDateStr(),
                                            timestamp = now
                                        )
                                        val updated = listOf(entry) + logs
                                        storage.saveLogs(updated)
                                        logs = updated

                                        val updatedAttendance = NightShiftAttendanceEngine.recordShiftActivity(attendanceRecords)
                                        storage.saveAttendance(updatedAttendance)
                                        attendanceRecords = updatedAttendance

                                        // Reset form
                                        primaryName = ""
                                        primaryDir = "Pick"
                                        primaryId = ""
                                        primaryDest = ""
                                        extraPassengers.clear()
                                        vehNum = ""
                                        driverName = ""
                                        timeOut = ""
                                        timeIn = ""
                                        storage.clearDraft()
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        activeTab = NavTab.LOGS
                                        showToast("Trip saved & attendance marked")
                                    }
                                )
                            }

                            NavTab.LOGS -> {
                                LogsScreen(
                                    palette = palette,
                                    density = density,
                                    logs = logs,
                                    searchQuery = searchQuery,
                                    onSearchChange = { searchQuery = it },
                                    onCheckIn = { checkInTarget = it },
                                    onEdit = { editTarget = it },
                                    onDelete = { deleteTarget = it }
                                )
                            }

                            NavTab.CONFIG -> {
                                ConfigScreen(
                                    palette = palette,
                                    density = density,
                                    profile = profile,
                                    themeMode = themeMode,
                                    spacingMode = spacingMode,
                                    hasCustomFont = customFontFamily != null,
                                    attendanceSection = {
                                        SettingsAttendanceCard(
                                            attendanceRecords = attendanceRecords,
                                            onUpdateAttendance = { date, status ->
                                                val updated = NightShiftAttendanceEngine.setManualStatus(attendanceRecords, date, status)
                                                storage.saveAttendance(updated)
                                                attendanceRecords = updated
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                showToast("Attendance updated")
                                            }
                                        )
                                    },
                                    onEditProfile = { showProfileDialog = true },
                                    onSelectSpacing = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        spacingMode = it
                                        storage.saveSpacing(it)
                                    },
                                    onPickCustomFont = {
                                        fontLauncher.launch(arrayOf("*/*"))
                                    },
                                    onResetCustomFont = {
                                        val targetFile = File(context.filesDir, "custom_font.ttf")
                                        if (targetFile.exists()) targetFile.delete()
                                        storage.saveCustomFontPath("")
                                        customFontPath = ""
                                        fontVersion++
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showToast("Default font restored")
                                    },
                                    onSelectTheme = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        themeMode = it
                                        storage.saveTheme(it)
                                    },
                                    onExportJson = {
                                        val dateTag = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                        exportLauncher.launch("task-forse-141-backup-$dateTag.json")
                                    },
                                    onImportJson = {
                                        importLauncher.launch(arrayOf("application/json", "*/*"))
                                    },
                                    onPurgeAll = { showPurgeDialog = true }
                                )
                            }
                        }
                    }
                }

                // Floating Spatial Bottom Dock
                BottomDock(
                    palette = palette,
                    activeTab = activeTab,
                    logsCount = logs.size,
                    onSelect = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeTab = it
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                )

                // Toast Banner
                AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 62.dp, start = 16.dp, end = 16.dp)
                ) {
                    toastMessage?.let { (msg, isError) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.modalBg,
                            border = BorderStroke(1.dp, palette.rimTop),
                            shadowElevation = 10.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isError) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isError) palette.danger else palette.success,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = msg,
                                    fontFamily = monoFont(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = palette.textMain
                                )
                            }
                        }
                    }
                }

                // Splash Screen
                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(palette.bg),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = palette.cardElevated,
                            border = BorderStroke(1.dp, palette.rimTop)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "TASK FORSE 141",
                                    fontFamily = monoFont(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp,
                                    color = palette.textMain
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "EXECUTIVE MONO",
                                    fontFamily = monoFont(),
                                    fontSize = 11.sp,
                                    letterSpacing = 2.5.sp,
                                    color = palette.textMuted
                                )
                            }
                        }
                    }
                }
            }

            // ==================== MODALS / BOTTOM SHEETS ====================

            // 1. Check-In Sheet
            checkInTarget?.let { target ->
                var pickedTime by remember(target.id) { mutableStateOf(currentTime24()) }
                BottomSheetDialog(palette = palette, onDismiss = { checkInTarget = null }) {
                    SheetHeader(palette, "CONFIRM RETURN TIME", "Set check-in time for active trip")
                    GlassCard(palette, density) {
                        TimeField(
                            palette = palette,
                            label = "TIME IN",
                            value = pickedTime,
                            onClick = { open24HourTimePicker(context, pickedTime) { pickedTime = it } },
                            onClear = { pickedTime = "" }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    PrimaryButton(palette, "CONFIRM CHECK IN", Icons.Filled.CheckCircle) {
                        if (pickedTime.isNotBlank()) {
                            val updated = logs.map { if (it.id == target.id) it.copy(timeIn = pickedTime) else it }
                            storage.saveLogs(updated)
                            logs = updated
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            checkInTarget = null
                            showToast("Checked in at $pickedTime")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryButton(palette, "CANCEL", null) { checkInTarget = null }
                }
            }

            // 2. Edit Trip Sheet
            editTarget?.let { target ->
                val firstPax = target.passengers.firstOrNull() ?: Passenger()
                var eName by remember(target.id) { mutableStateOf(firstPax.name) }
                var eDir by remember(target.id) { mutableStateOf(firstPax.type) }
                var eId by remember(target.id) { mutableStateOf(firstPax.id) }
                var eDest by remember(target.id) { mutableStateOf(firstPax.dest) }
                val eExtras = remember(target.id) {
                    mutableStateListOf<Passenger>().apply {
                        if (target.passengers.size > 1) addAll(target.passengers.drop(1))
                    }
                }
                var eVeh by remember(target.id) { mutableStateOf(target.vehNum) }
                var eDriver by remember(target.id) { mutableStateOf(target.driverName) }
                var eTimeOut by remember(target.id) { mutableStateOf(target.timeOut) }
                var eTimeIn by remember(target.id) { mutableStateOf(target.timeIn) }

                BottomSheetDialog(palette = palette, onDismiss = { editTarget = null }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 580.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        SheetHeader(palette, "EDIT TRIP RECORD", "Modify all details of this trip")

                        GlassCard(palette, density) {
                            CardSectionTitle(palette, "PRIMARY PASSENGER")
                            LabeledInput(palette, "FULL NAME", eName, { eName = it })
                            Spacer(modifier = Modifier.height(density.fieldGap))
                            FieldLabel(palette, "TRIP DIRECTION")
                            SegmentedRow(
                                palette = palette,
                                options = listOf("Pick" to "PICK", "Drop" to "DROP"),
                                selectedKey = eDir,
                                onSelect = { eDir = it }
                            )
                            Spacer(modifier = Modifier.height(density.fieldGap))
                            LabeledInput(palette, "ID NUMBER", eId, { eId = it }, numeric = true)
                            Spacer(modifier = Modifier.height(density.fieldGap))
                            LabeledInput(palette, "DESTINATION", eDest, { eDest = it })
                        }

                        Spacer(modifier = Modifier.height(density.sectionGap))

                        GlassCard(palette, density) {
                            CardSectionTitle(palette, "ADDITIONAL PASSENGERS")
                            eExtras.forEachIndexed { idx, pax ->
                                PassengerSubCard(
                                    palette = palette,
                                    density = density,
                                    passenger = pax,
                                    onChange = { eExtras[idx] = it },
                                    onRemove = { eExtras.removeAt(idx) }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            SecondaryButton(palette, "ADD PASSENGER", Icons.Filled.Add) {
                                eExtras.add(Passenger())
                            }
                        }

                        Spacer(modifier = Modifier.height(density.sectionGap))

                        GlassCard(palette, density) {
                            CardSectionTitle(palette, "VEHICLE & DRIVER")
                            LabeledInput(palette, "VEHICLE NUMBER", eVeh, { eVeh = it })
                            Spacer(modifier = Modifier.height(density.fieldGap))
                            LabeledInput(palette, "DRIVER NAME", eDriver, { eDriver = it })
                        }

                        Spacer(modifier = Modifier.height(density.sectionGap))

                        GlassCard(palette, density) {
                            CardSectionTitle(palette, "TIME SCHEDULE")
                            TimeField(
                                palette = palette,
                                label = "TIME OUT",
                                value = eTimeOut,
                                onClick = { open24HourTimePicker(context, eTimeOut) { eTimeOut = it } },
                                onClear = { eTimeOut = "" }
                            )
                            Spacer(modifier = Modifier.height(density.fieldGap))
                            TimeField(
                                palette = palette,
                                label = "TIME IN",
                                value = eTimeIn,
                                onClick = { open24HourTimePicker(context, eTimeIn) { eTimeIn = it } },
                                onClear = { eTimeIn = "" }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        PrimaryButton(palette, "UPDATE RECORD", Icons.Filled.Edit) {
                            val updatedPax = mutableListOf(
                                Passenger(
                                    name = eName.trim().ifBlank { "Primary Passenger" },
                                    id = eId.trim(),
                                    dest = eDest.trim(),
                                    type = eDir
                                )
                            )
                            eExtras.forEach { p ->
                                if (p.name.isNotBlank() || p.id.isNotBlank() || p.dest.isNotBlank()) {
                                    updatedPax.add(
                                        Passenger(
                                            name = p.name.trim().ifBlank { "Additional Passenger" },
                                            id = p.id.trim(),
                                            dest = p.dest.trim(),
                                            type = eDir
                                        )
                                    )
                                }
                            }
                            val updated = logs.map {
                                if (it.id == target.id) {
                                    it.copy(
                                        passengers = updatedPax,
                                        vehNum = eVeh.trim(),
                                        driverName = eDriver.trim(),
                                        timeOut = eTimeOut.trim(),
                                        timeIn = eTimeIn.trim()
                                    )
                                } else it
                            }
                            storage.saveLogs(updated)
                            logs = updated
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            editTarget = null
                            showToast("Trip record updated")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SecondaryButton(palette, "CANCEL", null) { editTarget = null }
                    }
                }
            }

            // 3. Delete Trip Confirmation
            deleteTarget?.let { target ->
                BottomSheetDialog(palette = palette, onDismiss = { deleteTarget = null }) {
                    SheetHeader(palette, "DELETE TRIP ENTRY", "Permanently remove this record from local logs?")
                    DangerButton("CONFIRM DELETE") {
                        val updated = logs.filterNot { it.id == target.id }
                        storage.saveLogs(updated)
                        logs = updated
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        deleteTarget = null
                        showToast("Trip deleted")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryButton(palette, "CANCEL", null) { deleteTarget = null }
                }
            }

            // 4. Vehicle Quick Lookup Sheet
            if (vehicleMatches.isNotEmpty()) {
                BottomSheetDialog(palette = palette, onDismiss = { vehicleMatches = emptyList() }) {
                    SheetHeader(palette, "VEHICLE MATCHES", "Tap a previous record to auto-fill")
                    GlassCard(palette, density) {
                        vehicleMatches.forEachIndexed { idx, (v, d) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.recessed,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vehNum = v
                                        driverName = d
                                        vehicleMatches = emptyList()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$v // ${d.ifBlank { "Unknown Driver" }}",
                                        fontFamily = monoFont(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = palette.textMain
                                    )
                                }
                            }
                            if (idx < vehicleMatches.lastIndex) Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryButton(palette, "CANCEL", null) { vehicleMatches = emptyList() }
                }
            }

            // 5. Escort Profile Sheet
            if (showProfileDialog) {
                var pName by remember { mutableStateOf(if (profile.name == "Security Escort") "" else profile.name) }
                var pId by remember { mutableStateOf(profile.id) }
                BottomSheetDialog(palette = palette, onDismiss = { showProfileDialog = false }) {
                    SheetHeader(palette, "ESCORT PROFILE", "Credentials attached to saved logs.")
                    GlassCard(palette, density) {
                        LabeledInput(palette, "ESCORT NAME", pName, { pName = it })
                        Spacer(modifier = Modifier.height(density.fieldGap))
                        LabeledInput(palette, "BADGE ID", pId, { pId = it }, numeric = true)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    PrimaryButton(palette, "SAVE PROFILE", Icons.Filled.Check) {
                        val updated = EscortProfile(
                            name = pName.trim().ifBlank { "Security Escort" },
                            id = pId.trim()
                        )
                        storage.saveProfile(updated)
                        profile = updated
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showProfileDialog = false
                        showToast("Escort profile saved")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryButton(palette, "CANCEL", null) { showProfileDialog = false }
                }
            }

            // 6. Purge Confirmation Sheet
            if (showPurgeDialog) {
                BottomSheetDialog(palette = palette, onDismiss = { showPurgeDialog = false }) {
                    SheetHeader(palette, "PURGE LOCAL RECORDS", "Delete every saved trip log from this device?")
                    DangerButton("PURGE ALL RECORDS") {
                        storage.saveLogs(emptyList())
                        logs = emptyList()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showPurgeDialog = false
                        showToast("All local records purged")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryButton(palette, "CANCEL", null) { showPurgeDialog = false }
                }
            }
        }
    }
}

/* ==========================================================================
   NEW ENTRY TAB
   ========================================================================== */
@Composable
private fun NewEntryScreen(
    palette: GlassPalette,
    density: DensityTokens,
    primaryName: String,
    onPrimaryNameChange: (String) -> Unit,
    primaryDir: String,
    onPrimaryDirChange: (String) -> Unit,
    primaryId: String,
    onPrimaryIdChange: (String) -> Unit,
    primaryDest: String,
    onPrimaryDestChange: (String) -> Unit,
    extraPassengers: List<Passenger>,
    onAddPassenger: () -> Unit,
    onUpdateExtra: (Int, Passenger) -> Unit,
    onRemoveExtra: (Int) -> Unit,
    vehNum: String,
    onVehNumChange: (String) -> Unit,
    onScanOcr: () -> Unit,
    driverName: String,
    onDriverNameChange: (String) -> Unit,
    timeOut: String,
    onPickTimeOut: () -> Unit,
    onClearTimeOut: () -> Unit,
    timeIn: String,
    onPickTimeIn: () -> Unit,
    onClearTimeIn: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 104.dp)
    ) {
        GlassCard(palette, density) {
            CardSectionTitle(palette, "PRIMARY PASSENGER")
            LabeledInput(palette, "FULL NAME", primaryName, onPrimaryNameChange)
            Spacer(modifier = Modifier.height(density.fieldGap))
            FieldLabel(palette, "TRIP DIRECTION")
            SegmentedRow(
                palette = palette,
                options = listOf("Pick" to "PICK", "Drop" to "DROP"),
                selectedKey = primaryDir,
                onSelect = onPrimaryDirChange
            )
            Spacer(modifier = Modifier.height(density.fieldGap))
            LabeledInput(palette, "ID NUMBER", primaryId, onPrimaryIdChange, numeric = true)
            Spacer(modifier = Modifier.height(density.fieldGap))
            LabeledInput(palette, "DESTINATION", primaryDest, onPrimaryDestChange)
        }

        Spacer(modifier = Modifier.height(density.sectionGap))

        GlassCard(palette, density) {
            CardSectionTitle(palette, "ADDITIONAL PASSENGERS")
            extraPassengers.forEachIndexed { idx, pax ->
                PassengerSubCard(
                    palette = palette,
                    density = density,
                    passenger = pax,
                    onChange = { onUpdateExtra(idx, it) },
                    onRemove = { onRemoveExtra(idx) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            SecondaryButton(palette, "ADD PASSENGER", Icons.Filled.Add, onClick = onAddPassenger)
        }

        Spacer(modifier = Modifier.height(density.sectionGap))

        GlassCard(palette, density) {
            CardSectionTitle(palette, "VEHICLE & DRIVER")
            FieldLabel(palette, "VEHICLE NUMBER")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.recessed)
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 13.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = vehNum,
                        onValueChange = onVehNumChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.textMain,
                            fontSize = 16.sp,
                            fontFamily = monoFont()
                        ),
                        cursorBrush = SolidColor(palette.textMain),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.size(46.dp)
                ) {
                    IconButton(onClick = onScanOcr) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Scan Plate",
                            tint = palette.success,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(density.fieldGap))
            LabeledInput(palette, "DRIVER NAME", driverName, onDriverNameChange)
        }

        Spacer(modifier = Modifier.height(density.sectionGap))

        GlassCard(palette, density) {
            CardSectionTitle(palette, "TIME SCHEDULE")
            TimeField(palette, "TIME OUT", timeOut, onPickTimeOut, onClearTimeOut)
            Spacer(modifier = Modifier.height(density.fieldGap))
            TimeField(palette, "TIME IN", timeIn, onPickTimeIn, onClearTimeIn)
        }

        Spacer(modifier = Modifier.height(14.dp))
        PrimaryButton(palette, "SAVE ENTRY", Icons.Filled.Save, onClick = onSave)
    }
}

/* ==========================================================================
   LOGS TAB
   ========================================================================== */
@Composable
private fun LogsScreen(
    palette: GlassPalette,
    density: DensityTokens,
    logs: List<TripLog>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onCheckIn: (TripLog) -> Unit,
    onEdit: (TripLog) -> Unit,
    onDelete: (TripLog) -> Unit
) {
    val q = searchQuery.trim().lowercase(Locale.getDefault())
    val filtered = remember(logs, q) {
        if (q.isEmpty()) logs
        else logs.filter { log ->
            log.vehNum.lowercase().contains(q) ||
                log.driverName.lowercase().contains(q) ||
                log.passengers.any { p ->
                    p.name.lowercase().contains(q) ||
                        p.id.lowercase().contains(q) ||
                        p.dest.lowercase().contains(q)
                }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = CircleShape,
                color = palette.recessed,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.textMain,
                            fontSize = 15.sp,
                            fontFamily = bodyFont()
                        ),
                        cursorBrush = SolidColor(palette.textMain),
                        modifier = Modifier.weight(1f)
                    )
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear",
                            tint = palette.textMuted,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onSearchChange("") }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "NO RECORDS FOUND",
                        fontFamily = monoFont(),
                        fontSize = 12.sp,
                        color = palette.textMuted
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { log ->
                TripLogCard(
                    palette = palette,
                    density = density,
                    log = log,
                    onCheckIn = { onCheckIn(log) },
                    onEdit = { onEdit(log) },
                    onDelete = { onDelete(log) }
                )
            }
        }
    }
}

@Composable
private fun TripLogCard(
    palette: GlassPalette,
    density: DensityTokens,
    log: TripLog,
    onCheckIn: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isActive = log.timeIn.isBlank()
    val borderColor = if (isActive) palette.successBorder else palette.border

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(density.cardPadding)) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = log.date,
                        fontFamily = monoFont(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = palette.textMuted
                    )
                    MiniIconBtn(palette, Icons.Filled.Edit, isDanger = false, onClick = onEdit)
                    MiniIconBtn(palette, Icons.Filled.Delete, isDanger = true, onClick = onDelete)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${log.timeOut.ifBlank { "--:--" }} ›",
                        fontFamily = monoFont(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = palette.textMuted
                    )
                    if (isActive) {
                        Surface(
                            shape = CircleShape,
                            color = palette.successSoft,
                            border = BorderStroke(1.dp, palette.successBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(palette.success)
                                )
                                Text(
                                    text = "IN TRIP",
                                    fontFamily = monoFont(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = palette.success
                                )
                            }
                        }
                    } else {
                        Text(
                            text = log.timeIn,
                            fontFamily = monoFont(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = palette.textMain
                        )
                    }
                }
            }

            HorizontalDivider(
                color = palette.border,
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            // Passengers
            log.passengers.forEachIndexed { idx, p ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (idx == 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.cardElevated,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Text(
                                    text = p.type.uppercase(),
                                    fontFamily = monoFont(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp,
                                    color = palette.textMuted,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = p.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = palette.textMain
                        )
                    }

                    if (p.id.isNotBlank() || p.dest.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (p.id.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = palette.recessed,
                                    border = BorderStroke(1.dp, palette.border)
                                ) {
                                    Text(
                                        text = "ID: ${p.id}",
                                        fontFamily = monoFont(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = palette.textMain,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (p.dest.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = palette.textMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = p.dest,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = palette.textMain,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                if (idx < log.passengers.lastIndex) {
                    HorizontalDivider(
                        color = palette.border,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vehicle & Driver Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.recessed,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = log.vehNum.ifBlank { "N/A" },
                            fontFamily = monoFont(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = palette.textMain
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Badge,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = log.driverName.ifBlank { "N/A" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = palette.textMain
                        )
                    }
                }
            }

            if (isActive) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = CircleShape,
                    color = palette.successSoft,
                    border = BorderStroke(1.dp, palette.successBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable(onClick = onCheckIn)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = palette.success,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "CHECK IN",
                            fontFamily = monoFont(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = palette.success
                        )
                    }
                }
            }
        }
    }
}

/* ==========================================================================
   CONFIG TAB
   ========================================================================== */
@Composable
private fun ConfigScreen(
    palette: GlassPalette,
    density: DensityTokens,
    profile: EscortProfile,
    themeMode: AppThemeMode,
    spacingMode: SpacingMode,
    hasCustomFont: Boolean,
    attendanceSection: @Composable () -> Unit,
    onEditProfile: () -> Unit,
    onSelectSpacing: (SpacingMode) -> Unit,
    onPickCustomFont: () -> Unit,
    onResetCustomFont: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onPurgeAll: () -> Unit
) {
    var openSection by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AccordionCard(
            palette = palette,
            title = "1. ESCORT PROFILE",
            expanded = openSection == 1,
            onToggle = { openSection = if (openSection == 1) 0 else 1 }
        ) {
            Text(
                text = profile.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = palette.textMain
            )
            Text(
                text = if (profile.id.isNotBlank()) "ID: ${profile.id}" else "ID: Unassigned",
                fontFamily = monoFont(),
                fontSize = 11.sp,
                color = palette.textMuted,
                modifier = Modifier.padding(top = 3.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(palette, "EDIT PROFILE DETAILS", Icons.Filled.Person, onClick = onEditProfile)
        }

        AccordionCard(
            palette = palette,
            title = "2. FONT & SPACING",
            expanded = openSection == 2,
            onToggle = { openSection = if (openSection == 2) 0 else 2 }
        ) {
            FieldLabel(palette, "SELECT LAYOUT DENSITY")
            SegmentedRow(
                palette = palette,
                options = SpacingMode.entries.map { it.key to it.label },
                selectedKey = spacingMode.key,
                onSelect = { onSelectSpacing(SpacingMode.fromKey(it)) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            FieldLabel(palette, "CUSTOM FONT (.TTF / .OTF)")
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.recessed,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ACTIVE FONT",
                        fontFamily = monoFont(),
                        fontSize = 10.5.sp,
                        color = palette.textMuted
                    )
                    Text(
                        text = if (hasCustomFont) "CUSTOM FONT" else "DEFAULT MONO",
                        fontFamily = monoFont(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        color = if (hasCustomFont) palette.success else palette.textMain
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                palette = palette,
                text = "SELECT CUSTOM FONT FILE",
                icon = Icons.Filled.Upload,
                onClick = onPickCustomFont
            )
            if (hasCustomFont) {
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryButton(
                    palette = palette,
                    text = "RESET DEFAULT FONT",
                    icon = Icons.Filled.Close,
                    onClick = onResetCustomFont
                )
            }
        }

        AccordionCard(
            palette = palette,
            title = "3. THEME PRESETS",
            expanded = openSection == 3,
            onToggle = { openSection = if (openSection == 3) 0 else 3 }
        ) {
            FieldLabel(palette, "SELECT COLOR THEME")
            SegmentedRow(
                palette = palette,
                options = AppThemeMode.entries.map { it.key to it.label },
                selectedKey = themeMode.key,
                onSelect = { onSelectTheme(AppThemeMode.fromKey(it)) }
            )
        }

        AccordionCard(
            palette = palette,
            title = "4. DATABASE MANAGEMENT",
            expanded = openSection == 4,
            onToggle = { openSection = if (openSection == 4) 0 else 4 }
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.recessed,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "STORAGE ENGINE",
                        fontFamily = monoFont(),
                        fontSize = 10.5.sp,
                        color = palette.textMuted
                    )
                    Text(
                        text = "LOCAL NATIVE",
                        fontFamily = monoFont(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        color = palette.success
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SecondaryButton(palette, "EXPORT JSON", Icons.Filled.Download, onClick = onExportJson)
                }
                Box(modifier = Modifier.weight(1f)) {
                    SecondaryButton(palette, "IMPORT JSON", Icons.Filled.Upload, onClick = onImportJson)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.dangerBg,
                border = BorderStroke(1.dp, palette.dangerBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clickable(onClick = onPurgeAll)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = palette.danger,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PURGE LOCAL RECORDS",
                        fontFamily = monoFont(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = palette.danger
                    )
                }
            }
        }

        AccordionCard(
            palette = palette,
            title = "5. DUTY ATTENDANCE",
            expanded = openSection == 5,
            onToggle = { openSection = if (openSection == 5) 0 else 5 }
        ) {
            attendanceSection()
        }
    }
}

/* ==========================================================================
   REUSABLE SPATIAL GLASS COMPONENTS
   ========================================================================== */
@Composable
private fun GlassCard(
    palette: GlassPalette,
    density: DensityTokens,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(density.cardPadding)) {
            content()
        }
    }
}

@Composable
private fun CardSectionTitle(palette: GlassPalette, text: String) {
    Text(
        text = text,
        fontFamily = monoFont(),
        fontWeight = FontWeight.Bold,
        fontSize = 10.5.sp,
        letterSpacing = 0.9.sp,
        color = palette.textMuted,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun FieldLabel(palette: GlassPalette, text: String) {
    Text(
        text = text,
        fontFamily = monoFont(),
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.6.sp,
        color = palette.textMuted,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun LabeledInput(
    palette: GlassPalette,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    numeric: Boolean = false
) {
    FieldLabel(palette, label)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.recessed)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 13.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text
            ),
            textStyle = TextStyle(
                color = palette.textMain,
                fontSize = 16.sp,
                fontFamily = if (numeric) monoFont() else bodyFont()
            ),
            cursorBrush = SolidColor(palette.textMain),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TimeField(
    palette: GlassPalette,
    label: String,
    value: String,
    onClick: () -> Unit,
    onClear: () -> Unit
) {
    FieldLabel(palette, label)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.recessed)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value.ifBlank { "--:--" },
                fontFamily = monoFont(),
                fontSize = 16.sp,
                color = if (value.isBlank()) palette.textMuted else palette.textMain
            )
        }
        if (value.isNotBlank()) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Clear time",
                tint = palette.textMuted,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onClear)
            )
        }
    }
}

@Composable
private fun SegmentedRow(
    palette: GlassPalette,
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(palette.recessed)
            .border(1.dp, palette.border, CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (key, label) ->
            val selected = key == selectedKey
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(if (selected) palette.segActiveBg else Color.Transparent)
                    .clickable { onSelect(key) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = monoFont(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (selected) palette.segActiveText else palette.textMuted
                )
            }
        }
    }
}

@Composable
private fun PassengerSubCard(
    palette: GlassPalette,
    density: DensityTokens,
    passenger: Passenger,
    onChange: (Passenger) -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.recessed,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PASSENGER",
                    fontFamily = monoFont(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = palette.textMuted
                )
                Surface(
                    shape = CircleShape,
                    color = palette.dangerBg,
                    border = BorderStroke(1.dp, palette.dangerBorder),
                    modifier = Modifier.clickable(onClick = onRemove)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            tint = palette.danger,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "REMOVE",
                            fontFamily = monoFont(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = palette.danger
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LabeledInput(palette, "FULL NAME", passenger.name, { onChange(passenger.copy(name = it)) })
            Spacer(modifier = Modifier.height(density.fieldGap))
            LabeledInput(palette, "ID NUMBER", passenger.id, { onChange(passenger.copy(id = it)) }, numeric = true)
            Spacer(modifier = Modifier.height(density.fieldGap))
            LabeledInput(palette, "DESTINATION", passenger.dest, { onChange(passenger.copy(dest = it)) })
        }
    }
}

@Composable
private fun AccordionCard(
    palette: GlassPalette,
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = monoFont(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = palette.textMain
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = if (expanded) palette.textMain else palette.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (expanded) {
                HorizontalDivider(color = palette.border, thickness = 1.dp)
                Column(modifier = Modifier.padding(16.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun PrimaryButton(
    palette: GlassPalette,
    text: String,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.ctaBg,
            contentColor = palette.textInverse
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontFamily = monoFont(),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun SecondaryButton(
    palette: GlassPalette,
    text: String,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardElevated,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.success,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontFamily = monoFont(),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = palette.textMain
            )
        }
    }
}

@Composable
private fun DangerButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFDC2626),
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Icon(imageVector = Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontFamily = monoFont(),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MiniIconBtn(
    palette: GlassPalette,
    icon: ImageVector,
    isDanger: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (isDanger) palette.dangerBg else palette.recessed,
        border = BorderStroke(1.dp, if (isDanger) palette.dangerBorder else palette.border),
        modifier = Modifier
            .size(28.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDanger) palette.danger else palette.textMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun BottomDock(
    palette: GlassPalette,
    activeTab: NavTab,
    logsCount: Int,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = palette.dockBg,
        border = BorderStroke(1.dp, palette.rimTop),
        shadowElevation = 14.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val items = listOf(
                Triple(NavTab.NEW, Icons.Filled.Add, 0),
                Triple(NavTab.LOGS, Icons.Filled.Checklist, logsCount),
                Triple(NavTab.CONFIG, Icons.Filled.Tune, 0)
            )
            items.forEach { (tab, icon, badge) ->
                val selected = tab == activeTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(if (selected) palette.segActiveBg else Color.Transparent)
                        .clickable { onSelect(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) palette.segActiveText else palette.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tab.label,
                            fontFamily = monoFont(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = if (selected) palette.segActiveText else palette.textMuted
                        )
                    }
                    if (badge > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 14.dp)
                                .clip(CircleShape)
                                .background(palette.success)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (badge > 99) "99+" else badge.toString(),
                                fontFamily = monoFont(),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                color = Color(0xFF041007)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomSheetDialog(
    palette: GlassPalette,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xA6000000))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                color = palette.modalBg,
                border = BorderStroke(1.dp, palette.rimTop),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(palette.border)
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(palette: GlassPalette, title: String, subtitle: String) {
    Text(
        text = title,
        fontFamily = monoFont(),
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        color = palette.textMain,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        text = subtitle,
        fontSize = 12.sp,
        color = palette.textMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 14.dp)
    )
}
