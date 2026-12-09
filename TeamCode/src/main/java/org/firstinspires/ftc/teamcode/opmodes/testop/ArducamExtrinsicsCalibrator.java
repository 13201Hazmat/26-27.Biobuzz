package org.firstinspires.ftc.teamcode.opmodes.testop;

import android.util.Size;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.matrices.VectorF;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;
import org.firstinspires.ftc.robotcore.external.navigation.Quaternion;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseRaw;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;
import org.firstinspires.ftc.robotcore.external.matrices.OpenGLMatrix;

import java.util.List;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Measures the ArduCam's extrinsics (its position + orientation) relative to the robot,
 * using AprilTag detections and the robot's odometry.
 *
 * <p>The camera pose in the robot frame is solved from the rigid-body transform chain:
 *
 * <pre>
 *   cameraInRobot = inv(robotInField) . tagInField . inv(tagInCamera)
 * </pre>
 *
 * where:
 * <ul>
 *   <li>{@code tagInCamera}  = the detection's raw pose (tag relative to the camera lens),</li>
 *   <li>{@code tagInField}   = the tag's known field pose from the tag library metadata,</li>
 *   <li>{@code robotInField} = the robot's field pose from odometry (anchored to the field).</li>
 * </ul>
 *
 * <p>Every sample gives an independent estimate of the camera extrinsics; the OpMode averages
 * many samples (position by mean, orientation by quaternion averaging) for a low-noise result.
 *
 * <p>CRITICAL: the odometry pose must be anchored to the SAME field frame the tag library uses,
 * otherwise the result is biased. Do this by placing the robot at a field pose you know and
 * pressing A to apply the manually-entered pose. (Anchoring from a tag using a guessed camera
 * pose is circular and will just return the guess.)
 */
@TeleOp(name = "Arducam Extrinsics Calibrator", group = "Test")
public class ArducamExtrinsicsCalibrator extends LinearOpMode {

    // ---- tuning ----
    private static final double POS_STEP_IN = 0.5;      // manual pose position step (inches)
    private static final double HEAD_STEP_DEG = 1.0;    // manual pose heading step (degrees)
    private static final long AUTO_CAPTURE_INTERVAL_NS = 120_000_000L; // ~8 samples/sec

    // FTC field frame <-> Pedro frame (must match Arducam.getPedroPose()).
    // Pedro:  pedroX = ftcY + 72 ; pedroY = 72 - ftcX ; pedroH = ftcH - 90deg
    // Inverse: ftcX = 72 - pedroY ; ftcY = pedroX - 72 ; ftcH = pedroH + 90deg
    private static final double FIELD_HALF = 72.0;

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;
    private Follower follower;
    private boolean odometryOk = false;

    // manually-entered robot field pose (FTC frame), used to anchor the odometry
    private double manX = FIELD_HALF;   // FTC X (in)
    private double manY = FIELD_HALF;   // FTC Y (in)
    private double manHead = 0.0;       // FTC heading (deg)

    private boolean anchored = false;
    private boolean autoCapture = true;
    private long lastCaptureNs = 0;

    // running averages
    private int n = 0;
    private double sFwd, sLeft, sUp;
    private double sQw, sQx, sQy, sQz;
    private double rQw, rQx, rQy, rQz; // reference quaternion for sign alignment
    private Sample last;

    // previous gamepad state (for edge detection)
    private boolean pA, pB, pX, pY, pUp, pDown, pLeft, pRight, pLb, pRb;

    @Override
    public void runOpMode() {
        initVision();

        try {
            follower = Constants.create(hardwareMap);
            odometryOk = true;
        } catch (Throwable t) {
            odometryOk = false;
            telemetry.addData("Odometry init FAILED", String.valueOf(t));
        }

        showInstructions();
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            if (odometryOk && follower != null) {
                try {
                    follower.update();
                } catch (Throwable t) {
                    odometryOk = false;
                }
            }

            handleInput();
            captureIfDue();
            buildTelemetry();

            telemetry.update();
            sleep(20);
        }

