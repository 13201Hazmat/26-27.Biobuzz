package org.firstinspires.ftc.teamcode.robot;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.onInterrupt;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.opmodes.auto.setup.PathsAndPoses.TurretPoses;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.data.Calc;
import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.mechanisms.Turret;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Set;

import dev.nextftc.hardware.RobotController;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextUtility;

public class HazmatRobot implements NextRobot {

	private Follower follower;
	private Intake intake;
	private final Transfer transfer;
	private Turret turret;
	private final Launcher launcher;
	private final Drivetrain drivetrain;

	private boolean isLaunching = false;
	private boolean isTransferManual = false;

	private boolean debugEnabled = false;

	private NextOpMode activeOpMode = null;
	private PoseFactory f = PoseFactory.degrees();
	public final Pose hpCorner = f.of(7.9, 132, -90);

	@Nullable
	public NextOpMode getActiveOpMode() {
		return activeOpMode;
	}

	public void setActiveOpMode(@Nullable NextOpMode activeOpMode) {
		if (activeOpMode != null) {
			offAll();
		}
		this.activeOpMode = activeOpMode;
	}

	public HazmatRobot() {
		intake = new Intake();
		transfer = new Transfer();
		launcher = new Launcher();
		turret = new Turret();
		drivetrain = new Drivetrain();
	}

	public Intake getIntake() {
		return intake;
	}

	public Turret getTurret() {
		return turret;
	}

	public Transfer getTransfer() {
		return transfer;
	}

	public Launcher getLauncher() {
		return launcher;
	}

	public Drivetrain getDrivetrain() {
		return drivetrain;
	}

	public Follower getFollower() {
		if (follower == null) {
			follower = Constants.create(RobotController.hardwareMap());
		}
		return follower;
	}

	public Command moveToPoint(com.pedropathing.paths.Path path) {
		return follow(getFollower(), path);
	}

	public Pose getPose() {
		return getFollower().pose();
	}

	public Velocity getVelocity() {
		return getFollower().velocity();
	}

	public void setPose(Pose pose) {
		getFollower().setPose(pose);
	}

	@NonNull
	@Override
	public Set<Mechanism> getMechanisms() {
		return Set.of(intake, transfer, launcher, turret, drivetrain);
	}

	public void toggleManualTransfer() {
		isTransferManual = !isTransferManual;
	}

	public void setManualTransferTrue() {
		isTransferManual = true;
	}

	public void setDebugEnabled(boolean on) {
		debugEnabled = on;
	}
	public boolean isUtilityOpMode() {
		return activeOpMode != null && activeOpMode.getClass().isAnnotationPresent(NextUtility.class);
	}

	public void relocalize() {
		setPose(hpCorner);
	}
	public void setTargetPose(Pose current) {
		if (current.y() > 70.5) {
			TurretPoses.targetPose = TurretPoses.farHive;
		} else {
			TurretPoses.targetPose = TurretPoses.audienceHive;
		}
	}

	public Command init() {
		return parallel(
			intake.setRampUp(),
			launcher.closeGate()
		);
	}

	public Command farInit() {
		return parallel(
				intake.setRampUp(),
				launcher.closeGate(),
				instant(() -> turret.setTurretAngle(242))
		);
	}


	public void offAll() {
		intake.off();
		transfer.off();
	}
	public Command launch() {
		return sequential(
			instant(() -> isLaunching = true),
			launcher.openGate(),
			waitMs(250),
			transfer.setForward(),
			intake.setForward(),
			waitMs(1500),
			launcher.closeGate(),
			instant(() -> {
				isLaunching = false;
			}
			)
		).raceWith(onInterrupt(() -> {
			isLaunching = false;
			transfer.setCount(0);
		}));
		// .unless(() -> transfer.getTransferSensing().getStoredBalls().isEmpty());
	}

	public void debugAll() {
		transfer.debug();
		intake.debug();
		launcher.debug();
		turret.debug();
	}

	public void updateStates() {
		if (isLaunching)
			return;

		int count = transfer.getCount();

		if (count >= 4) {
			launcher.autoSetVelocity(getPose());
			setIntakeAndTransfer(3);
			setIntakeAndTransfer(3);
		} else if (count >= 2) {
			launcher.autoSetVelocity(getPose());
			setIntakeAndTransfer(2);
		} else {
			launcher.setIdle();
			setIntakeAndTransfer(1);
		}
	}

	public Command quickReverse() {
		return sequential(
			instant(() -> isTransferManual = true),
			intake.setReverse(),
			waitMs(500),
			instant(() -> isTransferManual = false),
			intake.setForward()
		);
	}

	private void setIntakeAndTransfer(int state) {
		if (isTransferManual)
			return;

		switch (state) {
			case 1 :
				intake.forward();
				transfer.forward();
				break;

			case 2 :
				intake.forward();
				transfer.off();
				break;

			case 3 :
				intake.off();
				transfer.off();
				break;
		}
	}

	public void startFieldCentricDrive(Gamepad gamepad) {
		DrivePowers powers = ManualDrive.fieldCentric(
			-gamepad.left_stick_y,
			gamepad.left_stick_x,
			gamepad.right_stick_x,
			follower.pose().heading()
		);
		ManualDrive.driveOrHold(getFollower(), powers);
	}

	public void startRobotCentricDrive(Gamepad gamepad) {
		follower.manual(-gamepad.left_stick_y, -gamepad.left_stick_x, -gamepad.right_stick_x);
	}

	@Override
	public void periodic() {
		setTargetPose(getPose());

		if (!isUtilityOpMode()) {
			updateStates();
		}

		if (Turret.AUTO_AIM) {
			getTurret().trackGoal(TurretPoses.targetPose, Calc.predict(getPose(), getVelocity(), 0.05));
		}

		if (debugEnabled) {
			debugAll();
		}

		getFollower().update();
	}
}