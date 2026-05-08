package com.envsense.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.envsense.app.domain.model.BrightnessMode
import com.envsense.app.domain.model.BrightnessSettings
import com.envsense.app.presentation.ui.components.SectionHeader
import com.envsense.app.presentation.viewmodel.MainViewModel

@Composable
fun BrightnessScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val brightnessSettings by viewModel.brightnessSettings.collectAsState()
    val currentBrightness by viewModel.currentBrightness.collectAsState()
    val brightnessMode by viewModel.brightnessMode.collectAsState()

    var indoorMin by remember { mutableFloatStateOf(brightnessSettings.indoorBrightnessMin) }
    var indoorMax by remember { mutableFloatStateOf(brightnessSettings.indoorBrightnessMax) }
    var outdoorMin by remember { mutableFloatStateOf(brightnessSettings.outdoorBrightnessMin) }
    var outdoorMax by remember { mutableFloatStateOf(brightnessSettings.outdoorBrightnessMax) }
    var nightModeEnabled by remember { mutableStateOf(brightnessSettings.nightModeEnabled) }
    var nightStartHour by remember { mutableIntStateOf(brightnessSettings.nightModeStartHour) }
    var nightEndHour by remember { mutableIntStateOf(brightnessSettings.nightModeEndHour) }
    var hasChanges by remember { mutableStateOf(false) }

    LaunchedEffect(brightnessSettings) {
        indoorMin = brightnessSettings.indoorBrightnessMin
        indoorMax = brightnessSettings.indoorBrightnessMax
        outdoorMin = brightnessSettings.outdoorBrightnessMin
        outdoorMax = brightnessSettings.outdoorBrightnessMax
        nightModeEnabled = brightnessSettings.nightModeEnabled
        nightStartHour = brightnessSettings.nightModeStartHour
        nightEndHour = brightnessSettings.nightModeEndHour
        hasChanges = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "当前亮度",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${(currentBrightness * 100).toInt()}%",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (brightnessMode) {
                        BrightnessMode.INDOOR -> "室内模式"
                        BrightnessMode.OUTDOOR -> "户外模式"
                        BrightnessMode.NIGHT -> "夜间模式"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "自动亮度控制")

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
                        text = "自动亮度调节",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "根据环境光线自动调整",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = brightnessSettings.autoBrightnessEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.setAutoBrightnessEnabled(enabled)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "室内模式设置")

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrightnessRangeSlider(
                label = "最低亮度",
                value = indoorMin,
                onValueChange = {
                    indoorMin = it
                    hasChanges = true
                },
                range = 0.1f..0.5f
            )
            BrightnessRangeSlider(
                label = "最高亮度",
                value = indoorMax,
                onValueChange = {
                    indoorMax = it
                    hasChanges = true
                },
                range = 0.5f..0.9f
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "户外模式设置")

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrightnessRangeSlider(
                label = "最低亮度",
                value = outdoorMin,
                onValueChange = {
                    outdoorMin = it
                    hasChanges = true
                },
                range = 0.3f..0.7f
            )
            BrightnessRangeSlider(
                label = "最高亮度",
                value = outdoorMax,
                onValueChange = {
                    outdoorMax = it
                    hasChanges = true
                },
                range = 0.7f..1.0f
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(title = "夜间模式设置")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "启用夜间模式",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Switch(
                        checked = nightModeEnabled,
                        onCheckedChange = { enabled ->
                            nightModeEnabled = enabled
                            hasChanges = true
                        }
                    )
                }

                if (nightModeEnabled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "夜间时段: ${nightStartHour}:00 - ${nightEndHour}:00",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("开始时间", style = MaterialTheme.typography.bodySmall)
                        Text("结束时间", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.updateBrightnessSettings(
                    brightnessSettings.copy(
                        indoorBrightnessMin = indoorMin,
                        indoorBrightnessMax = indoorMax,
                        outdoorBrightnessMin = outdoorMin,
                        outdoorBrightnessMax = outdoorMax,
                        nightModeEnabled = nightModeEnabled,
                        nightModeStartHour = nightStartHour,
                        nightModeEndHour = nightEndHour
                    )
                )
                hasChanges = false
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = hasChanges
        ) {
            Text("保存设置")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { viewModel.setManualBrightness(currentBrightness) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("使用当前亮度作为手动值")
        }
    }
}

@Composable
private fun BrightnessRangeSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = ((range.endInclusive - range.start) * 10).toInt() - 1
        )
    }
}
