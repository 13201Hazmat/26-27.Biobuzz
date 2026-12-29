package org.firstinspires.ftc.teamcode.data;

import com.pedropathing.math.Pose;

public class PoseStorage {
	public static Pose endPose = new Pose(58, 119, Math.toRadians(-90));

	public static Pose get() {
		return endPose;
	}

	public static void save(Pose pose) {
		endPose = pose;
	}
}