package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.KidsDao
import com.example.data.model.Badge
import com.example.data.model.ChildProfile
import com.example.data.model.DailyMission
import com.example.data.model.GameCategory
import com.example.data.model.GameSession
import com.example.data.model.ParentSettings
import com.example.data.model.StoredChatMessage
import com.example.data.model.SubjectMastery
import com.example.security.PinHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar
import java.util.TimeZone

sealed interface PinVerificationResult {
    data object Success : PinVerificationResult
    data class Invalid(val remainingAttempts: Int) : PinVerificationResult
    data class LockedOut(val remainingMs: Long) : PinVerificationResult
}

sealed interface PinChangeResult {
    data object Success : PinChangeResult
    data class Error(val message: String) : PinChangeResult
}

class KidsRepository(private val dao: KidsDao) {

    val allChildren: Flow<List<ChildProfile>> = dao.getAllChildren()
    val activeChild: Flow<ChildProfile?> = dao.getActiveChild()
    val allRecentSessions: Flow<List<GameSession>> = dao.getAllRecentSessions()
    val parentSettings: Flow<ParentSettings?> = dao.getParentSettings()

    fun getTodayEpochDay(
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val offset = timeZone.getOffset(nowMs)
        return (nowMs + offset) / (1000L * 60 * 60 * 24)
    }

    fun computeUpdatedStreak(
        previousStreak: Int,
        lastPlayedTimestamp: Long,
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        if (lastPlayedTimestamp <= 0L) return 1
        val lastDay = getTodayEpochDay(lastPlayedTimestamp, timeZone)
        val today = getTodayEpochDay(nowMs, timeZone)
        val dayDiff = today - lastDay
        return when {
            dayDiff <= 0L -> previousStreak.coerceAtLeast(1)
            dayDiff == 1L -> previousStreak.coerceAtLeast(1) + 1
            else -> 1
        }
    }

    fun getChatMessagesForChild(childId: Long): Flow<List<StoredChatMessage>> =
        dao.getChatMessagesForChild(childId)

    suspend fun getChatMessagesForChildDirect(childId: Long): List<StoredChatMessage> =
        dao.getChatMessagesForChildDirect(childId)

    suspend fun saveChatMessage(message: StoredChatMessage): Long =
        dao.insertChatMessage(message)

    suspend fun clearChatMessagesForChild(childId: Long) {
        dao.clearChatMessagesForChild(childId)
    }

    fun getSessionsForChild(childId: Long): Flow<List<GameSession>> =
        dao.getSessionsForChild(childId)

    fun getBadgesForChild(childId: Long): Flow<List<Badge>> =
        dao.getBadgesForChild(childId)

    fun getDailyMissionsForChild(childId: Long): Flow<List<DailyMission>> {
        return dao.getDailyMissionsForChild(childId, getTodayEpochDay())
    }

    suspend fun ensureDailyMissions(childId: Long) {
        AppDatabase.seedDailyMissionsForChild(dao, childId, getTodayEpochDay())
    }

    suspend fun setActiveChild(childId: Long) {
        dao.clearActiveChildren()
        dao.setActiveChild(childId)
        ensureDailyMissions(childId)
    }

    suspend fun addChild(child: ChildProfile): Long {
        val newId = dao.insertChild(child)
        // Seed badges for the new child
        AppDatabase.seedBadgesForChild(dao, newId)
        // Seed daily missions for the new child
        AppDatabase.seedDailyMissionsForChild(dao, newId, getTodayEpochDay())
        return newId
    }

    suspend fun updateChild(child: ChildProfile) {
        dao.updateChild(child)
    }

    suspend fun deleteChild(childId: Long) {
        dao.deleteChild(childId)
        val children = dao.getAllChildren().firstOrNull() ?: emptyList()
        if (children.isNotEmpty() && children.none { it.isCurrentActive }) {
            dao.setActiveChild(children.first().id)
        }
    }

    suspend fun saveParentSettings(settings: ParentSettings) {
        val current = dao.getParentSettingsDirect()
        val sanitizedPin = when {
            settings.pinCode.isEmpty() && current != null -> current.pinCode
            settings.pinCode.isEmpty() -> PinHasher.hashPin("1234")
            PinHasher.isHashed(settings.pinCode) -> settings.pinCode
            else -> PinHasher.hashPin(settings.pinCode)
        }
        dao.saveParentSettings(settings.copy(pinCode = sanitizedPin))
    }

