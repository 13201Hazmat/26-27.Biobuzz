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
	protected final AutoCommands c;
	private Command auto;

	public BaseAuto(HazmatRobot robot) {
		super(robot);
		this.robot = robot;
		this.c = new AutoCommands(this.robot);
		robot.getTurret().setAutoAim(false);
		robot.farInit().schedule();
	}

	public abstract Command command();

	public abstract Pose pose();

	@Override
	public void start() {
		robot.getFollower().setPose(pose());
		robot.getTransfer().setCount(4);
		auto = command();
		auto.schedule();
	}

	@Override
	public void disabledPeriodic() {
		robot.init().schedule();
	}

	@Override
	public void periodic() {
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
