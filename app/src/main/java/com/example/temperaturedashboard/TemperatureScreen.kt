package com.example.temperaturedashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Main interface: TemperatureScreen
 * Function: Displays real-time temperature data (current, average, minimum, maximum), a line chart, and a history list
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemperatureScreen(viewModel: TemperatureViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val readings = uiState.readings

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Temperature Dashboard") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Show Temperature Statistics
            Text("Current: ${viewModel.currentTemp()?.format(2) ?: "--"}°F")
            Text("Average: ${viewModel.avgTemp()?.format(2) ?: "--"}°F")
            Text("Min: ${viewModel.minTemp()?.format(2) ?: "--"}°F")
            Text("Max: ${viewModel.maxTemp()?.format(2) ?: "--"}°F")

            // Draw a line chart
            if (readings.isNotEmpty()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(vertical = 4.dp)
                ) {
                    val path = Path()
                    val temps = readings.map { it.value }
                    val minTemp = temps.minOrNull() ?: 65f
                    val maxTemp = temps.maxOrNull() ?: 85f
                    val range = (maxTemp - minTemp).coerceAtLeast(1f)

                    val stepX = size.width / (temps.size - 1).coerceAtLeast(1)

                    temps.forEachIndexed { index, value ->
                        val x = index * stepX
                        val y = size.height - ((value - minTemp) / range * size.height * 0.8f + size.height * 0.1f)
                        if (index == 0) path.moveTo(x, y)
                        else path.lineTo(x, y)
                    }

                    drawPath(
                        path = path,
                        color = Color(0xFF2196F3),
                        style = Stroke(width = 4f)
                    )
                }
            }

            // Historical data list
            Text("Recent Readings:")
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(readings) { reading ->
                    Text("${reading.timestamp} — ${reading.value.format(2)}°F")
                }
            }

            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { viewModel.startSimulation() },
                    enabled = !uiState.isRunning
                ) {
                    Text("Start")
                }
                Button(
                    onClick = { viewModel.pauseSimulation() },
                    enabled = uiState.isRunning
                ) {
                    Text("Pause")
                }
            }
        }
    }
}

// Floating point formatting
fun Float.format(digits: Int) = "%.${digits}f".format(this)
