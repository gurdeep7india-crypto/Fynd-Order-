package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.AuditLogEntity
import com.example.data.entity.DailyFyndEntity
import com.example.data.entity.StoreEntity
import com.example.data.repository.FyndRepository
import com.example.util.AchievementStatus
import com.example.util.FyndCalculations
import com.example.util.MetricSummary
import com.example.util.StoreTypeFilter
import com.example.util.TimePeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AuthState(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val role: String = "", // "STORE_USER" or "ADMIN"
    val storeId: String = "",
    val storeName: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class AuthViewModel(private val repository: FyndRepository) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedSampleRecordsIfEmpty()
        }
    }

    fun login(
        userIdInput: String,
        passwordInput: String,
        selectedStoreId: String?,
        isAdminMode: Boolean
    ) {
        val trimmedUserId = userIdInput.trim()
        val trimmedPassword = passwordInput.trim()

        if (!isAdminMode && selectedStoreId.isNullOrBlank()) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                errorMessage = "Please select a store to proceed"
            )
            return
        }

        if (trimmedUserId.isEmpty()) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                errorMessage = "User ID cannot be empty"
            )
            return
        }

        if (trimmedPassword.isEmpty()) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                errorMessage = "Password cannot be empty"
            )
            return
        }

        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
            val result = repository.authenticateUser(
                userId = trimmedUserId,
                storeId = selectedStoreId,
                passwordInput = trimmedPassword,
                isAdminMode = isAdminMode
            )

            result.fold(
                onSuccess = { user ->
                    _authState.value = AuthState(
                        isLoggedIn = true,
                        userId = user.userId,
                        role = user.role,
                        storeId = if (user.role == "ADMIN") "" else (selectedStoreId ?: ""),
                        storeName = if (user.role == "ADMIN") "SANDY SIR CLUSTER" else (selectedStoreId ?: ""),
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Authentication failed"
                    )
                }
            )
        }
    }

    fun logout() {
        _authState.value = AuthState()
    }

    fun clearError() {
        _authState.value = _authState.value.copy(errorMessage = null)
    }
}

data class DailyEntryFormState(
    val date: String = FyndCalculations.getCurrentKolkataDate(),
    val ly: String = "",
    val target: String = "",
    val achievement: String = "",
    val remarks: String = "",
    val isEditMode: Boolean = false,
    val isAlreadySubmitted: Boolean = false,
    val existingRecord: DailyFyndEntity? = null,
    val validationError: String? = null,
    val successMessage: String? = null,
    val isSubmitting: Boolean = false
)

