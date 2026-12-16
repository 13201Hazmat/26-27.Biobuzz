package org.firstinspires.ftc.teamcode.opmodes.testop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Drive Train Debug")
public class DriveTrainDebug extends OpMode {
    DcMotorEx frontLeft;
    DcMotorEx frontRight;
    DcMotorEx backLeft;
    DcMotorEx backRight;

    @Override
    public void init() {
         frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
         frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
         backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");
    }

    @Override
    public void loop() {
        if(gamepad1.dpad_up) {
            frontLeft.setPower(1.0);
        } else {
            frontLeft.setPower(0.0);
        }

        if(gamepad1.dpad_down) {
            frontRight.setPower(1.0);
        } else {
            frontRight.setPower(0.0);
        }

        if(gamepad1.dpad_right) {
            backLeft.setPower(1.0);
        } else {
            backLeft.setPower(0.0);
        }

        if(gamepad1.dpad_down) {
            backRight.setPower(1.0);
        } else {
            backRight.setPower(0.0);
        }
    }
}
