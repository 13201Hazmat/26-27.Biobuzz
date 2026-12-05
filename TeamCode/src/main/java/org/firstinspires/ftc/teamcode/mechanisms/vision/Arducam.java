
package org.firstinspires.ftc.teamcode.mechanisms.vision;

import android.util.Size;

import com.pedropathing.math.Pose;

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

import dev.nextftc.hardware.RobotController;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.telemetry.Telemetry;

public class Arducam implements Mechanism {

    private VisionPortal visionPortal;
    private AprilTagProcessor aprilTag;

    private Position cameraPosition =
            new Position(DistanceUnit.INCH, 0, 0, 0, 0);

    private YawPitchRollAngles cameraOrientation =
            new YawPitchRollAngles(
                    AngleUnit.DEGREES,
                    0, -90, 0, 0
            );

    private List<AprilTagDetection> detectedTags =
            new ArrayList<>();

    public Arducam() {

        aprilTag = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setCameraPose(cameraPosition, cameraOrientation)
                .setOutputUnits(
                        DistanceUnit.INCH,
                        AngleUnit.DEGREES
                )
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(
                        RobotController.hardwareMap().get(
                                WebcamName.class,
                                Config.arducamName
                        )
                )
                .setCameraResolution(new Size(640, 480))
                .addProcessor(aprilTag)
                .build();
    }

    public List<AprilTagDetection> getDetectedTags() {
        return new ArrayList<>(detectedTags);
    }

    public AprilTagDetection getTagBySpecificId(int id) {
        if (this.detectedTags == null) return null;
        for (AprilTagDetection detection : this.detectedTags) {
            if (detection instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection singleDet = (AprilTagSingleDetection) detection;
                if (singleDet.id == id) {
                    return detection;
                }
            }
        }
        return null;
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

            YawPitchRollAngles orientation =
                    detection.robotPose.getOrientation();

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
        Pose2D ftcPose = getRelocalizationPosition();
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

    // Updates the list of currently detected tags.
    public void update() {

        List<AprilTagDetection> fresh =
                aprilTag.getDetections();

        detectedTags = fresh == null
                ? new ArrayList<>()
                : new ArrayList<>(fresh);
    }

    public void stop() {
        if (visionPortal != null) {
            visionPortal.close();
            visionPortal = null;
        }
    }

    public void debug() {

        if (detectedTags == null || detectedTags.isEmpty()) {
            Telemetry.log("AprilTags", "None detected");
            return;
        }

        AprilTagDetection detection = detectedTags.get(0);


        if (detection.ftcPose != null) {
            Telemetry.log("Tag X", detection.ftcPose.x);
            Telemetry.log("Tag Y", detection.ftcPose.y);
            Telemetry.log("Tag Pitch", detection.ftcPose.pitch);
        }
    }

    @Override
    public void periodic() {
        update();
    }
}
