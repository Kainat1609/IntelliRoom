package com.intelliroom.app.ui.main;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.intelliroom.app.R;
import com.intelliroom.app.data.AlertStore;
import com.intelliroom.app.data.DeviceStateStore;
import com.intelliroom.app.engine.CommandDispatcher;
import com.intelliroom.app.engine.CommandDispatcher.DispatchResult;
import com.intelliroom.app.engine.CommandDispatcher.ResultValue;
import com.intelliroom.app.engine.DecisionEngineStub;
import com.intelliroom.app.model.SafetyAlert;
import com.intelliroom.app.utils.SessionPrefs;

public class HomeFragment extends Fragment {

    private final DeviceStateStore stateStore = DeviceStateStore.getInstance();
    private final AlertStore alertStore = AlertStore.getInstance();
    private final CommandDispatcher dispatcher = new DecisionEngineStub();

    private TextView btnModeChip;
    private TextView btnSafetyChip;
    private TextView tvUserChip;

    // Engine Status Card
    private LinearLayout cardEngineStatus;
    private TextView tvEngineStatusTag;
    private ImageView ivEngineWave;
    private TextView tvEngineSubtext;

    // Light
    private LinearLayout cardLight;
    private ImageView ivLightIcon;
    private TextView btnLightToggle;
    private TextView tvLightStatus;
    private TextView tvLightValue;

    // Fan
    private LinearLayout cardFan;
    private ImageView ivFanIcon;
    private TextView btnFanToggle;
    private TextView tvFanStatus;
    private TextView tvFanValue;

    // AC
    private LinearLayout cardAc;
    private ImageView ivAcIcon;
    private TextView btnAcToggle;
    private TextView tvAcStatus;
    private TextView tvAcValue;

    // Heater
    private LinearLayout cardHeater;
    private ImageView ivHeaterIcon;
    private TextView btnHeaterToggle;
    private TextView tvHeaterStatus;
    private TextView tvHeaterValue;

    // Feedback
    private TextView tvFeedback;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupClickListeners(view);
        observeDeviceStates();
        loadUserInfo();

