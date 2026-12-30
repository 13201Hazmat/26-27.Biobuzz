package org.firstinspires.ftc.teamcode.opmodes.auto.basicBackAuto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.opmodes.auto.setup.CommonPoses;

public class BasicBackAutoPoses {
	public final PoseFactory factory = PoseFactory.degrees();
	public final Pose startingPose = factory.of(31.2587, 133.5892, 180);
	public final Pose frontLeavePose = CommonPoses.frontLeavePose;

	public final Path startingPose_To_frontLeavePose() {
		return Paths.line(startingPose, frontLeavePose).constant(startingPose);
	}
}
