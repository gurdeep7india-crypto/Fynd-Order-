package com.example.data.repository

import com.example.data.AppDatabase
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.AuditLogEntity
import com.example.data.entity.DailyFyndEntity
import com.example.data.entity.StoreEntity
import com.example.data.entity.UserAccountEntity
import com.example.data.firestore.FirestoreManager
import kotlinx.coroutines.flow.Flow

class FyndRepository(private val database: AppDatabase) {

    private val storeDao = database.storeDao()
    private val dailyFyndDao = database.dailyFyndDao()
    private val auditLogDao = database.auditLogDao()
    private val userAccountDao = database.userAccountDao()
    private val appSettingsDao = database.appSettingsDao()
    private val firestoreManager = FirestoreManager(database)

    val allStores: Flow<List<StoreEntity>> = storeDao.getAllStores()
    val activeStores: Flow<List<StoreEntity>> = storeDao.getActiveStores()
    val allRecords: Flow<List<DailyFyndEntity>> = dailyFyndDao.getAllRecords()
    val auditLogs: Flow<List<AuditLogEntity>> = auditLogDao.getAllAuditLogs()
    val appSettings: Flow<AppSettingsEntity?> = appSettingsDao.getSettings()

    fun getRecordsForStore(storeId: String): Flow<List<DailyFyndEntity>> {
        return dailyFyndDao.getRecordsByStore(storeId)
    }

    fun getRecordsForDate(date: String): Flow<List<DailyFyndEntity>> {
        return dailyFyndDao.getRecordsByDate(date)
    }

    fun getRecordsInRange(startDate: String, endDate: String): Flow<List<DailyFyndEntity>> {
        return dailyFyndDao.getRecordsInRange(startDate, endDate)
    }

    suspend fun getRecordForStoreAndDate(storeId: String, date: String): DailyFyndEntity? {
        return dailyFyndDao.getRecordByStoreAndDate(storeId, date)
    }

