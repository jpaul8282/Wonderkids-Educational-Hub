package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.GameCategory
import com.example.data.model.ParentSettings
import com.example.data.repository.KidsRepository
import com.example.data.repository.PinChangeResult
import com.example.data.repository.PinVerificationResult
import com.example.security.PinHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ParentSecurityAndMigrationTest {

    @Test
    fun `pin hasher uses unique random salts and verifies accurately`() {
        val hash1 = PinHasher.hashPin("4829")
        val hash2 = PinHasher.hashPin("4829")

        assertTrue(PinHasher.isHashed(hash1))
        assertNotEquals("Each hash should use a unique random salt", hash1, hash2)
        assertTrue(PinHasher.verifyPin("4829", hash1))
        assertTrue(PinHasher.verifyPin("4829", hash2))
        assertFalse(PinHasher.verifyPin("1234", hash1))
        assertFalse(PinHasher.verifyPin("", hash1))
        assertTrue(PinHasher.isValidPinFormat("0042"))
        assertFalse(PinHasher.isValidPinFormat("12a4"))
        assertFalse(PinHasher.isValidPinFormat("123"))
    }

    @Test
    fun `legacy plaintext pin auto migrates and lockout prevents bypass`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.kidsDao()
            val repository = KidsRepository(dao)

            // Simulate a legacy v2 row with plaintext PIN "1234"
            dao.saveParentSettings(
                ParentSettings(
                    id = 1,
                    pinCode = "1234",
                    pinMaxAttempts = 3,
                    pinLockoutSeconds = 30,
                    isDefaultPin = true
                )
            )

            repository.ensureParentPinHashed()
            val migrated = dao.getParentSettingsDirect()!!
            assertTrue("Legacy plaintext PIN should be upgraded to PBKDF2 hash", PinHasher.isHashed(migrated.pinCode))

            // Change PIN from default 1234 -> 9876
            val wrongCurrent = repository.changeParentPin("0000", "9876")
            assertTrue(wrongCurrent is PinChangeResult.Error)

            val changed = repository.changeParentPin("1234", "9876")
            assertTrue(changed is PinChangeResult.Success)
            val afterChange = dao.getParentSettingsDirect()!!
            assertFalse("isDefaultPin should clear after changing PIN", afterChange.isDefaultPin)

            // Confirm hardcoded default "1234" is rejected and counts toward lockout
            val baseTime = 1_700_000_000_000L
            val attempt1 = repository.verifyParentPin("1234", nowMs = baseTime)
            assertEquals(PinVerificationResult.Invalid(remainingAttempts = 2), attempt1)

            val attempt2 = repository.verifyParentPin("1111", nowMs = baseTime + 1_000L)
            assertEquals(PinVerificationResult.Invalid(remainingAttempts = 1), attempt2)

            val attempt3 = repository.verifyParentPin("2222", nowMs = baseTime + 2_000L)
            assertTrue("3rd invalid attempt should trigger lockout", attempt3 is PinVerificationResult.LockedOut)

            // Even the valid PIN must be blocked while lockout is active
            val duringLockout = repository.verifyParentPin("9876", nowMs = baseTime + 5_000L)
            assertTrue(duringLockout is PinVerificationResult.LockedOut)

            // After cooldown expires, valid PIN succeeds and resets failure counter
            val afterCooldown = repository.verifyParentPin("9876", nowMs = baseTime + 40_000L)
            assertEquals(PinVerificationResult.Success, afterCooldown)
            assertEquals(0, dao.getParentSettingsDirect()!!.failedPinAttempts)
            assertEquals(0L, dao.getParentSettingsDirect()!!.pinLockoutUntilEpochMs)
        } finally {
            db.close()
        }
    }

    @Test
    fun `explicit migrations 1 to 2 and 2 to 3 preserve existing data`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        // Create a v1 SQLite database manually with badges & parent_settings tables
        val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            rawDb.execSQL(
                """
                CREATE TABLE badges (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    childId INTEGER NOT NULL,
                    badgeCode TEXT NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    iconEmoji TEXT NOT NULL,
                    category TEXT NOT NULL,
                    isUnlocked INTEGER NOT NULL,
                    unlockedAtTimestamp INTEGER
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                INSERT INTO badges (childId, badgeCode, title, description, iconEmoji, category, isUnlocked, unlockedAtTimestamp)
                VALUES (1, 'FIRST_GAME', 'First Steps', 'Played first game', '🚀', 'GENERAL', 1, 123456)
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                CREATE TABLE parent_settings (
                    id INTEGER NOT NULL PRIMARY KEY,
                    parentName TEXT NOT NULL,
                    parentEmail TEXT NOT NULL,
                    pinCode TEXT NOT NULL,
                    dailyScreenLimitMinutes INTEGER NOT NULL,
                    soundEffectsEnabled INTEGER NOT NULL,
                    backgroundMusicEnabled INTEGER NOT NULL,
                    mathGateEnabled INTEGER NOT NULL,
                    bedtimeReminderEnabled INTEGER NOT NULL,
                    bedtimeHour INTEGER NOT NULL,
                    bedtimeMinute INTEGER NOT NULL
                )
                """.trimIndent()
            )
            rawDb.execSQL(
                """
                INSERT INTO parent_settings VALUES (1, 'Alex Parent', 'alex@example.com', '2468', 60, 1, 1, 1, 0, 21, 0)
                """.trimIndent()
            )
        } finally {
            rawDb.close()
        }

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val sqliteDb = helper.writableDatabase
        try {
            AppDatabase.MIGRATION_1_2.migrate(sqliteDb)
            AppDatabase.MIGRATION_2_3.migrate(sqliteDb)

            sqliteDb.query("SELECT badgeCode, rewardStars, moduleName FROM badges WHERE badgeCode = 'FIRST_GAME'").use { cursor ->
                assertTrue("Existing v1 badge must be preserved", cursor.moveToFirst())
                assertEquals("FIRST_GAME", cursor.getString(0))
                assertEquals(10, cursor.getInt(1))
                assertEquals("", cursor.getString(2))
            }

            sqliteDb.query("SELECT parentName, pinCode, failedPinAttempts, pinMaxAttempts, pinLockoutSeconds FROM parent_settings WHERE id = 1").use { cursor ->
                assertTrue("Existing v2 parent_settings row must be preserved", cursor.moveToFirst())
                assertEquals("Alex Parent", cursor.getString(0))
                assertEquals("2468", cursor.getString(1))
                assertEquals(0, cursor.getInt(2))
                assertEquals(5, cursor.getInt(3))
                assertEquals(30, cursor.getInt(4))
            }
        } finally {
            sqliteDb.close()
            helper.close()
            dbFile.delete()
        }
    }

    @Test
    fun `reset child sessions clears only target child session history`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.kidsDao()
            val repo = KidsRepository(dao)
            AppDatabase.populateInitialData(dao)
            val children = repo.allChildren.first()
            val first = children[0]
            val second = children[1]

            repo.recordGameCompletion(first.id, GameCategory.MATH, "Math", 100, 5, 5, 60, 5)
            repo.recordGameCompletion(second.id, GameCategory.SCIENCE, "Sci", 100, 5, 5, 60, 5)

            assertTrue(repo.getSessionsForChild(first.id).first().isNotEmpty())
            assertTrue(repo.getSessionsForChild(second.id).first().isNotEmpty())

            repo.resetChildSessions(first.id)

            assertTrue("Target child sessions should be cleared", repo.getSessionsForChild(first.id).first().isEmpty())
            assertTrue("Other child sessions must remain intact", repo.getSessionsForChild(second.id).first().isNotEmpty())
        } finally {
            db.close()
        }
    }
}
