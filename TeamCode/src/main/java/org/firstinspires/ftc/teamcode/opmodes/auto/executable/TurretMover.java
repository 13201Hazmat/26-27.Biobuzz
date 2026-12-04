package org.firstinspires.ftc.teamcode.opmodes.auto.executable;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.data.Alliance;
import org.firstinspires.ftc.teamcode.data.BallType;
import org.firstinspires.ftc.teamcode.data.PoseStorage;
import org.firstinspires.ftc.teamcode.opmodes.auto.setup.Runnables;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextAutonomous;
import dev.nextftc.robot.opmode.NextOpMode;

@NextAutonomous(name = "Turret Auto")
public class TurretMover extends NextOpMode {
    protected final HazmatRobot robot;
    public TurretMover(HazmatRobot robot) {
        super(robot);
        this.robot = robot;

        robot.getFollower();
    }

    public Command moveTurret() {
        return instant(() -> robot.getTurret().setTurretAngle(242));
    }

    @Override
    public void start() {
        moveTurret().schedule();
    }

    @Override
    public void disabledPeriodic() {
        robot.init().schedule();
    }

    @Override
    public void periodic() {
    }

    @Override
    public void end() {
        PoseStorage.save(robot.getFollower().pose());
    }
}
