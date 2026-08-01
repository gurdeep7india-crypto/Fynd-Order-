package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarViewMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.DailyFyndEntity
import com.example.data.entity.StoreEntity
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.HeaderBanner
import com.example.ui.components.KpiCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TargetVsAchievementChart
import com.example.ui.theme.AmberClose
import com.example.ui.theme.GreenAchieved
import com.example.ui.theme.GreyNotUpdated
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.RedAction
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.StoreRowPerformance
import com.example.ui.viewmodel.TableSortOption
import com.example.util.AchievementStatus
import com.example.util.FyndCalculations
import com.example.util.StoreTypeFilter
import com.example.util.TimePeriod

enum class AdminTab {
    DASHBOARD, MIS, COMPLETENESS, STORES, AUDIT, LOGOUT
}

@Composable
fun AdminContainer(
    adminViewModel: AdminViewModel,
    adminUserId: String,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(AdminTab.DASHBOARD) }
    var drillDownStoreId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Navy900,
                contentColor = Color.White
            ) {
                NavigationBarItem(
                    selected = selectedTab == AdminTab.DASHBOARD && drillDownStoreId == null,
                    onClick = {
                        drillDownStoreId = null
                        selectedTab = AdminTab.DASHBOARD
                    },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard", tint = Color.White) },
                    label = { Text("DASHBOARD", fontSize = 9.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.MIS,
                    onClick = {
                        drillDownStoreId = null
                        selectedTab = AdminTab.MIS
                    },
                    icon = { Icon(Icons.Default.ListAlt, contentDescription = "MIS", tint = Color.White) },
                    label = { Text("MIS REPORT", fontSize = 9.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.COMPLETENESS,
                    onClick = {
                        drillDownStoreId = null
                        selectedTab = AdminTab.COMPLETENESS
                    },
                    icon = { Icon(Icons.Default.CalendarViewMonth, contentDescription = "Completeness", tint = Color.White) },
                    label = { Text("STATUS GRID", fontSize = 9.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.STORES,
                    onClick = {
                        drillDownStoreId = null
                        selectedTab = AdminTab.STORES
                    },
                    icon = { Icon(Icons.Default.Store, contentDescription = "Stores", tint = Color.White) },
                    label = { Text("STORES", fontSize = 9.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.AUDIT,
                    onClick = {
                        drillDownStoreId = null
                        selectedTab = AdminTab.AUDIT
                    },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = "Audit", tint = Color.White) },
                    label = { Text("AUDIT TRAIL", fontSize = 9.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onLogout,
                    icon = { Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color(0xFFEF4444)) },
                    label = { Text("LOGOUT", fontSize = 9.sp, color = Color(0xFFEF4444)) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (drillDownStoreId != null) {
                AdminStoreDetailScreen(
                    adminViewModel = adminViewModel,
                    storeId = drillDownStoreId!!,
                    adminUser = adminUserId,
                    onBack = { drillDownStoreId = null }
                )
            } else {
                when (selectedTab) {
                    AdminTab.DASHBOARD -> AdminDashboardScreen(
                        adminViewModel = adminViewModel,
                        adminUser = adminUserId,
                        onSelectStoreDrillDown = { storeId -> drillDownStoreId = storeId }
                    )
                    AdminTab.MIS -> AdminMISScreen(adminViewModel = adminViewModel)
                    AdminTab.COMPLETENESS -> AdminCompletenessScreen(adminViewModel = adminViewModel)
                    AdminTab.STORES -> AdminStoreMasterScreen(adminViewModel = adminViewModel, adminUser = adminUserId)
                    AdminTab.AUDIT -> AdminAuditLogScreen(adminViewModel = adminViewModel)
                    AdminTab.LOGOUT -> onLogout()
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    adminUser: String,
    onSelectStoreDrillDown: (String) -> Unit
) {
    val clusterSummary by adminViewModel.clusterSummary.collectAsState()
    val storeRows by adminViewModel.storeRowPerformances.collectAsState()
    val pendingStores by adminViewModel.pendingStores.collectAsState()
    val submittedCountPair by adminViewModel.submittedStoresCount.collectAsState()
    val filter by adminViewModel.filter.collectAsState()
    val sortOption by adminViewModel.sortOption.collectAsState()

    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeaderBanner(
            title = "STYLE BAAZAR",
            subtitle = "FYND PERFORMANCE DASHBOARD",
            clusterTag = "SANDY SIR CLUSTER  |  ${FyndCalculations.formatDisplayDate(filter.selectedDate)}"
        )

        Column(modifier = Modifier.padding(14.dp)) {
            // Date Filter Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACTIVE DATE FILTER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        DatePickerField(
                            selectedDateIso = filter.selectedDate,
                            onDateSelected = { newDate -> adminViewModel.setDate(newDate) },
                            label = "Select Active Date"
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { adminViewModel.setDate(FyndCalculations.getCurrentKolkataDate()) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(52.dp).padding(top = 8.dp)
                    ) {
                        Text("TODAY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Period selector bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TimePeriod.values().take(4).forEach { period ->
                    val isSelected = filter.period == period
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) RoyalBlue else Color.Transparent)
                            .clickable { adminViewModel.setPeriod(period) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Navy900
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // LFL Eligible View Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (filter.isLflEligibleOnly) "Viewing: LFL Eligible Stores Only" else "Viewing: All Stores Performance",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy900
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("LFL Only", fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = filter.isLflEligibleOnly,
                        onCheckedChange = { adminViewModel.toggleLflEligibleOnly() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Cluster KPI Card
            KpiCard(
                title = "CLUSTER OVERALL PERFORMANCE (${filter.period.name})",
                summary = clusterSummary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Today's Entry Submission Tracker Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TODAY'S ENTRY STATUS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (pendingStores.isEmpty()) GreenAchieved.copy(alpha = 0.15f) else AmberClose.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Submitted: ${submittedCountPair.first} / ${submittedCountPair.second}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (pendingStores.isEmpty()) GreenAchieved else AmberClose
                            )
                        }
                    }

                    if (pendingStores.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Pending Stores (${pendingStores.size}):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RedAction
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pendingStores.take(5).forEach { store ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(RedAction.copy(alpha = 0.1f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = store.storeName.replace("SB-", ""),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = RedAction
                                    )
                                }
                            }
                            if (pendingStores.size > 5) {
                                Text("+${pendingStores.size - 5} more", fontSize = 10.sp, color = RedAction)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("🎉 All stores have submitted today's FYND entries!", fontSize = 11.sp, color = GreenAchieved)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Management Insights Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("📊 Management Insights:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    val submittedRatio = if (submittedCountPair.second > 0) (submittedCountPair.first * 100) / submittedCountPair.second else 0
                    Text("• $submittedRatio% of stores (${submittedCountPair.first}/${submittedCountPair.second}) have updated today's performance.", fontSize = 11.sp, color = Navy900)
                    Text("• Cluster achieved ${clusterSummary.achPercent}% of target for ${filter.period.name}.", fontSize = 11.sp, color = Navy900)
                    if (clusterSummary.isLflValid && clusterSummary.lflPercent != null) {
                        Text("• Cluster LFL Growth vs LY stands at ${if (clusterSummary.lflPercent!! >= 0) "+${clusterSummary.lflPercent}%" else "${clusterSummary.lflPercent}%"}.", fontSize = 11.sp, color = Navy900)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Store-wise Chart
            val chartItems = storeRows.map { it.store.storeName to (it.summary.target to it.summary.achievement) }
            TargetVsAchievementChart(items = chartItems)

            Spacer(modifier = Modifier.height(16.dp))

            // Store-Wise Performance Table Header & Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STORE-WISE PERFORMANCE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy900
                )

                Box {
                    OutlinedButton(
                        onClick = { showSortMenu = true },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sort", fontSize = 11.sp)
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Default Order") },
                            onClick = { adminViewModel.setSortOption(TableSortOption.DEFAULT); showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Highest Ach %") },
                            onClick = { adminViewModel.setSortOption(TableSortOption.HIGHEST_ACH_PERCENT); showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Lowest Ach %") },
                            onClick = { adminViewModel.setSortOption(TableSortOption.LOWEST_ACH_PERCENT); showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Highest Achievement") },
                            onClick = { adminViewModel.setSortOption(TableSortOption.HIGHEST_ACHIEVEMENT); showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Highest LFL %") },
                            onClick = { adminViewModel.setSortOption(TableSortOption.HIGHEST_LFL); showSortMenu = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Store Table Cards
            if (storeRows.isEmpty()) {
                Text("No store records match current filter.", fontSize = 12.sp, color = Color.Gray)
            } else {
                storeRows.forEach { row ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onSelectStoreDrillDown(row.store.storeId) }
                            .testTag("store_row_${row.store.storeId}"),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = row.store.storeName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Navy900
                                    )
                                    Text("Type: ${row.store.storeType}", fontSize = 11.sp, color = Color.Gray)
                                }
                                StatusBadge(status = row.status)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("LY: ${row.summary.ly}", fontSize = 12.sp)
                                Text("Target: ${row.summary.target}", fontSize = 12.sp)
                                Text("Ach: ${row.summary.achievement}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Ach %: ${row.summary.achPercent}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Gap: ${if (row.summary.gap >= 0) "+${row.summary.gap}" else "${row.summary.gap}"}", fontSize = 12.sp, color = if (row.summary.gap >= 0) GreenAchieved else RedAction)
                                Text("LFL: ${row.summary.lflPercent?.let { if (it >= 0) "+$it%" else "$it%" } ?: "N/A"}", fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            val storeProgress = if (row.summary.target > 0) (row.summary.achievement.toFloat() / row.summary.target.toFloat()).coerceIn(0f, 1f) else 0f
                            val statusColor = when (row.status) {
                                AchievementStatus.ACHIEVED -> GreenAchieved
                                AchievementStatus.CLOSE_TO_TARGET -> AmberClose
                                AchievementStatus.NEEDS_ACTION -> RedAction
                                AchievementStatus.NOT_UPDATED -> GreyNotUpdated
                                AchievementStatus.ALL -> RoyalBlue
                            }

                            LinearProgressIndicator(
                                progress = { storeProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = statusColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStoreDetailScreen(
    adminViewModel: AdminViewModel,
    storeId: String,
    adminUser: String,
    onBack: () -> Unit
) {
    val allRecords by adminViewModel.allRecords.collectAsState()
    val storeRecords = remember(allRecords, storeId) {
        allRecords.filter { it.storeId == storeId }.sortedByDescending { it.date }
    }

    var editingRecord by remember { mutableStateOf<DailyFyndEntity?>(null) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        HeaderBanner(
            title = "STORE PERFORMANCE DETAILS",
            subtitle = storeId,
            rightAction = {
                Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                    Text("BACK", fontSize = 10.sp, color = Navy900, fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            item {
                Text("Daily Transaction History", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Navy900)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (storeRecords.isEmpty()) {
                item {
                    Text("No recorded entries for this store yet.", fontSize = 12.sp, color = Color.Gray)
                }
            } else {
                items(storeRecords) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(FyndCalculations.formatDisplayDate(record.date), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row {
                                    IconButton(onClick = { editingRecord = record }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { adminViewModel.deleteRecordByAdmin(record.recordId, adminUser, storeId, record.date) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RedAction, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("LY: ${record.ly}", fontSize = 12.sp)
                                Text("Target: ${record.target}", fontSize = 12.sp)
                                Text("Achieved: ${record.achievement}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (record.remarks.isNotBlank()) {
                                Text("Remarks: ${record.remarks}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    // Admin Edit Entry Dialog
    if (editingRecord != null) {
        val rec = editingRecord!!
        var lyInput by remember { mutableStateOf(rec.ly.toString()) }
        var targetInput by remember { mutableStateOf(rec.target.toString()) }
        var achInput by remember { mutableStateOf(rec.achievement.toString()) }
        var remarksInput by remember { mutableStateOf(rec.remarks) }

        AlertDialog(
            onDismissRequest = { editingRecord = null },
            title = { Text("Admin Correct Entry (${rec.date})") },
            text = {
                Column {
                    OutlinedTextField(value = lyInput, onValueChange = { lyInput = it }, label = { Text("LY FYND") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = targetInput, onValueChange = { targetInput = it }, label = { Text("Target") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = achInput, onValueChange = { achInput = it }, label = { Text("Achievement") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = remarksInput, onValueChange = { remarksInput = it }, label = { Text("Remarks") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = rec.copy(
                            ly = lyInput.toIntOrNull() ?: rec.ly,
                            target = targetInput.toIntOrNull() ?: rec.target,
                            achievement = achInput.toIntOrNull() ?: rec.achievement,
                            remarks = remarksInput,
                            updatedAt = System.currentTimeMillis(),
                            updatedBy = adminUser
                        )
                        adminViewModel.editRecordByAdmin(updated, adminUser)
                        editingRecord = null
                    }
                ) {
                    Text("SAVE CORRECTION")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRecord = null }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
fun AdminMISScreen(adminViewModel: AdminViewModel) {
    val allRecords by adminViewModel.allRecords.collectAsState()
    val allStores by adminViewModel.allStores.collectAsState()
    val context = LocalContext.current

    val storeMap = remember(allStores) { allStores.associateBy { it.storeId } }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = remember(allRecords, searchQuery) {
        if (searchQuery.isBlank()) allRecords else {
            allRecords.filter { it.storeId.contains(searchQuery, ignoreCase = true) || it.date.contains(searchQuery) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBanner(
            title = "MIS REPORT",
            subtitle = "Style Baazar FYND Cluster Data Export"
        )

        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Store or Date") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))

                // Export CSV Button
                Button(
                    onClick = { exportCsv(context, filteredList, storeMap) },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAchieved),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("export_csv_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("EXPORT CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredList) { record ->
                    val store = storeMap[record.storeId]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(record.storeId, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${record.date} (${store?.storeType ?: "L2L"})", fontSize = 11.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Tgt: ${record.target} | Ach: ${record.achievement}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("LY: ${record.ly} | Gap: ${record.achievement - record.target}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun exportCsv(context: Context, records: List<DailyFyndEntity>, storeMap: Map<String, StoreEntity>) {
    val csvHeader = "Date,Store,Type,LY,Target,Achievement,Ach %,Gap,LFL %,Remarks\n"
    val csvBody = records.joinToString("\n") { r ->
        val store = storeMap[r.storeId]
        val achPct = if (r.target > 0) (r.achievement.toDouble() / r.target.toDouble()) * 100.0 else 0.0
        val gap = r.achievement - r.target
        val lfl = if (r.ly > 0) ((r.achievement.toDouble() - r.ly.toDouble()) / r.ly.toDouble()) * 100.0 else 0.0
        "${r.date},\"${r.storeId}\",${store?.storeType ?: "L2L"},${r.ly},${r.target},${r.achievement},${FyndCalculations.roundToOneDecimal(achPct)}%,$gap,${FyndCalculations.roundToOneDecimal(lfl)}%,\"${r.remarks}\""
    }
    val fullCsv = csvHeader + csvBody

    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, fullCsv)
        type = "text/csv"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Export FYND MIS CSV")
    context.startActivity(shareIntent)
}

@Composable
fun AdminCompletenessScreen(adminViewModel: AdminViewModel) {
    val allStores by adminViewModel.allStores.collectAsState()
    val allRecords by adminViewModel.allRecords.collectAsState()

    var filterDate by remember { mutableStateOf(FyndCalculations.getCurrentKolkataDate()) }

    val submittedMap = remember(allRecords) {
        allRecords.associateBy { "${it.storeId}_${it.date}" }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBanner(
            title = "DATA COMPLETENESS GRID",
            subtitle = "Daily Submission Matrix (Green = Submitted | Red = Missing)"
        )

        Column(modifier = Modifier.padding(12.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("INSPECT DATE COMPLETENESS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(2.dp))
                        DatePickerField(
                            selectedDateIso = filterDate,
                            onDateSelected = { filterDate = it },
                            label = "Select Inspection Date"
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { filterDate = FyndCalculations.getCurrentKolkataDate() },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(52.dp).padding(top = 8.dp)
                    ) {
                        Text("TODAY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(allStores.filter { it.active }) { store ->
                    val isSubmittedToday = submittedMap.containsKey("${store.storeId}_$filterDate")
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isSubmittedToday) Color(0xFFECFDF5) else Color(0xFFFEF2F2))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(store.storeName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Navy900)
                                Text("Type: ${store.storeType}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSubmittedToday) GreenAchieved else RedAction)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isSubmittedToday) "SUBMITTED" else "MISSING",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStoreMasterScreen(
    adminViewModel: AdminViewModel,
    adminUser: String
) {
    val allStores by adminViewModel.allStores.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBanner(
            title = "ADMIN STORE MASTER",
            subtitle = "Configure Store Master & Types"
        )

        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Stores (${allStores.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ADD STORE")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(allStores) { store ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(store.storeName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Type: ${store.storeType} | Display Order: ${store.displayOrder}", fontSize = 11.sp, color = Color.Gray)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (store.active) "Active" else "Inactive", fontSize = 11.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Switch(
                                    checked = store.active,
                                    onCheckedChange = { isActive ->
                                        adminViewModel.saveStoreMaster(store.copy(active = isActive), adminUser, isEdit = true)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var newStoreName by remember { mutableStateOf("") }
        var newStoreType by remember { mutableStateOf("L2L") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add New Store") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newStoreName,
                        onValueChange = { newStoreName = it },
                        label = { Text("Store Name (e.g. SB-NEWSTORE)") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Store Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row {
                        FilterChip(selected = newStoreType == "L2L", onClick = { newStoreType = "L2L" }, label = { Text("L2L") })
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(selected = newStoreType == "> 1 Year", onClick = { newStoreType = "> 1 Year" }, label = { Text("> 1 Year") })
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(selected = newStoreType == "New", onClick = { newStoreType = "New" }, label = { Text("New") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newStoreName.isNotBlank()) {
                            val store = StoreEntity(
                                storeId = newStoreName.trim(),
                                storeName = newStoreName.trim(),
                                storeType = newStoreType,
                                active = true,
                                displayOrder = allStores.size + 1
                            )
                            adminViewModel.saveStoreMaster(store, adminUser, isEdit = false)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("CREATE STORE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
fun AdminAuditLogScreen(adminViewModel: AdminViewModel) {
    val auditLogs by adminViewModel.auditLogs.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBanner(
            title = "AUDIT TRAIL",
            subtitle = "Security & Transaction Audit Logs"
        )

        if (auditLogs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No audit log events recorded yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                items(auditLogs) { log ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("User: ${log.user} | Action: ${log.action}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalBlue)
                                Text("Store: ${log.storeId}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("New: ${log.newValue}", fontSize = 11.sp)
                            if (log.oldValue.isNotBlank()) {
                                Text("Old: ${log.oldValue}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}
