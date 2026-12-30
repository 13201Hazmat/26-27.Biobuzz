package org.firstinspires.ftc.teamcode.opmodes.auto.setup;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

/**
 * The poses shared between the autos (garden intake, shoot, flower intakes,
 * leave/park). Every auto's poses class points at these instances, so editing a
 * pose here updates every auto that uses it.
 */
public final class CommonPoses {
	public static final PoseFactory factory = PoseFactory.degrees();

	// Start / garden
	public static final Pose startingPose = factory.of(30.43, 7.48, 180);
	public static final Pose gardenIntakePose = factory.of(9.2, 7.48, 180);

	// Shoot
	public static final Pose shootControl = factory.of(34.54, 76.12, 0);
	public static final Pose shootPose = factory.of(35.75, 116, 90);

	// Flower intake
	public static final Pose beforeFarFlowerIntakePose = factory.of(43, 117, 90);
	public static final Pose afterFarFlowerIntakePose = factory.of(43, 124.2, 90);
	public static final Pose beforeCloseFlowerIntakePose = factory.of(20.03, 46.64, 180);
	public static final Pose afterCloseFlowerIntakePose = factory.of(12, 46.64, 180);

	// Leave / park
	public static final Pose frontLeavePose = factory.of(7.5, 120.23, 0);

	private CommonPoses() {
	}
}
