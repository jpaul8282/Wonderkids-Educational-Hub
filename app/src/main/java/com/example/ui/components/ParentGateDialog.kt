package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.PinVerificationResult
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.PlayfulCoral
import com.example.ui.theme.PrimaryKids
import kotlinx.coroutines.delay

@Composable
fun ParentGateDialog(
    mathGateEnabled: Boolean,
    failedAttempts: Int,
    maxAttempts: Int,
    lockoutUntilEpochMs: Long,
    onVerifyPin: (String, (PinVerificationResult) -> Unit) -> Unit,
    onFailedMathAttempt: ((PinVerificationResult) -> Unit) -> Unit,
    onMathSuccess: () -> Unit,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: PIN, 1: Grown-up Math
    var enteredPin by remember { mutableStateOf("") }
    var pinErrorMessage by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }

    // Math challenge
    val num1 = remember { (6..12).random() }
    val num2 = remember { (6..12).random() }
    val expectedAnswer = remember { num1 * num2 }
    var enteredMathAnswer by remember { mutableStateOf("") }
    var mathErrorMessage by remember { mutableStateOf<String?>(null) }

    // Live lockout countdown driven by persisted Room timestamp
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var localLockoutUntilMs by remember(lockoutUntilEpochMs) { mutableLongStateOf(lockoutUntilEpochMs) }
    val remainingLockoutMs = (localLockoutUntilMs - nowMs).coerceAtLeast(0L)
    val isLockedOut = remainingLockoutMs > 0L
    val remainingSeconds = ((remainingLockoutMs + 999L) / 1000L).toInt()

    LaunchedEffect(localLockoutUntilMs) {
        while (System.currentTimeMillis() < localLockoutUntilMs) {
            nowMs = System.currentTimeMillis()
            delay(500L)
        }
        nowMs = System.currentTimeMillis()
    }

    LaunchedEffect(mathGateEnabled) {
        if (!mathGateEnabled && selectedTab == 1) {
            selectedTab = 0
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("parent_gate_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isLockedOut) PlayfulCoral.copy(alpha = 0.14f)
                            else ParentNavy.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isLockedOut) Icons.Default.LockClock else Icons.Default.Lock,
                        contentDescription = "Parent Gate",
                        tint = if (isLockedOut) PlayfulCoral else ParentNavy,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Parents Zone",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = ParentNavy
                        )
                    )
                    Text(
                        text = if (isLockedOut) "Temporarily locked" else "Adult verification required",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (isLockedOut) PlayfulCoral else Color.Gray
                        )
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isLockedOut) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFDECE8))
                            .padding(12.dp)
                            .testTag("parent_gate_lockout_banner"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Too many incorrect attempts.\nTry again in ${remainingSeconds}s.",
                            color = PlayfulCoral,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (mathGateEnabled) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color(0xFFEDF3EB),
                        contentColor = PrimaryKids,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .padding(bottom = 16.dp)
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Pin, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("4-Digit PIN")
                                }
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Math Gate")
                                }
                            }
                        )
                    }
                }

                if (selectedTab == 0) {
                    Text(
                        text = "Enter your 4-digit Parent PIN",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF414941)),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    if (!isLockedOut && failedAttempts > 0) {
                        val remaining = (maxAttempts - failedAttempts).coerceAtLeast(1)
                        Text(
                            text = "$remaining attempt${if (remaining == 1) "" else "s"} remaining before lockout",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PlayfulCoral,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // PIN Dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        if (isVerifying) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = PrimaryKids,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            for (i in 0 until 4) {
                                val filled = i < enteredPin.length
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                pinErrorMessage != null -> PlayfulCoral
                                                filled -> PrimaryKids
                                                else -> Color(0xFFDCE5DB)
                                            }
                                        )
                                )
                            }
                        }
                    }

                    pinErrorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = PlayfulCoral,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .testTag("parent_gate_error")
                        )
                    }

                    // Keypad Grid
                    val keypadEnabled = !isLockedOut && !isVerifying
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .alpha(if (keypadEnabled) 1f else 0.45f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("CLEAR", "0", "DEL")
                        )
                        for (row in rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (key in row) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (key.all { it.isDigit() }) Color(0xFFEDF3EB)
                                                else Color(0xFFDCE5DB)
                                            )
                                            .clickable(enabled = keypadEnabled) {
                                                pinErrorMessage = null
                                                when (key) {
                                                    "CLEAR" -> enteredPin = ""
                                                    "DEL" -> {
                                                        if (enteredPin.isNotEmpty()) {
                                                            enteredPin = enteredPin.dropLast(1)
                                                        }
                                                    }
                                                    else -> {
                                                        if (enteredPin.length < 4) {
                                                            val newPin = enteredPin + key
                                                            enteredPin = newPin
                                                            if (newPin.length == 4) {
                                                                isVerifying = true
                                                                onVerifyPin(newPin) { result ->
                                                                    isVerifying = false
                                                                    when (result) {
                                                                        is PinVerificationResult.Success -> {
                                                                            onSuccess()
                                                                        }
                                                                        is PinVerificationResult.Invalid -> {
                                                                            enteredPin = ""
                                                                            pinErrorMessage = "Incorrect PIN. ${result.remainingAttempts} attempt${if (result.remainingAttempts == 1) "" else "s"} left."
                                                                        }
                                                                        is PinVerificationResult.LockedOut -> {
                                                                            enteredPin = ""
                                                                            localLockoutUntilMs = System.currentTimeMillis() + result.remainingMs
                                                                            nowMs = System.currentTimeMillis()
                                                                            pinErrorMessage = null
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            .testTag("pin_key_$key"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.Default.Backspace,
                                                contentDescription = "Delete",
                                                tint = ParentNavy,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ParentNavy,
                                                    fontSize = if (key == "CLEAR") 12.sp else 18.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Math Challenge View
                    Text(
                        text = "Solve this equation to prove you are a grown-up:",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF414941)),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFEDF3EB))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$num1 × $num2 = ?",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryKids
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Entered: ${enteredMathAnswer.ifEmpty { "..." }}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (mathErrorMessage != null) PlayfulCoral else ParentNavy
                        )
                    )

                    mathErrorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = PlayfulCoral,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    val mathEnabled = !isLockedOut
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .alpha(if (mathEnabled) 1f else 0.45f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("C", "0", "OK")
                        )
                        for (row in rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (key in row) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (key == "OK") PrimaryKids
                                                else if (key.all { it.isDigit() }) Color(0xFFEDF3EB)
                                                else Color(0xFFDCE5DB)
                                            )
                                            .clickable(enabled = mathEnabled) {
                                                mathErrorMessage = null
                                                when (key) {
                                                    "C" -> enteredMathAnswer = ""
                                                    "OK" -> {
                                                        val userAns = enteredMathAnswer.toIntOrNull()
                                                        if (userAns == expectedAnswer) {
                                                            onMathSuccess()
                                                            onSuccess()
                                                        } else {
                                                            enteredMathAnswer = ""
                                                            onFailedMathAttempt { result ->
                                                                when (result) {
                                                                    is PinVerificationResult.Invalid -> {
                                                                        mathErrorMessage = "Incorrect answer. ${result.remainingAttempts} attempt${if (result.remainingAttempts == 1) "" else "s"} left."
                                                                    }
                                                                    is PinVerificationResult.LockedOut -> {
                                                                        localLockoutUntilMs = System.currentTimeMillis() + result.remainingMs
                                                                        nowMs = System.currentTimeMillis()
                                                                        mathErrorMessage = null
                                                                    }
                                                                    is PinVerificationResult.Success -> onSuccess()
                                                                }
                                                            }
                                                        }
                                                    }
                                                    else -> {
                                                        if (enteredMathAnswer.length < 4) {
                                                            enteredMathAnswer += key
                                                        }
                                                    }
                                                }
                                            }
                                            .testTag("math_key_$key"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (key == "OK") Color.White else ParentNavy
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_parent_gate")
            ) {
                Text("Back to Games", color = Color.Gray, fontWeight = FontWeight.SemiBold)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}
