package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.model.GameCategory
import com.example.ui.components.BadgeRewardDialog
import com.example.ui.components.DailyMissionRewardDialog
import com.example.ui.components.LearningProgressDashboardScreen
import com.example.ui.components.ModuleCompletionConfettiOverlay
import com.example.ui.components.ParentGateDialog
import com.example.ui.components.WellnessLockReason
import com.example.ui.components.WellnessRestScreen
import com.example.ui.components.WellnessSchedule
import com.example.ui.kids.BadgeShowcaseScreen
import com.example.ui.kids.GameHubScreen
import com.example.ui.kids.KidsChatbotScreen
import kotlinx.coroutines.delay
import com.example.ui.kids.KidsHomeScreen
import com.example.ui.kids.UserProfileScreen
import com.example.ui.kids.games.MathGalaxyScreen
import com.example.ui.kids.games.MemoryMatchScreen
import com.example.ui.kids.games.ScienceTriviaScreen
import com.example.ui.kids.games.ShapeKingdomScreen
import com.example.ui.kids.games.WordExplorerScreen
import com.example.ui.parent.ManageProfilesScreen
import com.example.ui.parent.ParentDashboardScreen
import com.example.ui.parent.ParentSettingsScreen
import com.example.ui.theme.WonderKidsTheme
import com.example.ui.viewmodel.KidsViewModel

object AppRoutes {
    const val KIDS_HOME = "kids_home"
    const val GAME_HUB = "game_hub"
    const val GAME_MATH = "game_math"
    const val GAME_WORD = "game_word"
    const val GAME_MEMORY = "game_memory"
    const val GAME_SCIENCE = "game_science"
    const val GAME_SHAPES = "game_shapes"
    const val BADGES = "badges"
    const val STUDENT_PROFILE = "student_profile"
    const val PARENT_DASHBOARD = "parent_dashboard"
    const val MANAGE_PROFILES = "manage_profiles"
    const val PARENT_SETTINGS = "parent_settings"
    const val LEARNING_PROGRESS = "learning_progress"
    const val AI_CHATBOT = "ai_chatbot"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModel creation
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            WonderKidsApp()
        }
    }
}

private enum class PendingGateAction {
    OPEN_PARENT_ZONE,
    OVERRIDE_BEDTIME,
    EXTEND_SCREEN_TIME
}

