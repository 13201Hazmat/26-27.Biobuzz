package org.firstinspires.ftc.teamcode.data;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector;
import com.pedropathing.math.Vector2D;
import com.pedropathing.math.Velocity;

import org.firstinspires.ftc.teamcode.opmodes.auto.setup.PathsAndPoses;

import dev.nextftc.control.util.InterpolatingMap;

public class Calc {
	private static double TURRET_OFFSET_IN_X = 0.0;
	private static double TURRET_OFFSET_IN_Y = 0.0;

	private static final int ITERATIONS = 10;

	private static final InterpolatingMap<Double> velocity = buildVelocity();

	private static InterpolatingMap<Double> buildVelocity() {
		InterpolatingMap<Double> map = InterpolatingMap.Companion.spline();
		map.put(2.517, 4250.00); // distance, velocity
		map.put(3.0153, 4300.00);
		map.put(3.30, 4450.00);
		map.put(3.66, 4600.00);
		map.put(4.08, 4575.000);
		map.put(4.65, 4750.00);
		map.put(5.28, 4825.00);
		map.put(5.8, 5225.00);
		map.put(6.2, 5350.00);
		return map;
	}

	private static final InterpolatingMap<Double> airTime = buildAirTime();
	private static InterpolatingMap<Double> buildAirTime() {
		InterpolatingMap<Double> map = InterpolatingMap.Companion.spline();
		map.put(0.0, 0.0); // distance, time
		return map;
	}

	public static double getVelocity(Pose current) {
		double d = clamp(distance(current), velocity.firstKey(), velocity.lastKey());
		return velocity.get(d);
	}

	public static double getAirTime(Vector current){
		double d = clamp(distance(current), airTime.firstKey(), airTime.lastKey());
		return airTime.get(d);
	}
	public static double distance(Pose current) {
		return Math.hypot(
			PathsAndPoses.TurretPoses.targetPose.x() - current.x(),
			PathsAndPoses.TurretPoses.targetPose.y() - current.y()
		) / 12;
	}

	public static double distance(Vector current) {
		return Math.hypot(
				PathsAndPoses.TurretPoses.targetPose.x() - current.toVector2D().toPose().x(),
				PathsAndPoses.TurretPoses.targetPose.y() - current.toVector2D().toPose().y()
		) / 12;
	}

	public static double turretKinematics(Pose g, Pose r) {
		double h = r.heading();
		double tx = r.x()  * Math.cos(h);
		double ty = r.y()  * Math.sin(h);
		double fieldAngle = Math.atan2(g.y() - ty, g.x() - tx);
		return (Math.toDegrees(fieldAngle - h));
	}

	private static Vector getTurretVelocity(Pose robotPose, Velocity robotVelocity) {
		double h = robotPose.heading();
		double vx = robotVelocity.vx - robotVelocity.omega * TURRET_OFFSET_IN_X * Math.sin(h);
		double vy = robotVelocity.vy + robotVelocity.omega * TURRET_OFFSET_IN_Y * Math.cos(h);
		return Vector2D.cartesian(vx, vy).toVector();
	}

	public static Pose predict(Pose r, Velocity velo, double lead) {
		return new Pose(r.x() + velo.vx * lead, r.y() + velo.vy * lead, r.heading() + velo.omega * lead);
	}

	public static double clamp(double value, double lo, double hi) {
		return Math.max(lo, Math.min(hi, value));
	}


	public static Pose calculateVirtualRobot(Pose robotPose, Velocity robotVelocity) {
		Vector robotVector = robotPose.toVector2D().toVector();
		Vector velocityVector = getTurretVelocity(robotPose, robotVelocity);
		if (velocityVector.magnitude() < 1) return robotPose;
		Vector virtualVector = robotVector;
		for (int i = 0; i < ITERATIONS; i++) {
			double airTime = getAirTime(virtualVector);
			virtualVector = robotVector.plus(velocityVector.times(airTime));
		}
		return virtualVector.toVector2D().toPose(robotPose.heading());
	}

}
