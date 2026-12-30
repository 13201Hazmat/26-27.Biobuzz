package org.firstinspires.ftc.teamcode.opmodes.auto.maxedauto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class MaxedAutoPoses {
	public final PoseFactory factory = PoseFactory.degrees();
	public final Pose startingPose = factory.of(30.43, 7.48, 180);
	public final Pose gardenIntakePose = factory.of(9.2, 7.48, 180);
	public final Pose frontLeavePose = factory.of(7.5, 120.23, 0);
	public final Pose beforeCloseFlowerIntakePose = factory.of(20.03, 46.64, 180);
	public final Pose afterCloseFlowerIntakePose = factory.of(12, 46.64, 180);
	public final Pose beforeFarFlowerIntakePose = factory.of(43, 117, 90);
	public final Pose afterFarFlowerIntakePose = factory.of(43, 124.2, 90);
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

	public final Pose shootControl = factory.of(34.54, 76.12, 0);
	public final Pose shootPose = factory.of(35.75, 116, 90);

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
