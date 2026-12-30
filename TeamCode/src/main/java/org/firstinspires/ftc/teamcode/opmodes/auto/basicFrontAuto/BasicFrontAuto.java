package org.firstinspires.ftc.teamcode.opmodes.auto.basicFrontAuto;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.opmodes.auto.setup.BaseAuto;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextAutonomous;

@NextAutonomous(name = "Front Auto")
public class BasicFrontAuto extends BaseAuto {
	private final BasicFrontAutoPoses paths;

	public BasicFrontAuto(HazmatRobot robot) {
		super(robot);
		paths = new BasicFrontAutoPoses();
		Alliance.currentAlliance = Alliance.RED;
	}

	@Override
	public Command command() {
		return sequential(
			c.setTurretAngle(242),
			waitMs(1000),
			c.launch(),
			c.move(paths.startingPose_To_backLeavePose())
		);
	}

	@Override
	public Pose pose() {
		return paths.startingPose;
	}
}
