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
    private AprilTagProcessor apriltag;
    private Position cameraPosition = new Position(DistanceUnit.INCH, 0, 0, 0, 0);
    private YawPitchRollAngles cameraOrientation = new YawPitchRollAngles(AngleUnit.DEGREES, 0, -90, 0, 0);
    private List<AprilTagDetection> detectedTags = new ArrayList<>();

    public Arducam() {
        apriltag = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setCameraPose(cameraPosition, cameraOrientation)
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(RobotController.hardwareMap().get(WebcamName.class, Config.arducamName))
                .setCameraResolution(new Size(640, 480))
                .addProcessor(apriltag)
                .build();
    }

    public List<AprilTagDetection> getDetectedTags() {
        return this.detectedTags;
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
        List<AprilTagDetection> tags = this.detectedTags;
        if (tags == null || tags.isEmpty()) {
            return null;
        }

        for (AprilTagDetection currDetection : tags) {
            if (currDetection != null && currDetection.robotPose != null) {
                Position pos = currDetection.robotPose.getPosition();
                YawPitchRollAngles orient = currDetection.robotPose.getOrientation();
                if (pos != null && orient != null) {
                    return new Pose2D(DistanceUnit.INCH, pos.x, pos.y, AngleUnit.DEGREES, orient.getYaw(AngleUnit.DEGREES));
                }
            }
        }

        return null;
    }

    public Pose getPedroPose() {
        Pose2D pose2D = getRelocalizationPosition();
        if (pose2D == null) {
            return null;
        }

        double pedroX = pose2D.getX(DistanceUnit.INCH) + 72.0;
        double pedroY = pose2D.getY(DistanceUnit.INCH) + 72.0;
        double headingRad = pose2D.getHeading(AngleUnit.RADIANS);

        return new Pose(pedroX, pedroY, headingRad);
    }

    public void update() {
        List<AprilTagDetection> fresh = apriltag.getFreshDetections();
        if (fresh != null) {
            this.detectedTags = fresh;
        }
    }

    public void stop() {
        if (visionPortal != null) {
            visionPortal.close();
        }
    }

    public void debug() {
        if (this.detectedTags != null && !this.detectedTags.isEmpty()) {
            AprilTagDetection det = this.detectedTags.get(0);
            if (det instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection singleDet = (AprilTagSingleDetection) det;
                Telemetry.log("Tag ID", singleDet.id);
                if (singleDet.ftcPose != null) {
                    Telemetry.log("X pos", singleDet.ftcPose.x);
                    Telemetry.log("Y pos", singleDet.ftcPose.y);
                    Telemetry.log("Pitch", singleDet.ftcPose.pitch);
                }
            }
        }
    }

    @Override
    public void periodic() {
        update();
    }
}