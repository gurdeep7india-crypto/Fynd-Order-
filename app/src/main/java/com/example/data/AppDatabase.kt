package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.AppSettingsDao
import com.example.data.dao.AuditLogDao
import com.example.data.dao.DailyFyndDao
import com.example.data.dao.StoreDao
import com.example.data.dao.UserAccountDao
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.AuditLogEntity
import com.example.data.entity.DailyFyndEntity
import com.example.data.entity.StoreEntity
import com.example.data.entity.UserAccountEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        StoreEntity::class,
        DailyFyndEntity::class,
        AuditLogEntity::class,
        UserAccountEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun storeDao(): StoreDao
    abstract fun dailyFyndDao(): DailyFyndDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "style_baazar_fynd_db"
                )
                .addCallback(DatabaseCallback())
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database)
                    }
                }
            }
        }

        suspend fun seedDatabase(database: AppDatabase) {
            val storeDao = database.storeDao()
            val userAccountDao = database.userAccountDao()
            val appSettingsDao = database.appSettingsDao()

            val defaultStores = listOf(
                StoreEntity("SB-AMTALA", "SB-AMTALA", "L2L", displayOrder = 1),
                StoreEntity("SB-BARUIPUR (01)", "SB-BARUIPUR (01)", "L2L", displayOrder = 2),
                StoreEntity("SB-GARIAHAT", "SB-GARIAHAT", "L2L", displayOrder = 3),
                StoreEntity("SB-JAMES LONG SARANI", "SB-JAMES LONG SARANI", "L2L", displayOrder = 4),
                StoreEntity("SB-KAKDWIP", "SB-KAKDWIP", "L2L", displayOrder = 5),
                StoreEntity("SB-METIABRUZ", "SB-METIABRUZ", "L2L", displayOrder = 6),
                StoreEntity("SB-METRO EMPORIUM", "SB-METRO EMPORIUM", "L2L", displayOrder = 7),
                StoreEntity("SB-THAKURPUKUR", "SB-THAKURPUKUR", "> 1 Year", displayOrder = 8),
                StoreEntity("SB-BARUIPUR (02)", "SB-BARUIPUR (02)", "> 1 Year", displayOrder = 9),
                StoreEntity("SB-BAGHAJATIN", "SB-BAGHAJATIN", "New", displayOrder = 10),
                StoreEntity("SB-BAKRAHAT", "SB-BAKRAHAT", "New", displayOrder = 11)
            )

            storeDao.insertStores(defaultStores)

            val defaultUsers = listOf(
                UserAccountEntity("Fynd08", "54321", "STORE_USER"),
                UserAccountEntity("Admin", "admin123", "ADMIN")
            )
            userAccountDao.insertUsers(defaultUsers)

            appSettingsDao.insertOrUpdateSettings(
                AppSettingsEntity(
                    id = 1,
                    trackingStartDate = "2026-08-01",
                    weekStart = "MONDAY",
                    timezone = "Asia/Kolkata",
                    historicalEditPolicy = "SAME_DAY_ONLY"
                )
            )
        }
    }
}
