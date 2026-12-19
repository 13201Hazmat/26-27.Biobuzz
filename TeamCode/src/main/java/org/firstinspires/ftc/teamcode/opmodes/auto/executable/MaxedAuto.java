package org.firstinspires.ftc.teamcode.opmodes.auto.executable;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.data.BallType;
import org.firstinspires.ftc.teamcode.data.PoseStorage;
import org.firstinspires.ftc.teamcode.opmodes.auto.setup.Runnables;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextAutonomous;
import dev.nextftc.robot.opmode.NextOpMode;

@NextAutonomous(name = "Maxed Auto")
public class MaxedAuto extends NextOpMode {
	protected final HazmatRobot robot;
	protected Runnables runnables;
	protected Pose startingPose;
	public MaxedAuto(HazmatRobot robot) {
		super(robot);
		this.robot = robot;

		robot.getTurret().setAutoAim(false);

		Alliance.currentAlliance = Alliance.RED;
		this.runnables = new Runnables(robot);
		this.startingPose = runnables.paths.cp.startingPose;
        robot.farInit().schedule();
	}

	@Override
	public void start() {
		robot.getFollower().setPose(runnables.paths.cp.startingPose);
		robot.getTransfer().setCount(4);
		runnables.doubleFlowerAuto().schedule();
	}

	@Override
	public void disabledPeriodic() {
		robot.farInit().schedule();
	}

	@Override
	public void periodic() {
		robot.getFollower().update();
		telemetry.addData("POSE", robot.getFollower().pose());
		telemetry.addData("ALLIANCE", Alliance.currentAlliance);
		telemetry.update();
	}

	@Override
	public void end() {
		PoseStorage.save(robot.getFollower().pose());
	}
}
