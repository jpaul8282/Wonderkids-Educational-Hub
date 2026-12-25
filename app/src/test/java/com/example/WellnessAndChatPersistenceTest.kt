package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.StoredChatMessage
import com.example.data.repository.KidsRepository
import com.example.ui.components.WellnessSchedule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WellnessAndChatPersistenceTest {

    @Test
    fun `bedtime schedule accurately handles evening overnight and daytime windows`() {
        val utc = TimeZone.getTimeZone("UTC")
        fun timeAt(hour: Int, minute: Int): Long = Calendar.getInstance(utc).apply {
            set(2026, Calendar.DECEMBER, 25, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // 20:00 -> 07:00 window
        assertTrue(WellnessSchedule.isBedtimeNow(true, 20, 0, 7, timeAt(20, 0), utc))
        assertTrue(WellnessSchedule.isBedtimeNow(true, 20, 0, 7, timeAt(23, 45), utc))
        assertTrue(WellnessSchedule.isBedtimeNow(true, 20, 0, 7, timeAt(6, 59), utc))
        assertFalse(WellnessSchedule.isBedtimeNow(true, 20, 0, 7, timeAt(7, 0), utc))
        assertFalse(WellnessSchedule.isBedtimeNow(true, 20, 0, 7, timeAt(15, 30), utc))
        assertFalse(WellnessSchedule.isBedtimeNow(false, 20, 0, 7, timeAt(22, 0), utc))

        assertEquals("8:00 PM", WellnessSchedule.formatTime(20, 0))
        assertEquals("8:30 PM", WellnessSchedule.formatTime(20, 30))
        assertEquals("7:00 AM", WellnessSchedule.formatTime(7, 0))
        assertEquals("12:00 AM", WellnessSchedule.formatTime(0, 0))
    }

    @Test
    fun `screen time limit respects rollover on a new calendar day`() {
        val utc = TimeZone.getTimeZone("UTC")
        val day1 = Calendar.getInstance(utc).apply {
            set(2026, Calendar.DECEMBER, 24, 18, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val day1Later = day1 + 60 * 60 * 1000L
        val day2Morning = Calendar.getInstance(utc).apply {
            set(2026, Calendar.DECEMBER, 25, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertFalse(WellnessSchedule.isScreenLimitReached(20, 45, day1, day1Later, utc))
        assertTrue(WellnessSchedule.isScreenLimitReached(45, 45, day1, day1Later, utc))
        assertFalse("New calendar day must reset effective screen time limit",
            WellnessSchedule.isScreenLimitReached(45, 45, day1, day2Morning, utc))
    }

    @Test
    fun `daily streak updates across consecutive and missed calendar days`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = KidsRepository(db.kidsDao())
            val utc = TimeZone.getTimeZone("UTC")
            val day1 = Calendar.getInstance(utc).apply { set(2026, Calendar.DECEMBER, 20, 12, 0, 0) }.timeInMillis
            val day1Evening = Calendar.getInstance(utc).apply { set(2026, Calendar.DECEMBER, 20, 21, 0, 0) }.timeInMillis
            val day2 = Calendar.getInstance(utc).apply { set(2026, Calendar.DECEMBER, 21, 8, 0, 0) }.timeInMillis
            val day4 = Calendar.getInstance(utc).apply { set(2026, Calendar.DECEMBER, 23, 8, 0, 0) }.timeInMillis

            assertEquals(3, repo.computeUpdatedStreak(3, day1, day1Evening, utc))
            assertEquals(4, repo.computeUpdatedStreak(3, day1, day2, utc))
            assertEquals(1, repo.computeUpdatedStreak(3, day1, day4, utc))
        } finally {
            db.close()
        }
    }

    @Test
    fun `migration 3 to 4 creates chat_messages and persists messages per child`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_3_4_test_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        rawDb.close()

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val sqliteDb = helper.writableDatabase
        try {
            AppDatabase.MIGRATION_3_4.migrate(sqliteDb)
            sqliteDb.query("PRAGMA table_info(`chat_messages`)").use { cursor ->
                val names = mutableSetOf<String>()
                while (cursor.moveToNext()) {
                    names.add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
                }
                assertTrue(names.containsAll(listOf("id", "childId", "text", "isFromUser", "topicEmoji", "timestamp")))
            }
        } finally {
            sqliteDb.close()
            helper.close()
            dbFile.delete()
        }

        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = KidsRepository(db.kidsDao())
            repo.saveChatMessage(StoredChatMessage(childId = 1, text = "Why is the sky blue?", isFromUser = true))
            repo.saveChatMessage(StoredChatMessage(childId = 2, text = "Help with 6 x 7", isFromUser = true))

            assertEquals(1, repo.getChatMessagesForChildDirect(1).size)
            assertEquals("Why is the sky blue?", repo.getChatMessagesForChild(1).first().first().text)

            repo.clearChatMessagesForChild(1)
            assertTrue(repo.getChatMessagesForChildDirect(1).isEmpty())
            assertEquals("Other child chat history must stay intact", 1, repo.getChatMessagesForChildDirect(2).size)
        } finally {
            db.close()
        }
    }
}
