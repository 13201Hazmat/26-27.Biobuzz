package org.firstinspires.ftc.teamcode.opmodes.auto.maxNoFlowerAuto;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.opmodes.auto.setup.BaseAuto;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextAutonomous;

@NextAutonomous(name = "Max No Flower Auto")
public class MaxNoFlowerAuto extends BaseAuto {
	private final MaxNoFlowerAutoPoses paths;

	public MaxNoFlowerAuto(HazmatRobot robot) {
		super(robot);
		paths = new MaxNoFlowerAutoPoses();
		Alliance.currentAlliance = Alliance.RED;
	}

	@Override
	public Command command() {
		return sequential(
			c.setTurretAngle(242),
			waitMs(1000),
			parallel(robot.getIntake().setForward(), robot.getTransfer().setForward()),
			c.launch(),
			waitMs(500),
			c.intakeAtSpeed(paths.startingPose_To_gardenIntakePose(), 0.4),
			waitMs(1000),
			c.move(paths.gardenIntakePose_To_shootPose()),
			c.setTurretAngle(200),
			c.launch(),
			c.move(paths.shootPose_To_beforeFarFlowerPose()),
			c.move(paths.shootPose_To_frontLeavePose())
		);
	}

	@Override
	public Pose pose() {
		return paths.startingPose;
	}
}
