package org.firstinspires.ftc.teamcode.data;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

/**
 * The hive poses the turret aims at, plus the pose it is currently tracking.
 */
public final class TurretPoses {
	public static final PoseFactory factory = PoseFactory.degrees();
	public static Pose targetPose = factory.of(0, 0, 0);
	public static final Pose audienceHive = factory.of(58, 53, 0);
	public static final Pose farHive = factory.of(58, 88, 0);

	private TurretPoses() {
	}
}
