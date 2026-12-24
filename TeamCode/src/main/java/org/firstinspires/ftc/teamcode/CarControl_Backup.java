package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.framework.FtcOpMode;
import org.firstinspires.ftc.teamcode.framework.FtcWebServer;
import org.firstinspires.ftc.teamcode.framework.GamepadConfig.*;
import org.firstinspires.ftc.teamcode.framework.RobotConfig;

@TeleOp(name="Car Control (Manual)", group="Current")
public class CarControl_Backup extends FtcOpMode {
    // --- Shooter servo state (spec: D-pad Up/Down = servo direction) ---
    private static final double SERVO_STEP = 0.05;
    private static final double SERVO_MIN  = 0.0;
    private static final double SERVO_MAX  = 0.25;
    private double shooterServoPosition = 0.5; // start centered

    @Override
    public void customInit() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        if (!gamepadConfig.isEmpty()) return;

        // ================= GAMEPAD 1 — DRIVER =================
        gamepadConfig.on(gamepad1)
                .track(Axis.LEFT_STICK_Y,  this::setDriveX, Axis.EXPONENTIAL.andThen(Axis.REVERSED))
                .track(Axis.LEFT_STICK_X,  this::setDriveY, Axis.EXPONENTIAL)
                .track(Axis.RIGHT_STICK_X, this::setDriveRx, Axis.EXPONENTIAL.andThen(Axis.REVERSED))

                .onClick(Button.A, () -> setSpeedMode("Slow"))
                .onClick(Button.X, () -> setSpeedMode("Normal"))
                .onClick(Button.B, () -> setSpeedMode("Fast"))
                .onClick(Button.Y, hardwareUtils.shooterSys::unjam)
                .onRelease(Button.Y, hardwareUtils.shooterSys::stopShooting)

                .onClick(Button.START, hardwareUtils::resetIMU)
                .onClick(Button.OPTIONS, () -> {
                    hardwareUtils.resetIMU();
                })

                .onClick(Button.LEFT_BUMPER, () -> hardwareUtils.setIntakeServoPosition(0.25))
                .onRelease(Button.LEFT_BUMPER, () -> hardwareUtils.setIntakeServoPosition(0))

                .onClick(Axis.LEFT_TRIGGER,  hardwareUtils.shooterSys::startIntake)
                .onRelease(Axis.LEFT_TRIGGER, hardwareUtils.shooterSys::stopIntake)

                .onClick(Button.RIGHT_BUMPER,  hardwareUtils.shooterSys::startIndexer)
                .onRelease(Button.RIGHT_BUMPER, hardwareUtils.shooterSys::stopIndexer)

                .onClick(Axis.RIGHT_TRIGGER, hardwareUtils.shooterSys::toggleShooter)

                .onClick(Button.DPAD_LEFT,  hardwareUtils.shooterSys::decreaseShooterSpeed)
                .onClick(Button.DPAD_RIGHT, hardwareUtils.shooterSys::increaseShooterSpeed)
                .onClick(Button.DPAD_UP, this::servoUp)
                .onClick(Button.DPAD_DOWN, this::servoDown);
    }

    private void servoUp() {
        shooterServoPosition = clamp(shooterServoPosition + SERVO_STEP);
        hardwareUtils.setServoPosition(shooterServoPosition);
    }

    private void servoDown() {
        shooterServoPosition = clamp(shooterServoPosition - SERVO_STEP);
        hardwareUtils.setServoPosition(shooterServoPosition);
    }

    private double clamp(double v) {
        return Math.max(SERVO_MIN, Math.min(SERVO_MAX, v));
    }
}
