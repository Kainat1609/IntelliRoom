package com.intelliroom.app.ui.gesture;

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;
import java.util.List;

public class GestureClassifier {

    public enum GestureType {
        FAN_TOGGLE,
        LIGHT_TOGGLE,
        AC_TOGGLE,
        HEATER_TOGGLE,
        MODE_AUTO,
        MODE_MANUAL,
        UNKNOWN
    }

    public static GestureType classify(List<NormalizedLandmark> landmarks) {
        if (landmarks == null || landmarks.size() < 21) {
            return GestureType.UNKNOWN;
        }

        // Wrist is landmark 0
        NormalizedLandmark wrist = landmarks.get(0);

        // Check extension status of fingers (comparing tip distance from wrist vs PIP joint distance from wrist)
        boolean indexExtended = isFingerExtended(landmarks, 8, 6, wrist);
        boolean middleExtended = isFingerExtended(landmarks, 12, 10, wrist);
        boolean ringExtended = isFingerExtended(landmarks, 16, 14, wrist);
        boolean pinkyExtended = isFingerExtended(landmarks, 20, 18, wrist);
        boolean thumbExtended = isThumbExtended(landmarks);
        boolean thumbUp = isThumbUp(landmarks);

        // Closed fist: all fingers curled
        if (!indexExtended && !middleExtended && !ringExtended && !pinkyExtended && !thumbExtended) {
            return GestureType.MODE_MANUAL;
        }

        // Thumbs up: thumb extended upward, others curled
        if (thumbUp && !indexExtended && !middleExtended && !ringExtended && !pinkyExtended) {
            return GestureType.MODE_AUTO;
        }

        // 1 finger (index only)
        if (indexExtended && !middleExtended && !ringExtended && !pinkyExtended) {
            return GestureType.FAN_TOGGLE;
        }

        // 2 fingers (index + middle)
        if (indexExtended && middleExtended && !ringExtended && !pinkyExtended) {
            return GestureType.LIGHT_TOGGLE;
        }

        // 3 fingers (index + middle + ring)
        if (indexExtended && middleExtended && ringExtended && !pinkyExtended) {
            return GestureType.AC_TOGGLE;
        }

        // 4 fingers (thumb tucked or not extended)
        if (indexExtended && middleExtended && ringExtended && pinkyExtended && !thumbExtended) {
            return GestureType.HEATER_TOGGLE;
        }

        return GestureType.UNKNOWN;
    }

    private static boolean isFingerExtended(List<NormalizedLandmark> landmarks, int tipIdx, int pipIdx, NormalizedLandmark wrist) {
        NormalizedLandmark tip = landmarks.get(tipIdx);
        NormalizedLandmark pip = landmarks.get(pipIdx);

        float tipDist = distance(tip, wrist);
        float pipDist = distance(pip, wrist);

        return tipDist > pipDist * 1.15f;
    }

    private static boolean isThumbExtended(List<NormalizedLandmark> landmarks) {
        NormalizedLandmark tip = landmarks.get(4);
        NormalizedLandmark ip = landmarks.get(3);
        NormalizedLandmark wrist = landmarks.get(0);
        return distance(tip, wrist) > distance(ip, wrist) * 1.15f;
    }

    private static boolean isThumbUp(List<NormalizedLandmark> landmarks) {
        NormalizedLandmark thumbTip = landmarks.get(4);
        NormalizedLandmark wrist = landmarks.get(0);
        // Thumb tip is significantly higher (smaller y in image coords) than wrist and MCP joints
        return thumbTip.y() < wrist.y() - 0.1f && isThumbExtended(landmarks);
    }

    private static float distance(NormalizedLandmark p1, NormalizedLandmark p2) {
        float dx = p1.x() - p2.x();
        float dy = p1.y() - p2.y();
        float dz = p1.z() - p2.z();
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
