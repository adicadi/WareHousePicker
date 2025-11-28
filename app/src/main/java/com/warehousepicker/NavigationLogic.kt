package com.warehousepicker

import kotlin.math.abs

fun getNextDirection(current: Station, target: Station): Direction {
    return when {
        current.row == target.row && current.col == target.col -> Direction.ARRIVED
        current.row < target.row -> Direction.FORWARD
        current.col < target.col -> Direction.RIGHT
        current.col > target.col -> Direction.LEFT
        else -> Direction.NONE
    }
}

fun moveOneStep(current: Station, direction: Direction): Station {
    return when (direction) {
        Direction.FORWARD -> current.copy(row = current.row + 1)
        Direction.LEFT -> current.copy(col = current.col - 1)
        Direction.RIGHT -> current.copy(col = current.col + 1)
        Direction.ARRIVED, Direction.NONE -> current
    }
}

fun directionToText(direction: Direction): String {
    return when (direction) {
        Direction.FORWARD -> "Move FORWARD"
        Direction.LEFT -> "Turn LEFT"
        Direction.RIGHT -> "Turn RIGHT"
        Direction.ARRIVED -> "ARRIVED at station"
        Direction.NONE -> "No direction"
    }
}

fun getHapticPattern(direction: Direction): LongArray {
    return when (direction) {
        Direction.FORWARD -> longArrayOf(0, 100) // 1 short
        Direction.LEFT -> longArrayOf(0, 100, 100, 100) // 2 short
        Direction.RIGHT -> longArrayOf(0, 300) // 1 long
        Direction.ARRIVED -> longArrayOf(0, 300, 100, 300) // 2 long
        Direction.NONE -> longArrayOf()
    }
}
