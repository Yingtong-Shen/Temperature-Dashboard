package com.example.temperaturedashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

/**
 * Data structure of a single temperature record
 */
data class TemperatureReading(val timestamp: String, val value: Float)

/**
 * Overall UI state class (maintained by StateFlow)
 */
data class TemperatureState(
    val readings: List<TemperatureReading> = emptyList(),
    val isRunning: Boolean = false
)

/**
 * TemperatureViewModel
 * Responsibilities:
 * - Manages temperature data sampling logic;
 * - Starts/pauses automatic temperature generation;
 * - Calculates current, average, maximum, and minimum temperatures;
 * - Implements real-time UI updates via StateFlow.
 */
class TemperatureViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TemperatureState())
    val uiState: StateFlow<TemperatureState> = _uiState

    private var autoJobRunning = false

    init {
        // Automatically start simulation when the program starts
        startSimulation()
    }

    // Start the temperature generation coroutine
    fun startSimulation() {
        if (_uiState.value.isRunning) return
        _uiState.value = _uiState.value.copy(isRunning = true)

        viewModelScope.launch {
            autoJobRunning = true
            while (_uiState.value.isRunning) {
                delay(2000L)
                val temp = Random.nextFloat() * 20 + 65 // 65°F - 85°F
                val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

                val updatedList = (_uiState.value.readings + TemperatureReading(timestamp, temp))
                    .takeLast(20)

                _uiState.value = _uiState.value.copy(readings = updatedList)
            }
            autoJobRunning = false
        }
    }

    // Stop
    fun pauseSimulation() {
        _uiState.value = _uiState.value.copy(isRunning = false)
    }

    // Calculation
    fun currentTemp(): Float? = _uiState.value.readings.lastOrNull()?.value
    fun avgTemp(): Float? = _uiState.value.readings.takeIf { it.isNotEmpty() }?.map { it.value }?.average()?.toFloat()
    fun maxTemp(): Float? = _uiState.value.readings.maxOfOrNull { it.value }
    fun minTemp(): Float? = _uiState.value.readings.minOfOrNull { it.value }
}
