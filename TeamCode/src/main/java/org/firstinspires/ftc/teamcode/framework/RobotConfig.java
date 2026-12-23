package org.firstinspires.ftc.teamcode.framework;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;

import java.util.HashMap;
import java.util.Map;

public class RobotConfig {
    public static final Map<Device, String> deviceMap;
    
    public static final double INITIAL_MOVE_SPEED;
    public static final double INITIAL_SHOOTER_SPEED;

    public static final double MIN_MOVE_SPEED, MAX_MOVE_SPEED,
            MIN_SHOOTER_SPEED, MAX_SHOOTER_SPEED, IDLE_SHOOTER_SPEED,
            MOVE_ADJUST_AMOUNT, SHOOTER_ADJUST_AMOUNT, INITIAL_INTAKE_SPEED, INDEXER_SPEED,
            MIN_SERVO_POS, MAX_SERVO_POS, MIN_INTAKE_SERVO_POS, MAX_INTAKE_SERVO_POS,
            P, I, D, F;

    public static final Map<String, Double> speedModes;

    public static final boolean USE_IMU, USE_INTAKE, USE_SERVO;

    public static final IMU.Parameters imuParameters;

    public static final Device[] reversedMotors;

    public enum Device {
        FRONT_LEFT, FRONT_RIGHT, BACK_LEFT, BACK_RIGHT, INDEXER, LEFT_SHOOTER, RIGHT_SHOOTER, LEFT_SERVO, RIGHT_SERVO, INTAKE_SERVO, INTAKE, IMU
    }

    static {
        USE_IMU = true;
        USE_INTAKE = true;
        USE_SERVO = true;
        deviceMap = new HashMap<>();
        speedModes = new HashMap<>();
        deviceMap.put(Device.FRONT_LEFT, "FL");
        deviceMap.put(Device.FRONT_RIGHT, "FR");
        deviceMap.put(Device.BACK_LEFT, "BL");
        deviceMap.put(Device.BACK_RIGHT, "BR");
        deviceMap.put(Device.INDEXER, "index");
        deviceMap.put(Device.LEFT_SHOOTER, "leftShooter");
        deviceMap.put(Device.RIGHT_SHOOTER, "rightShooter");
        if (USE_SERVO) {
            deviceMap.put(Device.LEFT_SERVO, "leftServo");
            deviceMap.put(Device.RIGHT_SERVO, "rightServo");
            deviceMap.put(Device.INTAKE_SERVO, "intakeServo");
        }
        if (USE_INTAKE) {
            deviceMap.put(Device.INTAKE, "intake"); }
        if (USE_IMU) {
            deviceMap.put(Device.IMU, "imu"); }
        imuParameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP));
        INITIAL_MOVE_SPEED = 0.5;
        INITIAL_SHOOTER_SPEED = 800;
        MIN_MOVE_SPEED = 0;
        MAX_MOVE_SPEED = 1;
        MIN_SHOOTER_SPEED = 100;
        MAX_SHOOTER_SPEED = 2100;
        IDLE_SHOOTER_SPEED = 200;
        MOVE_ADJUST_AMOUNT = 0.05;
        SHOOTER_ADJUST_AMOUNT = 100;
        INITIAL_INTAKE_SPEED = 0.8;
        INDEXER_SPEED = 1.0;
        MIN_SERVO_POS = 0.0;
        MAX_SERVO_POS = 0.3;
        MIN_INTAKE_SERVO_POS = 0.0;
        MAX_INTAKE_SERVO_POS = 0.205;

        P = 100;
        I = 3.5;
        D = 0.1;
        F = 0;

        reversedMotors = new Device[]{
                Device.FRONT_LEFT, Device.BACK_LEFT, Device.INTAKE, Device.LEFT_SHOOTER};
        speedModes.put("Slow", 0.50);
        speedModes.put("Normal", 0.75);
        speedModes.put("Fast", 1.0);

    }
/*
    public static Constants getConstants() {
        return new Constants() {
            public MecanumConfig drivetrainConfig() { return new MecanumConfig(
                    c -> {
                        c.frontLeftName.set(deviceMap.get(Device.FRONT_LEFT));
                        c.backLeftName.set(deviceMap.get(Device.BACK_LEFT));
                        c.frontRightName.set(deviceMap.get(Device.FRONT_RIGHT));
                        c.backRightName.set(deviceMap.get(Device.BACK_RIGHT));
                        for (Device device : reversedMotors) {
                            switch (device) {
                                case FRONT_LEFT: c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                                case FRONT_RIGHT: c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
                                case BACK_LEFT: c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                                case BACK_RIGHT: c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
                            }
                        }
                        c.manualBrakeMode.set(true);
                    }
            ); }
            public PinpointConfig localizerConfig() { return new PinpointConfig(
                    c -> {
                        c.name.set("pinpoint");
                        c.xPodOffset.set(2.187);
                        c.yPodOffset.set(-4.572);
                        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
                        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
                    }
            ); }
            public ForesightConfig foresightConfig() { return new ForesightConfig(
                    c -> {
                        Controller primaryTranslationalForward = Controller.proportional(0.3);
                        Controller secondaryTranslationalForward = Controller.proportional(0.1);
                        Controller primaryTranslationalLateral = Controller.proportional(0.3);
                        Controller secondaryTranslationalLateral = Controller.proportional(0.1);
                        c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                        c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
                        c.coast.set(Controller.proportionalFeedforward(0.010978350889324107));
                        c.brake.set(Controller.proportionalFeedforward(0.008731598255925491));
                        c.headingFeedback.set(Controller.proportional(5.258721785960744));
                        c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05642143125655298, 0.0063829525363003695));
                        c.linearBrakeCoefficients.set(Matrix.diag(0.10605894992901523, 0.08719146175596092));
                        c.quadraticBrakeCoefficients.set(Matrix.diag(0.0014663966976606565, 0.0013837064502458813));
                        c.maxAchievableForwardVelocity.set(72.72923108818539);
                        c.maxAchievableStrafeVelocity.set(52.34323936525474);
                        c.naturalForwardDeceleration.set(85.01144677379789);
                        c.naturalStrafeDeceleration.set(104.49787535782846);
                    }
            ); }
        };
    }*/
}
