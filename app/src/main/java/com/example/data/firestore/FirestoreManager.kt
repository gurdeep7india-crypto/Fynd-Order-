package com.example.data.firestore

import android.util.Log
import com.example.data.AppDatabase
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.AuditLogEntity
import com.example.data.entity.DailyFyndEntity
import com.example.data.entity.StoreEntity
import com.example.data.entity.UserAccountEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirestoreManager(private val database: AppDatabase) {

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    private val TAG = "FirestoreManager"

    // USERS Collection
    suspend fun saveUser(user: UserAccountEntity) = withContext(Dispatchers.IO) {
        try {
            val userMap = hashMapOf(
                "userId" to user.userId,
                "password" to user.password,
                "role" to user.role,
                "storeId" to (user.storeId ?: ""),
                "active" to user.active
            )
            db.collection(FirestoreCollections.USERS)
                .document(user.userId)
                .set(userMap, SetOptions.merge())
                .await()
            Log.d(TAG, "User saved to Firestore: ${user.userId}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save user to Firestore: ${e.message}")
        }
    }

    // STORES Collection
    suspend fun saveStore(store: StoreEntity) = withContext(Dispatchers.IO) {
        try {
            val storeMap = hashMapOf(
                "storeId" to store.storeId,
                "storeName" to store.storeName,
                "storeType" to store.storeType,
                "active" to store.active,
                "effectiveDate" to store.effectiveDate,
                "displayOrder" to store.displayOrder
            )
            db.collection(FirestoreCollections.STORES)
                .document(store.storeId)
                .set(storeMap, SetOptions.merge())
                .await()
            Log.d(TAG, "Store saved to Firestore: ${store.storeId}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save store to Firestore: ${e.message}")
        }
    }

    // DAILY_FYND Collection
    suspend fun saveDailyFyndRecord(record: DailyFyndEntity) = withContext(Dispatchers.IO) {
        try {
            val recordMap = hashMapOf(
                "recordId" to record.recordId,
                "date" to record.date,
                "storeId" to record.storeId,
                "ly" to record.ly,
                "target" to record.target,
                "achievement" to record.achievement,
                "remarks" to record.remarks,
                "createdAt" to record.createdAt,
                "createdBy" to record.createdBy,
                "updatedAt" to record.updatedAt,
                "updatedBy" to record.updatedBy
            )
            db.collection(FirestoreCollections.DAILY_FYND)
                .document(record.recordId)
                .set(recordMap, SetOptions.merge())
                .await()
            Log.d(TAG, "Daily FYND record saved to Firestore: ${record.recordId}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save Daily FYND record to Firestore: ${e.message}")
        }
    }

    // Delete Daily FYND Record
    suspend fun deleteDailyFyndRecord(recordId: String) = withContext(Dispatchers.IO) {
        try {
            db.collection(FirestoreCollections.DAILY_FYND)
                .document(recordId)
                .delete()
                .await()
            Log.d(TAG, "Daily FYND record deleted from Firestore: $recordId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete Daily FYND record from Firestore: ${e.message}")
        }
    }

    // AUDIT_LOG Collection
    suspend fun saveAuditLog(log: AuditLogEntity) = withContext(Dispatchers.IO) {
        try {
            val logMap = hashMapOf(
                "auditId" to log.auditId,
                "timestamp" to log.timestamp,
                "user" to log.user,
                "action" to log.action,
                "storeId" to log.storeId,
                "affectedDate" to log.affectedDate,
                "oldValue" to log.oldValue,
                "newValue" to log.newValue
            )
            val docId = if (log.auditId > 0) log.auditId.toString() else System.currentTimeMillis().toString()
            db.collection(FirestoreCollections.AUDIT_LOG)
                .document(docId)
                .set(logMap, SetOptions.merge())
                .await()
            Log.d(TAG, "Audit log saved to Firestore: $docId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save audit log to Firestore: ${e.message}")
        }
    }

    // APP_SETTINGS Collection
    suspend fun saveAppSettings(settings: AppSettingsEntity) = withContext(Dispatchers.IO) {
        try {
            val settingsMap = hashMapOf(
                "id" to settings.id,
                "trackingStartDate" to settings.trackingStartDate,
                "weekStart" to settings.weekStart,
                "timezone" to settings.timezone,
                "historicalEditPolicy" to settings.historicalEditPolicy
            )
            db.collection(FirestoreCollections.APP_SETTINGS)
                .document(settings.id.toString())
                .set(settingsMap, SetOptions.merge())
                .await()
            Log.d(TAG, "App settings saved to Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save app settings to Firestore: ${e.message}")
        }
    }

    // Initial sync function to pull from Firestore to Room or seed Firestore if empty
    suspend fun syncAllCollections() = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Initializing Firestore sync for USERS, STORES, DAILY_FYND, AUDIT_LOG, APP_SETTINGS...")
            // Sync logic can fetch documents and update Room DB if present
        } catch (e: Exception) {
            Log.e(TAG, "Firestore sync error: ${e.message}")
        }
    }
}