        if (visionPortal != null) visionPortal.close();
        if (follower != null) follower.stop();
    }

    // ---------------------------------------------------------------------
    // Vision
    // ---------------------------------------------------------------------
    private void initVision() {
        // No setCameraPose(): we are solving for it, and it does not affect rawPose anyway.
        aprilTag = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setTagFamily(AprilTagProcessor.TagFamily.TAG_36h11)
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .setCameraResolution(new Size(1280, 800))
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .addProcessor(aprilTag)
                .build();
    }

    // ---------------------------------------------------------------------
    // Input
    // ---------------------------------------------------------------------
    private void handleInput() {
        // A: anchor odometry to the manually-entered field pose
        boolean a = gamepad1.a;
        if (a && !pA) applyManualPose();
        pA = a;

        // B: toggle auto-capture
        boolean b = gamepad1.b;
        if (b && !pB) autoCapture = !autoCapture;
        pB = b;

        // X: reset averages
        boolean x = gamepad1.x;
        if (x && !pX) resetAverages();
        pX = x;

        // Y: capture a single sample now
        boolean y = gamepad1.y;
        if (y && !pY) tryCapture();
        pY = y;

        // D-pad: adjust manual field pose
        boolean up = gamepad1.dpad_up;
        if (up && !pUp) manY += POS_STEP_IN;
        pUp = up;

        boolean down = gamepad1.dpad_down;
        if (down && !pDown) manY -= POS_STEP_IN;
        pDown = down;

        boolean left = gamepad1.dpad_left;
        if (left && !pLeft) manX -= POS_STEP_IN;
        pLeft = left;

        boolean right = gamepad1.dpad_right;
        if (right && !pRight) manX += POS_STEP_IN;
        pRight = right;

        // Bumpers: adjust manual heading
        boolean lb = gamepad1.left_bumper;
        if (lb && !pLb) manHead -= HEAD_STEP_DEG;
        pLb = lb;

        boolean rb = gamepad1.right_bumper;
        if (rb && !pRb) manHead += HEAD_STEP_DEG;
        pRb = rb;
    }

    /** Convert the manual FTC field pose to Pedro and push it into the localizer. */
    private void applyManualPose() {
        if (!odometryOk || follower == null) return;
        double ftcHrad = Math.toRadians(manHead);
        double pedroX = manY + FIELD_HALF;
        double pedroY = FIELD_HALF - manX;
        double pedroH = ftcHrad - Math.PI / 2.0;
        follower.setPose(new Pose(pedroX, pedroY, pedroH));
        anchored = true;
    }

    private void resetAverages() {
        n = 0;
        sFwd = sLeft = sUp = 0;
        sQw = sQx = sQy = sQz = 0;
        rQw = rQx = rQy = rQz = 0;
        last = null;
    }

    // ---------------------------------------------------------------------
    // Capture / math
    // ---------------------------------------------------------------------
    private void captureIfDue() {
        if (!autoCapture || !anchored) return;
        long now = System.nanoTime();
        if (now - lastCaptureNs < AUTO_CAPTURE_INTERVAL_NS) return;
        lastCaptureNs = now;
        tryCapture();
    }

    /** Grab the best valid detection, solve the extrinsics for it, and fold it into the average. */
    private void tryCapture() {
        if (aprilTag == null || !anchored) return;
        List<AprilTagDetection> dets = aprilTag.getDetections();
        if (dets == null) return;
        for (AprilTagDetection det : dets) {
            Sample s = computeSample(det);
            if (s != null) {
                last = s;
                addSample(s);
                return;
            }
        }
    }

    /**
     * Solve cameraInRobot = inv(robotInField) . tagInField . inv(tagInCamera) for one detection.
     * Returns null if the detection or odometry is unusable.
     */
    private Sample computeSample(AprilTagDetection det) {
        if (!odometryOk || follower == null) return null;
        if (!(det instanceof AprilTagSingleDetection)) return null;
        AprilTagSingleDetection single = (AprilTagSingleDetection) det;
        if (single.metadata == null || det.rawPose == null || det.ftcPose == null) return null;

        Pose rp = follower.pose();
        if (rp == null) return null;

        // --- robotInField: odometry (Pedro) -> FTC field frame ---
        double ftcX = FIELD_HALF - rp.y();
        double ftcY = rp.x() - FIELD_HALF;
        double ftcH = rp.heading() + Math.PI / 2.0;

        OpenGLMatrix robotInField = OpenGLMatrix.identityMatrix()
                .translated((float) ftcX, (float) ftcY, 0f)
                .multiplied(OpenGLMatrix.rotation(AngleUnit.RADIANS, (float) ftcH, 0, 0, 1));

        // --- tagInField: from tag library metadata ---
        VectorF fp = single.metadata.fieldPosition;
        DistanceUnit fd = single.metadata.distanceUnit;
        float tgx = (float) DistanceUnit.INCH.fromUnit(fd, fp.get(0));
        float tgy = (float) DistanceUnit.INCH.fromUnit(fd, fp.get(1));
        float tgz = (float) DistanceUnit.INCH.fromUnit(fd, fp.get(2));
        OpenGLMatrix tagInField = OpenGLMatrix.identityMatrix()
                .translated(tgx, tgy, tgz)
                .multiplied(new OpenGLMatrix(single.metadata.fieldOrientation.toMatrix()));

        // --- tagInCamera: raw detection pose (tag relative to camera lens) ---
        AprilTagPoseRaw raw = det.rawPose;
        DistanceUnit du = det.distanceUnit;
        float cx = (float) DistanceUnit.INCH.fromUnit(du, raw.x);
        float cy = (float) DistanceUnit.INCH.fromUnit(du, raw.y);
        float cz = (float) DistanceUnit.INCH.fromUnit(du, raw.z);
        OpenGLMatrix tagInCamera = OpenGLMatrix.identityMatrix()
                .translated(cx, cy, cz)
                .multiplied(new OpenGLMatrix(raw.R));
        OpenGLMatrix cameraInTag = tagInCamera.inverted();

        // --- compose ---
        OpenGLMatrix camInRobot = robotInField.inverted()
                .multiplied(tagInField)
                .multiplied(cameraInTag);

        VectorF t = camInRobot.getTranslation();
        double fwd = t.get(0);
        double left = t.get(1);
        double up = t.get(2);

        // Orientation in the exact ZXZ convention used by AprilTagProcessor.setCameraPose().
        Orientation o = Orientation.getOrientation(camInRobot,
                AxesReference.INTRINSIC, AxesOrder.ZXZ, AngleUnit.DEGREES);
        double yaw = o.firstAngle;
        double pitch = o.secondAngle;
        double roll = o.thirdAngle;

        // Where the camera lens points, as an azimuth in the robot's horizontal plane.
        // OpenCV camera +Z = out of the lens; camInRobot maps camera axes into robot axes.
        double pointYaw = Math.toDegrees(Math.atan2(camInRobot.get(1, 2), camInRobot.get(0, 2)));

        Sample s = new Sample();
        s.id = single.id;
        s.pedroX = rp.x();
        s.pedroY = rp.y();
        s.pedroHeadDeg = Math.toDegrees(rp.heading());
        s.ftcX = ftcX;
        s.ftcY = ftcY;
        s.ftcHeadDeg = Math.toDegrees(ftcH);
        s.tagFx = tgx;
        s.tagFy = tgy;
        s.tagFz = tgz;
        s.camTx = cx;
        s.camTy = cy;
        s.camTz = cz;
        s.fwd = fwd;
        s.left = left;
        s.up = up;
        s.yaw = yaw;
        s.pitch = pitch;
        s.roll = roll;
        s.pointYaw = pointYaw;
        s.camInRobot = camInRobot;
        return s;
    }

    private void addSample(Sample s) {
        n++;
        sFwd += s.fwd;
        sLeft += s.left;
        sUp += s.up;

        // Orientation: average as quaternions (sign-aligned), not as Euler angles.
        Quaternion q = Quaternion.fromMatrix(s.camInRobot, 0);
        if (n == 1) {
            rQw = q.w; rQx = q.x; rQy = q.y; rQz = q.z;
        }
        double dot = q.w * rQw + q.x * rQx + q.y * rQy + q.z * rQz;
        double w = q.w, x = q.x, y = q.y, z = q.z;
        if (dot < 0) { w = -w; x = -x; y = -y; z = -z; } // keep on same hemisphere
        sQw += w; sQx += x; sQy += y; sQz += z;
    }

    // ---------------------------------------------------------------------
    // Telemetry
    // ---------------------------------------------------------------------
    private void showInstructions() {
        telemetry.addLine("=== ARDUCAM EXTRINSICS CALIBRATOR ===");
        telemetry.addLine("Solves: cameraInRobot = inv(robotInField)*tagInField*inv(tagInCamera)");
        telemetry.addLine("");
        telemetry.addLine("STEPS:");
        telemetry.addLine("1. Place robot at a field pose you KNOW");
        telemetry.addLine("   (e.g. your auto-start pose).");
        telemetry.addLine("2. Enter that pose with D-pad/L-R bumpers,");
        telemetry.addLine("   then press A to ANCHOR the odometry.");
        telemetry.addLine("3. Point the robot at an AprilTag (in library).");
        telemetry.addLine("4. Samples auto-capture. Watch RESULT build up.");
        telemetry.addLine("");
        telemetry.addLine("CONTROLS:");
        telemetry.addLine("  A    = anchor (apply manual pose)");
        telemetry.addLine("  B    = toggle auto-capture");
        telemetry.addLine("  Y    = capture one sample now");
        telemetry.addLine("  X    = reset averages");
        telemetry.addLine("  Dpad = adjust manual X/Y (0.5 in)");
        telemetry.addLine("  LB/RB= adjust heading (1 deg)");
        telemetry.addLine("");
        telemetry.addLine("NOTE: anchoring must NOT use a tag + guessed");
        telemetry.addLine("camera pose (that is circular). Use a pose you");
        telemetry.addLine("know from the field, not from the camera.");
    }

    private void buildTelemetry() {
        telemetry.addData("Samples", n);
        telemetry.addData("AutoCapture", autoCapture ? "ON" : "OFF");
        telemetry.addData("Anchored", anchored ? "YES" : "NO");
        telemetry.addData("Manual FTC pose (in/deg)",
                String.format("%.1f / %.1f / %.1f", manX, manY, manHead));

        if (odometryOk && follower != null && follower.pose() != null) {
            Pose rp = follower.pose();
            double ftcX = FIELD_HALF - rp.y();
            double ftcY = rp.x() - FIELD_HALF;
            double ftcH = Math.toDegrees(rp.heading() + Math.PI / 2.0);
            telemetry.addData("Odometry FTC pose (in/deg)",
                    String.format("%.2f / %.2f / %.1f", ftcX, ftcY, ftcH));
        } else {
            telemetry.addLine("Odometry: UNAVAILABLE");
        }

        if (last != null) {
            telemetry.addLine("--- STEP 1: detection (tag rel. camera, in) ---");
            telemetry.addData("  tag id / cam->tag xyz",
                    String.format("%d  %.2f / %.2f / %.2f", last.id, last.camTx, last.camTy, last.camTz));
            telemetry.addLine("--- STEP 2: tag in field (metadata, in) ---");
            telemetry.addData("  tag field xyz",
                    String.format("%.2f / %.2f / %.2f", last.tagFx, last.tagFy, last.tagFz));
            telemetry.addLine("--- STEP 3: robot odometry -> FTC field ---");
            telemetry.addData("  FTC robot pose x/y/heading",
                    String.format("%.2f / %.2f / %.1f", last.ftcX, last.ftcY, last.ftcHeadDeg));
            telemetry.addLine("--- STEP 4: camInRobot = inv(rIF)*tIF*inv(tIC) ---");
            telemetry.addData("  cam pos fwd/left/up (in)",
                    String.format("%.2f / %.2f / %.2f", last.fwd, last.left, last.up));
            telemetry.addData("  ZXZ yaw/pitch/roll (deg)",
                    String.format("%.1f / %.1f / %.1f", last.yaw, last.pitch, last.roll));
            telemetry.addData("  cam facing yaw (deg)",
                    String.format("%.1f", last.pointYaw));
        } else {
            telemetry.addLine("No valid single-tag detection yet.");
        }

        if (n > 0) {
            double mf = sFwd / n;
            double ml = sLeft / n;
            double mu = sUp / n;
            Quaternion avg = new Quaternion((float) sQw, (float) sQx, (float) sQy, (float) sQz, 0).normalized();
            OpenGLMatrix avgRot = new OpenGLMatrix(avg.toMatrix());
            Orientation o = Orientation.getOrientation(avgRot,
                    AxesReference.INTRINSIC, AxesOrder.ZXZ, AngleUnit.DEGREES);
            double yaw = o.firstAngle, pitch = o.secondAngle, roll = o.thirdAngle;
            double pointYaw = Math.toDegrees(Math.atan2(avgRot.get(1, 2), avgRot.get(0, 2)));

            telemetry.addLine("=========== RESULT (averaged) ===========");
            telemetry.addData("  cam position fwd/left/up (in)",
                    String.format("%.2f / %.2f / %.2f", mf, ml, mu));
            telemetry.addData("  cam position fwd/left/up (cm)",
                    String.format("%.1f / %.1f / %.1f", mf * 2.54, ml * 2.54, mu * 2.54));
            telemetry.addData("  yaw/pitch/roll ZXZ (deg)",
                    String.format("%.1f / %.1f / %.1f", yaw, pitch, roll));
            telemetry.addData("  cam facing yaw (deg)",
                    String.format("%.1f", pointYaw));
            telemetry.addLine("  paste into Arducam.setCameraPose():");
            telemetry.addData("    Position(INCH, fwd, left, up)",
                    String.format("%.3f, %.3f, %.3f", mf, ml, mu));
            telemetry.addData("    YawPitchRoll(DEG, yaw, pitch, roll)",
                    String.format("%.2f, %.2f, %.2f", yaw, pitch, roll));
            telemetry.addLine("=========================================");
        }
    }

    // ---------------------------------------------------------------------
    // Data holder
    // ---------------------------------------------------------------------
    private static class Sample {
        int id;
        double pedroX, pedroY, pedroHeadDeg;
        double ftcX, ftcY, ftcHeadDeg;
        double tagFx, tagFy, tagFz;
        double camTx, camTy, camTz;
        double fwd, left, up;
        double yaw, pitch, roll;
        double pointYaw;
        OpenGLMatrix camInRobot;
    }
}
