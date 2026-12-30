package org.firstinspires.ftc.teamcode.opmodes.auto.maxedauto;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.Paths;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.opmodes.auto.setup.BaseAuto;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

public class MaxedAuto extends BaseAuto {
	private MaxedAutoPoses paths;
	public MaxedAuto(HazmatRobot robot) {
		super(robot);
		paths = new MaxedAutoPoses();
	}

	@Override
	public Command command() {
		return sequential(
			instant(() -> robot.getTurret().setTurretAngle(242)),
			waitMs(200),
			parallel(robot.getIntake().setForward(), robot.getTransfer().setForward()),
			c.launch(),
			waitMs(250),
			c.intakeAtSpeed(paths.startingPose_To_gardenIntakePose(), 0.45),
			waitMs(250),
			parallel(
				c.move(paths.gardenIntakePose_To_shootPose()),
				instant(() -> robot.getTurret().setTurretAngle(210))
			),
			c.launch(),
			parallel(
				c.move(paths.shootPose_To_beforeFarFlowerPose()),
				robot.getIntake().setRampDown(),
				instant(() -> robot.getTurret().setTurretAngle(200))
			),
			c.intakeAtSpeed(paths.beforeFarFlowerIntakePose_To_afterFarFlowerIntakePose(), 0.6),
			c.launch(),
			parallel(
				c.move(paths.far_To_Close),
				sequential(
					waitMs(1000),
					robot.getIntake().setRampUp()
				)
			),
			c.flowerIntakeAtSpeed(
				paths.beforeCloseFlowerIntakePose_To_afterCloseFlowerIntakePose(), 0.4
			),
			c.move(paths.close_To_Far),
			c.launch(),
			c.move(paths.park)
		);
	}

	@Override
	public Pose pose() {
		return paths.startingPose;
	}

	@Override
	public void disabledPeriodic() {
		setStartingPose(paths.startingPose);
		setCommand(command());
	}
}