    /**
     * Automatically upgrades any legacy plaintext PIN in Room to a salted PBKDF2 hash.
     */
    suspend fun ensureParentPinHashed() {
        val current = dao.getParentSettingsDirect() ?: return
        if (current.pinCode.isEmpty()) {
            dao.updateParentPin(
                pinHash = PinHasher.hashPin("1234"),
                isDefaultPin = true
            )
        } else if (!PinHasher.isHashed(current.pinCode)) {
            val wasDefault = current.pinCode == "1234"
            dao.updateParentPin(
                pinHash = PinHasher.hashPin(current.pinCode),
                isDefaultPin = wasDefault
            )
        }
    }

    suspend fun verifyParentPin(
        candidatePin: String,
        nowMs: Long = System.currentTimeMillis()
    ): PinVerificationResult {
        ensureParentPinHashed()
        val current = dao.getParentSettingsDirect() ?: return PinVerificationResult.Invalid(4)

        if (current.pinLockoutUntilEpochMs > nowMs) {
            return PinVerificationResult.LockedOut(current.pinLockoutUntilEpochMs - nowMs)
        }

        if (PinHasher.verifyPin(candidatePin, current.pinCode)) {
            if (current.failedPinAttempts > 0 || current.pinLockoutUntilEpochMs > 0L) {
                dao.updateParentPinLockout(attempts = 0, lockoutUntilEpochMs = 0L)
            }
            return PinVerificationResult.Success
        }

        val maxAttempts = current.pinMaxAttempts.coerceIn(3, 10)
        val lockoutSeconds = current.pinLockoutSeconds.coerceIn(15, 600)
        val newAttempts = current.failedPinAttempts + 1

        return if (newAttempts >= maxAttempts) {
            val lockoutMs = lockoutSeconds * 1000L
            dao.updateParentPinLockout(
                attempts = newAttempts,
                lockoutUntilEpochMs = nowMs + lockoutMs
            )
            PinVerificationResult.LockedOut(lockoutMs)
        } else {
            dao.updateParentPinLockout(
                attempts = newAttempts,
                lockoutUntilEpochMs = 0L
            )
            PinVerificationResult.Invalid(remainingAttempts = maxAttempts - newAttempts)
        }
    }

    suspend fun recordFailedMathGateAttempt(
        nowMs: Long = System.currentTimeMillis()
    ): PinVerificationResult {
        val current = dao.getParentSettingsDirect() ?: return PinVerificationResult.Invalid(4)
        if (current.pinLockoutUntilEpochMs > nowMs) {
            return PinVerificationResult.LockedOut(current.pinLockoutUntilEpochMs - nowMs)
        }
        val maxAttempts = current.pinMaxAttempts.coerceIn(3, 10)
        val lockoutSeconds = current.pinLockoutSeconds.coerceIn(15, 600)
        val newAttempts = current.failedPinAttempts + 1
        return if (newAttempts >= maxAttempts) {
            val lockoutMs = lockoutSeconds * 1000L
            dao.updateParentPinLockout(newAttempts, nowMs + lockoutMs)
            PinVerificationResult.LockedOut(lockoutMs)
        } else {
            dao.updateParentPinLockout(newAttempts, 0L)
            PinVerificationResult.Invalid(maxAttempts - newAttempts)
        }
    }

    suspend fun clearParentPinLockoutOnSuccess() {
        dao.updateParentPinLockout(attempts = 0, lockoutUntilEpochMs = 0L)
    }

    suspend fun changeParentPin(currentPin: String, newPin: String): PinChangeResult {
        ensureParentPinHashed()
        val settings = dao.getParentSettingsDirect()
            ?: return PinChangeResult.Error("Parent settings not initialized yet.")
        if (!PinHasher.verifyPin(currentPin, settings.pinCode)) {
            return PinChangeResult.Error("Current PIN is incorrect.")
        }
        if (!PinHasher.isValidPinFormat(newPin)) {
            return PinChangeResult.Error("New PIN must be exactly 4 digits.")
        }
        if (currentPin == newPin) {
            return PinChangeResult.Error("Choose a different PIN from your current one.")
        }
        dao.updateParentPin(
            pinHash = PinHasher.hashPin(newPin),
            isDefaultPin = false
        )
        return PinChangeResult.Success
    }

