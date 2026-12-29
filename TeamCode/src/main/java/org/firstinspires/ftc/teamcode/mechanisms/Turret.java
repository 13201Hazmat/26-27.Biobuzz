package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.teamcode.data.Calc.clamp;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.data.Calc;
import org.firstinspires.ftc.teamcode.data.Config;

import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.telemetry.Telemetry;

public class Turret implements Mechanism {

	public static double targetTurretAng = 0.0;
	public static boolean AUTO_AIM = true;

	private final NextServo leftTurretServo = new NextServo(
			Config.leftTurretServoModule, Config.leftTurretServoPort, 0.001
	);
	private final NextServo rightTurretServo = new NextServo(
			Config.rightTurretServoModule, Config.rightTurretServoPort, 0.001
	);

	private final double GEAR_RATIO = 0.9923076923;
	private final double SERVO_RANGE = 337.25;
	private final double MAX_ANGLE = SERVO_RANGE / GEAR_RATIO; // ~339.9 deg

	private double curAngle = 0.0;
	private double servoPos = 0.0;

	public Turret() {
		AUTO_AIM = true;
		targetTurretAng = curAngle;

		rightTurretServo.setPwmRange(550, 2450);
		leftTurretServo.setPwmRange(550, 2450);
	}

	public double getAngle() {
		return curAngle;
	}

	public double getRightTurretServoPos() {
		return rightTurretServo.getPosition();
	}

	public double getLeftTurretServoPos() {
		return leftTurretServo.getPosition();
	}

	public void toggleAutoAim() {
		AUTO_AIM = !AUTO_AIM;
	}

	public void setAutoAim(boolean on) {
		AUTO_AIM = on;
	}

	public void setTurretAngle(double angle) {
		targetTurretAng = avoidGap(normalizeAngle(angle));
	}

	public void setPositions(double p) {
		p = clamp(p, 0, 1);
		rightTurretServo.setPosition(p);
		leftTurretServo.setPosition(p);
	}

	public Command increment(double i) {
		return instant(() -> {
			rightTurretServo.setPosition(getRightTurretServoPos() + i);
			leftTurretServo.setPosition(getLeftTurretServoPos() + i);
		});
	}

	private void track(Pose g, Pose r) {
		targetTurretAng = avoidGap(normalizeAngle(Calc.turretKinematics(g, r)));
	}

	public void trackGoal(Pose goal, Pose robot) {
		track(goal, robot);
	}

	public double normalizeAngle(double angDeg) {
		return ((angDeg % 360.0) + 360.0) % 360.0;
	}

	private double avoidGap(double angle) {
		if (angle <= MAX_ANGLE) return angle;
		return targetTurretAng < 180 ? 0 : MAX_ANGLE;
	}

	private double turretAngleToServo(double angle) {
		return angle * (GEAR_RATIO / SERVO_RANGE);
	}

	private void update() {
		servoPos = turretAngleToServo(targetTurretAng);
		setPositions(servoPos);
	}

	public void debug() {
		Telemetry.log("Right Turret Servo Position", getRightTurretServoPos());
		Telemetry.log("Left Turret Servo Position", getLeftTurretServoPos());
		Telemetry.log("Target Angle", targetTurretAng);
		Telemetry.log("Current Angle", curAngle);
		Telemetry.log("Error", targetTurretAng - curAngle);
	}

	@Override
	public void periodic() {
		update();
	}
}