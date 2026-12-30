package org.firstinspires.ftc.teamcode.opmodes.auto.setup;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import java.util.function.BooleanSupplier;

public class AutoCommands {
	private final HazmatRobot robot;
	public AutoCommands(HazmatRobot robot) {
		this.robot = robot;
	}
	public Command decidePath(BooleanSupplier condition, Path option1, Path option2) {
		return lazy(() -> condition.getAsBoolean() ? robot.moveToPoint(option1) : robot.moveToPoint(option2));
	}

	public Command move(Path path) {
		return robot.moveToPoint(path);
	}

	public Command intake(Path path) {
		return sequential(
			parallel(robot.moveToPoint(path), robot.getIntake().setForward()),
			waitMs(1000),
			robot.getIntake().setOff()
		);
	}

	public Command moveAtSpeed(Path path, double speed) {
		return move(atSpeed(path, speed));
	}

	public Command intakeAtSpeed(Path path, double speed) {
		return intake(atSpeed(path, speed));
	}

	public Command flowerIntakeAtSpeed(Path path, double speed) {
		return sequential(
			robot.getIntake().setRampDown(),
			waitMs(50),
			intakeAtSpeed(path, speed)
		);
	}

	public Command launch() {
		return sequential(
			waitUntil(() -> robot.getLauncher().isReady()).raceWith(waitMs(1000)),
			parallel(robot.getIntake().setForward(), robot.launch()),
			waitMs(100)
		);
	}

	public Command setTurretAngle(double angle) {
		return instant(() -> robot.getTurret().setTurretAngle(angle));
	}

	private static Path atSpeed(Path path, double speed) {
		return path.with(Constants.foresightConfig.maxPathSpeed.at(speed));
	}
}
