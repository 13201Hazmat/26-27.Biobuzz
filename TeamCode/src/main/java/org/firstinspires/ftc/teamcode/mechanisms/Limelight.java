package org.firstinspires.ftc.teamcode.mechanisms;

import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

import dev.nextftc.control.geometry.Pose2d;
import dev.nextftc.hardware.webcams.NextLimelight;
import dev.nextftc.robot.Mechanism;

public class Limelight implements Mechanism {
    private final NextLimelight limelight = new NextLimelight("limelight");

    public enum LimelightState {
        HIVE,
        TRACKING,
        IDLE
    }

    private static final int HIVE_PIPELINE = 0;
    private static final int TRACKING_PIPELINE = 4;
    private LimelightState limelightState = LimelightState.IDLE;

    public Limelight() {
        limelight.setPollRate(50);
    }

    public Command setHiveState() {
        return instant(() -> {
            this.limelightState = LimelightState.HIVE;
            limelight.setPipeline(HIVE_PIPELINE);
            if (!limelight.isRunning()) {
                limelight.start();
            }
        });
    }

    public Command setTrackingState() {
        return instant(() -> {
            this.limelightState = LimelightState.TRACKING;
            limelight.setPipeline(TRACKING_PIPELINE);
            if (!limelight.isRunning()) {
                limelight.start();
            }
        });
    }

    public Command idle() {
        return instant(() -> {
            this.limelightState = LimelightState.IDLE;
            if (limelight.isRunning()) {
                limelight.stop();
            }
        });
    }

    public LimelightState getLimelightState() {
        return this.limelightState;
    }

    public Command init() {
        return setHiveState();
    }

    public Command stop() {
        return idle();
    }

    public int getCurrentId() {
        LLResult result = limelight.getLatestResult();
        if (result != null && result.getFiducialResults() != null) {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
                return tag.getFiducialId();
            }
        }
        return -1;
    }

    public int getCurrId() {
        return -1;
    }

    public Pose2d getRelocalizePose() {
        return limelight.getPedroPose();
    }

    @Override
    public void periodic() {
        if (limelightState == LimelightState.HIVE || limelightState == LimelightState.TRACKING) {

        }
    }
}