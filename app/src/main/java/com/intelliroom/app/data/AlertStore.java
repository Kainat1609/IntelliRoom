package com.intelliroom.app.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.intelliroom.app.model.SafetyAlert;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AlertStore {

    private static final AlertStore INSTANCE = new AlertStore();

    public static AlertStore getInstance() {
        return INSTANCE;
    }

    private final MutableLiveData<List<SafetyAlert>> alertsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> buzzerLiveData = new MutableLiveData<>(true);
    private final List<SafetyAlert> alertsList = new ArrayList<>();

    private AlertStore() {
        initializeDefaultAlerts();
    }

    private void initializeDefaultAlerts() {
        long now = System.currentTimeMillis();

        // FR-45, FR-46, FR-47: Critical Gas Leakage Alert
        SafetyAlert gasLeakAlert = new SafetyAlert(
                "alert_gas_leak_1",
                "Gas Leakage Detected!",
                "Dangerous gas level detected in the room. Please take immediate action.",
                SafetyAlert.Severity.CRITICAL,
                "Critical",
                now - (3 * 60 * 1000), // 3 minutes ago
                true,
                false,
                "GAS_LEAK"
        );

        // Warning Alert
        SafetyAlert tempAlert = new SafetyAlert(
                "alert_temp_1",
                "High Room Temperature Warning",
                "Room temperature exceeded 38°C. Automated cooling response initiated.",
                SafetyAlert.Severity.WARNING,
                "Warning",
                now - (42 * 60 * 1000), // 42 minutes ago
                false,
                false,
                "HIGH_TEMP"
        );

        // Resolved Alert
        SafetyAlert smokeTestAlert = new SafetyAlert(
                "alert_smoke_1",
                "Smoke Sensor Diagnostic Normal",
                "Routine safety sensor check completed. No smoke or fire hazard detected.",
                SafetyAlert.Severity.RESOLVED,
                "Resolved",
                now - (120 * 60 * 1000), // 2 hours ago
                false,
                true,
                "SMOKE"
        );

        alertsList.add(gasLeakAlert);
        alertsList.add(tempAlert);
        alertsList.add(smokeTestAlert);

        alertsLiveData.setValue(new ArrayList<>(alertsList));
        updateBuzzerState();
    }

    public LiveData<List<SafetyAlert>> getAlertsLiveData() {
        return alertsLiveData;
    }

    public LiveData<Boolean> getBuzzerLiveData() {
        return buzzerLiveData;
    }

    public boolean isBuzzerActive() {
        return Boolean.TRUE.equals(buzzerLiveData.getValue());
    }

    public SafetyAlert getActiveCriticalAlert() {
        for (SafetyAlert alert : alertsList) {
            if (alert.getSeverity() == SafetyAlert.Severity.CRITICAL && !alert.isAcknowledged()) {
                return alert;
            }
        }
        return null;
    }

    public int getUnacknowledgedCount() {
        int count = 0;
        for (SafetyAlert alert : alertsList) {
            if (!alert.isAcknowledged()) {
                count++;
            }
        }
        return count;
    }

    /**
     * FR-45: Automatically generate an alert when a configured safety condition is detected.
     * FR-47: Activate the hardware buzzer whenever a new safety alert is generated.
     */
    public void generateAlert(String title, String description, SafetyAlert.Severity severity, String type) {
        String id = "alert_" + UUID.randomUUID().toString().substring(0, 8);
        boolean activateBuzzer = (severity == SafetyAlert.Severity.CRITICAL || severity == SafetyAlert.Severity.WARNING);
        String status = severity == SafetyAlert.Severity.CRITICAL ? "Critical" :
                        severity == SafetyAlert.Severity.WARNING ? "Warning" : "Resolved";

        SafetyAlert newAlert = new SafetyAlert(
                id,
                title,
                description,
                severity,
                status,
                System.currentTimeMillis(),
                activateBuzzer,
                false,
                type
        );

        alertsList.add(0, newAlert);
        if (activateBuzzer) {
            buzzerLiveData.setValue(true);
        }
        alertsLiveData.setValue(new ArrayList<>(alertsList));
    }

    public void generateGasLeakageAlert() {
        generateAlert(
                "Gas Leakage Detected!",
                "Dangerous gas level detected in the room. Please take immediate action.",
                SafetyAlert.Severity.CRITICAL,
                "GAS_LEAK"
        );
    }

    public void generateHighTempAlert() {
        generateAlert(
                "High Room Temperature Detected!",
                "Extreme heat level detected. Automated HVAC emergency mode triggered.",
                SafetyAlert.Severity.WARNING,
                "HIGH_TEMP"
        );
    }

    public void generateSmokeAlert() {
        generateAlert(
                "Smoke Hazard Warning!",
                "Smoke detected near ceiling sensor. Hardware alarm triggered.",
                SafetyAlert.Severity.CRITICAL,
                "SMOKE"
        );
    }

    /**
     * Acknowledge / Dismiss an alert
     */
    public void acknowledgeAlert(String alertId) {
        for (SafetyAlert alert : alertsList) {
            if (alert.getId().equals(alertId)) {
                alert.setAcknowledged(true);
                break;
            }
        }
        updateBuzzerState();
        alertsLiveData.setValue(new ArrayList<>(alertsList));
    }

    public void acknowledgeAllAlerts() {
        for (SafetyAlert alert : alertsList) {
            alert.setAcknowledged(true);
        }
        updateBuzzerState();
        alertsLiveData.setValue(new ArrayList<>(alertsList));
    }

    public void toggleBuzzer() {
        boolean currentState = isBuzzerActive();
        buzzerLiveData.setValue(!currentState);
    }

    public void silenceBuzzer() {
        buzzerLiveData.setValue(false);
        for (SafetyAlert alert : alertsList) {
            alert.setBuzzerActive(false);
        }
        alertsLiveData.setValue(new ArrayList<>(alertsList));
    }

    private void updateBuzzerState() {
        boolean hasUnacknowledgedCritical = false;
        for (SafetyAlert alert : alertsList) {
            if (alert.getSeverity() == SafetyAlert.Severity.CRITICAL && !alert.isAcknowledged() && alert.isBuzzerActive()) {
                hasUnacknowledgedCritical = true;
                break;
            }
        }
        buzzerLiveData.setValue(hasUnacknowledgedCritical);
    }
}
