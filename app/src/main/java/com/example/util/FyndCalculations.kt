package com.example.util

import com.example.data.entity.DailyFyndEntity
import com.example.data.entity.StoreEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

data class MetricSummary(
    val ly: Int,
    val target: Int,
    val achievement: Int,
    val achPercent: Double,
    val gap: Int,
    val lflPercent: Double?, // null represents "N/A"
    val isLflValid: Boolean
)

enum class TimePeriod {
    FTD, WTD, MTD, YTD, CUSTOM
}

enum class StoreTypeFilter {
    ALL, L2L, OVER_1_YEAR, NEW
}

enum class AchievementStatus {
    ALL, ACHIEVED, CLOSE_TO_TARGET, NEEDS_ACTION, NOT_UPDATED
}

object FyndCalculations {

    val KOLKATA_ZONE: ZoneId = ZoneId.of("Asia/Kolkata")
    val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val DISPLAY_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    fun getCurrentKolkataDate(): String {
        return LocalDate.now(KOLKATA_ZONE).format(DATE_FORMATTER)
    }

    fun getCurrentKolkataLocalDate(): LocalDate {
        return LocalDate.now(KOLKATA_ZONE)
    }

    fun formatDisplayDate(dateStr: String): String {
        return try {
            val date = LocalDate.parse(dateStr, DATE_FORMATTER)
            date.format(DISPLAY_DATE_FORMATTER)
        } catch (e: Exception) {
            dateStr
        }
    }

    fun parseDisplayDateToIso(displayStr: String): String {
        return try {
            val date = LocalDate.parse(displayStr, DISPLAY_DATE_FORMATTER)
            date.format(DATE_FORMATTER)
        } catch (e: Exception) {
            displayStr
        }
    }

    fun getStartDateForPeriod(period: TimePeriod, currentDateStr: String, customStart: String? = null): String {
        val currentDate = try {
            LocalDate.parse(currentDateStr, DATE_FORMATTER)
        } catch (e: Exception) {
            LocalDate.now(KOLKATA_ZONE)
        }

        return when (period) {
            TimePeriod.FTD -> currentDateStr
            TimePeriod.WTD -> currentDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).format(DATE_FORMATTER)
            TimePeriod.MTD -> currentDate.with(TemporalAdjusters.firstDayOfMonth()).format(DATE_FORMATTER)
            TimePeriod.YTD -> "2026-08-01" // Official tracking start date
            TimePeriod.CUSTOM -> customStart ?: "2026-08-01"
        }
    }

    fun calculateSummary(
        records: List<DailyFyndEntity>,
        isLflEligibleOnly: Boolean = false,
        storeMap: Map<String, StoreEntity> = emptyMap()
    ): MetricSummary {
        val filteredRecords = if (isLflEligibleOnly && storeMap.isNotEmpty()) {
            records.filter { record ->
                val type = storeMap[record.storeId]?.storeType
                type == "L2L" || type == "> 1 Year"
            }
        } else {
            records
        }

        val totalLy = filteredRecords.sumOf { it.ly }
        val totalTarget = filteredRecords.sumOf { it.target }
        val totalAchievement = filteredRecords.sumOf { it.achievement }

        val achPercent = if (totalTarget > 0) {
            (totalAchievement.toDouble() / totalTarget.toDouble()) * 100.0
        } else if (totalAchievement > 0) {
            100.0
        } else {
            0.0
        }

        val gap = totalAchievement - totalTarget

        val isLflValid = totalLy > 0
        val lflPercent = if (isLflValid) {
            ((totalAchievement.toDouble() - totalLy.toDouble()) / totalLy.toDouble()) * 100.0
        } else {
            null
        }

        return MetricSummary(
            ly = totalLy,
            target = totalTarget,
            achievement = totalAchievement,
            achPercent = roundToOneDecimal(achPercent),
            gap = gap,
            lflPercent = lflPercent?.let { roundToOneDecimal(it) },
            isLflValid = isLflValid
        )
    }

    fun getStatusForAchPercent(achPercent: Double, hasEntry: Boolean): AchievementStatus {
        if (!hasEntry) return AchievementStatus.NOT_UPDATED
        return when {
            achPercent >= 100.0 -> AchievementStatus.ACHIEVED
            achPercent >= 90.0 -> AchievementStatus.CLOSE_TO_TARGET
            else -> AchievementStatus.NEEDS_ACTION
        }
    }

    fun roundToOneDecimal(value: Double): Double {
        return (value * 10.0).roundToInt() / 10.0
    }
}
