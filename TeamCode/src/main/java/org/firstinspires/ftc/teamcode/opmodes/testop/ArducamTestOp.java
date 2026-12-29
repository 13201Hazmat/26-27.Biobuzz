package org.firstinspires.ftc.teamcode.opmodes.testop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.vision.Arducam;

@TeleOp(name = "This better work")
public class ArducamTestOp extends OpMode {

    Arducam aprilTagWebcam = new Arducam();
    @Override
    public void init() {
        aprilTagWebcam.init(hardwareMap);
    }

    @Override
    public void loop() {
        aprilTagWebcam.update();
        telemetry.addData("Can See April Tag", aprilTagWebcam.canSeeTag());
        telemetry.addData("Can see Red Scoring", aprilTagWebcam.canSeeRedScoring());
        telemetry.addData("Can see Red Audience", aprilTagWebcam.canSeeRedAudience());
        telemetry.addData("Can see Blue Scoring", aprilTagWebcam.canSeeBlueScoring());
        telemetry.addData("Can see Blue Audience", aprilTagWebcam.canSeeBlueAudience());
        telemetry.addData("Relocalization Pose", aprilTagWebcam.getPedroPose());
        telemetry.update();
    }
}