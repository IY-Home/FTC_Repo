package org.firstinspires.ftc.teamcode.framework;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.framework.RobotConfig.Device;
import static org.firstinspires.ftc.teamcode.framework.RobotConfig.*;

import java.util.Map;
import java.util.function.Supplier;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.IntStream;

public class HardwareUtils {
    public final DcMotor frontLeft, frontRight, backLeft, backRight;
    public final Servo leftServo, rightServo, intakeServo;
    public final IMU imu;
    private final org.firstinspires.ftc.robotcore.external.Telemetry debug;
    private final Config config;
    public final ShooterSystem shooterSys;
    private final Supplier<Boolean> isOpModeActive;

    static class Config {
        private Map<Device, String> deviceMap;
        private double moveSpeed;
        private double shooterSpeed;
        private double intakeSpeed;
        private final com.qualcomm.robotcore.hardware.HardwareMap hardwareMap;
        private final org.firstinspires.ftc.robotcore.external.Telemetry debug;



        public Config(com.qualcomm.robotcore.hardware.HardwareMap hardwareMap, org.firstinspires.ftc.robotcore.external.Telemetry debug) {
            this.hardwareMap = hardwareMap;
            this.debug = debug;
            debug("Created HardwareUtils.Config");
        }

        public DcMotor createMotor(Device motorName) {
            debug("Creating motor: " + motorName);
            try {
                String motorPath = deviceMap.get(motorName);
                DcMotor motor = hardwareMap.dcMotor.get(motorPath);
                return motor;
            } catch (Exception e) {
                debug("Encountered " + e.getClass().getSimpleName() + ": " + e.getMessage());
                return null;
            }
        }

        public <T extends com.qualcomm.robotcore.hardware.HardwareDevice> T createDevice(Class<T> clazz, Device deviceName) {
            debug("Creating device: " + deviceName);
            try {
                 String devicePath = deviceMap.get(deviceName);
                return hardwareMap.get(clazz, devicePath);
            } catch (Exception e) {
                debug("Encountered " + e.getClass().getSimpleName() + ": " + e.getMessage());
                return null;
            }
        }

        public double getMoveSpeed() {
            return moveSpeed;
        }

        public Config setMoveSpeed(double moveSpeed) {
            this.moveSpeed = moveSpeed;
            return this;
        }

        public double getShooterSpeed() {
            return shooterSpeed;
        }

        public Config setShooterSpeed(double shooterSpeed) {
            this.shooterSpeed = shooterSpeed;
            return this;
        }

        public double getIntakeSpeed() {
            return intakeSpeed;
        }

        public Config setIntakeSpeed(double intakeSpeed) {
            this.intakeSpeed = intakeSpeed;
            return this;
        }

        public Map<Device, String> getDeviceMap() {
            return deviceMap;
        }

        public Config setDeviceMap(Map<Device, String> deviceMap) {
            this.deviceMap = deviceMap;
            return this;
        }

        void debug(String message) {
            this.debug.addLine(message);
            debug.update();
        }
    }

    public HardwareUtils(com.qualcomm.robotcore.hardware.HardwareMap hardwareMap, org.firstinspires.ftc.robotcore.external.Telemetry debug, Supplier<Boolean> isOpModeActive) {
        this.debug = debug;
        this.isOpModeActive = isOpModeActive;

        this.config = new Config(hardwareMap, debug)
                .setDeviceMap(deviceMap)
                .setMoveSpeed(INITIAL_MOVE_SPEED)
                .setShooterSpeed(INITIAL_SHOOTER_SPEED)
                .setIntakeSpeed(INITIAL_INTAKE_SPEED);

        this.frontLeft = config.createMotor(Device.FRONT_LEFT);
        this.frontRight = config.createMotor(Device.FRONT_RIGHT);
        this.backLeft = config.createMotor(Device.BACK_LEFT);
        this.backRight = config.createMotor(Device.BACK_RIGHT);

        this.leftServo  = USE_SERVO ? config.createDevice(Servo.class, Device.LEFT_SERVO) : null;
        this.rightServo = USE_SERVO ? config.createDevice(Servo.class, Device.RIGHT_SERVO) : null;
        this.intakeServo = USE_SERVO ? config.createDevice(Servo.class, Device.INTAKE_SERVO) : null;
        this.imu = USE_IMU ? config.createDevice(IMU.class, Device.IMU) : null;

        initDevices();

        this.shooterSys = new ShooterSystem(config);
        shooterSys.init();
        debug("Created HardwareUtils");
    }

