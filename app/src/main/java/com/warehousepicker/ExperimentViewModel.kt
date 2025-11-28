package com.warehousepicker

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ExperimentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UIState())
    val uiState: StateFlow<UIState> = _uiState

    private var navigationJob: kotlinx.coroutines.Job? = null
    private var timerJob: kotlinx.coroutines.Job? = null
    private var startTime = 0L

    // ===== STATE TRANSITIONS =====
    fun selectMethod(methodId: Int, context: Context) {
        val method = ExperimentData.allMethods.find { it.methodId == methodId }
        if (method != null) {
            LoggingSystem.logEvent(
                LogEvent(
                    eventType = "METHOD_SELECTED",
                    methodId = methodId,
                    details = "Method $methodId selected"
                )
            )

            _uiState.value = _uiState.value.copy(
                currentState = ExperimentState.SHOW_TASK,
                selectedMethod = method,
                currentStepIndex = 0,
                totalSteps = method.steps.size,
                currentStation = method.steps[0].station,
                simulatedStation = Station("SPL-000", 0, 0, 0),
                errors = mutableListOf(),
                elapsedSeconds = 0
            )

            startTimer()
            showCurrentTask(context)
        }
    }

    fun startNavigation(context: Context) {
        LoggingSystem.logEvent(
            LogEvent(
                eventType = "NAVIGATION_START",
                methodId = _uiState.value.selectedMethod?.methodId ?: 0,
                stepIndex = _uiState.value.currentStepIndex,
                stationId = _uiState.value.currentStation?.id ?: ""
            )
        )

        _uiState.value = _uiState.value.copy(
            currentState = ExperimentState.NAVIGATING,
            navigationDirection = Direction.NONE,
            navigationText = ""
        )

        navigationJob?.cancel()
        navigationJob = viewModelScope.launch {
            simulateNavigation(context)
        }
    }

    fun arrivedAtStation(context: Context) {
        LoggingSystem.logEvent(
            LogEvent(
                eventType = "ARRIVED_AT_STATION",
                methodId = _uiState.value.selectedMethod?.methodId ?: 0,
                stepIndex = _uiState.value.currentStepIndex,
                stationId = _uiState.value.currentStation?.id ?: ""
            )
        )

        navigationJob?.cancel()
        HapticUtils.triggerHaptic(context, Direction.ARRIVED)

        _uiState.value = _uiState.value.copy(
            currentState = ExperimentState.AT_STATION,
            navigationDirection = Direction.ARRIVED
        )
    }

    fun confirmPick(context: Context) {
        LoggingSystem.logEvent(
            LogEvent(
                eventType = "PICK_CONFIRMED",
                methodId = _uiState.value.selectedMethod?.methodId ?: 0,
                stepIndex = _uiState.value.currentStepIndex,
                stationId = _uiState.value.currentStation?.id ?: ""
            )
        )

        HapticUtils.triggerConfirmation(context)

        val nextStep = _uiState.value.currentStepIndex + 1
        if (nextStep < _uiState.value.totalSteps) {
            _uiState.value = _uiState.value.copy(
                currentStepIndex = nextStep,
                currentStation = _uiState.value.selectedMethod!!.steps[nextStep].station,
                currentState = ExperimentState.SHOW_TASK,
                simulatedStation = Station("SPL-000", 0, 0, 0)
            )
            showCurrentTask(context)
        } else {
            finishExperiment(context)
        }
    }

    fun reportError(errorType: ErrorType, context: Context) {
        LoggingSystem.logEvent(
            LogEvent(
                eventType = "ERROR_REPORTED",
                methodId = _uiState.value.selectedMethod?.methodId ?: 0,
                stepIndex = _uiState.value.currentStepIndex,
                stationId = _uiState.value.currentStation?.id ?: "",
                errorType = errorType.name
            )
        )

        val currentErrors = _uiState.value.errors.toMutableList()
        currentErrors.add(errorType)

        _uiState.value = _uiState.value.copy(
            currentState = ExperimentState.ERROR_REPORT,
            errors = currentErrors,
            errorReportMessage = "Error logged: ${errorType.name}"
        )
    }

    fun continueAfterError(context: Context) {
        val nextStep = _uiState.value.currentStepIndex + 1
        if (nextStep < _uiState.value.totalSteps) {
            _uiState.value = _uiState.value.copy(
                currentStepIndex = nextStep,
                currentStation = _uiState.value.selectedMethod!!.steps[nextStep].station,
                currentState = ExperimentState.SHOW_TASK,
                simulatedStation = Station("SPL-000", 0, 0, 0)
            )
            showCurrentTask(context)
        } else {
            finishExperiment(context)
        }
    }

    fun finishExperiment(context: Context) {
        LoggingSystem.logEvent(
            LogEvent(
                eventType = "EXPERIMENT_FINISHED",
                methodId = _uiState.value.selectedMethod?.methodId ?: 0
            )
        )

        navigationJob?.cancel()
        timerJob?.cancel()

        LoggingSystem.saveLogToFile(context)

        _uiState.value = _uiState.value.copy(
            currentState = ExperimentState.SUMMARY
        )
    }

    fun resetExperiment() {
        navigationJob?.cancel()
        timerJob?.cancel()
        LoggingSystem.clearLogs()
        _uiState.value = UIState()
    }

    // ===== PRIVATE HELPERS =====
    private fun showCurrentTask(context: Context) {
        LoggingSystem.logEvent(
            LogEvent(
                eventType = "TASK_SHOWN",
                methodId = _uiState.value.selectedMethod?.methodId ?: 0,
                stepIndex = _uiState.value.currentStepIndex,
                stationId = _uiState.value.currentStation?.id ?: ""
            )
        )
    }

    private suspend fun simulateNavigation(context: Context) {
        val targetStation = _uiState.value.currentStation ?: return
        var simulated = _uiState.value.simulatedStation ?: Station("SPL-000", 0, 0, 0)

        while (simulated != targetStation) {
            delay(1000)

            val direction = getNextDirection(simulated, targetStation)
            if (direction == Direction.ARRIVED) {
                arrivedAtStation(context)
                break
            }

            HapticUtils.triggerHaptic(context, direction)
            simulated = moveOneStep(simulated, direction)

            LoggingSystem.logEvent(
                LogEvent(
                    eventType = "NAVIGATION_STEP",
                    methodId = _uiState.value.selectedMethod?.methodId ?: 0,
                    stepIndex = _uiState.value.currentStepIndex,
                    stationId = _uiState.value.currentStation?.id ?: "",
                    details = "Direction: ${direction.name}, Position: (${simulated.row}, ${simulated.col})"
                )
            )

            _uiState.value = _uiState.value.copy(
                simulatedStation = simulated,
                navigationDirection = direction,
                navigationText = directionToText(direction)
            )
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        startTime = System.currentTimeMillis()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val elapsed = ((System.currentTimeMillis() - startTime) / 1000).toInt()
                _uiState.value = _uiState.value.copy(elapsedSeconds = elapsed)
            }
        }
    }
}