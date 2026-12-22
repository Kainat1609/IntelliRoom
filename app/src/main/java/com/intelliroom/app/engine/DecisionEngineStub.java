package com.intelliroom.app.engine;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.intelliroom.app.data.DeviceStateStore;

import java.util.HashMap;
import java.util.Map;

public class DecisionEngineStub implements CommandDispatcher {

    private final DeviceStateStore stateStore = DeviceStateStore.getInstance();

    private FirebaseFirestore getDb() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    private FirebaseAuth getAuth() {
        try {
            return FirebaseAuth.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public DispatchResult dispatch(String device, String action, String source) {
        boolean isModeChange = "MODE".equals(device);

        // FR-30: Mode rule - device gestures are accepted only in MANUAL mode.
        // Auto/Manual switch gestures are always allowed.
        if (!isModeChange && stateStore.isAutoMode()) {
            DispatchResult res = new DispatchResult(
                    ResultValue.BLOCKED,
                    "Auto mode is active. Switch to Manual to control devices.",
                    true
            );
            logToFirestore(device, action, source, "BLOCKED", res.message);
            return res;
        }

        // Handle Mode change gestures
        if (isModeChange) {
            if ("AUTO".equals(action)) {
                stateStore.setAutoMode(true);
            } else if ("MANUAL".equals(action)) {
                stateStore.setAutoMode(false);
            }
            DispatchResult res = new DispatchResult(
                    ResultValue.EXECUTED,
                    "Mode switched to " + action + " (Simulated)",
                    true
            );
            logToFirestore(device, action, source, "EXECUTED", res.message);
            return res;
        }

        // FR-41, FR-43, FR-44: Safety Validator / AC & Heater Interlock rule
        if ("AC".equals(device) && "TOGGLE".equals(action)) {
            boolean nextAcState = !stateStore.isAcOn();
            if (nextAcState && stateStore.isHeaterOn()) {
                DispatchResult res = new DispatchResult(
                        ResultValue.BLOCKED,
                        "Interlock: Cannot turn AC ON while Heater is ON.",
                        true
                );
                logToFirestore(device, action, source, "BLOCKED", res.message);
                return res;
            }
        }
        if ("HEATER".equals(device) && "TOGGLE".equals(action)) {
            boolean nextHeaterState = !stateStore.isHeaterOn();
            if (nextHeaterState && stateStore.isAcOn()) {
                DispatchResult res = new DispatchResult(
                        ResultValue.BLOCKED,
                        "Interlock: Cannot turn Heater ON while AC is ON.",
                        true
                );
                logToFirestore(device, action, source, "BLOCKED", res.message);
                return res;
            }
        }

        // Execute device toggle
        String message = "";
        switch (device) {
            case "FAN":
                stateStore.toggleFan();
                message = "Fan turned " + (stateStore.isFanOn() ? "ON" : "OFF") + " (Simulated)";
                break;
            case "LIGHT":
                stateStore.toggleLight();
                message = "Light turned " + (stateStore.isLightOn() ? "ON" : "OFF") + " (Simulated)";
                break;
            case "AC":
                stateStore.toggleAc();
                message = "AC turned " + (stateStore.isAcOn() ? "ON" : "OFF") + " (Simulated)";
                break;
            case "HEATER":
                stateStore.toggleHeater();
                message = "Heater turned " + (stateStore.isHeaterOn() ? "ON" : "OFF") + " (Simulated)";
                break;
            default:
                DispatchResult res = new DispatchResult(ResultValue.NOT_UNDERSTOOD, "Gesture not understood", true);
                logToFirestore(device, action, source, "NOT_UNDERSTOOD", res.message);
                return res;
        }

        DispatchResult res = new DispatchResult(ResultValue.EXECUTED, message, true);
        logToFirestore(device, action, source, "EXECUTED", res.message);
        return res;
    }

    private void logToFirestore(String deviceId, String action, String source, String result, String message) {
        try {
            FirebaseAuth auth = getAuth();
            FirebaseUser user = auth != null ? auth.getCurrentUser() : null;
            String userId = user != null ? user.getUid() : "anonymous";

            Map<String, Object> log = new HashMap<>();
            log.put("timestamp", FieldValue.serverTimestamp());
            log.put("userId", userId);
            log.put("source", source != null ? source : "GESTURE");
            log.put("deviceId", deviceId);
            log.put("action", action);
            log.put("result", result);
            log.put("message", message);
            log.put("simulated", true);

            FirebaseFirestore db = getDb();
            if (db != null) {
                db.collection("activityLogs").add(log)
                        .addOnFailureListener(e -> {
                            // Offline persistence will queue it automatically
                        });
            }
        } catch (Exception ignored) {}
    }
}
