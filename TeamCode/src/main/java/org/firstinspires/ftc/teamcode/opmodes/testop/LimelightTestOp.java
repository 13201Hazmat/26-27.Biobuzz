package org.firstinspires.ftc.teamcode.opmodes.testop;

import static com.pedropathing.ivy.commands.Commands.instant;

import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextUtility;
import dev.nextftc.robot.triggers.CommandGamepad;
import dev.nextftc.robot.triggers.Trigger;

@NextUtility(name = "Limelight Test")
public class LimelightTestOp extends NextOpMode {
    private final HazmatRobot robot;

    public LimelightTestOp(HazmatRobot robot) {
        super(robot);
        this.robot = robot;

        robot.setActiveOpMode(this);

        Trigger.Companion.getDefaultEventLoop().clear();
    }

    @Override
    public void start() {
        CommandGamepad gp1 = new CommandGamepad(gamepad1);

        robot.getDrivetrain().startDrive(gamepad1);

        gp1.rightBumper().onTrue(robot.getLimelight().setHiveState());
        gp1.leftBumper().onTrue(robot.getLimelight().setTrackingState());
        gp1.x().onTrue(instant(robot::relocalize));
    }

    @Override
    public void periodic() {
        telemetry.addData("Limelight State", robot.getLimelight().getLimelightState());
        telemetry.addData("April Tag ID", robot.getLimelight().getCurrentId());
        telemetry.addData("Last Valid ID", robot.getLimelight().getCurrId());
        telemetry.update();
    }
}