package com.example.ui.parent

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Badge
import com.example.data.model.ChildProfile
import com.example.data.model.GameCategory
import com.example.data.model.GameSession
import com.example.data.model.SubjectMastery
import com.example.ui.theme.ParentAccent
import com.example.ui.theme.ParentEmerald
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.PlayfulGreen
import com.example.ui.theme.PlayfulOrange
import com.example.ui.theme.PlayfulPurple
import com.example.ui.theme.PlayfulSky
import com.example.ui.theme.PrimaryKids
import com.example.ui.theme.StarGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Clean native Jetpack Compose Parent Summary view visualizing:
 * - Subject accuracy & completion bar chart (Canvas)
 * - Areas of interest & time distribution donut chart (Canvas)
 * - Recent achievements & unlocked badges feed
 * - Google Play Store Families & Security compliance card
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentSummarySection(
    activeChild: ChildProfile?,
    sessions: List<GameSession>,
    subjectMasteries: List<SubjectMastery>,
    badges: List<Badge>,
    modifier: Modifier = Modifier
) {
    val childSessions = remember(sessions, activeChild) {
        if (activeChild == null) sessions else sessions.filter { it.childId == activeChild.id }
    }
    val unlockedBadges = remember(badges) {
        badges.filter { it.isUnlocked }.sortedByDescending { it.unlockedAtTimestamp ?: 0L }
    }

    // Compute favorite subject & interest distribution
    val interestBreakdown = remember(childSessions, subjectMasteries) {
        val total = childSessions.size.coerceAtLeast(1)
        GameCategory.values().map { cat ->
            val count = childSessions.count { it.gameCategory.equals(cat.name, ignoreCase = true) }
            val share = if (childSessions.isNotEmpty()) {
                (count.toFloat() / total.toFloat())
            } else {
                0.2f // Balanced baseline before first session
            }
            Triple(cat, count, share)
        }.sortedByDescending { it.second }
    }

    val topInterest = interestBreakdown.firstOrNull()?.first ?: GameCategory.MATH

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("parent_summary_section"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Highlighted Area of Interest & Executive Summary Card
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(topInterest.tagColorHex).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Insights,
                                contentDescription = null,
                                tint = Color(topInterest.tagColorHex),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Student Progress Summary",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = ParentNavy
                                )
                            )
                            Text(
                                text = "Top Interest: ${topInterest.displayName}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color(topInterest.tagColorHex),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFDCF0DF))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${unlockedBadges.size} Badges",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF386B3B)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Subject Accuracy Bar Chart (Clean Data Visualization)
                Text(
                    text = "Subject Mastery & Accuracy Chart",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = ParentNavy
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                SubjectMasteryBarChart(subjectMasteries = subjectMasteries)
            }
        }

        // 2. Areas of Interest Donut Chart Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Areas of Curiosity & Engagement",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = ParentNavy
                    )
                )
                Text(
                    text = "Proportion of learning sessions completed per subject",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Native Compose Donut Chart
                    InterestDonutChart(
                        slices = interestBreakdown.map { (cat, _, share) ->
                            Color(cat.tagColorHex) to share
                        },
                        centerLabel = "${childSessions.size}",
                        centerSubLabel = "Sessions",
                        modifier = Modifier.size(124.dp)
                    )

                    // Legend
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        interestBreakdown.forEach { (cat, count, share) ->
                            val pct = (share * 100).toInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(cat.tagColorHex))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = cat.displayName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = ParentNavy
                                        )
                                    )
                                }
                                Text(
                                    text = "$pct% ($count)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF475569)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Recent Achievements & Unlocked Badges Card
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recent Achievements",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = ParentNavy
                            )
                        )
                    }
                    Text(
                        text = "${unlockedBadges.size}/${badges.size} Earned",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PlayfulGreen,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (unlockedBadges.isEmpty()) {
                    Text(
                        text = "No badges unlocked yet. Complete a learning game to unlock the first achievement!",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        unlockedBadges.take(4).forEach { badge ->
                            val dateStr = badge.unlockedAtTimestamp?.let {
                                SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(it))
                            } ?: "Earned"

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFEF3C7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = badge.iconEmoji, fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = ParentNavy
                                        )
                                    )
                                    Text(
                                        text = badge.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color(0xFF64748B),
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+${badge.rewardStars}⭐",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309)
                                        )
                                    )
                                    Text(
                                        text = dateStr,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFF94A3B8),
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Google Play Store Production Ready & Child Safety Compliance Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(22.dp))
                .testTag("playstore_compliance_card")
        ) {
            Column {
                Image(
                    painter = painterResource(id = R.drawable.img_parent_safety_security),
                    contentDescription = "Family Safety and Security Shield",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Play Store Families & Security Verified",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = ParentNavy
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Zero ads, COPPA-compliant local-first storage, App Check AI attestation, and R8/ProGuard production hardening.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF475569),
                            fontSize = 11.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayStoreSymbolPill(
                            iconRes = R.drawable.ic_playstore_badge,
                            label = "Play Store Ready"
                        )
                        PlayStoreSymbolPill(
                            iconRes = R.drawable.ic_playstore_family,
                            label = "Teacher Approved"
                        )
                        PlayStoreSymbolPill(
                            iconRes = R.drawable.ic_playstore_shield,
                            label = "ProGuard & SSF"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayStoreSymbolPill(
    iconRes: Int,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF1F5F9))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = ParentNavy,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
private fun SubjectMasteryBarChart(
    subjectMasteries: List<SubjectMastery>
) {
    val items = subjectMasteries.ifEmpty {
        GameCategory.values().map {
            SubjectMastery(it, 0, 80, 0, "Starter")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { mastery ->
            val targetFraction = (mastery.accuracyPercentage / 100f).coerceIn(0.05f, 1f)
            val animatedFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                label = "bar_${mastery.category.name}"
            )
            val barColor = Color(mastery.category.tagColorHex)

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = mastery.category.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ParentNavy
                        )
                    )
                    Text(
                        text = "${mastery.accuracyPercentage}% (${mastery.totalPlayed} played)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                ) {
                    drawRoundRect(
                        color = Color(0xFFEDF3EB),
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset.Zero,
                        size = Size(width = size.width * animatedFraction, height = size.height),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun InterestDonutChart(
    slices: List<Pair<Color, Float>>,
    centerLabel: String,
    centerSubLabel: String,
    modifier: Modifier = Modifier
) {
    val sweepProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "donut_anim"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = 18.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            var startAngle = -90f

            slices.forEach { (color, fraction) ->
                val sweep = (fraction * 360f * sweepProgress).coerceAtLeast(2f)
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                startAngle += sweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = ParentNavy
                )
            )
            Text(
                text = centerSubLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF64748B),
                    fontSize = 10.sp
                )
            )
        }
    }
}
