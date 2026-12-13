package org.firstinspires.ftc.teamcode.opmode.tests

import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.algorithm.Foresight
import com.pedropathing.follower.Follower
import com.pedropathing.follower.ManualDrive
import com.pedropathing.math.Pose
import com.pedropathing.math.Vector2D
import com.pedropathing.revhub.drivetrains.Mecanum
import com.pedropathing.revhub.localizers.PinpointLocalizer
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.Gamepad
import org.firstinspires.ftc.teamcode.pedro.Constants
import org.firstinspires.ftc.teamcode.subsystem.Poses

@TeleOp(name = "Drive Test", group = "Tests")
class DriveTest : OpMode() {
    val panelsTelemetry = PanelsTelemetry.telemetry
    val follower: Follower by lazy {
        with (Constants) {
            Follower(
                PinpointLocalizer(hardwareMap, pinpointConfig),
                Mecanum(hardwareMap, mecanumConfig),
                Foresight(foresightConfig)
            )
        }
    }
    var perspective: Perspective = Perspective.RED

    override fun init() {
        follower
    }

    override fun init_loop() {
        telemetry.addData("Perspective", perspective.name)
        perspective = when {
            gamepad1.dpad_left -> Perspective.BLUE
            gamepad1.dpad_right -> Perspective.RED
            gamepad1.dpad_up -> Perspective.OPPOSITE
            gamepad1.dpad_down -> Perspective.AUDIENCE
            else -> perspective
        }
    }

    override fun loop() {
        setLocalDrivePowers()
        tickSubsystems()
        addTelemetry()
        controlResetPosition()
    }
    enum class Perspective {
        RED,
        AUDIENCE,
        BLUE,
        OPPOSITE
    }
    fun setAbsoluteDrivePowers() {
        val forward = when (perspective) {
            Perspective.RED -> -gamepad1.left_stick_y
            Perspective.AUDIENCE -> gamepad1.left_stick_x
            Perspective.BLUE -> gamepad1.left_stick_y
            Perspective.OPPOSITE -> -gamepad1.left_stick_x
        }.toDouble()
        val lateral = when (perspective) {
            Perspective.RED -> gamepad1.left_stick_x
            Perspective.AUDIENCE -> gamepad1.left_stick_y
            Perspective.BLUE -> -gamepad1.left_stick_x
            Perspective.OPPOSITE -> -gamepad1.left_stick_y
        }.toDouble()
        follower.manual(
            ManualDrive.fieldCentric(
                forward,
                lateral,
                gamepad1.right_stick_x.toDouble(),
                follower.pose().heading()
            )
        )
    }
    fun setLocalDrivePowers() {
        follower.manual(
            -gamepad1.left_stick_y.toDouble(),
            (gamepad1.right_trigger - gamepad1.left_trigger).toDouble(),
            -gamepad1.left_stick_x.toDouble()
        )
    }
    fun tickSubsystems() {
        follower.update()
        Poses.currentPose = follower.pose()
    }
    fun controlResetPosition() {
        if (gamepad1.start && gamepad2.start) {
            val vec = follower.pose().toVector2D()
            val distanceToLeft = vec.x() - 9.0
            val distanceToRight = 135.0 - vec.x()
            val distanceToBottom = vec.y() - 9.0
            val distanceToTop = 135.0 - vec.y()
            val roundedVec = Vector2D.cartesian(
                if (distanceToLeft < distanceToRight) 9.0 else 135.0,
                if (distanceToBottom < distanceToTop) 9.0 else 135.0
            )

            val roundedHeading = Math.toRadians(when (Math.toDegrees(follower.pose().heading())) {
                in -180.0..<-135.0 -> 180.0
                in -135.0..<-45.0 -> -90.0
                in -45.0..<45.0 -> 0.0
                in 45.0..<135.0 -> 90.0
                in 135.0..180.0 -> 180.0
                else -> 0.0
            })
            follower.setPose(
                Pose(roundedVec.x(), roundedVec.y(), roundedHeading)
            )
            gamepad1.runRumbleEffect(Gamepad.RumbleEffect.Builder().addStep(1.0, 1.0, 100).build())
            gamepad2.runRumbleEffect(Gamepad.RumbleEffect.Builder().addStep(1.0, 1.0, 100).build())
        }
    }
    fun addTelemetry() {
        with (panelsTelemetry) {
            addData("X", "${follower.pose().x()} Inches")
            addData("Y", "${follower.pose().y()} Inches")
            addData("Heading", "${Math.toDegrees(follower.pose().heading())} Degrees")
            update(telemetry)
        }
    }
}