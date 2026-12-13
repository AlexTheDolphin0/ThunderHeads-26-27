package org.firstinspires.ftc.teamcode.opmode.tests

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.Servo

@TeleOp(name = "Hold Turret", group = "Tests")
class HoldTurret : OpMode() {
    val servos by lazy { listOf(
        hardwareMap["turretLeft"] as Servo,
        hardwareMap["turretMid"] as Servo,
        hardwareMap["turretRight"] as Servo
    ) }
    override fun init() {
        for (servo in servos) servo.position = 0.5
    }

    override fun loop() {
        for (servo in servos) servo.position = 0.5
    }
}