    suspend fun resetChildSessions(childId: Long) {
        dao.deleteSessionsForChild(childId)
    }

    suspend fun recordGameCompletion(
        childId: Long,
        gameCategory: GameCategory,
        gameTitle: String,
        score: Int,
        totalQuestions: Int,
        correctAnswers: Int,
        durationSeconds: Int,
        starsEarned: Int
    ): List<Badge> {
        val now = System.currentTimeMillis()
        val minutesSpent = maxOf(1, durationSeconds / 60)

        // Insert session record
        dao.insertGameSession(
            GameSession(
                childId = childId,
                gameCategory = gameCategory.name,
                gameTitle = gameTitle,
                score = score,
                totalQuestions = totalQuestions,
                correctAnswers = correctAnswers,
                durationSeconds = durationSeconds,
                starsEarned = starsEarned,
                timestamp = now
            )
        )

        // Increment stars, rollover today's playtime on a new calendar day, and update daily streak
        val existingChild = dao.getChildById(childId)
        val isNewDay = existingChild != null &&
            getTodayEpochDay(existingChild.lastPlayedTimestamp) < getTodayEpochDay(now)
        val baseMinutes = if (isNewDay) 0 else (existingChild?.todayPlayedMinutes ?: 0)
        val newTodayMinutes = baseMinutes + minutesSpent
        val newStreakDays = if (existingChild != null) {
            computeUpdatedStreak(existingChild.currentStreakDays, existingChild.lastPlayedTimestamp, now)
        } else {
            1
        }
        dao.updateChildSessionProgress(
            childId = childId,
            stars = starsEarned,
            newTodayMinutes = newTodayMinutes,
            newStreakDays = newStreakDays,
            timestamp = now
        )

        // Update Daily Missions progress
        val todayEpochDay = getTodayEpochDay()
        ensureDailyMissions(childId)
        val activeMissions = dao.getDailyMissionsDirect(childId, todayEpochDay)
        for (mission in activeMissions) {
            val matchesCategory = mission.category.equals(gameCategory.name, ignoreCase = true) ||
                    mission.category.equals("ALL", ignoreCase = true)
            if (matchesCategory && !mission.isCompleted) {
                val newProgress = (mission.currentProgress + 1).coerceAtMost(mission.targetCount)
                val isNowCompleted = newProgress >= mission.targetCount
                dao.updateMissionProgress(
                    missionId = mission.id,
                    progress = newProgress,
                    isCompleted = isNowCompleted
                )
            }
        }

        // Check if all today's missions are completed
        val updatedMissions = dao.getDailyMissionsDirect(childId, todayEpochDay)
        if (updatedMissions.isNotEmpty() && updatedMissions.all { it.isCompleted }) {
            dao.unlockBadge(childId, "MISSION_CHAMPION", now)
        }

        // Ensure standard badges are present in Room database
        AppDatabase.ensureBadgesForChild(dao, childId)

        val newlyUnlockedBadges = mutableListOf<Badge>()

        suspend fun attemptUnlock(code: String) {
            val badge = dao.getBadgeByCode(childId, code) ?: return
            if (!badge.isUnlocked) {
                val updatedRows = dao.unlockBadgeIfNotUnlocked(childId, code, now)
                if (updatedRows > 0) {
                    if (badge.rewardStars > 0) {
                        dao.incrementChildStarsAndPlaytime(
                            childId = childId,
                            stars = badge.rewardStars,
                            minutesToAdd = 0,
                            timestamp = now
                        )
                    }
                    newlyUnlockedBadges.add(badge.copy(isUnlocked = true, unlockedAtTimestamp = now))
                }
            }
        }

        // 1. General First Game
        attemptUnlock("FIRST_GAME")

        // 2. Specific Learning Module Completion Badges
        when (gameCategory) {
            GameCategory.MATH -> attemptUnlock("MODULE_MATH_GRAD")
            GameCategory.SPELLING -> attemptUnlock("MODULE_WORD_GRAD")
            GameCategory.MEMORY -> attemptUnlock("MODULE_MEMORY_GRAD")
            GameCategory.SCIENCE -> attemptUnlock("MODULE_SCIENCE_GRAD")
            GameCategory.SHAPES -> attemptUnlock("MODULE_SHAPES_GRAD")
        }

        // 3. Score & Accuracy Module Badges
        if (score == 100) {
            attemptUnlock("MODULE_PERFECT_100")
        }
        if (score == 100 && gameCategory == GameCategory.MATH) {
            attemptUnlock("MATH_WIZARD")
        }
        if (gameCategory == GameCategory.SPELLING && correctAnswers >= 4) {
            attemptUnlock("WORD_MASTER")
        }
        if (gameCategory == GameCategory.MEMORY && score == 100) {
            attemptUnlock("MEMORY_GENIUS")
        }
        if (gameCategory == GameCategory.SCIENCE) {
            attemptUnlock("SCIENCE_EXPLORER")
        }
        if (gameCategory == GameCategory.SHAPES && score == 100) {
            attemptUnlock("SHAPE_ARTIST")
        }

        // 4. Module Session Milestones & All-5-Curriculum Conqueror
        val totalSessions = dao.getCompletedSessionCountForChild(childId)
        if (totalSessions >= 5) {
            attemptUnlock("MODULES_COUNT_5")
        }
        if (totalSessions >= 10) {
            attemptUnlock("MODULES_COUNT_10")
        }

        val completedCategories = dao.getDistinctCompletedCategories(childId)
        val requiredCoreCategories = listOf("MATH", "SPELLING", "MEMORY", "SCIENCE", "SHAPES")
        if (completedCategories.containsAll(requiredCoreCategories)) {
            attemptUnlock("MODULE_ALL_FIVE")
        }

        // 5. Star and Streak Milestones
        val child = dao.getChildById(childId)
        if (child != null) {
            if (child.totalStars >= 50) {
                attemptUnlock("STAR_50")
            }
            if (child.totalStars >= 100) {
                attemptUnlock("STAR_100")
            }
            if (child.currentStreakDays >= 3) {
                attemptUnlock("STREAK_3")
            }
            if (child.currentStreakDays >= 7) {
                attemptUnlock("STREAK_7")
            }
        }

        return newlyUnlockedBadges
    }

