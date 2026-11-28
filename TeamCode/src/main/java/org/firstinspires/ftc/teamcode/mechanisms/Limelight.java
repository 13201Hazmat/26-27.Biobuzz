package org.firstinspires.ftc.teamcode.mechanisms;

import static com.pedropathing.ivy.groups.Groups.parallel;

import com.pedropathing.ivy.Command;

import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.hardware.webcams.NextLimelight;
import dev.nextftc.robot.Mechanism;

public class Limelight implements Mechanism {
    private NextServo limelightServo = new NextServo("limelightServo");
    private NextLimelight limelight = new NextLimelight("limelight");

    public enum LimelightState {
        HIVE,
        TRACKING,
        OFF
    }
    private static final double HIVE_POS = 1.0;
    private static final double TRACKING_POS = 0.0;
    private static final int HIVE_PIPELINE = 1;
    private static final int TRACKING_PIPELINE = 1;
    public LimelightState limelightState;


    public Limelight() {
        limelight.setPollRate(50);
        limelightState = LimelightState.HIVE;
    }

    public Command setHiveState() {
        return instant(() -> this.limelightState = LimelightState.HIVE);
    }

    public Command setTrackingState() {
        return instant(() -> this.limelightState = LimelightState.TRACKING);
    }

    public Command off() {
        return instant(() -> this.limelightState = LimelightState.OFF);
    }

    public LimelightState getLimelightState() {
        return this.limelightState;
    }

    private Command setHivePos() {
        return instant(() -> limelightServo.setPosition(HIVE_POS));
    }

    private Command setTrackingPos() {
        return instant(() -> limelightServo.setPosition(TRACKING_POS));
    }

    private Command setHivePipeline() {
        return instant(() -> limelight.setPipeline(HIVE_PIPELINE));
    }

    private Command setTrackingPipeline() {
        return instant(() -> limelight.setPipeline(TRACKING_PIPELINE));
    }

    public Command setHive() {
        return parallel(setHivePos(), setHivePipeline(), setHiveState());
    }

    public Command setTracking() {
        return parallel(setTrackingPos(), setTrackingPipeline(), setTrackingState());
    }

    public Command init() {
        return parallel(setHive(), instant(() -> limelight.start()));
    }

    public Command stop() {
        return instant(limelight::stop);
    }

    @Override
    public void periodic() {
        if(limelightState == LimelightState.HIVE) {
            setHive();
        } else if (limelightState == LimelightState.TRACKING) {
            setTracking();
        } else {
            stop();
        }
    }
}
