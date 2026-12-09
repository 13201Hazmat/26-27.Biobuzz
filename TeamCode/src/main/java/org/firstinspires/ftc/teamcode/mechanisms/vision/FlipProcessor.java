package org.firstinspires.ftc.teamcode.mechanisms.vision;

import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.firstinspires.ftc.vision.VisionProcessor;
import android.graphics.Canvas;

public class FlipProcessor implements VisionProcessor {

    @Override
    public void init(int width, int height, CameraCalibration calibration) {
        // Initialization code if needed
    }

    @Override
    public Object processFrame(Mat frame, long captureTimeNanos) {
        // Flip the image in place
        // flipCode = 0: flip vertically (upside down)
        // flipCode = 1: flip horizontally (mirror)
        // flipCode = -1: flip both (180-degree rotation)
        Core.flip(frame, frame, 0);

        // Add your detection or color processing logic here

        return null;
    }

    @Override
    public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight, float scaleBmpPxToCanvasPx, float scaleCanvasDensity, Object userContext) {
        // Optional drawing code
    }
}