    suspend fun claimMissionReward(childId: Long, missionId: Long): DailyMission? {
        val now = System.currentTimeMillis()
        val todayEpochDay = getTodayEpochDay()
        val missions = dao.getDailyMissionsDirect(childId, todayEpochDay)
        val mission = missions.find { it.id == missionId } ?: return null

        if (!mission.isRewardClaimed) {
            // Mark claimed
            dao.markMissionRewardClaimed(missionId)

            // Award reward stars
            dao.incrementChildStarsAndPlaytime(
                childId = childId,
                stars = mission.rewardStars,
                minutesToAdd = 0,
                timestamp = now
            )

            // Unlock the corresponding virtual badge
            dao.unlockBadge(childId, mission.rewardBadgeCode, now)

            // Check if all missions are completed, unlock all-star hero
            val refreshed = dao.getDailyMissionsDirect(childId, todayEpochDay)
            if (refreshed.isNotEmpty() && refreshed.all { it.isCompleted }) {
                dao.unlockBadge(childId, "MISSION_CHAMPION", now)
            }

            return mission.copy(isRewardClaimed = true)
        }
        return mission
    }

    suspend fun computeSubjectMastery(childId: Long): List<SubjectMastery> {
        val list = mutableListOf<SubjectMastery>()
        for (cat in GameCategory.values()) {
            val sessions = dao.getSessionsByChildAndCategory(childId, cat.name)
            val totalPlayed = sessions.size
            val totalQuestions = sessions.sumOf { it.totalQuestions }
            val correct = sessions.sumOf { it.correctAnswers }
            val accuracy = if (totalQuestions > 0) (correct * 100) / totalQuestions else 85
            val starsWon = sessions.sumOf { it.starsEarned }
            val level = when {
                totalPlayed >= 5 && accuracy >= 80 -> "Mastery Level 3 ⭐⭐⭐"
                totalPlayed >= 2 && accuracy >= 60 -> "Explorer Level 2 ⭐⭐"
                else -> "Starter Level 1 ⭐"
            }
            list.add(
                SubjectMastery(
                    category = cat,
                    totalPlayed = totalPlayed,
                    accuracyPercentage = accuracy,
                    starsWon = starsWon,
                    recommendedLevel = level
                )
            )
        }
        return list
    }
}