    public HardwareUtils increaseMoveSpeed(double by) {
        config.setMoveSpeed(Math.min(MAX_MOVE_SPEED, config.getMoveSpeed() + by));
        debug("Increasing move speed by " + by + ", new speed " + config.getMoveSpeed());
        return this;
    }

    public HardwareUtils decreaseMoveSpeed(double by) {
        config.setMoveSpeed(Math.max(MIN_MOVE_SPEED, config.getMoveSpeed() - by));
        debug("Decreasing move speed by " + by + ", new speed " + config.getMoveSpeed());
        return this;
    }

    public HardwareUtils increaseMoveSpeed() {
        return this.increaseMoveSpeed(MOVE_ADJUST_AMOUNT);
    }

    public HardwareUtils decreaseMoveSpeed() {
        return this.decreaseMoveSpeed(MOVE_ADJUST_AMOUNT);
    }

    public HardwareUtils setMoveSpeed(double speed) {
        config.setMoveSpeed(Math.min(MAX_MOVE_SPEED, Math.max(MIN_MOVE_SPEED, speed)));
        debug("Setting move speed to " + speed + ", new speed " + config.getMoveSpeed());
        return this;
    }

    public double getMoveSpeed() {
        return config.getMoveSpeed();
    }

    public double getFrontLeftSpeed() {
        return frontLeft.getPower();
    }

    public double getFrontRightSpeed() {
        return frontRight.getPower();
    }

    public double getBackLeftSpeed() {
        return backLeft.getPower();
    }

    public double getBackRightSpeed() {
        return backRight.getPower();
    }
    public double getHeading() {
        return imu == null ? 0 : imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }

    public double getHeadingRadians() {
        return imu == null ? 0 : imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
    }

    public double getPitch() {
        return imu == null ? 0 : imu.getRobotYawPitchRollAngles().getPitch(AngleUnit.DEGREES);
    }

    public double getRoll() {
        return imu == null ? 0 : imu.getRobotYawPitchRollAngles().getRoll(AngleUnit.DEGREES);
    }


    private boolean anyNull(Object... objects) {
        // 1. Safety check for the array itself
        if (objects == null || objects.length == 0) return true;

        // 2. Stream directly from the array and check for any nulls
        return Arrays.stream(objects).anyMatch(Objects::isNull);
    }
    private String anyNullMessage(Object... objects) {
        // 1. Safety check for the array itself
        if (objects == null || objects.length == 0) {
            return "Empty";
        }

        // 2. Stream the indices and find the first index where the element is null
        int nullIndex = IntStream.range(0, objects.length)
                .filter(i -> Objects.isNull(objects[i]))
                .findFirst()
                .orElse(-1); // Returns -1 if no null is found

        // 3. Return the index message or the success message
        if (nullIndex != -1) {
            return "Null found at index: " + nullIndex;
        }

        return "None are null";
    }



    private void initDevices() {
        // Set motor directions
        for (Device motor : reversedMotors) {
            config.createMotor(motor).setDirection(DcMotorSimple.Direction.REVERSE);
        }

        // Set brake mode for better control
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        if (imu != null) imu.initialize(imuParameters);
    }

