package com.intelliroom.app.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class DeviceStateStore {
    private static final DeviceStateStore INSTANCE = new DeviceStateStore();

    public static DeviceStateStore getInstance() {
        return INSTANCE;
    }

    private final MutableLiveData<Boolean> fanOn = new MutableLiveData<>(false);
    private final MutableLiveData<String> fanSpeed = new MutableLiveData<>("MED"); // LOW, MED, HIGH

    private final MutableLiveData<Boolean> lightOn = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> lightBrightness = new MutableLiveData<>(75); // 0..100%

    private final MutableLiveData<Boolean> acOn = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> acTemp = new MutableLiveData<>(22); // °C

    private final MutableLiveData<Boolean> heaterOn = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> heaterTemp = new MutableLiveData<>(26); // °C

    private final MutableLiveData<Boolean> autoMode = new MutableLiveData<>(false); // false = MANUAL, true = AUTO
    private final MutableLiveData<Boolean> systemSafe = new MutableLiveData<>(true); // true = SAFE

    private DeviceStateStore() {}

    public LiveData<Boolean> getFanOn() { return fanOn; }
    public LiveData<String> getFanSpeed() { return fanSpeed; }
    public LiveData<Boolean> getLightOn() { return lightOn; }
    public LiveData<Integer> getLightBrightness() { return lightBrightness; }
    public LiveData<Boolean> getAcOn() { return acOn; }
    public LiveData<Integer> getAcTemp() { return acTemp; }
    public LiveData<Boolean> getHeaterOn() { return heaterOn; }
    public LiveData<Integer> getHeaterTemp() { return heaterTemp; }
    public LiveData<Boolean> getAutoMode() { return autoMode; }
    public LiveData<Boolean> getSystemSafe() { return systemSafe; }

    public boolean isFanOn() { return Boolean.TRUE.equals(fanOn.getValue()); }
    public String getFanSpeedValue() { return fanSpeed.getValue() != null ? fanSpeed.getValue() : "MED"; }
    public boolean isLightOn() { return Boolean.TRUE.equals(lightOn.getValue()); }
    public int getLightBrightnessValue() { return lightBrightness.getValue() != null ? lightBrightness.getValue() : 75; }
    public boolean isAcOn() { return Boolean.TRUE.equals(acOn.getValue()); }
    public int getAcTempValue() { return acTemp.getValue() != null ? acTemp.getValue() : 22; }
    public boolean isHeaterOn() { return Boolean.TRUE.equals(heaterOn.getValue()); }
    public int getHeaterTempValue() { return heaterTemp.getValue() != null ? heaterTemp.getValue() : 26; }
    public boolean isAutoMode() { return Boolean.TRUE.equals(autoMode.getValue()); }
    public boolean isSystemSafe() { return Boolean.TRUE.equals(systemSafe.getValue()); }

    public void setFanOn(boolean value) { fanOn.setValue(value); }
    public void setLightOn(boolean value) { lightOn.setValue(value); }
    public void setAcOn(boolean value) { acOn.setValue(value); }
    public void setHeaterOn(boolean value) { heaterOn.setValue(value); }
    public void setAutoMode(boolean value) { autoMode.setValue(value); }
    public void setSystemSafe(boolean value) { systemSafe.setValue(value); }

    public void toggleFan() { setFanOn(!isFanOn()); }
    public void toggleLight() { setLightOn(!isLightOn()); }
    public void toggleAc() { setAcOn(!isAcOn()); }
    public void toggleHeater() { setHeaterOn(!isHeaterOn()); }
    public void toggleAutoMode() { setAutoMode(!isAutoMode()); }

    // Fan speed controls
    public void increaseFanSpeed() {
        if (!isFanOn()) {
            setFanOn(true);
            return;
        }
        String current = getFanSpeedValue();
        if ("LOW".equals(current)) fanSpeed.setValue("MED");
        else if ("MED".equals(current)) fanSpeed.setValue("HIGH");
    }

    public void decreaseFanSpeed() {
        String current = getFanSpeedValue();
        if ("HIGH".equals(current)) fanSpeed.setValue("MED");
        else if ("MED".equals(current)) fanSpeed.setValue("LOW");
        else if ("LOW".equals(current)) setFanOn(false);
    }

    // Light brightness controls
    public void increaseLightBrightness() {
        if (!isLightOn()) {
            setLightOn(true);
            return;
        }
        int b = getLightBrightnessValue();
        if (b < 100) {
            lightBrightness.setValue(Math.min(100, b + 10));
        }
    }

    public void decreaseLightBrightness() {
        int b = getLightBrightnessValue();
        if (b > 10) {
            lightBrightness.setValue(Math.max(10, b - 10));
        } else {
            setLightOn(false);
        }
    }

    // AC controls
    public void increaseAcTemp() {
        if (!isAcOn()) {
            setAcOn(true);
            return;
        }
        int t = getAcTempValue();
        if (t < 30) acTemp.setValue(t + 1);
    }

    public void decreaseAcTemp() {
        int t = getAcTempValue();
        if (t > 16) acTemp.setValue(t - 1);
    }

    // Heater controls
    public void increaseHeaterTemp() {
        if (!isHeaterOn()) {
            setHeaterOn(true);
            return;
        }
        int t = getHeaterTempValue();
        if (t < 35) heaterTemp.setValue(t + 1);
    }

    public void decreaseHeaterTemp() {
        int t = getHeaterTempValue();
        if (t > 18) heaterTemp.setValue(t - 1);
    }

    // Master shortcuts
    public void setSafeAllOn() {
        setFanOn(true);
        setLightOn(true);
        setAcOn(true);
        setHeaterOn(false);
    }

    public void setAllOff() {
        setFanOn(false);
        setLightOn(false);
        setAcOn(false);
        setHeaterOn(false);
    }
}
