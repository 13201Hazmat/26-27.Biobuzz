package org.firstinspires.ftc.teamcode.opmodes.testop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Utility(name = "Drive Train Debug")
public class DriveTrainDebug extends LinearOpMode {
	@Override
	public void runOpMode() throws InterruptedException {
		// Declare our motors
		// Make sure your ID's match your configuration
		DcMotor frontLeftMotor = hardwareMap.dcMotor.get("frontLeft");
		DcMotor backLeftMotor = hardwareMap.dcMotor.get("backLeft");
		DcMotor frontRightMotor = hardwareMap.dcMotor.get("frontRight");
		DcMotor backRightMotor = hardwareMap.dcMotor.get("backRight");

		waitForStart();

		if (isStopRequested())
			return;

		while (opModeIsActive()) {
			if (gamepad1.dpad_up) {
				frontLeftMotor.setPower(0.5);
			} else {
				frontLeftMotor.setPower(0.0);
			}

			if (gamepad1.dpad_down) {
				backLeftMotor.setPower(0.5);
			} else {
				backLeftMotor.setPower(0.0);
			}

			if (gamepad1.dpad_right) {
				frontRightMotor.setPower(0.5);
			} else {
				frontRightMotor.setPower(0.0);
			}

			if (gamepad1.dpad_left) {
				backRightMotor.setPower(0.5);
			} else {
				backRightMotor.setPower(0.0);
			}
		}
	}
}