class StoreUserViewModel(
    private val repository: FyndRepository,
    private val storeId: String
) : ViewModel() {

    val activeStores: StateFlow<List<StoreEntity>> = repository.activeStores.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val storeRecords: StateFlow<List<DailyFyndEntity>> = repository.getRecordsForStore(storeId).stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _entryState = MutableStateFlow(DailyEntryFormState())
    val entryState: StateFlow<DailyEntryFormState> = _entryState.asStateFlow()

    private val currentDate = FyndCalculations.getCurrentKolkataDate()

    val ftdSummary: StateFlow<MetricSummary> = storeRecords.map { list ->
        val ftdRecords = list.filter { it.date == currentDate }
        FyndCalculations.calculateSummary(ftdRecords)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MetricSummary(0, 0, 0, 0.0, 0, null, false))

    val wtdSummary: StateFlow<MetricSummary> = storeRecords.map { list ->
        val start = FyndCalculations.getStartDateForPeriod(TimePeriod.WTD, currentDate)
        val wtdRecords = list.filter { it.date >= start && it.date <= currentDate }
        FyndCalculations.calculateSummary(wtdRecords)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MetricSummary(0, 0, 0, 0.0, 0, null, false))

    val mtdSummary: StateFlow<MetricSummary> = storeRecords.map { list ->
        val start = FyndCalculations.getStartDateForPeriod(TimePeriod.MTD, currentDate)
        val mtdRecords = list.filter { it.date >= start && it.date <= currentDate }
        FyndCalculations.calculateSummary(mtdRecords)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MetricSummary(0, 0, 0, 0.0, 0, null, false))

    val ytdSummary: StateFlow<MetricSummary> = storeRecords.map { list ->
        val start = FyndCalculations.getStartDateForPeriod(TimePeriod.YTD, currentDate)
        val ytdRecords = list.filter { it.date >= start && it.date <= currentDate }
        FyndCalculations.calculateSummary(ytdRecords)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MetricSummary(0, 0, 0, 0.0, 0, null, false))

    init {
        checkDateEntry(currentDate)
    }

    fun onDateChanged(newDate: String) {
        _entryState.value = _entryState.value.copy(date = newDate)
        checkDateEntry(newDate)
    }

    fun onLyChanged(newLy: String) {
        _entryState.value = _entryState.value.copy(ly = newLy, validationError = null)
    }

    fun onTargetChanged(newTarget: String) {
        _entryState.value = _entryState.value.copy(target = newTarget, validationError = null)
    }

    fun onAchievementChanged(newAchievement: String) {
        _entryState.value = _entryState.value.copy(achievement = newAchievement, validationError = null)
    }

    fun onRemarksChanged(newRemarks: String) {
        _entryState.value = _entryState.value.copy(remarks = newRemarks)
    }

    fun checkDateEntry(date: String) {
        viewModelScope.launch {
            val record = repository.getRecordForStoreAndDate(storeId, date)
            if (record != null) {
                _entryState.value = _entryState.value.copy(
                    isAlreadySubmitted = true,
                    existingRecord = record,
                    ly = record.ly.toString(),
                    target = record.target.toString(),
                    achievement = record.achievement.toString(),
                    remarks = record.remarks,
                    isEditMode = false
                )
            } else {
                _entryState.value = _entryState.value.copy(
                    isAlreadySubmitted = false,
                    existingRecord = null,
                    ly = "",
                    target = "",
                    achievement = "",
                    remarks = "",
                    isEditMode = false
                )
            }
        }
    }

    fun enableEditMode() {
        _entryState.value = _entryState.value.copy(isEditMode = true)
    }

    fun submitEntry(userId: String) {
        val state = _entryState.value
        val lyInt = state.ly.toIntOrNull()
        val targetInt = state.target.toIntOrNull()
        val achInt = state.achievement.toIntOrNull()

        if (lyInt == null || lyInt < 0) {
            _entryState.value = state.copy(validationError = "Please enter valid LY FYND (whole number >= 0)")
            return
        }
        if (targetInt == null || targetInt < 0) {
            _entryState.value = state.copy(validationError = "Please enter valid Daily FYND Target (whole number >= 0)")
            return
        }
        if (achInt == null || achInt < 0) {
            _entryState.value = state.copy(validationError = "Please enter valid FYND Achievement (whole number >= 0)")
            return
        }

        if (state.date < "2026-08-01") {
            _entryState.value = state.copy(validationError = "Date cannot be before tracking start date (01-Aug-2026)")
            return
        }

        viewModelScope.launch {
            _entryState.value = state.copy(isSubmitting = true, validationError = null)
            val record = DailyFyndEntity(
                recordId = "${storeId}_${state.date}",
                date = state.date,
                storeId = storeId,
                ly = lyInt,
                target = targetInt,
                achievement = achInt,
                remarks = state.remarks,
                createdAt = state.existingRecord?.createdAt ?: System.currentTimeMillis(),
                createdBy = state.existingRecord?.createdBy ?: userId,
                updatedAt = System.currentTimeMillis(),
                updatedBy = userId
            )

            val result = repository.saveDailyFyndRecord(
                record = record,
                user = userId,
                isEdit = state.isAlreadySubmitted || state.isEditMode
            )

            result.fold(
                onSuccess = {
                    _entryState.value = _entryState.value.copy(
                        isSubmitting = false,
                        successMessage = "FYND performance submitted successfully.",
                        isAlreadySubmitted = true,
                        existingRecord = record,
                        isEditMode = false
                    )
                },
                onFailure = { err ->
                    _entryState.value = _entryState.value.copy(
                        isSubmitting = false,
                        validationError = err.message ?: "Failed to save entry"
                    )
                }
            )
        }
    }

    fun resetForm() {
        _entryState.value = DailyEntryFormState(
            date = currentDate
        )
        checkDateEntry(currentDate)
    }

    fun clearMessages() {
        _entryState.value = _entryState.value.copy(successMessage = null, validationError = null)
    }
}

