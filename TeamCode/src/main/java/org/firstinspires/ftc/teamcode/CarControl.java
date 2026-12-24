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

@TeleOp(name="Car Control", group="Current")
public class CarControl extends FtcOpMode {
    // --- Shooter servo state (spec: D-pad Up/Down = servo direction) ---
    private static final double SERVO_STEP = 0.05;
    private static final double SERVO_MIN  = 0.0;
    private static final double SERVO_MAX  = 0.25;
    private double shooterServoPosition = 0.5; // start centered

    private double distFromCenter;

    private double xPos = 0, yPos = 0, rPos = 0;

    GoBildaPinpointDriver pinpoint;

    int port;

    @Override
    public void customInit() {
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        pinpoint.setOffsets(-84.0, -168.0, DistanceUnit.MM); //these are tuned for 3110-0002-0001 Product Insight #1

        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);

        pinpoint.resetPosAndIMU();

        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));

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
                    pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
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
        gamepadConfig.on(gamepad2)
                .onClick(Button.OPTIONS, () -> {
                    pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, -79.6516, 51.7232, AngleUnit.DEGREES, 0));
                });

        /*port = FtcWebServer.initServer(9371, this);
        FtcWebServer.server.on("/x", exchange -> exchange.send(String.valueOf(xPos)))
                .on("/y", exchange -> exchange.send(String.valueOf(yPos)))
                .on("/r", exchange -> exchange.send(String.valueOf(rPos)))
                .on("/status", "OK").start();*/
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

    @Override
    public void run() {
        pinpoint.update();
        Pose2D pose2D = pinpoint.getPosition();

        xPos = pose2D.getX(DistanceUnit.INCH);
        yPos = pose2D.getY(DistanceUnit.INCH);
        rPos = pose2D.getHeading(AngleUnit.DEGREES);

        telemetry.addData("X coordinate (IN)", xPos);
        telemetry.addData("Y coordinate (IN)", yPos);
        telemetry.addData("Heading angle (DEGREES)", rPos);
        telemetry.addData("PORT", port);

        distFromCenter = Math.sqrt(Math.pow(0 - yPos, 2) + Math.pow(0 - xPos, 2));

        telemetry.addData("Dist", distFromCenter);

        hardwareUtils.shooterSys.setShooterSpeed(2.89916*(distFromCenter) + 640.73529);
        hardwareUtils.setServoPosition(0.00680672*(distFromCenter) - 0.185882);
    }
}
