package com.envsense.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.envsense.app.domain.model.DailyStatistics
import com.envsense.app.domain.model.EnvironmentState
import com.envsense.app.domain.model.HabitSummary
import com.envsense.app.presentation.ui.components.SectionHeader
import com.envsense.app.presentation.ui.components.StatCard
import com.envsense.app.presentation.ui.theme.*
import com.envsense.app.presentation.viewmodel.MainViewModel

@Composable
fun HabitsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val weeklyStats by viewModel.weeklyStatistics.collectAsState()
    val habitSummary by viewModel.habitSummary.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(title = "习惯摘要")
        }

        item {
            HabitSummaryCard(habitSummary)
        }

        item {
            SectionHeader(title = "本周使用时长趋势")
        }

        item {
            WeeklyUsageChart(weeklyStats)
        }

        item {
            SectionHeader(title = "环境偏好分析")
        }

        item {
            EnvironmentPreferenceCard(habitSummary)
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HabitSummaryCard(summary: HabitSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "平均每日使用",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = formatDurationLong(summary.averageScreenTime),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "活跃天数",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "${summary.activeDaysPerWeek}/7",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (summary.typicalSleepStart != null && summary.typicalSleepEnd != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "平均睡眠时间",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "${summary.typicalSleepStart} - ${summary.typicalSleepEnd}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyUsageChart(stats: List<DailyStatistics>) {
    if (stats.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "暂无本周数据",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            val maxScreenTime = stats.maxOfOrNull { it.totalScreenTime } ?: 1L

            stats.take(7).reversed().forEach { dayStats ->
                val dayLabel = formatDayLabel(dayStats.date)
                val percentage = if (maxScreenTime > 0)
                    dayStats.totalScreenTime.toFloat() / maxScreenTime else 0f

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dayLabel,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = formatDurationLong(dayStats.totalScreenTime),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { percentage },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun EnvironmentPreferenceCard(summary: HabitSummary) {
    val envInfo = when (summary.mostCommonEnvironment) {
        EnvironmentState.INDOOR_BRIGHT -> Triple(EnvIndoorBright, "室内明亮", "大部分时间在明亮的室内环境")
        EnvironmentState.INDOOR_DIM -> Triple(EnvIndoorDim, "室内昏暗", "偏好较暗的室内空间")
        EnvironmentState.OUTDOOR_DAY -> Triple(EnvOutdoorDay, "户外白天", "经常在户外活动")
        EnvironmentState.OUTDOOR_NIGHT -> Triple(EnvOutdoorNight, "户外夜晚", "夜间活动较多")
        EnvironmentState.IN_VEHICLE -> Triple(EnvInVehicle, "乘车中", "经常乘车出行")
        EnvironmentState.RESTING -> Triple(EnvResting, "静止休息", "使用手机时多处于休息状态")
        EnvironmentState.UNKNOWN -> Triple(EnvUnknown, "未知", "数据不足以判断")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = envInfo.first.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = envInfo.first.copy(alpha = 0.2f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "🏠",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "主要环境",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = envInfo.second,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = envInfo.first
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = envInfo.third,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }
    }
}

private fun formatDurationLong(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "0m"
    }
}

private fun formatDayLabel(dateStr: String): String {
    return try {
        val parts = dateStr.split("-")
        if (parts.size == 3) {
            "${parts[1]}/${parts[2]}"
        } else {
            dateStr
        }
    } catch (e: Exception) {
        dateStr
    }
}
