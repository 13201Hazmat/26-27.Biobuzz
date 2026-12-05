
package org.firstinspires.ftc.teamcode.opmodes.testop;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.telemetry.Telemetry;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextUtility;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextUtility(name = "Arducam Test")
public class ArducamTestOp extends NextOpMode {

    private final HazmatRobot robot;

    public ArducamTestOp(HazmatRobot robot) {
        super(robot);
        this.robot = robot;

        robot.setActiveOpMode(this);
    }

    @Override
    public void start() {

        CommandGamepad gp1 = new CommandGamepad(gamepad1);

        robot.getDrivetrain().startDrive(gamepad1);

        gp1.x().onTrue(
                instant(() -> {
                    Pose visionPose = robot.getArducam().getPedroPose();
                    if (visionPose != null) {
                        robot.setPose(visionPose);
                        Telemetry.log("Relocalization", "SUCCESS");
                        Telemetry.log("Vision Pose", visionPose);
                    } else {
                        Telemetry.log("Relocalization", "FAILED");
                        Telemetry.log("Reason", "No valid AprilTag pose");
                    }
                })
        );
    }

    @Override
    public void periodic() {
        robot.getArducam().debug();
        Telemetry.log("Pedro Pose", robot.getPose());
        Pose visionPose = robot.getArducam().getPedroPose();
        if (visionPose != null) {
            Telemetry.log("Robot Pose", visionPose);
        } else {
            Telemetry.log("Robot Pose", "No valid detection");
        }
    }

    @Override
    public void end() {
        robot.getArducam().stop();
    }
}
