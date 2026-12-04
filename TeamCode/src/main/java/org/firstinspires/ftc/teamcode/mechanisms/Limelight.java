package org.firstinspires.ftc.teamcode.mechanisms;

import com.pedropathing.ivy.Command;
import dev.nextftc.hardware.webcams.NextLimelight;
import dev.nextftc.robot.Mechanism;

public class Limelight implements Mechanism {
    private final NextLimelight limelight = new NextLimelight("limelight");

    public enum LimelightState {
        TRACKING,
        IDLE
    }

    private static final int TRACKING_PIPELINE = 4;
    private LimelightState limelightState = LimelightState.IDLE;

    public Limelight() {
        limelight.setPollRate(50);
    }

    public Command setTrackingMode() {
        return instant(() -> {
            this.limelightState = LimelightState.TRACKING;
            limelight.setPipeline(TRACKING_PIPELINE);
            if (!limelight.isRunning()) {
                limelight.start();
            }
        });
    }

    private Command setIdle() {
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
        return setTrackingMode();
    }

    public Command stop() {
        return setIdle();
    }

    @Override
    public void periodic() {
    }
}