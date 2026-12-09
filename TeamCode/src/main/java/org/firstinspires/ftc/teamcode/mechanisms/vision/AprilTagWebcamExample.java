package org.firstinspires.ftc.teamcode.mechanisms.vision;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@TeleOp(name = "This better work")
public class AprilTagWebcamExample extends OpMode {

    Arducam aprilTagWebcam = new Arducam();
    @Override
    public void init() {
        aprilTagWebcam.init(hardwareMap);
    }

    @Override
    public void loop() {
        aprilTagWebcam.update();
//        AprilTagDetection id20 = aprilTagWebcam.getTagBySpecificId(20);
//        aprilTagWebcam.debug(id20);
        telemetry.addData("Can See April Tag", aprilTagWebcam.canSeeTag());
        telemetry.addData("Relocalization Pose", aprilTagWebcam.getPedroPose());
        telemetry.update();
    }
}
