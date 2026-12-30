package org.firstinspires.ftc.teamcode.opmodes.auto.maxNoFlowerAuto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.opmodes.auto.setup.CommonPoses;

public class MaxNoFlowerAutoPoses {
	public final PoseFactory factory = PoseFactory.degrees();
	public final Pose startingPose = CommonPoses.startingPose;
	public final Pose gardenIntakePose = CommonPoses.gardenIntakePose;
	public final Pose shootControl = CommonPoses.shootControl;
	public final Pose shootPose = CommonPoses.shootPose;
	public final Pose beforeFarFlowerIntakePose = CommonPoses.beforeFarFlowerIntakePose;
	public final Pose frontLeavePose = CommonPoses.frontLeavePose;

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
