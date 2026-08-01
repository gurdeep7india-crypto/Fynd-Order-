package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.AuditLogEntity
import com.example.data.entity.DailyFyndEntity
import com.example.data.entity.StoreEntity
import com.example.data.entity.UserAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores ORDER BY displayOrder ASC, storeName ASC")
    fun getAllStores(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM stores WHERE active = 1 ORDER BY displayOrder ASC, storeName ASC")
    fun getActiveStores(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM stores WHERE storeId = :storeId")
    suspend fun getStoreById(storeId: String): StoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: StoreEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(stores: List<StoreEntity>)

    @Update
    suspend fun updateStore(store: StoreEntity)
}

@Dao
interface DailyFyndDao {
    @Query("SELECT * FROM daily_fynd ORDER BY date DESC")
    fun getAllRecords(): Flow<List<DailyFyndEntity>>

    @Query("SELECT * FROM daily_fynd WHERE storeId = :storeId ORDER BY date DESC")
    fun getRecordsByStore(storeId: String): Flow<List<DailyFyndEntity>>

    @Query("SELECT * FROM daily_fynd WHERE date = :date")
    fun getRecordsByDate(date: String): Flow<List<DailyFyndEntity>>

    @Query("SELECT * FROM daily_fynd WHERE storeId = :storeId AND date = :date")
    suspend fun getRecordByStoreAndDate(storeId: String, date: String): DailyFyndEntity?

    @Query("SELECT * FROM daily_fynd WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getRecordsInRange(startDate: String, endDate: String): Flow<List<DailyFyndEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRecord(record: DailyFyndEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateRecord(record: DailyFyndEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<DailyFyndEntity>)

    @Update
    suspend fun updateRecord(record: DailyFyndEntity)

    @Query("DELETE FROM daily_fynd WHERE recordId = :recordId")
    suspend fun deleteRecord(recordId: String)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_log ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)
}

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts")
    fun getAllUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE userId = :userId AND active = 1")
    suspend fun getUserById(userId: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserAccountEntity>)
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: AppSettingsEntity)
}