data class AdminDashboardFilter(
    val selectedDate: String = FyndCalculations.getCurrentKolkataDate(),
    val period: TimePeriod = TimePeriod.FTD,
    val customStartDate: String = "2026-08-01",
    val storeType: StoreTypeFilter = StoreTypeFilter.ALL,
    val status: AchievementStatus = AchievementStatus.ALL,
    val selectedStoreId: String? = null,
    val isLflEligibleOnly: Boolean = false,
    val searchQuery: String = ""
)

enum class TableSortOption {
    DEFAULT, HIGHEST_ACHIEVEMENT, LOWEST_ACHIEVEMENT, HIGHEST_ACH_PERCENT, LOWEST_ACH_PERCENT, HIGHEST_LFL, LOWEST_LFL, HIGHEST_GAP, LOWEST_GAP
}

data class StoreRowPerformance(
    val store: StoreEntity,
    val summary: MetricSummary,
    val hasSubmittedToday: Boolean,
    val todayRecord: DailyFyndEntity?,
    val status: AchievementStatus
)

class AdminViewModel(private val repository: FyndRepository) : ViewModel() {

    val allStores: StateFlow<List<StoreEntity>> = repository.allStores.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allRecords: StateFlow<List<DailyFyndEntity>> = repository.allRecords.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.auditLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _filter = MutableStateFlow(AdminDashboardFilter())
    val filter: StateFlow<AdminDashboardFilter> = _filter.asStateFlow()

    private val _sortOption = MutableStateFlow(TableSortOption.DEFAULT)
    val sortOption: StateFlow<TableSortOption> = _sortOption.asStateFlow()

    val clusterSummary: StateFlow<MetricSummary> = combine(
        allRecords, allStores, filter
    ) { records, stores, f ->
        val startDate = FyndCalculations.getStartDateForPeriod(f.period, f.selectedDate, f.customStartDate)
        val periodRecords = records.filter { it.date >= startDate && it.date <= f.selectedDate }
        val storeMap = stores.associateBy { it.storeId }
        
        val filteredByStoreType = if (f.storeType != StoreTypeFilter.ALL) {
            periodRecords.filter { r ->
                val type = storeMap[r.storeId]?.storeType
                when (f.storeType) {
                    StoreTypeFilter.L2L -> type == "L2L"
                    StoreTypeFilter.OVER_1_YEAR -> type == "> 1 Year"
                    StoreTypeFilter.NEW -> type == "New"
                    else -> true
                }
            }
        } else {
            periodRecords
        }

        FyndCalculations.calculateSummary(filteredByStoreType, isLflEligibleOnly = f.isLflEligibleOnly, storeMap = storeMap)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MetricSummary(0, 0, 0, 0.0, 0, null, false))

