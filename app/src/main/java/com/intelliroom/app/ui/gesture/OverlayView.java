package com.intelliroom.app.ui.gesture;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult;
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;

import java.util.List;

public class OverlayView extends View {

    private HandLandmarkerResult results;
    private Paint pointPaint;
    private Paint linePaint;
    private int imageWidth = 1;
    private int imageHeight = 1;

    // MediaPipe Hand landmark connections
    private static final int[][] CONNECTIONS = {
            {0, 1}, {1, 2}, {2, 3}, {3, 4},       // Thumb
            {0, 5}, {5, 6}, {6, 7}, {7, 8},       // Index
            {5, 9}, {9, 10}, {10, 11}, {11, 12},  // Middle
            {9, 13}, {13, 14}, {14, 15}, {15, 16},// Ring
            {13, 17}, {17, 18}, {18, 19}, {19, 20},// Pinky
            {0, 17}                               // Palm base
    };

    public OverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        pointPaint = new Paint();
        pointPaint.setColor(Color.parseColor("#00C6FF")); // Cyan accent
        pointPaint.setStrokeWidth(8f);
        pointPaint.setStyle(Paint.Style.FILL);

        linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#FFFFFF")); // White skeleton
        linePaint.setStrokeWidth(4f);
        linePaint.setStyle(Paint.Style.STROKE);
    }

    public void setResults(HandLandmarkerResult handLandmarkerResults, int width, int height) {
        this.results = handLandmarkerResults;
        this.imageWidth = width;
        this.imageHeight = height;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (results == null || results.landmarks() == null || results.landmarks().isEmpty()) {
            return;
        }

        float scaleX = getWidth() / (float) imageWidth;
        float scaleY = getHeight() / (float) imageHeight;

        for (List<NormalizedLandmark> landmarkList : results.landmarks()) {
            // Draw connections
            for (int[] connection : CONNECTIONS) {
                NormalizedLandmark start = landmarkList.get(connection[0]);
                NormalizedLandmark end = landmarkList.get(connection[1]);
                canvas.drawLine(
                        start.x() * imageWidth * scaleX,
                        start.y() * imageHeight * scaleY,
                        end.x() * imageWidth * scaleX,
                        end.y() * imageHeight * scaleY,
                        linePaint
                );
            }

            // Draw points
            for (NormalizedLandmark landmark : landmarkList) {
                canvas.drawCircle(
                        landmark.x() * imageWidth * scaleX,
                        landmark.y() * imageHeight * scaleY,
                        6f,
                        pointPaint
                );
            }
        }
    }
}