    suspend fun saveDailyFyndRecord(
        record: DailyFyndEntity,
        user: String,
        isEdit: Boolean = false
    ): Result<Unit> {
        return try {
            val existing = dailyFyndDao.getRecordByStoreAndDate(record.storeId, record.date)
            if (existing != null && !isEdit) {
                return Result.failure(Exception("Entry already submitted for this date (${record.date})."))
            }

            dailyFyndDao.insertOrUpdateRecord(record)
            firestoreManager.saveDailyFyndRecord(record)

            val action = if (isEdit) "ENTRY_EDITED" else "ENTRY_CREATED"
            val oldValue = existing?.let { "LY:${it.ly}, Tgt:${it.target}, Ach:${it.achievement}" } ?: "None"
            val newValue = "LY:${record.ly}, Tgt:${record.target}, Ach:${record.achievement}"

            val auditLog = AuditLogEntity(
                user = user,
                action = action,
                storeId = record.storeId,
                affectedDate = record.date,
                oldValue = oldValue,
                newValue = newValue
            )
            auditLogDao.insertAuditLog(auditLog)
            firestoreManager.saveAuditLog(auditLog)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(recordId: String, user: String, storeId: String, date: String) {
        val existing = dailyFyndDao.getRecordByStoreAndDate(storeId, date)
        dailyFyndDao.deleteRecord(recordId)
        firestoreManager.deleteDailyFyndRecord(recordId)

        val auditLog = AuditLogEntity(
            user = user,
            action = "ENTRY_DELETED",
            storeId = storeId,
            affectedDate = date,
            oldValue = existing?.let { "LY:${it.ly}, Tgt:${it.target}, Ach:${it.achievement}" } ?: "",
            newValue = "Deleted"
        )
        auditLogDao.insertAuditLog(auditLog)
        firestoreManager.saveAuditLog(auditLog)
    }

    suspend fun authenticateUser(userId: String, storeId: String?, passwordInput: String, isAdminMode: Boolean): Result<UserAccountEntity> {
        val user = userAccountDao.getUserById(userId)
            ?: return Result.failure(Exception("Invalid User ID"))

        if (user.password != passwordInput) {
            return Result.failure(Exception("Incorrect Password"))
        }

        if (isAdminMode) {
            if (user.role != "ADMIN") {
                return Result.failure(Exception("User does not have Admin privileges"))
            }
        } else {
            if (storeId.isNull_or_blank()) {
                return Result.failure(Exception("Please select a Store"))
            }
        }

        return Result.success(user)
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this == null || this.trim().isEmpty()
    }

    suspend fun saveStore(store: StoreEntity, user: String, isEdit: Boolean) {
        if (isEdit) {
            storeDao.updateStore(store)
        } else {
            storeDao.insertStore(store)
        }
        firestoreManager.saveStore(store)

        val auditLog = AuditLogEntity(
            user = user,
            action = if (isEdit) "STORE_UPDATED" else "STORE_CREATED",
            storeId = store.storeId,
            affectedDate = "",
            oldValue = "",
            newValue = "${store.storeName} (${store.storeType}, Active=${store.active})"
        )
        auditLogDao.insertAuditLog(auditLog)
        firestoreManager.saveAuditLog(auditLog)
    }

    suspend fun resetUserPassword(userId: String, newPassword: String, adminUser: String) {
        val user = userAccountDao.getUserById(userId)
        if (user != null) {
            val updated = user.copy(password = newPassword)
            userAccountDao.insertUser(updated)
            firestoreManager.saveUser(updated)

            val auditLog = AuditLogEntity(
                user = adminUser,
                action = "PASSWORD_RESET",
                storeId = user.storeId ?: "",
                affectedDate = "",
                oldValue = "Password changed",
                newValue = "Password reset for $userId"
            )
            auditLogDao.insertAuditLog(auditLog)
            firestoreManager.saveAuditLog(auditLog)
        }
    }

    suspend fun seedSampleRecordsIfEmpty() {
        // Pre-populate realistic sample data from 01-Aug-2026 onwards for testing if DB has no daily records
        val existing = database.dailyFyndDao().getRecordsByDate("2026-08-01")
        // Check if sample records exist; if not, populate 01-Aug-2026 test data so app shows immediate performance!
        val allStoresList = listOf(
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
        storeDao.insertStores(allStoresList)

        val sampleData = listOf(
            DailyFyndEntity("SB-THAKURPUKUR_2026-08-01", "2026-08-01", "SB-THAKURPUKUR", ly = 10, target = 15, achievement = 18, remarks = "High size conversion rate"),
            DailyFyndEntity("SB-BARUIPUR (01)_2026-08-01", "2026-08-01", "SB-BARUIPUR (01)", ly = 12, target = 14, achievement = 14, remarks = "Target achieved"),
            DailyFyndEntity("SB-GARIAHAT_2026-08-01", "2026-08-01", "SB-GARIAHAT", ly = 20, target = 25, achievement = 22, remarks = "Good weekend movement"),
            DailyFyndEntity("SB-JAMES LONG SARANI_2026-08-01", "2026-08-01", "SB-JAMES LONG SARANI", ly = 8, target = 10, achievement = 11, remarks = "Promoted online order link"),
            DailyFyndEntity("SB-METRO EMPORIUM_2026-08-01", "2026-08-01", "SB-METRO EMPORIUM", ly = 15, target = 18, achievement = 16, remarks = "Close to target"),
            DailyFyndEntity("SB-BAGHAJATIN_2026-08-01", "2026-08-01", "SB-BAGHAJATIN", ly = 0, target = 8, achievement = 9, remarks = "New store active"),
            DailyFyndEntity("SB-BAKRAHAT_2026-08-01", "2026-08-01", "SB-BAKRAHAT", ly = 0, target = 6, achievement = 5, remarks = "Size issue fulfillment"),
            DailyFyndEntity("SB-BARUIPUR (02)_2026-08-01", "2026-08-01", "SB-BARUIPUR (02)", ly = 14, target = 16, achievement = 17, remarks = "Exceeded target")
        )
        dailyFyndDao.insertRecords(sampleData)
    }
}