@Composable
fun WonderKidsApp(
    viewModel: KidsViewModel = viewModel(factory = KidsViewModel.Factory)
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val allChildren by viewModel.allChildren.collectAsStateWithLifecycle()
    val activeChild by viewModel.activeChild.collectAsStateWithLifecycle()
    val sessions by viewModel.recentSessions.collectAsStateWithLifecycle()
    val subjectMasteryList by viewModel.subjectMasteryList.collectAsStateWithLifecycle()
    val badges by viewModel.badges.collectAsStateWithLifecycle()
    val dailyMissions by viewModel.dailyMissions.collectAsStateWithLifecycle()
    val rewardCelebrationMission by viewModel.rewardCelebrationMission.collectAsStateWithLifecycle()
    val newlyUnlockedBadge by viewModel.newlyUnlockedBadge.collectAsStateWithLifecycle()
    val moduleConfettiMessage by viewModel.moduleConfettiMessage.collectAsStateWithLifecycle()
    val parentSettings by viewModel.parentSettings.collectAsStateWithLifecycle()
    val pendingChatbotPrompt by viewModel.pendingChatbotPrompt.collectAsStateWithLifecycle()
    val bedtimeOverrideActive by viewModel.bedtimeOverrideActive.collectAsStateWithLifecycle()
    val extraMinutesGranted by viewModel.extraMinutesGranted.collectAsStateWithLifecycle()

    var pendingGateAction by remember { mutableStateOf<PendingGateAction?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val isParentRoute = currentRoute == AppRoutes.PARENT_DASHBOARD ||
        currentRoute == AppRoutes.MANAGE_PROFILES ||
        currentRoute == AppRoutes.PARENT_SETTINGS

    val effectiveDailyLimit = parentSettings.dailyScreenLimitMinutes + extraMinutesGranted
    val currentChild = activeChild
    val lockReason = if (isParentRoute) {
        WellnessLockReason.NONE
    } else when {
        !bedtimeOverrideActive && WellnessSchedule.isBedtimeNow(
            bedtimeEnabled = parentSettings.bedtimeReminderEnabled,
            bedtimeHour = parentSettings.bedtimeHour,
            bedtimeMinute = parentSettings.bedtimeMinute,
            nowMs = nowMs
        ) -> WellnessLockReason.BEDTIME
        currentChild != null && WellnessSchedule.isScreenLimitReached(
            todayPlayedMinutes = currentChild.todayPlayedMinutes,
            dailyLimitMinutes = effectiveDailyLimit,
            lastPlayedTimestamp = currentChild.lastPlayedTimestamp,
            nowMs = nowMs
        ) -> WellnessLockReason.SCREEN_LIMIT
        else -> WellnessLockReason.NONE
    }

    val askWonderBuddy: (String) -> Unit = { prompt ->
        viewModel.queueChatbotPrompt(prompt)
        navController.navigate(AppRoutes.AI_CHATBOT)
    }

    WonderKidsTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val showNavigationRail = maxWidth >= 600.dp && !isParentRoute && lockReason == WellnessLockReason.NONE

                Row(modifier = Modifier.fillMaxSize()) {
                    if (showNavigationRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .testTag("tablet_navigation_rail")
                        ) {
                            Spacer(modifier = Modifier.weight(0.5f))
                            NavigationRailItem(
                                selected = currentRoute == AppRoutes.KIDS_HOME,
                                onClick = {
                                    navController.navigate(AppRoutes.KIDS_HOME) {
                                        launchSingleTop = true
                                        popUpTo(AppRoutes.KIDS_HOME) { inclusive = false }
                                    }
                                },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home") },
                                modifier = Modifier.testTag("rail_home")
                            )
                            NavigationRailItem(
                                selected = currentRoute == AppRoutes.GAME_HUB,
                                onClick = {
                                    navController.navigate(AppRoutes.GAME_HUB) { launchSingleTop = true }
                                },
                                icon = { Icon(Icons.Default.SportsEsports, contentDescription = "Games") },
                                label = { Text("Games") },
                                modifier = Modifier.testTag("rail_games")
                            )
                            NavigationRailItem(
                                selected = currentRoute == AppRoutes.LEARNING_PROGRESS,
                                onClick = {
                                    navController.navigate(AppRoutes.LEARNING_PROGRESS) { launchSingleTop = true }
                                },
                                icon = { Icon(Icons.Default.BarChart, contentDescription = "Progress") },
                                label = { Text("Progress") },
                                modifier = Modifier.testTag("rail_progress")
                            )
                            NavigationRailItem(
                                selected = currentRoute == AppRoutes.BADGES,
                                onClick = {
                                    navController.navigate(AppRoutes.BADGES) { launchSingleTop = true }
                                },
                                icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Badges") },
                                label = { Text("Badges") },
                                modifier = Modifier.testTag("rail_badges")
                            )
                            NavigationRailItem(
                                selected = currentRoute == AppRoutes.AI_CHATBOT,
                                onClick = {
                                    navController.navigate(AppRoutes.AI_CHATBOT) { launchSingleTop = true }
                                },
                                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "WonderBuddy AI") },
                                label = { Text("Buddy AI") },
                                modifier = Modifier.testTag("rail_buddy")
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            NavigationRailItem(
                                selected = false,
                                onClick = { pendingGateAction = PendingGateAction.OPEN_PARENT_ZONE },
                                icon = { Icon(Icons.Default.Lock, contentDescription = "Parents Zone") },
                                label = { Text("Parents") },
                                modifier = Modifier.testTag("rail_parents")
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.KIDS_HOME
                        ) {
                // 1. Kids Home Screen (Discovery Hub)
                composable(AppRoutes.KIDS_HOME) {
                    KidsHomeScreen(
                        activeChild = activeChild,
                        allChildren = allChildren,
                        badges = badges,
                        dailyMissions = dailyMissions,
                        onSelectChild = { childId -> viewModel.selectChild(childId) },
                        onNavigateToGame = { route -> navController.navigate(route) },
                        onNavigateToGameHub = { navController.navigate(AppRoutes.GAME_HUB) },
                        onNavigateToBadges = { navController.navigate(AppRoutes.BADGES) },
                        onNavigateToProfile = { navController.navigate(AppRoutes.STUDENT_PROFILE) },
                        onClaimMissionReward = { mission -> viewModel.claimMissionReward(mission) },
                        onOpenParentZone = { pendingGateAction = PendingGateAction.OPEN_PARENT_ZONE },
                        onUpdateAvatar = { childId, avatarId -> viewModel.updateChildAvatar(childId, avatarId) },
                        onNavigateToProgress = { navController.navigate(AppRoutes.LEARNING_PROGRESS) },
                        onNavigateToChatbot = { navController.navigate(AppRoutes.AI_CHATBOT) }
                    )
                }

                // 2. Dedicated Game Hub Screen (Interactive Mini-Games & Skills Lab)
                composable(AppRoutes.GAME_HUB) {
                    GameHubScreen(
                        activeChild = activeChild,
                        allChildren = allChildren,
                        sessions = sessions,
                        subjectMasteryList = subjectMasteryList,
                        badges = badges,
                        dailyMissions = dailyMissions,
                        onBack = { navController.popBackStack() },
                        onNavigateToGame = { route -> navController.navigate(route) },
                        onNavigateToBadges = { navController.navigate(AppRoutes.BADGES) },
                        onOpenParentZone = { pendingGateAction = PendingGateAction.OPEN_PARENT_ZONE },
                        onSelectChild = { childId -> viewModel.selectChild(childId) },
                        onNavigateToChatbot = { navController.navigate(AppRoutes.AI_CHATBOT) },
                        onNavigateToAddProfile = { pendingGateAction = PendingGateAction.OPEN_PARENT_ZONE }
                    )
                }

                // 2. Math Galaxy Game
                composable(AppRoutes.GAME_MATH) {
                    MathGalaxyScreen(
                        child = activeChild,
                        onBack = { navController.popBackStack() },
                        soundEffectsEnabled = parentSettings.soundEffectsEnabled,
                        onAskWonderBuddy = askWonderBuddy,
                        onGameFinished = { category, title, score, total, correct, duration, stars ->
                            viewModel.recordGameSession(category, title, score, total, correct, duration, stars)
                        }
                    )
                }

                // 3. Word Explorer Game
                composable(AppRoutes.GAME_WORD) {
                    WordExplorerScreen(
                        child = activeChild,
                        onBack = { navController.popBackStack() },
                        soundEffectsEnabled = parentSettings.soundEffectsEnabled,
                        onAskWonderBuddy = askWonderBuddy,
                        onGameFinished = { category, title, score, total, correct, duration, stars ->
                            viewModel.recordGameSession(category, title, score, total, correct, duration, stars)
                        }
                    )
                }

                // 4. Memory Match Game
                composable(AppRoutes.GAME_MEMORY) {
                    MemoryMatchScreen(
                        child = activeChild,
                        onBack = { navController.popBackStack() },
                        soundEffectsEnabled = parentSettings.soundEffectsEnabled,
                        onAskWonderBuddy = askWonderBuddy,
                        onGameFinished = { category, title, score, total, correct, duration, stars ->
                            viewModel.recordGameSession(category, title, score, total, correct, duration, stars)
                        }
                    )
                }

                // 5. Science Trivia Game
                composable(AppRoutes.GAME_SCIENCE) {
                    ScienceTriviaScreen(
                        child = activeChild,
                        onBack = { navController.popBackStack() },
                        soundEffectsEnabled = parentSettings.soundEffectsEnabled,
                        onAskWonderBuddy = askWonderBuddy,
                        onGameFinished = { category, title, score, total, correct, duration, stars ->
                            viewModel.recordGameSession(category, title, score, total, correct, duration, stars)
                        }
                    )
                }

                // 6. Shape & Color Game
                composable(AppRoutes.GAME_SHAPES) {
                    ShapeKingdomScreen(
                        child = activeChild,
                        onBack = { navController.popBackStack() },
                        soundEffectsEnabled = parentSettings.soundEffectsEnabled,
                        onAskWonderBuddy = askWonderBuddy,
                        onGameFinished = { category, title, score, total, correct, duration, stars ->
                            viewModel.recordGameSession(category, title, score, total, correct, duration, stars)
                        }
                    )
                }

                // 7. Trophy & Badge Showcase
                composable(AppRoutes.BADGES) {
                    BadgeShowcaseScreen(
                        child = activeChild,
                        badges = badges,
                        onBack = { navController.popBackStack() }
                    )
                }

                // 8. Dedicated Student Profile & Achievement Showcase
                composable(AppRoutes.STUDENT_PROFILE) {
                    UserProfileScreen(
                        child = activeChild,
                        allChildren = allChildren,
                        badges = badges,
                        sessions = sessions,
                        subjectMasteries = subjectMasteryList,
                        onSelectChild = { childId -> viewModel.selectChild(childId) },
                        onNavigateToGame = { route -> navController.navigate(route) },
                        onBack = { navController.popBackStack() },
                        onUpdateAvatar = { childId, avatarId -> viewModel.updateChildAvatar(childId, avatarId) }
                    )
                }

                // 9. Parent Dashboard
                composable(AppRoutes.PARENT_DASHBOARD) {
                    ParentDashboardScreen(
                        activeChild = activeChild,
                        allChildren = allChildren,
                        sessions = sessions,
                        subjectMasteryList = subjectMasteryList,
                        parentSettings = parentSettings,
                        badges = badges,
                        onSelectChild = { childId -> viewModel.selectChild(childId) },
                        onNavigateToProfiles = { navController.navigate(AppRoutes.MANAGE_PROFILES) },
                        onNavigateToSettings = { navController.navigate(AppRoutes.PARENT_SETTINGS) },
                        onExitParentZone = { navController.navigate(AppRoutes.KIDS_HOME) { popUpTo(AppRoutes.KIDS_HOME) { inclusive = true } } },
                        onLaunchSubject = { category ->
                            when (category) {
                                GameCategory.MATH -> navController.navigate(AppRoutes.GAME_MATH)
                                GameCategory.SPELLING -> navController.navigate(AppRoutes.GAME_WORD)
                                GameCategory.MEMORY -> navController.navigate(AppRoutes.GAME_MEMORY)
                                GameCategory.SCIENCE -> navController.navigate(AppRoutes.GAME_SCIENCE)
                                GameCategory.SHAPES -> navController.navigate(AppRoutes.GAME_SHAPES)
                            }
                        }
                    )
                }

                // 9. Manage Child Profiles
                composable(AppRoutes.MANAGE_PROFILES) {
                    ManageProfilesScreen(
                        children = allChildren,
                        activeChildId = activeChild?.id ?: 1L,
                        onSelectChild = { childId -> viewModel.selectChild(childId) },
                        onAddChild = { name, age, grade, avatar, goal ->
                            viewModel.addChild(name, age, grade, avatar, goal)
                        },
                        onUpdateChild = { child -> viewModel.updateChild(child) },
                        onDeleteChild = { childId -> viewModel.deleteChild(childId) },
                        onBack = { navController.popBackStack() },
                        onUpdateChildAvatar = { childId, avatarId -> viewModel.updateChildAvatar(childId, avatarId) }
                    )
                }

                // 10. Parent Account Settings & Controls
                composable(AppRoutes.PARENT_SETTINGS) {
                    ParentSettingsScreen(
                        settings = parentSettings,
                        onUpdateSettings = { newSettings -> viewModel.updateParentSettings(newSettings) },
                        onChangePin = { currentPin, newPin, onResult ->
                            viewModel.changeParentPin(currentPin, newPin, onResult)
                        },
                        onResetScreenTime = { viewModel.resetTodayScreenTime() },
                        onResetAllProgress = { viewModel.resetAllProgress() },
                        onBack = { navController.popBackStack() }
                    )
                }

                // 11. Dedicated Learning Progress & Milestone Dashboard
                composable(AppRoutes.LEARNING_PROGRESS) {
                    LearningProgressDashboardScreen(
                        activeChild = activeChild,
                        allChildren = allChildren,
                        sessions = sessions,
                        subjectMasteries = subjectMasteryList,
                        badges = badges,
                        onSelectChild = { childId -> viewModel.selectChild(childId) },
                        onLaunchSubject = { category ->
                            when (category) {
                                GameCategory.MATH -> navController.navigate(AppRoutes.GAME_MATH)
                                GameCategory.SPELLING -> navController.navigate(AppRoutes.GAME_WORD)
                                GameCategory.MEMORY -> navController.navigate(AppRoutes.GAME_MEMORY)
                                GameCategory.SCIENCE -> navController.navigate(AppRoutes.GAME_SCIENCE)
                                GameCategory.SHAPES -> navController.navigate(AppRoutes.GAME_SHAPES)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // 12. Friendly AI Kids Chatbot (WonderBuddy)
                composable(AppRoutes.AI_CHATBOT) {
                    KidsChatbotScreen(
                        activeChild = activeChild,
                        onBack = { navController.popBackStack() },
                        repository = viewModel.kidsRepository,
                        initialPrompt = pendingChatbotPrompt,
                        onInitialPromptConsumed = { viewModel.consumeChatbotPrompt() }
                    )
                }
            }

                        // Module Completion Celebratory Confetti Overlay
                        ModuleCompletionConfettiOverlay(
                            visible = moduleConfettiMessage != null,
                            bannerMessage = moduleConfettiMessage,
                            onFinished = { viewModel.dismissModuleConfetti() }
                        )

                        // Friendly Bedtime & Daily Screen-Time Limit Enforcement Overlay
                        if (lockReason != WellnessLockReason.NONE) {
                            WellnessRestScreen(
                                reason = lockReason,
                                child = activeChild,
                                bedtimeHour = parentSettings.bedtimeHour,
                                bedtimeMinute = parentSettings.bedtimeMinute,
                                dailyLimitMinutes = effectiveDailyLimit,
                                onParentOverrideClick = {
                                    pendingGateAction = if (lockReason == WellnessLockReason.BEDTIME) {
                                        PendingGateAction.OVERRIDE_BEDTIME
                                    } else {
                                        PendingGateAction.EXTEND_SCREEN_TIME
                                    }
                                },
                                onOpenParentZoneClick = {
                                    pendingGateAction = PendingGateAction.OPEN_PARENT_ZONE
                                }
                            )
                        }
                    }
                }
            }

            // Secure Adult Gate Modal
            if (pendingGateAction != null) {
                ParentGateDialog(
                    mathGateEnabled = parentSettings.mathGateEnabled,
                    failedAttempts = parentSettings.failedPinAttempts,
                    maxAttempts = parentSettings.pinMaxAttempts,
                    lockoutUntilEpochMs = parentSettings.pinLockoutUntilEpochMs,
                    onVerifyPin = { enteredPin, onResult ->
                        viewModel.verifyParentPin(enteredPin, onResult)
                    },
                    onFailedMathAttempt = { onResult ->
                        viewModel.recordFailedMathAttempt(onResult)
                    },
                    onMathSuccess = { viewModel.clearLockoutAfterMathSuccess() },
                    onSuccess = {
                        when (pendingGateAction) {
                            PendingGateAction.OVERRIDE_BEDTIME -> viewModel.grantBedtimeOverride()
                            PendingGateAction.EXTEND_SCREEN_TIME -> viewModel.grantExtraScreenTime(15)
                            PendingGateAction.OPEN_PARENT_ZONE -> navController.navigate(AppRoutes.PARENT_DASHBOARD)
                            null -> Unit
                        }
                        pendingGateAction = null
                    },
                    onDismiss = { pendingGateAction = null }
                )
            }

            // Daily Mission Badge Reward Celebration Modal
            rewardCelebrationMission?.let { mission ->
                DailyMissionRewardDialog(
                    mission = mission,
                    onDismiss = { viewModel.dismissRewardCelebration() },
                    onViewBadges = {
                        viewModel.dismissRewardCelebration()
                        navController.navigate(AppRoutes.BADGES)
                    }
                )
            }

            // Learning Module Achievement Badge Unlocked Celebration Modal
            newlyUnlockedBadge?.let { badge ->
                BadgeRewardDialog(
                    badge = badge,
                    onDismiss = { viewModel.dismissBadgeCelebration() },
                    onViewProfile = {
                        viewModel.dismissBadgeCelebration()
                        navController.navigate(AppRoutes.STUDENT_PROFILE)
                    }
                )
            }
        }
    }
}
