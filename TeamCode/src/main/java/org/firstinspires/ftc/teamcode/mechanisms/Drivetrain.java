package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.data.Config;

import java.util.function.Supplier;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.telemetry.Telemetry;
import dev.nextftc.robot.drive.DriveCommands;

public class Drivetrain implements Mechanism {
	public final NextMotor frontLeft = new NextMotor("frontLeft");
	public final NextMotor frontRight = new NextMotor("frontRight");
	public final NextMotor backLeft = new NextMotor("backLeft");
	public final NextMotor backRight = new NextMotor("backRight");

	public Drivetrain() {
		frontLeft.setDirection(NextMotor.Direction.REVERSE);
		frontRight.setDirection(NextMotor.Direction.REVERSE);
		backLeft.setDirection(NextMotor.Direction.REVERSE);
		backRight.setDirection(NextMotor.Direction.FORWARD);

//		frontLeft.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
//		backLeft.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
//		frontRight.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
//		frontLeft.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
	}

	public void debug() {
		Telemetry.log("FL -", frontLeft.getThrottle());
		Telemetry.log("FR -", frontRight.getThrottle());
		Telemetry.log("BL -", backLeft.getThrottle());
		Telemetry.log("BR -", backRight.getThrottle());
	}
	public void startDrive(Gamepad gamepad, Supplier<Double> heading) {
		double offset = Alliance.currentAlliance == Alliance.RED ? Math.PI / 2 : Math.PI * 1.5;

		DriveCommands.mecanumDriveFieldCentric(
			frontLeft, frontRight, backLeft, backRight,
			gamepad,
			() -> heading.get() + offset
		).schedule();
	}

	public void startDrive(Gamepad gamepad) {
		DriveCommands.mecanumDrive(
			frontLeft,
			frontRight,
			backLeft,
			backRight,
			gamepad
		).schedule();
	}
}