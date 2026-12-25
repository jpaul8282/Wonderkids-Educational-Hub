package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildProfile
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.PlayfulGreen
import com.example.ui.theme.PlayfulOrange
import com.example.ui.theme.StarGold
import java.util.Calendar
import java.util.TimeZone

enum class WellnessLockReason {
    NONE,
    BEDTIME,
    SCREEN_LIMIT
}

object WellnessSchedule {
    const val WAKE_HOUR = 7

    fun isBedtimeNow(
        bedtimeEnabled: Boolean,
        bedtimeHour: Int,
        bedtimeMinute: Int,
        wakeHour: Int = WAKE_HOUR,
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        if (!bedtimeEnabled) return false
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMs }
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val bedtimeStartMinutes = bedtimeHour.coerceIn(0, 23) * 60 + bedtimeMinute.coerceIn(0, 59)
        val wakeMinutes = wakeHour.coerceIn(0, 23) * 60

        return if (bedtimeStartMinutes >= wakeMinutes) {
            currentMinutes >= bedtimeStartMinutes || currentMinutes < wakeMinutes
        } else {
            currentMinutes in bedtimeStartMinutes until wakeMinutes
        }
    }

    fun isScreenLimitReached(
        todayPlayedMinutes: Int,
        dailyLimitMinutes: Int,
        lastPlayedTimestamp: Long,
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        if (dailyLimitMinutes <= 0) return false
        val lastOffset = timeZone.getOffset(lastPlayedTimestamp)
        val nowOffset = timeZone.getOffset(nowMs)
        val lastDay = (lastPlayedTimestamp + lastOffset) / (1000L * 60 * 60 * 24)
        val today = (nowMs + nowOffset) / (1000L * 60 * 60 * 24)
        if (lastPlayedTimestamp > 0L && lastDay < today) {
            return false // New calendar day resets effective usage
        }
        return todayPlayedMinutes >= dailyLimitMinutes
    }

    fun formatTime(hour24: Int, minute: Int): String {
        val safeHour = hour24.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val amPm = if (safeHour < 12) "AM" else "PM"
        val hour12 = when {
            safeHour == 0 -> 12
            safeHour > 12 -> safeHour - 12
            else -> safeHour
        }
        return "$hour12:${safeMinute.toString().padStart(2, '0')} $amPm"
    }
}

@Composable
fun WellnessRestScreen(
    reason: WellnessLockReason,
    child: ChildProfile?,
    bedtimeHour: Int,
    bedtimeMinute: Int,
    dailyLimitMinutes: Int,
    onParentOverrideClick: () -> Unit,
    onOpenParentZoneClick: () -> Unit
) {
    val isBedtime = reason == WellnessLockReason.BEDTIME
    val gradientColors = if (isBedtime) {
        listOf(Color(0xFF1E293B), Color(0xFF312E81), Color(0xFF1E3A5F))
    } else {
        listOf(Color(0xFF0F766E), Color(0xFF0284C7), Color(0xFF1E40AF))
    }

    val childName = child?.name ?: "Explorer"
    val stars = child?.totalStars ?: 0
    val minutesPlayed = child?.todayPlayedMinutes ?: 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
            .padding(24.dp)
            .testTag(if (isBedtime) "bedtime_rest_screen" else "screen_limit_rest_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(
                            if (isBedtime) Color(0xFFEEF2FF) else Color(0xFFE0F2FE)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isBedtime) Icons.Default.Bedtime else Icons.Default.Timer,
                        contentDescription = if (isBedtime) "Bedtime Rest" else "Daily Limit Reached",
                        tint = if (isBedtime) Color(0xFF4338CA) else Color(0xFF0284C7),
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = if (isBedtime) "Sweet Dreams, $childName!" else "Great Learning Today, $childName!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = ParentNavy
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isBedtime) {
                        "WonderKids is tucked in for rest from ${WellnessSchedule.formatTime(bedtimeHour, bedtimeMinute)} until 7:00 AM. Great minds recharge with good sleep!"
                    } else {
                        "You reached your daily learning goal of $dailyLimitMinutes minutes! Give your eyes a break and come back tomorrow for new adventures."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF475569),
                        lineHeight = 22.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SummaryBadgeTile(
                        icon = Icons.Default.Star,
                        iconTint = StarGold,
                        value = "$stars",
                        label = "Total Stars",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryBadgeTile(
                        icon = Icons.Default.Timer,
                        iconTint = if (isBedtime) Color(0xFF4338CA) else PlayfulOrange,
                        value = "${minutesPlayed}m",
                        label = "Learned Today",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onParentOverrideClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBedtime) Color(0xFF4338CA) else PlayfulGreen
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("wellness_parent_override_button")
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBedtime) "Parent Unlock (This Session)" else "Parent Override (+15 mins)",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onOpenParentZoneClick,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("wellness_parent_zone_button")
                ) {
                    Text(
                        text = "Open Parents Zone",
                        color = ParentNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryBadgeTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF8FAFC))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = ParentNavy
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B))
        )
    }
}
