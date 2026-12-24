package org.firstinspires.ftc.teamcode.framework;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import static org.firstinspires.ftc.teamcode.framework.RobotConfig.*;

public class ShooterSystem implements Subsystem {
    public final DcMotor indexer, intake;
    public final DcMotorEx leftShooter, rightShooter;
    private final HardwareUtils.Config config;
    private boolean indexerOn, intakeOn, shooterOn;

    ShooterSystem(HardwareUtils.Config config) {
        this.config = config;
        this.indexer = config.createMotor(RobotConfig.Device.INDEXER);
        this.leftShooter = config.createDevice(DcMotorEx.class, RobotConfig.Device.LEFT_SHOOTER);
        this.rightShooter = config.createDevice(DcMotorEx.class, RobotConfig.Device.RIGHT_SHOOTER);
        this.intake = USE_INTAKE ? config.createMotor(Device.INTAKE) : null;
    }

    public double getLeftShooterSpeed() {
        return leftShooter.getVelocity();
    }

    public double getRightShooterSpeed() {
        return rightShooter.getVelocity();
    }

    public double getIndexerSpeed() {
        return indexer.getPower();
    }

    public double getIntakeSpeed() {
        return intake != null ? intake.getPower() : 0.0;
    }

    @Override
    public void init() {
        leftShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        indexer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Set Intake and Shooter motors
        leftShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftShooter.setDirection(DcMotor.Direction.REVERSE);
        rightShooter.setDirection(DcMotor.Direction.FORWARD);
        indexer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        leftShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(P, I, D, F));
        rightShooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(P, I, D, F));
    }


    // ==================== SHOOTER CORE FUNCTIONS ====================

    /**
     * Spin up the shooter at the configured speed.
     */
    public void startShooter() {
        double speed = config.getShooterSpeed();
        leftShooter.setVelocity(speed);
        rightShooter.setVelocity(speed);
        shooterOn = true;
    }

    /**
     * Stop the shooter.
     */
    public void stopShooter() {
        leftShooter.setVelocity(IDLE_SHOOTER_SPEED);
        rightShooter.setVelocity(IDLE_SHOOTER_SPEED);
        shooterOn = false;
    }

    /**
     * Spin the shooter backward (for unjamming).
     */
    public void reverseShooter() {
        double speed = config.getShooterSpeed();
        leftShooter.setVelocity(-speed);
        rightShooter.setVelocity(-speed);
        shooterOn = true;
    }

    /**
     * Run the indexer forward (feed a ball into the shooter).
     */
    public void startIndexer() {
        indexer.setPower(INDEXER_SPEED);
        intakeOn = true;
    }

    /**
     * Run the indexer backward (reverse a ball out).
     */
    public void reverseIndexer() {
        indexer.setPower(-INDEXER_SPEED);
        intakeOn = true;
    }

    /**
     * Stop the indexer.
     */
    public void stopIndexer() {
        indexer.setPower(0);
        intakeOn = false;
    }

    /**
     * Shoot a single ball by spinning the indexer for a fixed time.
     */
    public void shootOneBall() {
        startIntake();
        sleep(100);
        startIndexer();
        sleep(500);
        stopIndexer();
        stopIntake();
        sleep(200);
    }

    /**
     * Shoot multiple balls in sequence.
     */
    public void shootBalls(int count) {
        startShooter();
        sleep(1500); // Wait for shooter to spin up
        for (int i = 0; i < count; i++) {
            shootOneBall();
        }
        stopShooter();
    }

    // ==================== INTAKE CORE FUNCTIONS ====================

    /**
     * Spin up the intake at the configured speed.
     */
    public void startIntake() {
        if (intake == null) return;
        double speed = config.getIntakeSpeed();
        intake.setPower(speed);
        intakeOn = true;
    }

    public void startIntakeSafe() {
        if (intake == null) return;
        double speed = config.getIntakeSpeed();
        intake.setPower(speed);
        indexer.setPower(-(INDEXER_SPEED / 2));
        intakeOn = true;
        indexerOn = true;
    }


    /**
     * Stop the intake.
     */
    public void stopIntake() {
        if (intake == null) return;
        intake.setPower(0);
        intakeOn = false;
    }

    public void stopIntakeSafe() {
        if (intake == null) return;
        intake.setPower(0);
        indexer.setPower(0);
        intakeOn = false;
        indexerOn = false;
    }

    /**
     * Spin the intake backward (for unjamming).
     */
    public void reverseIntake() {
        if (intake == null) return;
        double speed = config.getIntakeSpeed();
        intake.setPower(-speed);
        intakeOn = true;
    }


    public void unjam() {
        reverseIntake();
        reverseShooter();
        reverseIndexer();
    }

    public void unjam(long sleepMillis) {
        reverseIntake();
        reverseShooter();
        reverseIndexer();
        sleep(sleepMillis);
        stopShooting();
    }

    public void stopShooting() {
        stopIntake();
        stopIndexer();
        stopShooter();
        shooterOn = false; indexerOn = false; intakeOn = false;
    }

    public void toggleShooter() {
        if (shooterOn) stopShooter();
        else startShooter();
    }

    public void toggleIndexer() {
        if (indexerOn) stopIndexer();
        else startIndexer();
    }

    public void toggleIntake() {
        if (intakeOn) stopIntake();
        else startIntake();
    }

    public void increaseShooterSpeed(double by) {
        config.setShooterSpeed(Math.min(MAX_SHOOTER_SPEED, config.getShooterSpeed() + by));
        config.debug("Increasing shooter speed by " + by + ", new speed " + config.getShooterSpeed());
    }

    public void decreaseShooterSpeed(double by) {
        config.setShooterSpeed(Math.max(MIN_SHOOTER_SPEED, config.getShooterSpeed() - by));
        config.debug("Decreasing shooter speed by " + by + ", new speed " + config.getShooterSpeed());
    }

    public void increaseShooterSpeed() {
        increaseShooterSpeed(SHOOTER_ADJUST_AMOUNT);
    }

    public void decreaseShooterSpeed() {
        decreaseShooterSpeed(SHOOTER_ADJUST_AMOUNT);
    }

    public void setShooterSpeed(double speed) {
        config.setShooterSpeed(Math.min(MAX_SHOOTER_SPEED, Math.max(MIN_SHOOTER_SPEED, speed)));
        if (shooterOn) {
            leftShooter.setVelocity(speed);
            rightShooter.setVelocity(speed);
        }
        //config.debug("Setting shooter speed to " + speed + ", new speed " + config.getShooterSpeed());
    }

    public double getTargetShooterSpeed() {
        return config.getShooterSpeed();
    }

    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
