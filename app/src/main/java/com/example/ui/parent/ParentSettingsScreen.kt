package com.example.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParentSettings
import com.example.data.repository.PinChangeResult
import com.example.ui.components.WellnessSchedule
import com.example.ui.theme.ParentAccent
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.ParentRose

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentSettingsScreen(
    settings: ParentSettings,
    onUpdateSettings: (ParentSettings) -> Unit,
    onChangePin: (String, String, (PinChangeResult) -> Unit) -> Unit,
    onResetScreenTime: () -> Unit,
    onResetAllProgress: () -> Unit,
    onBack: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showResetDataDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Account Settings & Controls", fontWeight = FontWeight.Bold, color = Color.White)
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ParentNavy
                )
            )
        },
        containerColor = Color(0xFFFBFCF8)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Account Profile Header Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDF3EB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = ParentAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = settings.parentName,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = ParentNavy
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFDCF0DF))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "FAMILY PRO",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF235527),
                                                fontSize = 9.sp
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = settings.parentEmail,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF717970))
                                )
                            }
                            TextButton(
                                onClick = { showEditProfileDialog = true },
                                modifier = Modifier.testTag("edit_parent_profile_button")
                            ) {
                                Text("Edit", color = ParentAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 2. Screen Time & Limits Section
            item {
                Text(
                    text = "⏱️ Screen Time & Wellness",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ParentNavy
                    )
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Slider for Daily Limit
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daily Screen Limit",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ParentNavy
                                    )
                                )
                                Text(
                                    text = "${settings.dailyScreenLimitMinutes} mins/day",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = ParentAccent
                                    )
                                )
                            }

                            Slider(
                                value = settings.dailyScreenLimitMinutes.toFloat(),
                                onValueChange = { newLimit ->
                                    val rounded = ((newLimit / 15).toInt() * 15).coerceIn(15, 120)
                                    onUpdateSettings(settings.copy(dailyScreenLimitMinutes = rounded))
                                },
                                valueRange = 15f..120f,
                                steps = 6,
                                colors = SliderDefaults.colors(
                                    thumbColor = ParentAccent,
                                    activeTrackColor = ParentAccent
                                ),
                                modifier = Modifier.testTag("screen_limit_slider")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("15m", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF717970)))
                                Text("45m", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF717970)))
                                Text("90m", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF717970)))
                                Text("120m", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF717970)))
                            }
                        }

                        // Bedtime lock switch with editable start time
                        SettingsToggleRow(
                            icon = Icons.Default.Bedtime,
                            title = "Bedtime Mode (${WellnessSchedule.formatTime(settings.bedtimeHour, settings.bedtimeMinute)} - 7:00 AM)",
                            subtitle = "Shows a friendly rest screen during evening rest hours",
                            checked = settings.bedtimeReminderEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(bedtimeReminderEnabled = it)) }
                        )

                        if (settings.bedtimeReminderEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFEDF3EB))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Starts at",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ParentNavy
                                    )
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val newHour = (settings.bedtimeHour - 1).coerceIn(18, 23)
                                            onUpdateSettings(settings.copy(bedtimeHour = newHour))
                                        },
                                        modifier = Modifier.testTag("bedtime_hour_minus")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Earlier bedtime hour", tint = ParentNavy)
                                    }
                                    Text(
                                        text = WellnessSchedule.formatTime(settings.bedtimeHour, settings.bedtimeMinute),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            color = ParentAccent
                                        ),
                                        modifier = Modifier.testTag("bedtime_start_time_label")
                                    )
                                    IconButton(
                                        onClick = {
                                            val newHour = (settings.bedtimeHour + 1).coerceIn(18, 23)
                                            onUpdateSettings(settings.copy(bedtimeHour = newHour))
                                        },
                                        modifier = Modifier.testTag("bedtime_hour_plus")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Later bedtime hour", tint = ParentNavy)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0 to ":00", 30 to ":30").forEach { (min, label) ->
                                    FilterChip(
                                        selected = settings.bedtimeMinute == min,
                                        onClick = { onUpdateSettings(settings.copy(bedtimeMinute = min)) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFDCF0DF),
                                            selectedLabelColor = ParentNavy
                                        ),
                                        modifier = Modifier.testTag("bedtime_minute_$min")
                                    )
                                }
                            }
                        }

                        // Reset today's screen time button
                        Button(
                            onClick = onResetScreenTime,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEDF3EB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_today_timer_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = ParentNavy, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Today's Screen Time Counter", color = ParentNavy, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 3. Security & Parent Gate
            item {
                Text(
                    text = "🔒 Security & Parental Controls",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ParentNavy
                    )
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Default PIN safety banner
                        if (settings.isDefaultPin) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFFF7ED))
                                    .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                                    .testTag("default_pin_warning_banner"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LockClock,
                                    contentDescription = null,
                                    tint = Color(0xFFC2410C),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Default PIN is active. Set a personal 4-digit PIN to better protect parent controls.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF9A3412),
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }

                        // Change PIN row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPinDialog = true }
                                .padding(vertical = 4.dp)
                                .testTag("change_pin_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEDF3EB)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = ParentAccent, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Parent Access PIN",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = ParentNavy
                                        )
                                    )
                                    Text(
                                        text = "Salted PBKDF2 protected •••• (Tap to change)",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF717970))
                                    )
                                }
                            }
                            Text("Change", color = ParentAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        // PIN Lockout Policy
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Max Failed Attempts Before Lockout",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ParentNavy
                                )
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3, 5, 10).forEach { attempts ->
                                    FilterChip(
                                        selected = settings.pinMaxAttempts == attempts,
                                        onClick = { onUpdateSettings(settings.copy(pinMaxAttempts = attempts)) },
                                        label = { Text("$attempts tries") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFDCF0DF),
                                            selectedLabelColor = ParentNavy
                                        ),
                                        modifier = Modifier.testTag("lockout_attempts_$attempts")
                                    )
                                }
                            }

                            Text(
                                text = "Lockout Cooldown Duration",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ParentNavy
                                )
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(30 to "30s", 60 to "60s", 300 to "5m").forEach { (seconds, label) ->
                                    FilterChip(
                                        selected = settings.pinLockoutSeconds == seconds,
                                        onClick = { onUpdateSettings(settings.copy(pinLockoutSeconds = seconds)) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFDCF0DF),
                                            selectedLabelColor = ParentNavy
                                        ),
                                        modifier = Modifier.testTag("lockout_seconds_$seconds")
                                    )
                                }
                            }
                        }

                        // Sound Effects switch
                        SettingsToggleRow(
                            icon = Icons.Default.VolumeUp,
                            title = "Game Sound Effects",
                            subtitle = "Fun audio cues on correct answers and game milestones",
                            checked = settings.soundEffectsEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(soundEffectsEnabled = it)) }
                        )

                        // Background Music switch
                        SettingsToggleRow(
                            icon = Icons.Default.MusicNote,
                            title = "Playful Background Music",
                            subtitle = "Gentle ambient melodies during game exploration",
                            checked = settings.backgroundMusicEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(backgroundMusicEnabled = it)) }
                        )

                        // Math Gate Verification switch
                        SettingsToggleRow(
                            icon = Icons.Default.School,
                            title = "Grown-up Math Gate",
                            subtitle = "Show a multiplication challenge tab alongside the PIN gate",
                            checked = settings.mathGateEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(mathGateEnabled = it)) }
                        )
                    }
                }
            }

            // 4. Data Management Section
            item {
                Text(
                    text = "⚙️ Data & Reset",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ParentNavy
                    )
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Reset Progress",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ParentRose
                            )
                        )
                        Text(
                            text = "Clear recent activity sessions and restart mastery metrics from scratch.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF717970)),
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                        Button(
                            onClick = { showResetDataDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBECE8)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_all_progress_button")
                        ) {
                            Text("Reset Learning Data", color = ParentRose, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Change PIN Dialog (masked, verifies current PIN, stores salted PBKDF2 hash)
    if (showPinDialog) {
        var currentPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf("") }
        var isSaving by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isSaving) showPinDialog = false },
            title = { Text("Change Parent PIN", fontWeight = FontWeight.Bold, color = ParentNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Confirm your current PIN and choose a new 4-digit PIN. PINs are stored hashed on this device.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF414941))
                    )
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) currentPin = it },
                        label = { Text("Current 4-digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ParentAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("current_pin_input")
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) newPin = it },
                        label = { Text("New 4-digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ParentAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_pin_input")
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) confirmPin = it },
                        label = { Text("Confirm new PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ParentAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_new_pin_input")
                    )
                    if (errorMsg.isNotEmpty()) {
                        Text(errorMsg, color = ParentRose, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSaving,
                    onClick = {
                        when {
                            currentPin.length != 4 -> errorMsg = "Enter your current 4-digit PIN."
                            newPin.length != 4 -> errorMsg = "New PIN must be exactly 4 digits."
                            newPin != confirmPin -> errorMsg = "New PIN entries do not match."
                            else -> {
                                isSaving = true
                                errorMsg = ""
                                onChangePin(currentPin, newPin) { result ->
                                    isSaving = false
                                    when (result) {
                                        is PinChangeResult.Success -> showPinDialog = false
                                        is PinChangeResult.Error -> errorMsg = result.message
                                    }
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ParentAccent),
                    modifier = Modifier.testTag("confirm_pin_change_button")
                ) {
                    Text(if (isSaving) "Saving..." else "Save PIN", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = { showPinDialog = false }
                ) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }

    // Edit Parent Profile Dialog
    if (showEditProfileDialog) {
        var parentNameInput by remember { mutableStateOf(settings.parentName) }
        var parentEmailInput by remember { mutableStateOf(settings.parentEmail) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Parent Account", fontWeight = FontWeight.Bold, color = ParentNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = parentNameInput,
                        onValueChange = { parentNameInput = it },
                        label = { Text("Parent / Guardian Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ParentAccent),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = parentEmailInput,
                        onValueChange = { parentEmailInput = it },
                        label = { Text("Contact Email") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ParentAccent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings(
                            settings.copy(
                                parentName = parentNameInput.trim(),
                                parentEmail = parentEmailInput.trim()
                            )
                        )
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ParentAccent)
                ) {
                    Text("Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }

    // Reset Confirmation Dialog
    if (showResetDataDialog) {
        AlertDialog(
            onDismissRequest = { showResetDataDialog = false },
            title = { Text("Confirm Data Reset?", fontWeight = FontWeight.Bold, color = ParentRose) },
            text = { Text("This will clear learning activity sessions and recalculate subject masteries. Child profiles and current stars will be preserved.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllProgress()
                        showResetDataDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ParentRose)
                ) {
                    Text("Yes, Reset Data", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDataDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEF2FF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ParentAccent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ParentNavy
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ParentAccent
            )
        )
    }
}

