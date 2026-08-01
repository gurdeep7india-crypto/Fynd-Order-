package com.example.data.firestore

import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@IgnoreExtraProperties
data class UserDataModel(
    @get:PropertyName("userId") @set:PropertyName("userId") var userId: String = "",
    @get:PropertyName("password") @set:PropertyName("password") var password: String = "",
    @get:PropertyName("role") @set:PropertyName("role") var role: String = "STORE_USER",
    @get:PropertyName("storeId") @set:PropertyName("storeId") var storeId: String = "",
    @get:PropertyName("active") @set:PropertyName("active") var active: Boolean = true
)

@IgnoreExtraProperties
data class StoreDataModel(
    @get:PropertyName("storeId") @set:PropertyName("storeId") var storeId: String = "",
    @get:PropertyName("storeName") @set:PropertyName("storeName") var storeName: String = "",
    @get:PropertyName("storeType") @set:PropertyName("storeType") var storeType: String = "L2L",
    @get:PropertyName("active") @set:PropertyName("active") var active: Boolean = true,
    @get:PropertyName("effectiveDate") @set:PropertyName("effectiveDate") var effectiveDate: String = "2026-08-01",
    @get:PropertyName("displayOrder") @set:PropertyName("displayOrder") var displayOrder: Int = 0
)

@IgnoreExtraProperties
data class DailyFyndDataModel(
    @get:PropertyName("recordId") @set:PropertyName("recordId") var recordId: String = "",
    @get:PropertyName("date") @set:PropertyName("date") var date: String = "",
    @get:PropertyName("storeId") @set:PropertyName("storeId") var storeId: String = "",
    @get:PropertyName("ly") @set:PropertyName("ly") var ly: Int = 0,
    @get:PropertyName("target") @set:PropertyName("target") var target: Int = 0,
    @get:PropertyName("achievement") @set:PropertyName("achievement") var achievement: Int = 0,
    @get:PropertyName("remarks") @set:PropertyName("remarks") var remarks: String = "",
    @get:PropertyName("createdAt") @set:PropertyName("createdAt") var createdAt: Long = System.currentTimeMillis(),
    @get:PropertyName("createdBy") @set:PropertyName("createdBy") var createdBy: String = "",
    @get:PropertyName("updatedAt") @set:PropertyName("updatedAt") var updatedAt: Long = System.currentTimeMillis(),
    @get:PropertyName("updatedBy") @set:PropertyName("updatedBy") var updatedBy: String = ""
)

@IgnoreExtraProperties
data class AuditLogDataModel(
    @get:PropertyName("auditId") @set:PropertyName("auditId") var auditId: Long = 0,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("user") @set:PropertyName("user") var user: String = "",
    @get:PropertyName("action") @set:PropertyName("action") var action: String = "",
    @get:PropertyName("storeId") @set:PropertyName("storeId") var storeId: String = "",
    @get:PropertyName("affectedDate") @set:PropertyName("affectedDate") var affectedDate: String = "",
    @get:PropertyName("oldValue") @set:PropertyName("oldValue") var oldValue: String = "",
    @get:PropertyName("newValue") @set:PropertyName("newValue") var newValue: String = ""
)

@IgnoreExtraProperties
data class AppSettingsDataModel(
    @get:PropertyName("id") @set:PropertyName("id") var id: Int = 1,
    @get:PropertyName("trackingStartDate") @set:PropertyName("trackingStartDate") var trackingStartDate: String = "2026-08-01",
    @get:PropertyName("weekStart") @set:PropertyName("weekStart") var weekStart: String = "MONDAY",
    @get:PropertyName("timezone") @set:PropertyName("timezone") var timezone: String = "Asia/Kolkata",
    @get:PropertyName("historicalEditPolicy") @set:PropertyName("historicalEditPolicy") var historicalEditPolicy: String = "SAME_DAY_ONLY"
)
