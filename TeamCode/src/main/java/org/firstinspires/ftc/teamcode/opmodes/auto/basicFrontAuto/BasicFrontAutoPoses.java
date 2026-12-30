package org.firstinspires.ftc.teamcode.opmodes.auto.basicFrontAuto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class BasicFrontAutoPoses {
	public final PoseFactory factory = PoseFactory.degrees();
	public final Pose startingPose = factory.of(30.43, 7.48, 180);
	public final Pose backLeavePose = factory.of(8.0, 94.95, 0);

	public final Path startingPose_To_backLeavePose() {
		return Paths.line(startingPose, backLeavePose).linear(startingPose, backLeavePose);
	}
}
