package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Navy900
import com.example.ui.theme.RoyalBlue
import com.example.util.FyndCalculations
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AppDatePickerDialog(
    initialDateIso: String,
    onDateSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val initialLocalDate = remember(initialDateIso) {
        try {
            LocalDate.parse(initialDateIso, FyndCalculations.DATE_FORMATTER)
        } catch (e: Exception) {
            FyndCalculations.getCurrentKolkataLocalDate()
        }
    }

    var selectedDate by remember { mutableStateOf(initialLocalDate) }
    var viewYearMonth by remember { mutableStateOf(YearMonth.from(initialLocalDate)) }

    var showMonthDropdown by remember { mutableStateOf(false) }
    var showYearDropdown by remember { mutableStateOf(false) }

    val todayKolkata = remember { FyndCalculations.getCurrentKolkataLocalDate() }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = {
                    val dateIso = selectedDate.format(FyndCalculations.DATE_FORMATTER)
                    onDateSelected(dateIso)
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("confirm_date_btn")
            ) {
                Text("SELECT DATE", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = {
                        val today = FyndCalculations.getCurrentKolkataLocalDate()
                        selectedDate = today
                        viewYearMonth = YearMonth.from(today)
                    },
                    modifier = Modifier.testTag("today_date_btn")
                ) {
                    Icon(Icons.Default.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("TODAY", fontWeight = FontWeight.Bold, color = RoyalBlue)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDismissRequest) {
                    Text("CANCEL", color = Color.Gray)
                }
            }
        },
        title = {
            Column {
                Text(
                    text = "SELECT DATE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = selectedDate.format(FyndCalculations.DISPLAY_DATE_FORMATTER),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy900
                )
                Text(
                    text = selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                    fontSize = 13.sp,
                    color = RoyalBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                // Month & Year Navigation Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewYearMonth = viewYearMonth.minusMonths(1) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("prev_month_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Month",
                            tint = Navy900,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Month Dropdown Trigger
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showMonthDropdown = true }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = viewYearMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy900
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Month", tint = Navy900)
                            }

                            DropdownMenu(
                                expanded = showMonthDropdown,
                                onDismissRequest = { showMonthDropdown = false }
                            ) {
                                Month.values().forEach { m ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = m.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                                                fontWeight = if (m == viewYearMonth.month) FontWeight.Bold else FontWeight.Normal,
                                                color = if (m == viewYearMonth.month) RoyalBlue else Navy900
                                            )
                                        },
                                        onClick = {
                                            viewYearMonth = YearMonth.of(viewYearMonth.year, m)
                                            showMonthDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Year Dropdown Trigger
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showYearDropdown = true }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = viewYearMonth.year.toString(),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy900
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Year", tint = Navy900)
                            }

                            DropdownMenu(
                                expanded = showYearDropdown,
                                onDismissRequest = { showYearDropdown = false }
                            ) {
                                (2020..2030).forEach { y ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = y.toString(),
                                                fontWeight = if (y == viewYearMonth.year) FontWeight.Bold else FontWeight.Normal,
                                                color = if (y == viewYearMonth.year) RoyalBlue else Navy900
                                            )
                                        },
                                        onClick = {
                                            viewYearMonth = YearMonth.of(y, viewYearMonth.month)
                                            showYearDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewYearMonth = viewYearMonth.plusMonths(1) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("next_month_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next Month",
                            tint = Navy900,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days Header (Mon -> Sun)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { dayLabel ->
                        Text(
                            text = dayLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Calendar Days Grid
                val firstDayOfMonth = viewYearMonth.atDay(1)
                // DayOfWeek.MONDAY = 1, SUNDAY = 7. Offset = getValue() - 1
                val startPaddingDays = firstDayOfMonth.dayOfWeek.value - 1
                val totalDaysInMonth = viewYearMonth.lengthOfMonth()

                val calendarCells = remember(viewYearMonth) {
                    val cells = mutableListOf<LocalDate?>()
                    repeat(startPaddingDays) { cells.add(null) }
                    for (day in 1..totalDaysInMonth) {
                        cells.add(viewYearMonth.atDay(day))
                    }
                    cells
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(calendarCells) { date ->
                        if (date == null) {
                            Box(modifier = Modifier.aspectRatio(1f))
                        } else {
                            val isSelected = date == selectedDate
                            val isToday = date == todayKolkata

                            val bgColor = when {
                                isSelected -> RoyalBlue
                                else -> Color.Transparent
                            }

                            val textColor = when {
                                isSelected -> Color.White
                                isToday -> RoyalBlue
                                else -> Navy900
                            }

                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(bgColor)
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(1.5.dp, RoyalBlue, CircleShape)
                                        } else Modifier
                                    )
                                    .clickable {
                                        selectedDate = date
                                    }
                                    .testTag("date_cell_${date.dayOfMonth}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun DatePickerField(
    selectedDateIso: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Select Date",
    enabled: Boolean = true
) {
    var showDialog by remember { mutableStateOf(false) }

    val displayDate = remember(selectedDateIso) {
        FyndCalculations.formatDisplayDate(selectedDateIso)
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = displayDate,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = "Calendar", tint = RoyalBlue) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = Navy900) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("date_picker_trigger"),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Navy900,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLeadingIconColor = RoyalBlue,
                disabledTrailingIconColor = Navy900
            )
        )

        // Overlay transparent click box to capture touches reliably
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) {
                    showDialog = true
                }
        )
    }

    if (showDialog) {
        AppDatePickerDialog(
            initialDateIso = selectedDateIso,
            onDateSelected = { newDateIso ->
                onDateSelected(newDateIso)
                showDialog = false
            },
            onDismissRequest = {
                showDialog = false
            }
        )
    }
}
