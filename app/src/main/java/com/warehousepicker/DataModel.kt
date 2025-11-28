package com.warehousepicker

import java.time.LocalDateTime

// ===== STATE MACHINE =====
enum class ExperimentState {
    SELECT_METHOD,
    SHOW_TASK,
    NAVIGATING,
    AT_STATION,
    ERROR_REPORT,
    SUMMARY
}

enum class Direction {
    FORWARD, LEFT, RIGHT, ARRIVED, NONE
}

enum class ErrorType {
    BROKEN_BOX, MISSING_BOX, WRONG_STATION
}

// ===== CORE DATA MODELS =====
data class Station(
    val id: String,
    val row: Int,
    val col: Int,
    val checkDigit: Int
)

data class PickStep(
    val station: Station,
    val boxCount: Int
)

data class MethodScript(
    val methodId: Int,
    val lpn: String,
    val steps: List<PickStep>
)

// ===== LOGGING =====
data class LogEvent(
    val timestamp: String = LocalDateTime.now().toString(),
    val participantId: String = "TEST_PARTICIPANT_001",
    val methodId: Int = 0,
    val stepIndex: Int = 0,
    val eventType: String,
    val stationId: String = "",
    val errorType: String? = null,
    val details: String = ""
)

// ===== UI STATE =====
data class UIState(
    val currentState: ExperimentState = ExperimentState.SELECT_METHOD,
    val selectedMethod: MethodScript? = null,
    val currentStepIndex: Int = 0,
    val totalSteps: Int = 0,
    val currentStation: Station? = null,
    val simulatedStation: Station? = null,
    val errors: MutableList<ErrorType> = mutableListOf(),
    val navigationDirection: Direction = Direction.NONE,
    val navigationText: String = "",
    val elapsedSeconds: Int = 0,
    val errorReportMessage: String = ""
)

// ===== HARDCODED METHODS =====
object ExperimentData {
    val METHOD_1 = MethodScript(
        methodId = 1,
        lpn = "LPN-ABC123",
        steps = listOf(
            PickStep(Station("SPL-115", 1, 1, 5), 5),
            PickStep(Station("SPL-225", 2, 2, 5), 7),
            PickStep(Station("SPL-335", 3, 3, 5), 9),
            PickStep(Station("SPL-445", 4, 4, 5), 6)
        )
    )

    val METHOD_2 = MethodScript(
        methodId = 2,
        lpn = "LPN-DEF456",
        steps = listOf(
            PickStep(Station("SPL-111", 1, 1, 1), 2),
            PickStep(Station("SPL-120", 1, 2, 0), 6),
            PickStep(Station("SPL-211", 2, 1, 1), 5),
            PickStep(Station("SPL-230", 2, 3, 0), 4),
            PickStep(Station("SPL-331", 3, 3, 1), 10),
            PickStep(Station("SPL-340", 3, 4, 0), 9),
            PickStep(Station("SPL-441", 4, 4, 1), 7),
            PickStep(Station("SPL-449", 4, 4, 9), 3)
        )
    )

    val METHOD_3 = MethodScript(
        methodId = 3,
        lpn = "LPN-GHI789",
        steps = listOf(
            PickStep(Station("SPL-114", 1, 1, 4), 3),
            PickStep(Station("SPL-224", 2, 2, 4), 10),
            PickStep(Station("SPL-334", 3, 3, 4), 8),
            PickStep(Station("SPL-444", 4, 4, 4), 4)
        )
    )

    val allMethods = listOf(METHOD_1, METHOD_2, METHOD_3)
}