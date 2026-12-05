package org.firstinspires.ftc.teamcode.opmodes.auto.executable;

import com.skeletonarmy.marrow.prompts.OptionPrompt;
import com.skeletonarmy.marrow.prompts.Prompter;

import org.firstinspires.ftc.teamcode.opmodes.auto.setup.PathsAndPoses;
import org.firstinspires.ftc.teamcode.opmodes.auto.setup.Runnables;
import org.firstinspires.ftc.teamcode.robot.HazmatRobot;

import dev.nextftc.robot.opmode.NextAutonomous;
import dev.nextftc.robot.opmode.NextOpMode;

@NextAutonomous(name = "Hive Open Auto")
public class HiveOpenAuto extends NextOpMode {
    private final HazmatRobot robot;
    private Runnables runnables;
    private PathsAndPoses paths;
    private final Prompter prompter = new Prompter(telemetry, gamepad1, gamepad2);
    public HiveOpenAuto(HazmatRobot robot) {
        super(robot);
        this.robot = robot;
        this.runnables = new Runnables(robot);
        this.paths = new PathsAndPoses();
    }

    public void onPromptsComplete() {
        double delay = prompter.get("delay");
        boolean enablePark = prompter.get("enable_park");
        int parkLocation = prompter.getOrDefault("park_location", 0);

        telemetry.addData("Selected Delay", delay);
        telemetry.addData("Is Parking?", enablePark);
        telemetry.addData("Selected Park Location", parkLocation);
        telemetry.update();
    }

    @Override
    public void disabledPeriodic() {
        prompter.prompt("runnable", new OptionPrompt<>("Select Runnable",
                "Leave Auto",
                "Preload Auto",
                "Garden Auto",
                "Close Flower Auto",
                "Far Flower Auto",
                "Everything Auto"
        ));
    }

    @Override
    public void start() {
    }

    @Override
    public void end() {
    }
}
