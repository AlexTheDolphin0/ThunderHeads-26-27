package org.firstinspires.ftc.teamcode.opmode.tests

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.teamcode.subsystem.shooter.turret.CRTurret
import org.firstinspires.ftc.teamcode.subsystem.shooter.turret.PTurret

@TeleOp(name = "Turret Test", group = "Tests")
class TurretTest : OpMode() {
    val turret by lazy {
        PTurret(
            servoLeft = hardwareMap["turretLeft"] as Servo,
            servoMid = hardwareMap["turretMid"] as Servo,
            servoRight = hardwareMap["turretRight"] as Servo,
        )
    }
    override fun init() {
    }

    override fun loop() {
        turret.angle += gamepad2.right_stick_x
    }
}