    val storeRowPerformances: StateFlow<List<StoreRowPerformance>> = combine(
        allStores, allRecords, filter, sortOption
    ) { stores, records, f, sort ->
        val startDate = FyndCalculations.getStartDateForPeriod(f.period, f.selectedDate, f.customStartDate)
        val periodRecords = records.filter { it.date >= startDate && it.date <= f.selectedDate }
        val todayRecordsMap = records.filter { it.date == f.selectedDate }.associateBy { it.storeId }

        val activeList = stores.filter { it.active }

        val rows = activeList.map { store ->
            val storePeriodRecords = periodRecords.filter { it.storeId == store.storeId }
            val summary = FyndCalculations.calculateSummary(storePeriodRecords)
            val todayRecord = todayRecordsMap[store.storeId]
            val hasSubmitted = todayRecord != null
            val status = FyndCalculations.getStatusForAchPercent(summary.achPercent, hasSubmitted)

            StoreRowPerformance(
                store = store,
                summary = summary,
                hasSubmittedToday = hasSubmitted,
                todayRecord = todayRecord,
                status = status
            )
        }

        // Apply filters
        val filteredRows = rows.filter { row ->
            val matchesStoreType = when (f.storeType) {
                StoreTypeFilter.ALL -> true
                StoreTypeFilter.L2L -> row.store.storeType == "L2L"
                StoreTypeFilter.OVER_1_YEAR -> row.store.storeType == "> 1 Year"
                StoreTypeFilter.NEW -> row.store.storeType == "New"
            }

            val matchesStatus = when (f.status) {
                AchievementStatus.ALL -> true
                else -> row.status == f.status
            }

            val matchesSearch = if (f.searchQuery.isNotBlank()) {
                row.store.storeName.contains(f.searchQuery, ignoreCase = true)
            } else true

            matchesStoreType && matchesStatus && matchesSearch
        }

        // Apply Sorting
        when (sort) {
            TableSortOption.HIGHEST_ACHIEVEMENT -> filteredRows.sortedByDescending { it.summary.achievement }
            TableSortOption.LOWEST_ACHIEVEMENT -> filteredRows.sortedBy { it.summary.achievement }
            TableSortOption.HIGHEST_ACH_PERCENT -> filteredRows.sortedByDescending { it.summary.achPercent }
            TableSortOption.LOWEST_ACH_PERCENT -> filteredRows.sortedBy { it.summary.achPercent }
            TableSortOption.HIGHEST_LFL -> filteredRows.sortedByDescending { it.summary.lflPercent ?: -999.0 }
            TableSortOption.LOWEST_LFL -> filteredRows.sortedBy { it.summary.lflPercent ?: 999.0 }
            TableSortOption.HIGHEST_GAP -> filteredRows.sortedByDescending { it.summary.gap }
            TableSortOption.LOWEST_GAP -> filteredRows.sortedBy { it.summary.gap }
            TableSortOption.DEFAULT -> filteredRows.sortedBy { it.store.displayOrder }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingStores: StateFlow<List<StoreEntity>> = combine(
        allStores, allRecords, filter
    ) { stores, records, f ->
        val todaySubmittedStoreIds = records.filter { it.date == f.selectedDate }.map { it.storeId }.toSet()
        stores.filter { it.active && !todaySubmittedStoreIds.contains(it.storeId) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val submittedStoresCount: StateFlow<Pair<Int, Int>> = combine(
        allStores, pendingStores
    ) { stores, pending ->
        val activeCount = stores.count { it.active }
        val submittedCount = activeCount - pending.size
        Pair(submittedCount, activeCount)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(0, 0))

    fun setPeriod(period: TimePeriod) {
        _filter.value = _filter.value.copy(period = period)
    }

    fun setDate(date: String) {
        _filter.value = _filter.value.copy(selectedDate = date)
    }

    fun setStoreType(type: StoreTypeFilter) {
        _filter.value = _filter.value.copy(storeType = type)
    }

    fun setStatusFilter(status: AchievementStatus) {
        _filter.value = _filter.value.copy(status = status)
    }

    fun toggleLflEligibleOnly() {
        _filter.value = _filter.value.copy(isLflEligibleOnly = !_filter.value.isLflEligibleOnly)
    }

    fun setSortOption(sort: TableSortOption) {
        _sortOption.value = sort
    }

    fun setSearchQuery(query: String) {
        _filter.value = _filter.value.copy(searchQuery = query)
    }

    fun resetFilters() {
        _filter.value = AdminDashboardFilter()
        _sortOption.value = TableSortOption.DEFAULT
    }

    fun saveStoreMaster(store: StoreEntity, adminUser: String, isEdit: Boolean) {
        viewModelScope.launch {
            repository.saveStore(store, adminUser, isEdit)
        }
    }

    fun editRecordByAdmin(record: DailyFyndEntity, adminUser: String) {
        viewModelScope.launch {
            repository.saveDailyFyndRecord(record, adminUser, isEdit = true)
        }
    }

    fun deleteRecordByAdmin(recordId: String, adminUser: String, storeId: String, date: String) {
        viewModelScope.launch {
            repository.deleteRecord(recordId, adminUser, storeId, date)
        }
    }

    fun resetStoreUserPassword(userId: String, newPass: String, adminUser: String) {
        viewModelScope.launch {
            repository.resetUserPassword(userId, newPass, adminUser)
        }
    }
}

class ViewModelFactory(private val repository: FyndRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdminViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class StoreUserViewModelFactory(
    private val repository: FyndRepository,
    private val storeId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StoreUserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StoreUserViewModel(repository, storeId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
