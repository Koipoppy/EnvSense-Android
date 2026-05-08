package com.envsense.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.envsense.app.domain.model.DailyStatistics
import com.envsense.app.domain.model.EnvironmentInfo
import com.envsense.app.presentation.ui.components.*
import com.envsense.app.presentation.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentEnvironment by viewModel.currentEnvironment.collectAsState()
    val todayStats by viewModel.todayStatistics.collectAsState()
    val recentRecords by viewModel.recentRecords.collectAsState()
    val isMonitoring by viewModel.isMonitoring.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        EnvironmentStateCard(
            state = currentEnvironment.state,
            lightLevel = currentEnvironment.lightLevel,
            confidence = currentEnvironment.confidence
        )

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "监测控制")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "习惯记录",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isMonitoring) "正在记录使用习惯" else "已暂停记录",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isMonitoring,
                    onCheckedChange = { enabled ->
                        if (enabled) viewModel.startMonitoring() else viewModel.stopMonitoring()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "今日概览")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "使用时长",
                value = formatDuration(todayStats?.totalScreenTime ?: 0),
                subtitle = "屏幕亮起时间",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "环境变化",
                value = "${recentRecords.take(10).map { it.environmentState }.distinct().size}",
                subtitle = "不同环境数",
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "环境时间分布")

        todayStats?.let { stats ->
            EnvironmentTimeDistribution(stats)
        } ?: Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "暂无数据",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "传感器状态")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SensorStatusChip(
                label = "光线传感器",
                available = viewModel.hasLightSensor,
                modifier = Modifier.weight(1f)
            )
            SensorStatusChip(
                label = "加速度计",
                available = viewModel.hasAccelerometer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EnvironmentTimeDistribution(stats: DailyStatistics) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val total = stats.indoorBrightTime + stats.indoorDimTime +
                stats.outdoorDayTime + stats.outdoorNightTime +
                stats.vehicleTime + stats.restingTime

        if (total > 0) {
            TimeBar("室内明亮", stats.indoorBrightTime, total, com.envsense.app.presentation.ui.theme.EnvIndoorBright)
            TimeBar("室内昏暗", stats.indoorDimTime, total, com.envsense.app.presentation.ui.theme.EnvIndoorDim)
            TimeBar("户外白天", stats.outdoorDayTime, total, com.envsense.app.presentation.ui.theme.EnvOutdoorDay)
            TimeBar("户外夜晚", stats.outdoorNightTime, total, com.envsense.app.presentation.ui.theme.EnvOutdoorNight)
            TimeBar("乘车中", stats.vehicleTime, total, com.envsense.app.presentation.ui.theme.EnvInVehicle)
            TimeBar("静止休息", stats.restingTime, total, com.envsense.app.presentation.ui.theme.EnvResting)
        } else {
            Text(
                text = "暂无记录",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimeBar(
    label: String,
    duration: Long,
    total: Long,
    color: androidx.compose.ui.graphics.Color
) {
    val percentage = if (total > 0) (duration.toFloat() / total * 100).toInt() else 0

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "${formatDuration(duration)} ($percentage%)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { percentage / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
private fun SensorStatusChip(
    label: String,
    available: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (available)
                com.envsense.app.presentation.ui.theme.EnvIndoorBright.copy(alpha = 0.1f)
            else
                com.envsense.app.presentation.ui.theme.EnvUnknown.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (available) "✓" else "✗",
                color = if (available)
                    com.envsense.app.presentation.ui.theme.EnvIndoorBright
                else
                    com.envsense.app.presentation.ui.theme.EnvUnknown
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatDuration(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "0m"
    }
}
