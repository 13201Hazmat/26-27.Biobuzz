package org.firstinspires.ftc.teamcode.mechanisms.vision;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.mechanisms.vision.Arducam;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@Autonomous(name = "This better work")
public class AprilTagWebcamExample extends OpMode {

    Arducam aprilTagWebcam = new Arducam();
    @Override
    public void init() {
        aprilTagWebcam.init(hardwareMap, telemetry);
    }

    @Override
    public void loop() {
        aprilTagWebcam.update();
        AprilTagDetection id20 = aprilTagWebcam.getTagBySpecificId(20);
        aprilTagWebcam.displayDetectionTelemetry(id20);
    }
}
