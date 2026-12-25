package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Badge
import com.example.data.model.ChildProfile
import com.example.data.model.GameCategory
import com.example.data.model.GameSession
import com.example.data.model.SubjectMastery
import com.example.ui.theme.ParentNavy
import com.example.ui.theme.PlayfulGreen
import com.example.ui.theme.PlayfulOrange
import com.example.ui.theme.PlayfulPurple
import com.example.ui.theme.PlayfulSky
import com.example.ui.theme.PrimaryKids
import com.example.ui.theme.StarGold

data class SubjectProgressData(
    val category: GameCategory,
    val title: String,
    val emoji: String,
    val description: String,
    val gradientColors: List<Color>,
    val completionPercentage: Int,
    val sessionsPlayed: Int,
    val targetSessions: Int = 4,
    val accuracy: Int,
    val starsWon: Int,
    val proficiencyLabel: String,
    val achievedMilestones: List<SubjectMilestone>,
    val nextMilestone: SubjectMilestone?
)

data class SubjectMilestone(
    val tier: Int,
    val title: String,
    val iconEmoji: String,
    val requirement: String,
    val isAchieved: Boolean,
    val rewardStars: Int = 15
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningProgressDashboard(
    activeChild: ChildProfile?,
    sessions: List<GameSession>,
    subjectMasteries: List<SubjectMastery>,
    badges: List<Badge>,
    onLaunchSubject: (GameCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategoryFilter by remember { mutableStateOf<GameCategory?>(null) }
    var selectedMilestoneForDialog by remember { mutableStateOf<SubjectMilestone?>(null) }

    val progressDataList = remember(sessions, subjectMasteries, badges, activeChild) {
        calculateSubjectProgress(subjectMasteries, sessions, activeChild?.id)
    }

    val overallCompletion = remember(progressDataList) {
        if (progressDataList.isEmpty()) 0
        else (progressDataList.sumOf { it.completionPercentage } / progressDataList.size)
    }

    val totalMilestonesCount = remember(progressDataList) {
        progressDataList.sumOf { it.achievedMilestones.size + if (it.nextMilestone != null) 1 else 0 }
    }
    val achievedMilestonesCount = remember(progressDataList) {
        progressDataList.sumOf { it.achievedMilestones.count { m -> m.isAchieved } }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("learning_progress_dashboard"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OverallCurriculumCard(
            childName = activeChild?.name ?: "Learner",
            overallPercentage = overallCompletion,
            achievedMilestones = achievedMilestonesCount,
            totalMilestones = totalMilestonesCount,
            totalStars = activeChild?.totalStars ?: 0
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFFF1F5F9),
            contentColor = ParentNavy,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Subject Progress", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                },
                modifier = Modifier.testTag("tab_subject_progress")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Milestones & Badges", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                },
                modifier = Modifier.testTag("tab_milestones_badges")
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryFilter == null,
                    onClick = { selectedCategoryFilter = null },
                    label = { Text("All Subjects (${progressDataList.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ParentNavy,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_all_subjects")
                )
            }
            items(GameCategory.values()) { category ->
                val isSelected = selectedCategoryFilter == category
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedCategoryFilter = if (isSelected) null else category
                    },
                    label = {
                        Text("${getCategoryEmoji(category)} ${category.displayName}")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(category.tagColorHex),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_subject_${category.name.lowercase()}")
                )
            }
        }

        val filteredList = progressDataList.filter {
            selectedCategoryFilter == null || it.category == selectedCategoryFilter
        }

        if (selectedTab == 0) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                filteredList.forEach { data ->
                    SubjectProgressCard(
                        data = data,
                        onLaunch = { onLaunchSubject(data.category) },
                        onMilestoneClick = { selectedMilestoneForDialog = it }
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                filteredList.forEach { data ->
                    SubjectMilestoneBadgeGroupCard(
                        data = data,
                        onMilestoneClick = { selectedMilestoneForDialog = it }
                    )
                }
            }
        }
    }

    selectedMilestoneForDialog?.let { milestone ->
        MilestoneDetailDialog(
            milestone = milestone,
            onDismiss = { selectedMilestoneForDialog = null }
        )
    }
}

