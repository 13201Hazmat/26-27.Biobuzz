package org.firstinspires.ftc.teamcode.opmodes.auto.maxNoFlowerAuto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class MaxNoFlowerAutoPoses {
	public final PoseFactory factory = PoseFactory.degrees();
	public final Pose startingPose = factory.of(30.43, 7.48, 180);
	public final Pose gardenIntakePose = factory.of(9.2, 7.48, 180);
	public final Pose shootControl = factory.of(34.54, 76.12, 0);
	public final Pose shootPose = factory.of(35.75, 116, 90);
	public final Pose beforeFarFlowerIntakePose = factory.of(43, 117, 90);
	public final Pose frontLeavePose = factory.of(7.5, 120.23, 0);

	public final Path startingPose_To_gardenIntakePose() {
		return Paths.line(startingPose, gardenIntakePose).constant(startingPose);
	}

	public final Path gardenIntakePose_To_shootPose() {
		return Paths.curve(gardenIntakePose, shootControl, shootPose).linear(gardenIntakePose, shootPose);
	}

	public final Path shootPose_To_beforeFarFlowerPose() {
		return Paths.line(shootPose, beforeFarFlowerIntakePose).constant(shootPose);
	}

	public final Path shootPose_To_frontLeavePose() {
		return Paths.line(shootPose, frontLeavePose).linear(shootPose, frontLeavePose);
	}
}
