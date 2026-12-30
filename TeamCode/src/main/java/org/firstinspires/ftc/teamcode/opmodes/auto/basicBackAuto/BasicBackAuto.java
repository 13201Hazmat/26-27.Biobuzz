package org.firstinspires.ftc.teamcode.opmodes.auto.basicBackAuto;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.opmodes.auto.setup.BaseAuto;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextAutonomous;

@NextAutonomous(name = "Back Auto")
public class BasicBackAuto extends BaseAuto {
	private final BasicBackAutoPoses paths;

	public BasicBackAuto(HazmatRobot robot) {
		super(robot);
		paths = new BasicBackAutoPoses();
		Alliance.currentAlliance = Alliance.RED;
	}

	@Override
	public Command command() {
		return sequential(
			c.setTurretAngle(115),
			waitMs(20000),
			c.launch(),
			c.move(paths.startingPose_To_frontLeavePose())
		);
	}

	@Override
	public Pose pose() {
		return paths.startingPose;
	}
}
