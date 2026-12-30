package org.firstinspires.ftc.teamcode.opmodes.auto.setup;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.data.PoseStorage;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextAutonomous;
import dev.nextftc.robot.opmode.NextOpMode;

@NextAutonomous(name = "Base Auto", preselectTeleop = "TeleOp")
@Disabled
public abstract class BaseAuto extends NextOpMode {
	protected final HazmatRobot robot;
	protected Pose startingPose;
	protected Command auto;
	protected AutoCommands c;
	public BaseAuto(HazmatRobot robot) {
		super(robot);
		this.robot = robot;
		c = new AutoCommands(this.robot);
		robot.getTurret().setAutoAim(false);
		robot.farInit().schedule();
	}

	protected void setStartingPose(Pose s) {
		this.startingPose = s;
	}
	protected void setCommand(Command c) {
		this.auto = c;
	}

	public abstract Command command();
	public abstract Pose pose();

	@Override
	public void start() {
		robot.getFollower().setPose(startingPose);
		robot.getTransfer().setCount(4);
		auto.schedule();
	}

	@Override
	public void disabledPeriodic() {
		robot.init().schedule();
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
		Scheduler.cancel(auto);
		robot.getFollower().stop();
	}
}
