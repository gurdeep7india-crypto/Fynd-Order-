package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val storeId: String,
    val storeName: String,
    val storeType: String, // "L2L", "> 1 Year", "New"
    val active: Boolean = true,
    val effectiveDate: String = "2026-08-01",
    val displayOrder: Int = 0
)

@Entity(tableName = "daily_fynd")
data class DailyFyndEntity(
    @PrimaryKey val recordId: String, // "${storeId}_${date}"
    val date: String, // "YYYY-MM-DD" e.g. "2026-08-01"
    val storeId: String,
    val ly: Int,
    val target: Int,
    val achievement: Int,
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val createdBy: String = "Fynd08",
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedBy: String = "Fynd08"
)

@Entity(tableName = "audit_log")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val auditId: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val user: String,
    val action: String,
    val storeId: String,
    val affectedDate: String,
    val oldValue: String = "",
    val newValue: String = ""
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val password: String,
    val role: String, // "STORE_USER" or "ADMIN"
    val storeId: String? = null,
    val active: Boolean = true
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val trackingStartDate: String = "2026-08-01",
    val weekStart: String = "MONDAY",
    val timezone: String = "Asia/Kolkata",
    val historicalEditPolicy: String = "SAME_DAY_ONLY"
)
