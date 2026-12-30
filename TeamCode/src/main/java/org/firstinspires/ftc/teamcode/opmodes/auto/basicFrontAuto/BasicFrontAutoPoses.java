package org.firstinspires.ftc.teamcode.opmodes.auto.basicFrontAuto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.opmodes.auto.setup.CommonPoses;

public class BasicFrontAutoPoses {
	public final PoseFactory factory = PoseFactory.degrees();
	public final Pose startingPose = CommonPoses.startingPose;
	public final Pose backLeavePose = factory.of(8.0, 94.95, 0);

	public final Path startingPose_To_backLeavePose() {
		return Paths.line(startingPose, backLeavePose).linear(startingPose, backLeavePose);
	}
}
