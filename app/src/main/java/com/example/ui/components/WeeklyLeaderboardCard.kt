package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildProfile
import com.example.data.model.GameSession
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.PlayfulGreen
import com.example.ui.theme.PlayfulPurple
import com.example.ui.theme.PrimaryKids
import com.example.ui.theme.StarGold
import com.example.ui.theme.StreakFire

data class LeaderboardEntry(
    val child: ChildProfile,
    val weeklyStars: Int,
    val weeklySessions: Int,
    val rank: Int
)

/**
 * Weekly Learner Leaderboard component ranking all enrolled learner profiles
 * in the Room database by weekly stars and activity, fostering healthy encouragement.
 */
@Composable
fun WeeklyLeaderboardCard(
    activeChild: ChildProfile?,
    allChildren: List<ChildProfile>,
    sessions: List<GameSession>,
    onSelectChild: (Long) -> Unit,
    onAddFriendOrSibling: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weekCutoffMs = remember { System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L }

    val rankedEntries = remember(allChildren, sessions) {
        val scored = allChildren.map { child ->
            val weeklySessions = sessions.filter {
                it.childId == child.id && it.timestamp >= weekCutoffMs
            }
            val earnedThisWeek = weeklySessions.sumOf { it.starsEarned }
            // Combine recent session stars with cumulative progress for newly seeded learners
            val scoreMetric = earnedThisWeek.coerceAtLeast(child.totalStars)
            Triple(child, scoreMetric, weeklySessions.size)
        }.sortedByDescending { it.second }

        scored.mapIndexed { idx, (child, stars, sessionCount) ->
            LeaderboardEntry(
                child = child,
                weeklyStars = stars,
                weeklySessions = sessionCount,
                rank = idx + 1
            )
        }
    }

    val topStars = rankedEntries.firstOrNull()?.weeklyStars?.coerceAtLeast(1) ?: 1

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFDCE5DB), RoundedCornerShape(22.dp))
            .testTag("weekly_learner_leaderboard")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(StarGold, Color(0xFFF59E0B)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Leaderboard,
                            contentDescription = "Weekly Leaderboard",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Weekly Learner Leaderboard",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = ParentNavy
                            )
                        )
                        Text(
                            text = "Friendly weekly star challenge across learners",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFEF3C7))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "🏆 THIS WEEK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF92400E),
                            fontSize = 10.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (rankedEntries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Play games to appear on the Weekly Leaderboard!",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rankedEntries.forEach { entry ->
                        val isMe = entry.child.id == activeChild?.id
                        val avatar = AvatarHelper.getAvatar(entry.child.avatarId)
                        val medal = when (entry.rank) {
                            1 -> "🥇"
                            2 -> "🥈"
                            3 -> "🥉"
                            else -> "#${entry.rank}"
                        }
                        val progressRatio = (entry.weeklyStars.toFloat() / topStars.toFloat()).coerceIn(0.08f, 1f)

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) Color(0xFFEDF3EB) else Color(0xFFF8FAFC)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isMe) 1.5.dp else 1.dp,
                                    color = if (isMe) PrimaryKids else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectChild(entry.child.id) }
                                .testTag("leaderboard_row_${entry.child.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Rank Medal
                                    Box(
                                        modifier = Modifier.width(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = medal,
                                            fontSize = if (entry.rank <= 3) 20.sp else 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = ParentNavy
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Avatar
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(avatar.bgColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = avatar.emoji, fontSize = 20.sp)
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    // Name & Stats
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = entry.child.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ParentNavy
                                                )
                                            )
                                            if (isMe) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(PrimaryKids)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "YOU",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Black,
                                                            color = Color.White,
                                                            fontSize = 9.sp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${entry.child.gradeLevel} • 🔥 ${entry.child.currentStreakDays}d • ${entry.weeklySessions} games this week",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color(0xFF64748B),
                                                fontSize = 10.sp
                                            )
                                        )
                                    }

                                    // Stars Badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFFBF1DD))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "⭐ ${entry.weeklyStars}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF92400E)
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                LinearProgressIndicator(
                                    progress = { progressRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = when (entry.rank) {
                                        1 -> StarGold
                                        2 -> PrimaryKids
                                        else -> PlayfulPurple
                                    },
                                    trackColor = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Add Sibling / Friend Profile CTA
            OutlinedButton(
                onClick = onAddFriendOrSibling,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leaderboard_add_learner_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = PrimaryKids,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Family Learner to Compare Progress",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryKids
                    )
                )
            }
        }
    }
}
