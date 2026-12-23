package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.framework.AutoOp;

@Autonomous(name = "AutoOp (Red)", group = "FTC")
public class AutoOp_Red extends AutoOp {

    @Override
    protected void onSequenceStart() {
        totalSteps = 6;
        resetIMU();
        nextStep("Drive backward");
    }

    @Override
    protected void runSequence() {

    }
}