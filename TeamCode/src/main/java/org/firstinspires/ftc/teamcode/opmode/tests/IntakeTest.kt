package org.firstinspires.ftc.teamcode.opmode.tests

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.Servo
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.teamcode.subsystem.transfer.Deflowerer
import org.firstinspires.ftc.teamcode.subsystem.transfer.Intake

@TeleOp(name = "Intake Test", group = "Tests")
class IntakeTest : OpMode() {
    val intake by lazy {
        Intake(hardwareMap["intake"] as Servo)
    }
    val deflowerer by lazy {
        Deflowerer(
            hardwareMap["deflowerer"] as Servo
        )
    }
    val elapsedTime = ElapsedTime()
    var latestMilli: Double = 0.0
    override fun init() {

    }
    override fun start() {
        elapsedTime.reset()
    }

    override fun loop() {
        if (gamepad1.xWasPressed()) intake.mode = when (intake.mode) {
            Intake.Mode.UP -> Intake.Mode.DOWN
            Intake.Mode.DOWN -> Intake.Mode.FURTHER_DOWN
            Intake.Mode.FURTHER_DOWN -> Intake.Mode.UP
            Intake.Mode.DESCORER -> Intake.Mode.DESCORER
        }
        if (gamepad1.leftBumperWasPressed()) deflowerer.mode = when (deflowerer.mode) {
            Deflowerer.Mode.UP -> Deflowerer.Mode.DOWN.also { intake.mode = Intake.Mode.DESCORER }
            Deflowerer.Mode.DOWN -> Deflowerer.Mode.UP.also { intake.mode = Intake.Mode.DOWN }
        }
        deflowerer.tick(elapsedTime.milliseconds())
        intake.tick(elapsedTime.milliseconds() - latestMilli, elapsedTime.milliseconds())
        telemetry.addData("Intake Mode", intake.mode.name)
        telemetry.addData("Intake Position", intake.servo.position)

        latestMilli = elapsedTime.milliseconds()
    }
}