        return view;
    }

    private void initViews(View view) {
        btnModeChip = view.findViewById(R.id.btnModeChip);
        btnSafetyChip = view.findViewById(R.id.btnSafetyChip);
        tvUserChip = view.findViewById(R.id.tvUserChip);

        // Engine Status Card
        cardEngineStatus = view.findViewById(R.id.cardEngineStatus);
        tvEngineStatusTag = view.findViewById(R.id.tvEngineStatusTag);
        ivEngineWave = view.findViewById(R.id.ivEngineWave);
        tvEngineSubtext = view.findViewById(R.id.tvEngineSubtext);

        // Light
        cardLight = view.findViewById(R.id.cardLight);
        ivLightIcon = view.findViewById(R.id.ivLightIcon);
        btnLightToggle = view.findViewById(R.id.btnLightToggle);
        tvLightStatus = view.findViewById(R.id.tvLightStatus);
        tvLightValue = view.findViewById(R.id.tvLightValue);

        // Fan
        cardFan = view.findViewById(R.id.cardFan);
        ivFanIcon = view.findViewById(R.id.ivFanIcon);
        btnFanToggle = view.findViewById(R.id.btnFanToggle);
        tvFanStatus = view.findViewById(R.id.tvFanStatus);
        tvFanValue = view.findViewById(R.id.tvFanValue);

        // AC
        cardAc = view.findViewById(R.id.cardAc);
        ivAcIcon = view.findViewById(R.id.ivAcIcon);
        btnAcToggle = view.findViewById(R.id.btnAcToggle);
        tvAcStatus = view.findViewById(R.id.tvAcStatus);
        tvAcValue = view.findViewById(R.id.tvAcValue);

        // Heater
        cardHeater = view.findViewById(R.id.cardHeater);
        ivHeaterIcon = view.findViewById(R.id.ivHeaterIcon);
        btnHeaterToggle = view.findViewById(R.id.btnHeaterToggle);
        tvHeaterStatus = view.findViewById(R.id.tvHeaterStatus);
        tvHeaterValue = view.findViewById(R.id.tvHeaterValue);

        // Feedback
        tvFeedback = view.findViewById(R.id.tvFeedback);
    }

    private void loadUserInfo() {
        if (getContext() == null) return;
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String name = SessionPrefs.getLocalName(requireContext());
        if (user != null) {
            if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
                name = user.getDisplayName();
            } else if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                name = user.getEmail().split("@")[0];
            }
        }
        if (tvUserChip != null) {
            tvUserChip.setText("👤 " + name);
        }
    }

    private void setupClickListeners(View view) {
        // Mode Chip
        btnModeChip.setOnClickListener(v -> stateStore.toggleAutoMode());

        // Light Controls
        btnLightToggle.setOnClickListener(v -> handleDeviceToggle("LIGHT"));
        view.findViewById(R.id.btnLightMinus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.decreaseLightBrightness();
            tvFeedback.setText("Tap - Light (" + stateStore.getLightBrightnessValue() + "%)");
            resetEngineStatusToNormal();
        });
        view.findViewById(R.id.btnLightPlus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.increaseLightBrightness();
            tvFeedback.setText("Tap - Light (" + stateStore.getLightBrightnessValue() + "%)");
            resetEngineStatusToNormal();
        });

        // Fan Controls
        btnFanToggle.setOnClickListener(v -> handleDeviceToggle("FAN"));
        view.findViewById(R.id.btnFanMinus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.decreaseFanSpeed();
            tvFeedback.setText("Tap - Fan (" + stateStore.getFanSpeedValue() + ")");
            resetEngineStatusToNormal();
        });
        view.findViewById(R.id.btnFanPlus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.increaseFanSpeed();
            tvFeedback.setText("Tap - Fan (" + stateStore.getFanSpeedValue() + ")");
            resetEngineStatusToNormal();
        });

        // AC Controls
        btnAcToggle.setOnClickListener(v -> handleDeviceToggle("AC"));
        view.findViewById(R.id.btnAcMinus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.decreaseAcTemp();
            tvFeedback.setText("Tap - AC (" + stateStore.getAcTempValue() + "°C)");
            resetEngineStatusToNormal();
        });
        view.findViewById(R.id.btnAcPlus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.increaseAcTemp();
            tvFeedback.setText("Tap - AC (" + stateStore.getAcTempValue() + "°C)");
            resetEngineStatusToNormal();
        });

        // Heater Controls
        btnHeaterToggle.setOnClickListener(v -> handleDeviceToggle("HEATER"));
        view.findViewById(R.id.btnHeaterMinus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.decreaseHeaterTemp();
            tvFeedback.setText("Tap - Heater (" + stateStore.getHeaterTempValue() + "°C)");
            resetEngineStatusToNormal();
        });
        view.findViewById(R.id.btnHeaterPlus).setOnClickListener(v -> {
            if (checkAutoModeBlocked()) return;
            stateStore.increaseHeaterTemp();
            tvFeedback.setText("Tap - Heater (" + stateStore.getHeaterTempValue() + "°C)");
            resetEngineStatusToNormal();
        });

        // All OFF Button
        view.findViewById(R.id.btnAllOff).setOnClickListener(v -> {
            stateStore.setAllOff();
            tvFeedback.setText("Tap - All OFF");
            resetEngineStatusToNormal();
        });
    }

    private boolean checkAutoModeBlocked() {
        if (stateStore.isAutoMode()) {
            String msg = "Blocked: Auto mode active. Switch to Manual to control devices.";
            tvFeedback.setText(msg);
            setEngineStatusBlocked(msg);
            return true;
        }
        return false;
    }

    private void handleDeviceToggle(String device) {
        DispatchResult result = dispatcher.dispatch(device, "TOGGLE", "DASHBOARD");
        if (result.result == ResultValue.BLOCKED) {
            String cleanMsg = "Blocked: " + (result.message.contains("Interlock") ? "AC and Heater cannot run together." : result.message);
            tvFeedback.setText(cleanMsg);
            setEngineStatusBlocked(cleanMsg);
        } else {
            boolean isNowOn = getDeviceOnState(device);
            tvFeedback.setText("Tap - " + formatDeviceName(device) + " (" + (isNowOn ? "ON" : "OFF") + ")");
            resetEngineStatusToNormal();
        }
    }

    private boolean getDeviceOnState(String device) {
        switch (device) {
            case "LIGHT": return stateStore.isLightOn();
            case "FAN": return stateStore.isFanOn();
            case "AC": return stateStore.isAcOn();
            case "HEATER": return stateStore.isHeaterOn();
            default: return false;
        }
    }

    private String formatDeviceName(String device) {
        switch (device) {
            case "LIGHT": return "Light";
            case "FAN": return "Fan";
            case "AC": return "AC";
            case "HEATER": return "Heater";
            default: return device;
        }
    }

    private void setEngineStatusBlocked(String subtextMessage) {
        tvEngineStatusTag.setText("BLOCKED");
        tvEngineStatusTag.setBackgroundResource(R.drawable.bg_chip_critical);
        tvEngineStatusTag.setTextColor(Color.parseColor("#D32F2F"));
        ivEngineWave.setImageTintList(ColorStateList.valueOf(Color.parseColor("#D32F2F")));
        cardEngineStatus.setBackgroundResource(R.drawable.bg_card_critical);
        tvEngineSubtext.setText(subtextMessage);
    }

    private void resetEngineStatusToNormal() {
        SafetyAlert criticalAlert = alertStore.getActiveCriticalAlert();
        if (criticalAlert != null) {
            tvEngineStatusTag.setText("CRITICAL");
            tvEngineStatusTag.setBackgroundResource(R.drawable.bg_chip_critical);
            tvEngineStatusTag.setTextColor(Color.parseColor("#D32F2F"));
            ivEngineWave.setImageTintList(ColorStateList.valueOf(Color.parseColor("#D32F2F")));
            cardEngineStatus.setBackgroundResource(R.drawable.bg_card_critical);
            tvEngineSubtext.setText("CRITICAL ALERT: Gas Leakage Detected!");
            return;
        }

        tvEngineStatusTag.setText("STANDBY");
        tvEngineStatusTag.setBackgroundResource(R.drawable.bg_chip_mode);
        tvEngineStatusTag.setTextColor(Color.parseColor("#0070FF"));
        ivEngineWave.setImageTintList(ColorStateList.valueOf(Color.parseColor("#0070FF")));
        cardEngineStatus.setBackgroundResource(R.drawable.bg_card);
        tvEngineSubtext.setText("Safety: MQ-2 45 ppm • Interlock ON • Validated 0 (Blocked 0)");
    }

    private void observeDeviceStates() {
        // Auto / Manual mode
        stateStore.getAutoMode().observe(getViewLifecycleOwner(), auto -> {
            boolean isAuto = Boolean.TRUE.equals(auto);
            btnModeChip.setText(isAuto ? "AUTO" : "MANUAL");
        });

        // Safety Status & Alerts
        alertStore.getAlertsLiveData().observe(getViewLifecycleOwner(), alerts -> updateSafetyStatusUI());
        stateStore.getSystemSafe().observe(getViewLifecycleOwner(), safe -> updateSafetyStatusUI());

        // Light
        stateStore.getLightOn().observe(getViewLifecycleOwner(), on -> updateLightUI());
        stateStore.getLightBrightness().observe(getViewLifecycleOwner(), b -> updateLightUI());

        // Fan
        stateStore.getFanOn().observe(getViewLifecycleOwner(), on -> updateFanUI());
        stateStore.getFanSpeed().observe(getViewLifecycleOwner(), speed -> updateFanUI());

        // AC
        stateStore.getAcOn().observe(getViewLifecycleOwner(), on -> updateAcUI());
        stateStore.getAcTemp().observe(getViewLifecycleOwner(), temp -> updateAcUI());

        // Heater
        stateStore.getHeaterOn().observe(getViewLifecycleOwner(), on -> updateHeaterUI());
        stateStore.getHeaterTemp().observe(getViewLifecycleOwner(), temp -> updateHeaterUI());
    }

    private void updateSafetyStatusUI() {
        SafetyAlert criticalAlert = alertStore.getActiveCriticalAlert();
        boolean isSafe = Boolean.TRUE.equals(stateStore.getSystemSafe().getValue()) && (criticalAlert == null);

        if (isSafe) {
            btnSafetyChip.setText("• SAFE");
            btnSafetyChip.setBackgroundResource(R.drawable.bg_chip_safe);
            btnSafetyChip.setTextColor(Color.parseColor("#10B981"));
            resetEngineStatusToNormal();
        } else {
            btnSafetyChip.setText("• ALERT");
            btnSafetyChip.setBackgroundResource(R.drawable.bg_chip_critical);
            btnSafetyChip.setTextColor(Color.parseColor("#D32F2F"));

            tvEngineStatusTag.setText("CRITICAL");
            tvEngineStatusTag.setBackgroundResource(R.drawable.bg_chip_critical);
            tvEngineStatusTag.setTextColor(Color.parseColor("#D32F2F"));
            ivEngineWave.setImageTintList(ColorStateList.valueOf(Color.parseColor("#D32F2F")));
            cardEngineStatus.setBackgroundResource(R.drawable.bg_card_critical);
            tvEngineSubtext.setText("CRITICAL ALERT: Gas Leakage Detected!");
        }
    }

    private void updateLightUI() {
        boolean isOn = stateStore.isLightOn();
        int brightness = stateStore.getLightBrightnessValue();

        tvLightValue.setText(brightness + "%");
        tvLightStatus.setText(isOn ? brightness + "%" : "OFF");

        if (isOn) {
            cardLight.setBackgroundResource(R.drawable.bg_card_light_on);
            ivLightIcon.setBackgroundResource(R.drawable.bg_circle_icon_light_on);
            ivLightIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));
            btnLightToggle.setText("ON");
            btnLightToggle.setBackgroundResource(R.drawable.bg_pill_on_light_amber);
            btnLightToggle.setTextColor(Color.WHITE);
            tvLightStatus.setTextColor(Color.parseColor("#FF9800"));
            tvLightValue.setTextColor(Color.parseColor("#FF9800"));
        } else {
            cardLight.setBackgroundResource(R.drawable.bg_card);
            ivLightIcon.setBackgroundResource(R.drawable.bg_circle_icon_light_off);
            ivLightIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#5F6B76")));
            btnLightToggle.setText("OFF");
            btnLightToggle.setBackgroundResource(R.drawable.bg_pill_off_light);
            btnLightToggle.setTextColor(Color.parseColor("#5F6B76"));
            tvLightStatus.setTextColor(Color.parseColor("#073255"));
            tvLightValue.setTextColor(Color.parseColor("#073255"));
        }
    }

    private void updateFanUI() {
        boolean isOn = stateStore.isFanOn();
        String speed = stateStore.getFanSpeedValue();

        tvFanValue.setText(speed);
        tvFanStatus.setText(isOn ? speed : "OFF");

        if (isOn) {
            cardFan.setBackgroundResource(R.drawable.bg_card_fan_on);
            ivFanIcon.setBackgroundResource(R.drawable.bg_circle_icon_fan_on);
            ivFanIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#00ACC1")));
            btnFanToggle.setText("ON");
            btnFanToggle.setBackgroundResource(R.drawable.bg_pill_on_fan);
            btnFanToggle.setTextColor(Color.WHITE);
            tvFanStatus.setTextColor(Color.parseColor("#00ACC1"));
            tvFanValue.setTextColor(Color.parseColor("#00ACC1"));
        } else {
            cardFan.setBackgroundResource(R.drawable.bg_card);
            ivFanIcon.setBackgroundResource(R.drawable.bg_circle_icon_light_off);
            ivFanIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#5F6B76")));
            btnFanToggle.setText("OFF");
            btnFanToggle.setBackgroundResource(R.drawable.bg_pill_off_light);
            btnFanToggle.setTextColor(Color.parseColor("#5F6B76"));
            tvFanStatus.setTextColor(Color.parseColor("#073255"));
            tvFanValue.setTextColor(Color.parseColor("#073255"));
        }
    }

    private void updateAcUI() {
        boolean isOn = stateStore.isAcOn();
        int temp = stateStore.getAcTempValue();

        tvAcValue.setText(temp + "°C");
        tvAcStatus.setText(isOn ? temp + "°C" : "OFF");

        if (isOn) {
            cardAc.setBackgroundResource(R.drawable.bg_card_ac_on);
            ivAcIcon.setBackgroundResource(R.drawable.bg_circle_icon_ac_on);
            ivAcIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#0070FF")));
            btnAcToggle.setText("ON");
            btnAcToggle.setBackgroundResource(R.drawable.bg_pill_on_light);
            btnAcToggle.setTextColor(Color.WHITE);
            tvAcStatus.setTextColor(Color.parseColor("#0070FF"));
            tvAcValue.setTextColor(Color.parseColor("#0070FF"));
        } else {
            cardAc.setBackgroundResource(R.drawable.bg_card);
            ivAcIcon.setBackgroundResource(R.drawable.bg_circle_icon_light_off);
            ivAcIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#5F6B76")));
            btnAcToggle.setText("OFF");
            btnAcToggle.setBackgroundResource(R.drawable.bg_pill_off_light);
            btnAcToggle.setTextColor(Color.parseColor("#5F6B76"));
            tvAcStatus.setTextColor(Color.parseColor("#073255"));
            tvAcValue.setTextColor(Color.parseColor("#073255"));
        }
    }

    private void updateHeaterUI() {
        boolean isOn = stateStore.isHeaterOn();
        int temp = stateStore.getHeaterTempValue();

        tvHeaterValue.setText(temp + "°C");
        tvHeaterStatus.setText(isOn ? temp + "°C" : "OFF");

        if (isOn) {
            cardHeater.setBackgroundResource(R.drawable.bg_card_heater_on);
            ivHeaterIcon.setBackgroundResource(R.drawable.bg_circle_icon_heater_on);
            ivHeaterIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#FF5722")));
            btnHeaterToggle.setText("ON");
            btnHeaterToggle.setBackgroundResource(R.drawable.bg_pill_on_heater);
            btnHeaterToggle.setTextColor(Color.WHITE);
            tvHeaterStatus.setTextColor(Color.parseColor("#FF5722"));
            tvHeaterValue.setTextColor(Color.parseColor("#FF5722"));
        } else {
            cardHeater.setBackgroundResource(R.drawable.bg_card);
            ivHeaterIcon.setBackgroundResource(R.drawable.bg_circle_icon_light_off);
            ivHeaterIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#5F6B76")));
            btnHeaterToggle.setText("OFF");
            btnHeaterToggle.setBackgroundResource(R.drawable.bg_pill_off_light);
            btnHeaterToggle.setTextColor(Color.parseColor("#5F6B76"));
            tvHeaterStatus.setTextColor(Color.parseColor("#073255"));
            tvHeaterValue.setTextColor(Color.parseColor("#073255"));
        }
    }
}