@Composable
private fun OverallCurriculumCard(
    childName: String,
    overallPercentage: Int,
    achievedMilestones: Int,
    totalMilestones: Int,
    totalStars: Int
) {
    val animatedPercent by animateFloatAsState(
        targetValue = overallPercentage / 100f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "overall_progress_anim"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
            .testTag("overall_curriculum_card")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF8FAFC), Color.White)
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(PrimaryKids.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = PrimaryKids,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Learning Completion Rate",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ParentNavy
                            )
                        )
                    }
                    Text(
                        text = "$childName's curriculum journey across 5 subjects",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(PrimaryKids, PlayfulPurple)))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$overallPercentage%",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedPercent.coerceIn(0.02f, 1f))
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PlayfulSky, PrimaryKids, PlayfulPurple, StarGold)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏆", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "$achievedMilestones / $totalMilestones",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = ParentNavy)
                        )
                        Text("Milestones Achieved", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⭐", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "$totalStars",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = ParentNavy)
                        )
                        Text("Learning Stars", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎓", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = when {
                                overallPercentage >= 80 -> "Scholar"
                                overallPercentage >= 50 -> "Explorer"
                                else -> "Starter"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (overallPercentage >= 80) PlayfulGreen else PrimaryKids
                            )
                        )
                        Text("Mastery Level", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectProgressCard(
    data: SubjectProgressData,
    onLaunch: () -> Unit,
    onMilestoneClick: (SubjectMilestone) -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = data.completionPercentage / 100f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "subject_anim_${data.category.name}"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(22.dp))
            .testTag("subject_progress_card_${data.category.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(data.gradientColors.first().copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = data.emoji, fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = data.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ParentNavy
                            )
                        )
                        Text(
                            text = "${data.proficiencyLabel} • ${data.sessionsPlayed}/${data.targetSessions} Sessions",
                            style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF64748B))
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(data.gradientColors))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${data.completionPercentage}%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0.02f, 1f))
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(data.gradientColors))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Milestones:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val allMilestones = data.achievedMilestones + listOfNotNull(data.nextMilestone)
                    allMilestones.forEach { milestone ->
                        MilestoneBadgePill(
                            milestone = milestone,
                            onClick = { onMilestoneClick(milestone) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🎯 ${data.accuracy}% Accuracy",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (data.accuracy >= 80) PlayfulGreen else PlayfulOrange
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "⭐ ${data.starsWon} stars",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF8B6A2B)
                        )
                    )
                }

                Button(
                    onClick = onLaunch,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = data.gradientColors.first()
                    ),
                    modifier = Modifier.testTag("launch_subject_${data.category.name.lowercase()}")
                ) {
                    Text("Practice", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun MilestoneBadgePill(
    milestone: SubjectMilestone,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (milestone.isAchieved) Color(0xFFFEF3C7)
                else Color(0xFFF1F5F9)
            )
            .border(
                width = 1.dp,
                color = if (milestone.isAchieved) StarGold else Color(0xFFCBD5E1),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = milestone.iconEmoji, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${milestone.tier}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (milestone.isAchieved) Color(0xFF92400E) else Color(0xFF64748B),
                    fontSize = 11.sp
                )
            )
            if (milestone.isAchieved) {
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Achieved",
                    tint = PlayfulGreen,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectMilestoneBadgeGroupCard(
    data: SubjectProgressData,
    onMilestoneClick: (SubjectMilestone) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
            .testTag("milestone_card_${data.category.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = data.emoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${data.title} Milestones",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ParentNavy
                        )
                    )
                }

                Text(
                    text = "${data.completionPercentage}% Complete",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = data.gradientColors.first(),
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val allMilestones = data.achievedMilestones + listOfNotNull(data.nextMilestone)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                allMilestones.forEach { milestone ->
                    MilestoneTile(
                        milestone = milestone,
                        onClick = { onMilestoneClick(milestone) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneTile(
    milestone: SubjectMilestone,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (milestone.isAchieved) Color(0xFFFFFBEB) else Color(0xFFF8FAFC))
            .border(
                width = if (milestone.isAchieved) 1.5.dp else 1.dp,
                color = if (milestone.isAchieved) StarGold else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (milestone.isAchieved) Color(0xFFFEF3C7) else Color(0xFFEDF2F7)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = milestone.iconEmoji, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (milestone.isAchieved) ParentNavy else Color(0xFF64748B)
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    if (milestone.isAchieved) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Achieved",
                            tint = PlayfulGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = "${milestone.tier}% Milestone • +${milestone.rewardStars}⭐",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (milestone.isAchieved) Color(0xFFB45309) else Color(0xFF94A3B8),
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun MilestoneDetailDialog(
    milestone: SubjectMilestone,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(if (milestone.isAchieved) Color(0xFFFEF3C7) else Color(0xFFEDF2F7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = milestone.iconEmoji, fontSize = 36.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ParentNavy
                    )
                )

                Text(
                    text = if (milestone.isAchieved) "🎉 Milestone Achieved!" else "🎯 Milestone In Progress",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (milestone.isAchieved) PlayfulGreen else PlayfulOrange,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Requirement:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = milestone.requirement,
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Reward: +${milestone.rewardStars} Stars ⭐",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ParentNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Got It!")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningProgressDashboardScreen(
    activeChild: ChildProfile?,
    allChildren: List<ChildProfile>,
    sessions: List<GameSession>,
    subjectMasteries: List<SubjectMastery>,
    badges: List<Badge>,
    onSelectChild: (Long) -> Unit,
    onLaunchSubject: (GameCategory) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📊", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Learning Progress Dashboard",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("progress_dashboard_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ParentNavy
                )
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                if (allChildren.size > 1) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allChildren) { child ->
                            val isSelected = child.id == activeChild?.id
                            Card(
                                onClick = { onSelectChild(child.id) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) ParentNavy else Color.White
                                ),
                                modifier = Modifier.border(
                                    1.dp,
                                    if (isSelected) ParentNavy else Color(0xFFCBD5E1),
                                    RoundedCornerShape(16.dp)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = child.name,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isSelected) Color.White else ParentNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                LearningProgressDashboard(
                    activeChild = activeChild,
                    sessions = sessions,
                    subjectMasteries = subjectMasteries,
                    badges = badges,
                    onLaunchSubject = onLaunchSubject
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun calculateSubjectProgress(
    masteries: List<SubjectMastery>,
    sessions: List<GameSession>,
    childId: Long?
): List<SubjectProgressData> {
    return GameCategory.values().map { cat ->
        val catSessions = sessions.filter {
            (childId == null || it.childId == childId) &&
                it.gameCategory.equals(cat.name, ignoreCase = true)
        }
        val mastery = masteries.find { it.category == cat }
        val sessionsPlayed = catSessions.size
        val targetSessions = 4

        val totalQ = catSessions.sumOf { it.totalQuestions }
        val correctQ = catSessions.sumOf { it.correctAnswers }
        val accuracy = if (totalQ > 0) ((correctQ * 100) / totalQ) else (mastery?.accuracyPercentage ?: 85)
        val stars = catSessions.sumOf { it.starsEarned }.coerceAtLeast(mastery?.starsWon ?: 0)

        val sessionFactor = (sessionsPlayed.toFloat() / targetSessions.toFloat()).coerceIn(0f, 1f) * 60f
        val accuracyFactor = (accuracy / 100f).coerceIn(0f, 1f) * 40f
        val rawCompletion = (sessionFactor + accuracyFactor).toInt().coerceIn(15, 100)

        val gradient = when (cat) {
            GameCategory.MATH -> listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
            GameCategory.SPELLING -> listOf(Color(0xFF0288D1), Color(0xFF00B0FF))
            GameCategory.MEMORY -> listOf(Color(0xFF00897B), Color(0xFF26A69A))
            GameCategory.SCIENCE -> listOf(Color(0xFF8E24AA), Color(0xFFD81B60))
            GameCategory.SHAPES -> listOf(Color(0xFFFF8F00), Color(0xFFFF5722))
        }

        val emoji = getCategoryEmoji(cat)
        val desc = when (cat) {
            GameCategory.MATH -> "Mental math, counting, & logic"
            GameCategory.SPELLING -> "Phonics, vocabulary, & spelling"
            GameCategory.MEMORY -> "Visual recall & focus puzzles"
            GameCategory.SCIENCE -> "Nature, cosmos, & curiosities"
            GameCategory.SHAPES -> "Color theory & geometry"
        }

        val proficiency = when {
            rawCompletion >= 90 -> "Mastery Level 4"
            rawCompletion >= 65 -> "Scholar Level 3"
            rawCompletion >= 40 -> "Explorer Level 2"
            else -> "Starter Level 1"
        }

        val milestones = listOf(
            SubjectMilestone(
                tier = 25,
                title = "${cat.displayName} Initiate",
                iconEmoji = "🌱",
                requirement = "Complete 1 session in ${cat.displayName}",
                isAchieved = sessionsPlayed >= 1 || rawCompletion >= 25,
                rewardStars = 10
            ),
            SubjectMilestone(
                tier = 50,
                title = "${cat.displayName} Explorer",
                iconEmoji = "⭐",
                requirement = "Complete 2 sessions with 70%+ accuracy",
                isAchieved = (sessionsPlayed >= 2 && accuracy >= 70) || rawCompletion >= 50,
                rewardStars = 15
            ),
            SubjectMilestone(
                tier = 75,
                title = "${cat.displayName} Scholar",
                iconEmoji = "🚀",
                requirement = "Complete 3 sessions with 80%+ accuracy",
                isAchieved = (sessionsPlayed >= 3 && accuracy >= 80) || rawCompletion >= 75,
                rewardStars = 20
            ),
            SubjectMilestone(
                tier = 100,
                title = "${cat.displayName} Grand Master",
                iconEmoji = "👑",
                requirement = "Master all 4 curriculum sessions with high accuracy",
                isAchieved = (sessionsPlayed >= 4 && accuracy >= 85) || rawCompletion >= 95,
                rewardStars = 30
            )
        )

        val achieved = milestones.filter { it.isAchieved }
        val next = milestones.firstOrNull { !it.isAchieved }

        SubjectProgressData(
            category = cat,
            title = cat.displayName,
            emoji = emoji,
            description = desc,
            gradientColors = gradient,
            completionPercentage = rawCompletion,
            sessionsPlayed = sessionsPlayed,
            targetSessions = targetSessions,
            accuracy = accuracy,
            starsWon = stars,
            proficiencyLabel = proficiency,
            achievedMilestones = achieved,
            nextMilestone = next
        )
    }
}

private fun getCategoryEmoji(cat: GameCategory): String {
    return when (cat) {
        GameCategory.MATH -> "🚀"
        GameCategory.SPELLING -> "📚"
        GameCategory.MEMORY -> "🧠"
        GameCategory.SCIENCE -> "🔬"
        GameCategory.SHAPES -> "🎨"
    }
}
