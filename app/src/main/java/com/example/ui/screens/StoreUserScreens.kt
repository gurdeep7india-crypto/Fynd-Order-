package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.HeaderBanner
import com.example.ui.components.KpiCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.GreenAchieved
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.RedAction
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.StoreUserViewModel
import com.example.util.FyndCalculations

enum class StoreUserTab {
    HOME, ENTRY, HISTORY
}

@Composable
fun StoreUserContainer(
    storeUserViewModel: StoreUserViewModel,
    storeId: String,
    userId: String,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(StoreUserTab.HOME) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Navy900,
                contentColor = Color.White
            ) {
                NavigationBarItem(
                    selected = selectedTab == StoreUserTab.HOME,
                    onClick = { selectedTab = StoreUserTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home", tint = Color.White) },
                    label = { Text("HOME", fontSize = 10.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == StoreUserTab.ENTRY,
                    onClick = { selectedTab = StoreUserTab.ENTRY },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Daily Entry", tint = Color.White) },
                    label = { Text("DAILY ENTRY", fontSize = 10.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == StoreUserTab.HISTORY,
                    onClick = { selectedTab = StoreUserTab.HISTORY },
                    icon = { Icon(Icons.Default.History, contentDescription = "History", tint = Color.White) },
                    label = { Text("MY HISTORY", fontSize = 10.sp, color = Color.White) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onLogout,
                    icon = { Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color(0xFFEF4444)) },
                    label = { Text("LOGOUT", fontSize = 10.sp, color = Color(0xFFEF4444)) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                StoreUserTab.HOME -> StoreUserHomeScreen(
                    viewModel = storeUserViewModel,
                    storeId = storeId,
                    onNavigateToEntry = { selectedTab = StoreUserTab.ENTRY },
                    onNavigateToHistory = { selectedTab = StoreUserTab.HISTORY }
                )
                StoreUserTab.ENTRY -> DailyEntryFormScreen(
                    viewModel = storeUserViewModel,
                    storeId = storeId,
                    userId = userId
                )
                StoreUserTab.HISTORY -> StoreHistoryScreen(
                    viewModel = storeUserViewModel
                )
            }
        }
    }
}

@Composable
fun StoreUserHomeScreen(
    viewModel: StoreUserViewModel,
    storeId: String,
    onNavigateToEntry: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val ftdSummary by viewModel.ftdSummary.collectAsState()
    val wtdSummary by viewModel.wtdSummary.collectAsState()
    val mtdSummary by viewModel.mtdSummary.collectAsState()
    val ytdSummary by viewModel.ytdSummary.collectAsState()

    val currentDate = FyndCalculations.formatDisplayDate(FyndCalculations.getCurrentKolkataDate())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeaderBanner(
            title = "STYLE BAAZAR",
            subtitle = "FYND ORDER PERFORMANCE",
            clusterTag = "STORE: $storeId  |  $currentDate"
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Welcome Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Welcome",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = storeId,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Button(
                        onClick = onNavigateToEntry,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("UPDATE TODAY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Today / FTD Card
            KpiCard(title = "TODAY / FTD PERFORMANCE", summary = ftdSummary)

            Spacer(modifier = Modifier.height(12.dp))

            // WTD Card
            KpiCard(title = "WTD PERFORMANCE (WEEK TO DATE)", summary = wtdSummary)

            Spacer(modifier = Modifier.height(12.dp))

            // MTD Card
            KpiCard(title = "MTD PERFORMANCE (MONTH TO DATE)", summary = mtdSummary)

            Spacer(modifier = Modifier.height(12.dp))

            // YTD Card
            KpiCard(title = "YTD PERFORMANCE (01-AUG-2026 ONWARDS)", summary = ytdSummary)

            Spacer(modifier = Modifier.height(20.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToEntry,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("update_today_fynd_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("UPDATE TODAY'S FYND", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onNavigateToHistory,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_history_btn"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("VIEW HISTORY", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DailyEntryFormScreen(
    viewModel: StoreUserViewModel,
    storeId: String,
    userId: String
) {
    val entryState by viewModel.entryState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeaderBanner(
            title = "DAILY FYND ENTRY",
            subtitle = storeId,
            clusterTag = "Official Tracking starts from 01-Aug-2026"
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Enter FYND Performance Data",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy900
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Store Name (Locked)
                    Text("Store Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = storeId,
                        onValueChange = {},
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "Locked") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Date
                    Text("Date * (DD-MM-YYYY)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    DatePickerField(
                        selectedDateIso = entryState.date,
                        onDateSelected = { newDateIso ->
                            viewModel.onDateChanged(newDateIso)
                        },
                        label = "Select Entry Date",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_date_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Duplicate Notice Banner if entry already exists
                    if (entryState.isAlreadySubmitted && !entryState.isEditMode) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = "Warning", tint = Color(0xFFD97706))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Entry already submitted for this date.",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF92400E)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                val rec = entryState.existingRecord
                                if (rec != null) {
                                    Text(
                                        text = "Saved: LY=${rec.ly} | Target=${rec.target} | Ach=${rec.achievement}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF78350F)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { viewModel.enableEditMode() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("EDIT ENTRY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // LY FYND
                    Text("LY FYND * (Last Year Comparable)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = entryState.ly,
                        onValueChange = { viewModel.onLyChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ly_input"),
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = !entryState.isAlreadySubmitted || entryState.isEditMode
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Daily FYND Target
                    Text("Daily FYND Target *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = entryState.target,
                        onValueChange = { viewModel.onTargetChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("target_input"),
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = !entryState.isAlreadySubmitted || entryState.isEditMode
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // FYND Achievement
                    Text("FYND Achievement *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = entryState.achievement,
                        onValueChange = { viewModel.onAchievementChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("achievement_input"),
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = !entryState.isAlreadySubmitted || entryState.isEditMode
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Remarks
                    Text("Remarks (Optional)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = entryState.remarks,
                        onValueChange = { viewModel.onRemarksChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("remarks_input"),
                        placeholder = { Text("e.g. Size not available conversion") },
                        enabled = !entryState.isAlreadySubmitted || entryState.isEditMode
                    )

                    // Error Message
                    if (entryState.validationError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = entryState.validationError ?: "",
                            fontSize = 12.sp,
                            color = RedAction,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Success Message
                    if (entryState.successMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenAchieved)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = entryState.successMessage ?: "",
                                fontSize = 13.sp,
                                color = GreenAchieved,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.submitEntry(userId) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("submit_entry_btn"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            enabled = (!entryState.isAlreadySubmitted || entryState.isEditMode) && !entryState.isSubmitting
                        ) {
                            if (entryState.isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("SAVE / SUBMIT", fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = { viewModel.resetForm() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reset_form_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("RESET", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoreHistoryScreen(
    viewModel: StoreUserViewModel
) {
    val storeRecords by viewModel.storeRecords.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        HeaderBanner(
            title = "MY HISTORY",
            subtitle = "FYND Daily Performance Records"
        )

        var filterDate by remember { mutableStateOf<String?>(null) }

        val filteredRecords = remember(storeRecords, filterDate) {
            if (filterDate.isNullOrBlank()) storeRecords
            else storeRecords.filter { it.date == filterDate }
        }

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
                        Text("FILTER BY DATE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(2.dp))
                        DatePickerField(
                            selectedDateIso = filterDate ?: FyndCalculations.getCurrentKolkataDate(),
                            onDateSelected = { filterDate = it },
                            label = "Select Filter Date"
                        )
                    }

                    if (filterDate != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { filterDate = null },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(52.dp).padding(top = 8.dp)
                        ) {
                            Text("SHOW ALL", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (filterDate != null) "No records found for ${FyndCalculations.formatDisplayDate(filterDate!!)}" else "No FYND performance has been submitted yet.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredRecords) { record ->
                    val achPercent = if (record.target > 0) {
                        FyndCalculations.roundToOneDecimal((record.achievement.toDouble() / record.target.toDouble()) * 100.0)
                    } else if (record.achievement > 0) 100.0 else 0.0

                    val gap = record.achievement - record.target
                    val lflVal = if (record.ly > 0) {
                        FyndCalculations.roundToOneDecimal(((record.achievement.toDouble() - record.ly.toDouble()) / record.ly.toDouble()) * 100.0)
                    } else null

                    val status = FyndCalculations.getStatusForAchPercent(achPercent, record.target > 0 || record.achievement > 0)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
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
                                Text(
                                    text = FyndCalculations.formatDisplayDate(record.date),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Navy900
                                )
                                StatusBadge(status = status)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("LY: ${record.ly}", fontSize = 12.sp)
                                Text("Target: ${record.target}", fontSize = 12.sp)
                                Text("Achievement: ${record.achievement}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Ach %: $achPercent%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Gap: ${if (gap >= 0) "+$gap" else "$gap"}", fontSize = 12.sp, color = if (gap >= 0) GreenAchieved else RedAction)
                                Text("LFL: ${lflVal?.let { if (it >= 0) "+$it%" else "$it%" } ?: "N/A"}", fontSize = 12.sp)
                            }

                            if (record.remarks.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Remarks: ${record.remarks}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
}

