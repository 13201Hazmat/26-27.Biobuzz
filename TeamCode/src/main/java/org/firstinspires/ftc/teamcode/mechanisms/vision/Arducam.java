package org.firstinspires.ftc.teamcode.mechanisms.vision;

import android.util.Size;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.data.Config;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.ArrayList;
import java.util.List;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.telemetry.Telemetry;

public class Arducam implements Mechanism {
    private AprilTagProcessor aprilTagProcessor;
    private VisionPortal visionPortal;

    private List<AprilTagDetection> detectedTags = new ArrayList<>();

    private Position cameraPose = new Position(DistanceUnit.CM, 0, 19.89105, 4.45, 0);
    private YawPitchRollAngles angles = new YawPitchRollAngles(AngleUnit.DEGREES, 0, 40, 0, 0);

    public Arducam() {
    }

    public void init(HardwareMap hwMap) {
        if (visionPortal != null)
            return;

        aprilTagProcessor = new AprilTagProcessor.Builder().setDrawTagID(true).setDrawTagOutline(true).setDrawAxes(
                true
        ).setCameraPose(cameraPose, angles).setTagFamily(AprilTagProcessor.TagFamily.TAG_36h11).setDrawCubeProjection(
                true
        ).setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES).build();

        VisionPortal.Builder builder = new VisionPortal.Builder();

        builder.setCamera(hwMap.get(WebcamName.class, Config.arducamName));
        builder.setCameraResolution(new Size(640, 480));
        builder.setStreamFormat(VisionPortal.StreamFormat.MJPEG);
        builder.addProcessor(aprilTagProcessor);
        builder.addProcessor(new FlipProcessor());

        visionPortal = builder.build();
    }

    public void update() {
        if (aprilTagProcessor != null) {
            List<AprilTagDetection> fresh = aprilTagProcessor.getDetections();
            this.detectedTags = fresh == null ? new ArrayList<>() : new ArrayList<>(fresh);
        }
    }

    public boolean canSeeTag() {
        if (aprilTagProcessor == null) {
            return false;
        }
        List<AprilTagDetection> detections = aprilTagProcessor.getDetections();
        return detections != null && !detections.isEmpty();
    }

    // Red scoring tags: 30-33
    public boolean canSeeRedScoring() {
        if (aprilTagProcessor == null) {
            return false;
        }
        List<AprilTagDetection> detections = aprilTagProcessor.getDetections();
        if (detections == null || detections.isEmpty()) {
            return false;
        }
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagSingleDetection)) {
                continue;
            }
            int id = ((AprilTagSingleDetection) detection).id;
            if (id >= 30 && id <= 33) {
                return true;
            }
        }
        return false;
    }

    // Blue scoring tags: 42-45
    public boolean canSeeBlueScoring() {
        if (aprilTagProcessor == null) {
            return false;
        }
        List<AprilTagDetection> detections = aprilTagProcessor.getDetections();
        if (detections == null || detections.isEmpty()) {
            return false;
        }
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagSingleDetection)) {
                continue;
            }
            int id = ((AprilTagSingleDetection) detection).id;
            if (id >= 42 && id <= 45) {
                return true;
            }
        }
        return false;
    }

    // Red audience tags: 34-37
    public boolean canSeeRedAudience() {
        if (aprilTagProcessor == null) {
            return false;
        }
        List<AprilTagDetection> detections = aprilTagProcessor.getDetections();
        if (detections == null || detections.isEmpty()) {
            return false;
        }
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagSingleDetection)) {
                continue;
            }
            int id = ((AprilTagSingleDetection) detection).id;
            if (id >= 34 && id <= 37) {
                return true;
            }
        }
        return false;
    }

    // Blue audience tags: 38-41
    public boolean canSeeBlueAudience() {
        if (aprilTagProcessor == null) {
            return false;
        }
        List<AprilTagDetection> detections = aprilTagProcessor.getDetections();
        if (detections == null || detections.isEmpty()) {
            return false;
        }
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagSingleDetection)) {
                continue;
            }
            int id = ((AprilTagSingleDetection) detection).id;
            if (id >= 38 && id <= 41) {
                return true;
            }
        }
        return false;
    }

    private Pose2D getRelocalizationPosition() {
        if (detectedTags == null || detectedTags.isEmpty()) {
            return null;
        }
        for (AprilTagDetection detection : detectedTags) {
            if (detection == null || detection.robotPose == null) {
                continue;
            }
            Position pos = detection.robotPose.getPosition();
            YawPitchRollAngles orientation = detection.robotPose.getOrientation();
            if (pos == null || orientation == null) {
                continue;
            }
            return new Pose2D(
                    DistanceUnit.INCH,
                    pos.x,
                    pos.y,
                    AngleUnit.DEGREES,
                    orientation.getYaw(AngleUnit.DEGREES)
            );
        }

        return null;
    }

    public Pose getPedroPose() {
        return toPedroPose(getRelocalizationPosition());
    }

    private Pose toPedroPose(Pose2D ftcPose) {
        if (ftcPose == null) {
            return null;
        }
        double ftcX = ftcPose.getX(DistanceUnit.INCH);
        double ftcY = ftcPose.getY(DistanceUnit.INCH);
        double ftcHeading = ftcPose.getHeading(AngleUnit.RADIANS);
        double pedroX = ftcY + 72.0;
        double pedroY = 72.0 - ftcX;
        double pedroHeading = ftcHeading - Math.PI / 2.0;
        return new Pose(
                pedroX,
                pedroY,
                pedroHeading
        );
    }

    public void debug(AprilTagDetection detection) {
        if (detection == null)
            return;
        if (detection instanceof AprilTagSingleDetection) {
            AprilTagSingleDetection det = (AprilTagSingleDetection) detection;
            if (det.ftcPose != null) {
                Telemetry.log(
                        "", String.format("\n==== (ID %d) %s", det.id, det.metadata != null ? det.metadata.name : "Tag")
                );
                Telemetry.log(
                        "", String.format("XYZ %6.1f %6.1f %6.1f  (inch)", det.ftcPose.x, det.ftcPose.y, det.ftcPose.z)
                );
                Telemetry.log(
                        "",
                        String.format("PRY %6.1f %6.1f %6.1f  (deg)", det.ftcPose.pitch, det.ftcPose.roll, det.ftcPose.yaw)
                );
                Telemetry.log(
                        "",
                        String.format(
                                "RBE %6.1f %6.1f %6.1f  (inch, deg, deg)", det.ftcPose.range, det.ftcPose.bearing,
                                det.ftcPose.elevation
                        )
                );
            } else {
                Telemetry.log("", String.format("\n==== (ID %d) Unknown", det.id));
                Telemetry.log("", String.format("Center %6.0f %6.0f   (pixels)", det.center.x, det.center.y));
            }
        }
    }

    public void stop() {
        if (visionPortal != null) {
            visionPortal.close();
            visionPortal = null;
        }
    }

    @Override
    public void periodic() {
        update();
    }
}