    // Drive
    public void drive(double y, double x, double rx) {
        double oldX = x;
        x = -y;
        y = -oldX;
        rx = -rx;

        // Apply deadzone to prevent stick drift
        if (Math.abs(y) < 0.05) y = 0;
        if (Math.abs(x) < 0.05) x = 0;
        if (Math.abs(rx) < 0.05) rx = 0;

        double rotX, rotY;
        if (imu == null) {
            // Robot-centric: no rotation transformation
            rotX = x;
            rotY = y;
        } else {
            // Field-centric: transform based on robot heading
            double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
            double cos = Math.cos(-botHeading);
            double sin = Math.sin(-botHeading);
            rotY =  y * cos + x * sin;
            rotX = -y * sin + x * cos;
        }

        // Normalize to prevent motor clipping
        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rx), 1);
        double frontLeftPower = (rotY + rotX + rx) / denominator * config.getMoveSpeed();
        double backLeftPower = (rotY - rotX + rx) / denominator * config.getMoveSpeed();
        double frontRightPower = (rotY - rotX - rx) / denominator * config.getMoveSpeed();
        double backRightPower = (rotY + rotX - rx) / denominator * config.getMoveSpeed();

        // Set motor powers
        frontLeft.setPower(frontLeftPower);
        backLeft.setPower(backLeftPower);
        frontRight.setPower(frontRightPower);
        backRight.setPower(backRightPower);
    }

    /**
     * Stop all drivetrain motors immediately.
     */
    public void stopDrivetrain() {
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }

    /**
     * Drive straight forward/backward for a specific distance (in inches).
     * Uses time-based approximation.
     */
    public void driveStraight(double inches, double speed) {
        double timeSeconds = Math.abs(inches / (24.0 * speed));
        drive(speed * Math.signum(inches), 0, 0);
        sleep((long)(timeSeconds * 1000));
        stopDrivetrain();
    }

    /**
     * Strafe left/right for a specific distance (in inches).
     */
    public void strafe(double inches, double speed) {
        double timeSeconds = Math.abs(inches / (24.0 * speed));
        drive(0, speed * Math.signum(inches), 0);
        sleep((long)(timeSeconds * 1000));
        stopDrivetrain();
    }

    /**
     * Turn to a specific absolute angle using the IMU.
     */
    public void turnTo(double targetAngleDegrees) {
        if (imu == null) return;
        double currentAngle = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        double error = targetAngleDegrees - currentAngle;

        while (error > 180) error -= 360;
        while (error < -180) error += 360;

        double turnPower = (error > 0) ? 0.3 : -0.3;

        // Turn in place
        double y = 0, x = 0, rx = turnPower;
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
        double frontLeftPower = (y + x + rx) / denominator * 0.5;
        double backLeftPower = (y - x + rx) / denominator * 0.5;
        double frontRightPower = (y - x - rx) / denominator * 0.5;
        double backRightPower = (y + x - rx) / denominator * 0.5;

        frontLeft.setPower(frontLeftPower);
        backLeft.setPower(backLeftPower);
        frontRight.setPower(frontRightPower);
        backRight.setPower(backRightPower);

        ElapsedTime timer = new ElapsedTime();
        while (isOpModeActive.get() && timer.seconds() < 3) {
            currentAngle = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            error = targetAngleDegrees - currentAngle;
            while (error > 180) error -= 360;
            while (error < -180) error += 360;
            if (Math.abs(error) < 2) break;
        }
        stopDrivetrain();
    }

    public double getLeftServoPosition() {
        if (!USE_SERVO) return 0;
        return leftServo.getPosition();
    }

    public double getRightServoPosition() {
        if (!USE_SERVO) return 0;
        return rightServo.getPosition();
    }

    public void setServoPosition(double position) {
        if (!USE_SERVO) return;
        double setPosition = Math.max(MIN_SERVO_POS, Math.min(MAX_SERVO_POS, position));
        if (leftServo  != null) leftServo.setPosition(setPosition);
        if (rightServo != null) rightServo.setPosition(setPosition);
    }
    public void setLeftServoPosition(double position) {
        if (!USE_SERVO) return;
        double setPosition = Math.max(MIN_SERVO_POS, Math.min(MAX_SERVO_POS, position));
        if (leftServo  != null) leftServo.setPosition(setPosition);
    }

    public void setRightServoPosition(double position) {
        if (!USE_SERVO) return;
        double setPosition = Math.max(MIN_SERVO_POS, Math.min(MAX_SERVO_POS, position));
        if (rightServo != null) rightServo.setPosition(setPosition);
    }

    public double getIntakeServoPosition() {
        if (!USE_SERVO) return 0;
        return intakeServo.getPosition();
    }


    public void setIntakeServoPosition(double position) {
        if (!USE_SERVO) return;
        double setPosition = Math.max(MIN_INTAKE_SERVO_POS, Math.min(MAX_INTAKE_SERVO_POS, position));
        if (intakeServo != null) intakeServo.setPosition(setPosition);
    }

    // ==================== UTILITY FUNCTIONS ====================

    /**
     * Reset the IMU yaw to zero.
     */
    public void resetIMU() {
        if (imu != null) imu.resetYaw();
    }


    /**
     * Sleep helper (blocks the thread).
     */
    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void debug(String message) {
        this.debug.addLine(message);
        this.debug.update();
    }
}