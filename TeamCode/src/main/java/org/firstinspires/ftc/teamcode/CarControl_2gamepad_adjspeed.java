package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.framework.FtcOpMode;
import org.firstinspires.ftc.teamcode.framework.GamepadConfig.*;
@TeleOp(name = "Car Control - 2 Gamepad (Shooter Speed Adjustable)", group = "FTC_Old")
public class CarControl_2gamepad_adjspeed extends FtcOpMode {
    @Override
    public void customInit() {
        gamepadConfig.on(gamepad1)
                .track(Axis.LEFT_STICK_Y, this::setDriveY)
                .track(Axis.LEFT_STICK_X, this::setDriveX)
                .track(Axis.RIGHT_STICK_X, this::setDriveRx)
                .onClick(Button.A, () -> setSpeedMode("Precision"))
                .onClick(Button.B, () -> setSpeedMode("Slow"))
                .onClick(Button.X, () -> setSpeedMode("Fast"))
                .onClick(Button.Y, () -> setSpeedMode("Turbo"))
                .onClick(Button.OPTIONS, hardwareUtils::resetIMU)
                .onClick(Button.LEFT_BUMPER, hardwareUtils.shooterSys::unjam)
                .onRelease(Button.LEFT_BUMPER, hardwareUtils.shooterSys::stopShooting)
                .onClick(Button.RIGHT_BUMPER, hardwareUtils.shooterSys::startIndexer)
                .onRelease(Button.RIGHT_BUMPER, hardwareUtils.shooterSys::stopIndexer);

        gamepadConfig.on(gamepad2)
                .onClick(Axis.LEFT_TRIGGER, hardwareUtils.shooterSys::startShooter)
                .onRelease(Axis.LEFT_TRIGGER, hardwareUtils.shooterSys::stopShooter)
                .onClick(Axis.RIGHT_TRIGGER, hardwareUtils.shooterSys::reverseShooter)
                .onRelease(Axis.RIGHT_TRIGGER, hardwareUtils.shooterSys::stopShooter)
                .onClick(Button.RIGHT_BUMPER, hardwareUtils.shooterSys::increaseShooterSpeed)
                .onClick(Button.LEFT_BUMPER, hardwareUtils.shooterSys::decreaseShooterSpeed);
    }
}