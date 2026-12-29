package org.firstinspires.ftc.teamcode.opmodes.auto.setup;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.Paths;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import java.util.function.BooleanSupplier;

public class Runnables {

	private final HazmatRobot robot;
	public final PathsAndPoses paths;

	public Runnables(HazmatRobot robot) {
		this.robot = robot;
		this.paths = new PathsAndPoses();
	}

	/**
	 * Defers path selection until runtime execution using lazy(...). Dynamically
	 * evaluates condition at runtime and executes only the selected path command.
	 */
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
		return move(path.with(Constants.foresightConfig.maxPathSpeed.at(speed)));
	}

	public Command intakeAtSpeed(Path path, double speed) {
		return intake(path.with(Constants.foresightConfig.maxPathSpeed.at(speed)));
	}

	public Command flowerIntakeAtSpeed(Path path, double speed) {
		return sequential(
					robot.getIntake().setRampDown(),
				waitMs(50),
				intake(
					path.with(Constants.foresightConfig.maxPathSpeed.at(speed)))
		);
	}

	/* FRONT AUTOS (We are shooting first) */

	public Command randomEngineerAuto() {
		Pose start = new Pose(62.0, 9.5, 0);
		Pose control = new Pose(18.37, 16.79, 0);
		Path start_To_end = Paths.curve(start, control, paths.cp.backLeavePose).constant(start);
		return sequential(
			instant(() -> robot.getTurret().setTurretAngle(95)),
			waitMs(1000),
			launch(),
			waitMs(10000),
			move(start_To_end)
		);
	}

	public Command launch() {
		return sequential(
			waitUntil(() -> robot.getLauncher().isReady()).raceWith(waitMs(1000)),
			parallel(robot.getIntake().setForward(), robot.launch()),
			waitMs(100)
		);
	}

	public Command leaveAuto() {
		return sequential(
			instant(() -> robot.getTurret().setTurretAngle(242)),
			waitMs(1000),
			launch(),
			move(paths.leavePoses.startingPose_To_backLeavePose())
			// conditional(
			// isFront,
			// move(paths.leavePoses.startingPose_To_frontLeavePose()),
			// move(paths.leavePoses.startingPose_To_backLeavePose())
		);
	}

	public Command preloadAuto() {
		return sequential(
			instant(() -> robot.getTurret().setTurretAngle(242)),
			robot.getIntake().setOff(),
			waitMs(500),
			launch(),
			waitMs(500),
			intake(paths.cp.startingPose_To_gardenIntakePose()),
			waitMs(100),
			intake(paths.leavePoses.gardenIntakePose_To_shootPose()),
			instant(() -> robot.getTurret().setTurretAngle(10)),
			launch()
		);
	}

	public Command preloadFarAuto() {
		return sequential(
			instant(() -> robot.getTurret().setTurretAngle(242)),
			waitMs(1000),
			parallel(robot.getIntake().setForward(), robot.getTransfer().setForward()),
			launch(),
			waitMs(500),
			intakeAtSpeed(paths.cp.startingPose_To_gardenIntakePose(), 0.4),
			waitMs(1000),
			// if false dont go through middle
			// TODO WE ARE RUNNING THIS
			move(paths.leavePoses.gardenIntakePose_To_shootPose()),
			instant(() -> robot.getTurret().setTurretAngle(200)),
			launch(),
			move(paths.leavePoses.shootPose_To_beforeFarFlowerPose()),
			move(paths.leavePoses.shootPose_To_frontLeavePose())
		);
	}

	public Command doubleFlowerAuto() {
		final Pose fristControl = new Pose(7.41, 81.37);
		final Pose secondControl = new Pose(28.77, 62.97);

		final Path far_To_Close = Paths.curve(
			paths.cp.afterFarFlowerIntakePose, fristControl, paths.cp.beforeCloseFlowerIntakePose
		).linear(paths.cp.afterFarFlowerIntakePose, paths.cp.beforeCloseFlowerIntakePose);
		final Path close_To_Far = Paths.curve(
			paths.cp.afterCloseFlowerIntakePose, secondControl, paths.cp.beforeFarFlowerIntakePose
		).linear(paths.cp.afterCloseFlowerIntakePose, paths.cp.beforeFarFlowerIntakePose);

		final Path park = Paths.line(paths.cp.beforeFarFlowerIntakePose, paths.cp.frontLeavePose).linear(paths.cp.beforeFarFlowerIntakePose, paths.cp.frontLeavePose);

		return sequential(
			instant(() -> robot.getTurret().setTurretAngle(242)),
			waitMs(200),
			parallel(robot.getIntake().setForward(), robot.getTransfer().setForward()),
			launch(),
			waitMs(250),
			intakeAtSpeed(paths.cp.startingPose_To_gardenIntakePose(), 0.45),
			waitMs(250),
			parallel(
				move(paths.leavePoses.gardenIntakePose_To_shootPose()),
				instant(() -> robot.getTurret().setTurretAngle(210))
			),
			launch(),
			parallel(
				move(paths.leavePoses.shootPose_To_beforeFarFlowerPose()),
				robot.getIntake().setRampDown(),
				instant(() -> robot.getTurret().setTurretAngle(200))
			),
			intakeAtSpeed(paths.farFlowerPoses.beforeFarFlowerIntakePose_To_afterFarFlowerIntakePose(), 0.6),
			launch(),
			parallel(
					move(far_To_Close),
					sequential(
						waitMs(1000),
						robot.getIntake().setRampUp()
					)
			),
			flowerIntakeAtSpeed(
				paths.closeFlowerPoses.beforeCloseFlowerIntakePose_To_afterCloseFlowerIntakePose(), 0.4
			),
			move(close_To_Far),
			launch(),
				move(park)
		);
	}

	/* BACK AUTOS (We are waiting first) */

	public Command backLeaveAuto(BooleanSupplier isFront) {
		return sequential(
			instant(() -> robot.getTurret().setTurretAngle(115)),
			waitMs(20000),
			launch(),
			move(paths.backLeaveAutoPoses.start_To_leave())
		);
	}

	public Command backFarFlowerAuto(BooleanSupplier isFront) {
		return sequential(
			intake(paths.backLeaveAutoPoses.backStartingPose_To_beforeFarFlowerIntakePose()),
			intake(paths.farFlowerPoses.beforeFarFlowerIntakePose_To_afterFarFlowerIntakePose()),
			move(paths.farFlowerPoses.afterFarFlowerIntakePose_To_backLeavePose())
		);
	}

}