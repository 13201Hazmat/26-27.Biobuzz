package org.firstinspires.ftc.teamcode.opmodes.auto.maxedauto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.opmodes.auto.setup.CommonPoses;

public class MaxedAutoPoses {
	public final PoseFactory factory = PoseFactory.degrees();
	public final Pose startingPose = CommonPoses.startingPose;
	public final Pose gardenIntakePose = CommonPoses.gardenIntakePose;
	public final Pose frontLeavePose = CommonPoses.frontLeavePose;
	public final Pose beforeCloseFlowerIntakePose = CommonPoses.beforeCloseFlowerIntakePose;
	public final Pose afterCloseFlowerIntakePose = CommonPoses.afterCloseFlowerIntakePose;
	public final Pose beforeFarFlowerIntakePose = CommonPoses.beforeFarFlowerIntakePose;
	public final Pose afterFarFlowerIntakePose = CommonPoses.afterFarFlowerIntakePose;
	final Pose firstControl = new Pose(7.41, 81.37);
	final Pose secondControl = new Pose(28.77, 62.97);

	public final Path startingPose_To_gardenIntakePose() {
		return Paths.line(startingPose, gardenIntakePose).constant(startingPose);
	}
	final Path far_To_Close = Paths.curve(
		afterFarFlowerIntakePose, firstControl, beforeCloseFlowerIntakePose
	).linear(afterFarFlowerIntakePose, beforeCloseFlowerIntakePose);
	final Path close_To_Far = Paths.curve(
		afterCloseFlowerIntakePose, secondControl, beforeFarFlowerIntakePose
	).linear(afterCloseFlowerIntakePose, beforeFarFlowerIntakePose);
	final Path park = Paths.line(beforeFarFlowerIntakePose, frontLeavePose).linear(
		beforeFarFlowerIntakePose, frontLeavePose
	);

	public final Pose shootControl = CommonPoses.shootControl;
	public final Pose shootPose = CommonPoses.shootPose;

	public final Path gardenIntakePose_To_shootPose() {
		return Paths.curve(gardenIntakePose, shootControl, shootPose).linear(gardenIntakePose, shootPose);
	}

	public final Path shootPose_To_beforeFarFlowerPose() {
		return Paths.line(shootPose, beforeFarFlowerIntakePose).constant(shootPose);
	}

	public Path beforeFarFlowerIntakePose_To_afterFarFlowerIntakePose() {
		return Paths.line(beforeFarFlowerIntakePose, afterFarFlowerIntakePose).constant(
			afterFarFlowerIntakePose
		);
	}

	public Path beforeCloseFlowerIntakePose_To_afterCloseFlowerIntakePose() {
		return Paths.line(beforeCloseFlowerIntakePose, afterCloseFlowerIntakePose).constant(
			afterCloseFlowerIntakePose
		);
	}

}
