package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberClose
import com.example.ui.theme.GreenAchieved
import com.example.ui.theme.GreyNotUpdated
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.RedAction
import com.example.ui.theme.RoyalBlue
import com.example.util.AchievementStatus
import com.example.util.FyndCalculations
import com.example.util.MetricSummary

@Composable
fun HeaderBanner(
    title: String = "STYLE BAAZAR",
    subtitle: String = "FYND ORDER PERFORMANCE TRACKER",
    clusterTag: String? = "SANDY SIR CLUSTER",
    rightAction: @Composable (() -> Unit)? = null
) {
    Surface(
        color = Navy900,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B), // Warm Gold
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    if (clusterTag != null) {
                        Text(
                            text = clusterTag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
                rightAction?.invoke()
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    summary: MetricSummary,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Target", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "${summary.target}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(text = "Achievement", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "${summary.achievement}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.achievement >= summary.target && summary.target > 0) GreenAchieved else Navy900
                    )
                }
                Column {
                    Text(text = "Ach %", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "${summary.achPercent}%",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = getStatusColor(FyndCalculations.getStatusForAchPercent(summary.achPercent, summary.target > 0 || summary.achievement > 0))
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val progressFloat = if (summary.target > 0) (summary.achievement.toFloat() / summary.target.toFloat()).coerceIn(0f, 1f) else 0f
            val statusColor = getStatusColor(FyndCalculations.getStatusForAchPercent(summary.achPercent, summary.target > 0 || summary.achievement > 0))

            LinearProgressIndicator(
                progress = { progressFloat },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Gap: ", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = if (summary.gap >= 0) "+${summary.gap}" else "${summary.gap}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.gap >= 0) GreenAchieved else RedAction
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "LY: ", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "${summary.ly}  |  LFL: ",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = if (summary.isLflValid && summary.lflPercent != null) {
                            if (summary.lflPercent >= 0) "+${summary.lflPercent}%" else "${summary.lflPercent}%"
                        } else "N/A",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.isLflValid && summary.lflPercent != null) {
                            if (summary.lflPercent >= 0) GreenAchieved else RedAction
                        } else GreyNotUpdated
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: AchievementStatus) {
    val (label, bg, fg) = when (status) {
        AchievementStatus.ACHIEVED -> Triple("ACHIEVED", GreenAchieved.copy(alpha = 0.15f), GreenAchieved)
        AchievementStatus.CLOSE_TO_TARGET -> Triple("CLOSE TO TARGET", AmberClose.copy(alpha = 0.15f), AmberClose)
        AchievementStatus.NEEDS_ACTION -> Triple("NEEDS ACTION", RedAction.copy(alpha = 0.15f), RedAction)
        AchievementStatus.NOT_UPDATED -> Triple("NOT UPDATED", GreyNotUpdated.copy(alpha = 0.15f), GreyNotUpdated)
        AchievementStatus.ALL -> Triple("ALL", Color.LightGray, Color.DarkGray)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

fun getStatusColor(status: AchievementStatus): Color {
    return when (status) {
        AchievementStatus.ACHIEVED -> GreenAchieved
        AchievementStatus.CLOSE_TO_TARGET -> AmberClose
        AchievementStatus.NEEDS_ACTION -> RedAction
        AchievementStatus.NOT_UPDATED -> GreyNotUpdated
        AchievementStatus.ALL -> Color.DarkGray
    }
}

// Custom Jetpack Compose Target vs Achievement Bar Chart
@Composable
fun TargetVsAchievementChart(
    items: List<Pair<String, Pair<Int, Int>>>, // StoreName -> (Target, Achievement)
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val maxVal = (items.flatMap { listOf(it.second.first, it.second.second) }.maxOrNull() ?: 10).coerceAtLeast(1)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Target vs Achievement by Store",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Navy900
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFF94A3B8), CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Target", fontSize = 10.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).background(RoyalBlue, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Achievement", fontSize = 10.sp)
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(top = 10.dp)
            ) {
                val width = size.width
                val height = size.height
                val barGroupWidth = width / items.size
                val barWidth = (barGroupWidth * 0.35f).coerceAtMost(24.dp.toPx())

                items.forEachIndexed { index, (storeName, pair) ->
                    val targetHeight = (pair.first.toFloat() / maxVal.toFloat()) * (height - 30.dp.toPx())
                    val achHeight = (pair.second.toFloat() / maxVal.toFloat()) * (height - 30.dp.toPx())

                    val groupX = index * barGroupWidth + (barGroupWidth - barWidth * 2 - 4.dp.toPx()) / 2

                    // Target Bar
                    drawRect(
                        color = Color(0xFFCBD5E1),
                        topLeft = Offset(groupX, height - 20.dp.toPx() - targetHeight),
                        size = Size(barWidth, targetHeight)
                    )

                    // Achievement Bar
                    drawRect(
                        color = if (pair.second >= pair.first && pair.first > 0) GreenAchieved else RoyalBlue,
                        topLeft = Offset(groupX + barWidth + 4.dp.toPx(), height - 20.dp.toPx() - achHeight),
                        size = Size(barWidth, achHeight)
                    )
                }
            }

            // Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                items.forEach { (name, _) ->
                    Text(
                        text = name.replace("SB-", "").take(5),
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.width(28.dp)
                    )
                }
            }
        }
    }
}
