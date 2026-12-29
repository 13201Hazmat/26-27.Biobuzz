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
        Core.flip(frame, frame, 0);

        return null;
    }

    @Override
    public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight, float scaleBmpPxToCanvasPx, float scaleCanvasDensity, Object userContext) {
    }
}