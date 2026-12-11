
package org.firstinspires.ftc.teamcode.opmodes.testop;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.telemetry.Telemetry;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextUtility;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextUtility(name = "Arducam Test")
public class ArducamTestOp extends NextOpMode {

	private final HazmatRobot robot;

	public ArducamTestOp(HazmatRobot robot) {
		super(robot);
		this.robot = robot;
		robot.getFollower().setPose(new Pose(55.2, 8.2, Math.toRadians(180)));
		robot.getArducam().init(hardwareMap);
		robot.setActiveOpMode(this);
	}

	@Override
	public void start() {
		CommandGamepad gp1 = new CommandGamepad(gamepad1);

		gp1.x().onTrue(
			instant(() -> {
				Pose visionPose = robot.getArducam().getPedroPose();
				if (visionPose != null) {
					robot.setPose(visionPose);
					Telemetry.log("Relocalization", "SUCCESS");
					Telemetry.log("Vision Pose", visionPose);
				} else {
					Telemetry.log("Relocalization", "FAILED");
					Telemetry.log("Reason", "No valid AprilTag pose");
				}
			})
		);
	}

	@Override
	public void periodic() {
		robot.startRobotCentricDrive(gamepad1);
		robot.getArducam().update();
		telemetry.addData("Can see april tag", robot.getArducam().canSeeTag());
		telemetry.addData("Relocalize point", robot.getArducam().getPedroPose());
		telemetry.update();
	}

	@Override
	public void end() {
		robot.getArducam().stop();
	}
}
