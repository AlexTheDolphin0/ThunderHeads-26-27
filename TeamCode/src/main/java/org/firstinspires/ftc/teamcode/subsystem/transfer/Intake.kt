package org.firstinspires.ftc.teamcode.subsystem.transfer

import com.bylazar.configurables.annotations.Configurable
import com.qualcomm.robotcore.hardware.Servo

class Intake(
    val servo: Servo
) {
    companion object {
        val WIGGLE_DISTANCE: Double = 0.01
        val WIGGLE_PERIOD_MS: Double = 200.0
        val MILLIS_BEFORE_UP = 250.0
    }
    enum class Mode(val position: Double) {
        UP(0.6),
        DOWN(0.16),
        FURTHER_DOWN(0.1),
        DESCORER(0.19),
    }
    var mode: Mode = Mode.UP
        set(mode) {
            field = mode
            millisSinceModeChange = 0.0
            servo.position = mode.position
        }
    var millisSinceModeChange: Double = 0.0
    fun tick(deltaTimeMillis: Double, milliseconds: Double) {
        millisSinceModeChange += deltaTimeMillis
        if (mode == Mode.DESCORER) {
            servo.wiggle(mode.position, milliseconds)
        }
    }

    private fun Servo.wiggle(nonWigglePosition: Double, milliseconds: Double) {
        val wiggleUp = milliseconds % WIGGLE_PERIOD_MS < WIGGLE_PERIOD_MS / 2
        this.position = nonWigglePosition + when {
            wiggleUp -> WIGGLE_DISTANCE
            else -> -WIGGLE_DISTANCE
        }
    }

    fun up() {
        mode = Mode.UP
    }

    fun down() {
        mode = Mode.DOWN
    }

    fun descorer() {
        mode = Mode.DESCORER
    }
}