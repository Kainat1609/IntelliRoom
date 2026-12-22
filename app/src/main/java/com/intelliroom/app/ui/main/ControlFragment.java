package com.intelliroom.app.ui.main;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.Image;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult;
import com.intelliroom.app.R;
import com.intelliroom.app.data.DeviceStateStore;
import com.intelliroom.app.engine.CommandDispatcher;
import com.intelliroom.app.engine.DecisionEngineStub;
import com.intelliroom.app.ui.gesture.GestureClassifier;
import com.intelliroom.app.ui.gesture.GestureMapper;
import com.intelliroom.app.ui.gesture.OverlayView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ControlFragment extends Fragment {

    private static final String TAG = "ControlFragment";
    private static final int PERMISSION_REQUEST_CAMERA = 1001;
    private static final int PERMISSION_REQUEST_AUDIO = 1002;

    // Tabs
    private Button btnTabGesture, btnTabVoice, btnTabManual;
    private LinearLayout layoutGestureSection, layoutVoiceSection, layoutManualSection;

    // Gesture Views
    private PreviewView previewView;
    private OverlayView overlayView;
    private TextView tvCameraChip, tvDetectionStatus, tvHoldInstruction;
    private ProgressBar holdProgressBar;
    private Button btnToggleCamera;
    private ImageButton btnSwitchCamera;

    // Voice Views
    private ImageButton btnMic;
    private TextView tvVoiceStatus, tvSpokenText;
    private SpeechRecognizer speechRecognizer;

    // Manual Views
    private Button btnToggleModeManual;
    private TextView btnManualLightToggle, btnManualFanToggle, btnManualAcToggle, btnManualHeaterToggle;
    private TextView tvManualLightStatus, tvManualFanStatus, tvManualAcStatus, tvManualHeaterStatus;

    // Shared Views
    private TextView tvFeedback, tvModeChip, tvDeviceStrip;

    private boolean isCameraRunning = false;
    private int lensFacing = CameraSelector.LENS_FACING_FRONT;
    private ProcessCameraProvider cameraProvider;
    private ExecutorService cameraExecutor;
    private HandLandmarker handLandmarker;

    private final DecisionEngineStub decisionEngine = new DecisionEngineStub();
    private final DeviceStateStore stateStore = DeviceStateStore.getInstance();

    // State machine for hold & cooldown
    private GestureClassifier.GestureType currentHoldingGesture = GestureClassifier.GestureType.UNKNOWN;
    private long holdStartTime = 0;
    private final long holdDurationMs = 1000;
    private boolean isCooldown = false;
    private long cooldownEndTime = 0;
    private final long cooldownDurationMs = 2000;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_control, container, false);

        initViews(view);
        setupTabs();
        setupGestureControls();
        setupVoiceControls();
        setupManualControls();
        observeDeviceStates();

        cameraExecutor = Executors.newSingleThreadExecutor();
        setupHandLandmarker();

        return view;
    }

    private void initViews(View view) {
        // Tabs
        btnTabGesture = view.findViewById(R.id.btnTabGesture);
        btnTabVoice = view.findViewById(R.id.btnTabVoice);
        btnTabManual = view.findViewById(R.id.btnTabManual);

        // Sections
        layoutGestureSection = view.findViewById(R.id.layoutGestureSection);
        layoutVoiceSection = view.findViewById(R.id.layoutVoiceSection);
        layoutManualSection = view.findViewById(R.id.layoutManualSection);

        // Gesture Views
        previewView = view.findViewById(R.id.previewView);
        overlayView = view.findViewById(R.id.overlayView);
        tvCameraChip = view.findViewById(R.id.tvCameraChip);
        tvDetectionStatus = view.findViewById(R.id.tvDetectionStatus);
        tvHoldInstruction = view.findViewById(R.id.tvHoldInstruction);
        holdProgressBar = view.findViewById(R.id.holdProgressBar);
        btnToggleCamera = view.findViewById(R.id.btnToggleCamera);
        btnSwitchCamera = view.findViewById(R.id.btnSwitchCamera);

        // Voice Views
        btnMic = view.findViewById(R.id.btnMic);
        tvVoiceStatus = view.findViewById(R.id.tvVoiceStatus);
        tvSpokenText = view.findViewById(R.id.tvSpokenText);

        // Manual Views
        btnToggleModeManual = view.findViewById(R.id.btnToggleModeManual);
        btnManualLightToggle = view.findViewById(R.id.btnManualLightToggle);
        btnManualFanToggle = view.findViewById(R.id.btnManualFanToggle);
        btnManualAcToggle = view.findViewById(R.id.btnManualAcToggle);
        btnManualHeaterToggle = view.findViewById(R.id.btnManualHeaterToggle);

        tvManualLightStatus = view.findViewById(R.id.tvManualLightStatus);
        tvManualFanStatus = view.findViewById(R.id.tvManualFanStatus);
        tvManualAcStatus = view.findViewById(R.id.tvManualAcStatus);
        tvManualHeaterStatus = view.findViewById(R.id.tvManualHeaterStatus);

        // Shared Views
        tvFeedback = view.findViewById(R.id.tvFeedback);
        tvModeChip = view.findViewById(R.id.tvModeChip);
        tvDeviceStrip = view.findViewById(R.id.tvDeviceStrip);
    }

    private void setupTabs() {
        btnTabGesture.setOnClickListener(v -> switchTab(0));
        btnTabVoice.setOnClickListener(v -> switchTab(1));
        btnTabManual.setOnClickListener(v -> switchTab(2));
    }

    private void switchTab(int tabIndex) {
        if (tabIndex != 0 && isCameraRunning) {
            stopCamera();
        }

        layoutGestureSection.setVisibility(tabIndex == 0 ? View.VISIBLE : View.GONE);
        layoutVoiceSection.setVisibility(tabIndex == 1 ? View.VISIBLE : View.GONE);
        layoutManualSection.setVisibility(tabIndex == 2 ? View.VISIBLE : View.GONE);

        btnTabGesture.setBackgroundResource(tabIndex == 0 ? R.drawable.bg_button : android.R.color.transparent);
        btnTabGesture.setTextColor(tabIndex == 0 ? Color.WHITE : Color.parseColor("#5F6B76"));

        btnTabVoice.setBackgroundResource(tabIndex == 1 ? R.drawable.bg_button : android.R.color.transparent);
        btnTabVoice.setTextColor(tabIndex == 1 ? Color.WHITE : Color.parseColor("#5F6B76"));

        btnTabManual.setBackgroundResource(tabIndex == 2 ? R.drawable.bg_button : android.R.color.transparent);
        btnTabManual.setTextColor(tabIndex == 2 ? Color.WHITE : Color.parseColor("#5F6B76"));
    }

    private void setupGestureControls() {
        btnToggleCamera.setOnClickListener(v -> {
            if (isCameraRunning) {
                stopCamera();
            } else {
                checkCameraPermissionAndStart();
            }
        });

        btnSwitchCamera.setOnClickListener(v -> {
            lensFacing = (lensFacing == CameraSelector.LENS_FACING_FRONT) ?
                    CameraSelector.LENS_FACING_BACK : CameraSelector.LENS_FACING_FRONT;
            if (isCameraRunning) {
                startCamera();
            }
        });
    }

    private void setupVoiceControls() {
        btnMic.setOnClickListener(v -> checkAudioPermissionAndStartSpeech());
    }

    private void checkAudioPermissionAndStartSpeech() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            startSpeechRecognition();
        } else {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST_AUDIO);
        }
    }

    private void startSpeechRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            Toast.makeText(requireContext(), "Speech recognition is not available on this device.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext());
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) {
                    tvVoiceStatus.setText("Listening... Speak an English or Roman Urdu command.");
                    btnMic.setBackgroundResource(R.drawable.bg_chip_critical);
                }

                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) {}
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() {
                    tvVoiceStatus.setText("Processing speech command...");
                    btnMic.setBackgroundResource(R.drawable.bg_control_btn_light);
                }

                @Override public void onError(int error) {
                    tvVoiceStatus.setText("Voice recognition error. Tap mic icon to try again.");
                    btnMic.setBackgroundResource(R.drawable.bg_control_btn_light);
                }

                @Override public void onResults(Bundle results) {
                    btnMic.setBackgroundResource(R.drawable.bg_control_btn_light);
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        String spoken = matches.get(0);
                        processVoiceCommand(spoken);
                    } else {
                        tvVoiceStatus.setText("No speech recognized. Tap mic to retry.");
                    }
                }

                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        speechRecognizer.startListening(intent);
    }

    private void processVoiceCommand(String text) {
        if (text == null) return;
        tvSpokenText.setText("You said: \"" + text + "\"");

        String lower = text.toLowerCase().trim();
        String device = null;
        String action = null;

        // FR-18 English & FR-19 Roman Urdu Commands Mapping
        if (lower.contains("fan on") || lower.contains("turn on fan") || lower.contains("fan chalao") || lower.contains("pankha chalao") || lower.contains("fan kholo")) {
            device = "FAN"; action = "TOGGLE";
        } else if (lower.contains("fan off") || lower.contains("turn off fan") || lower.contains("fan band") || lower.contains("pankha band")) {
            device = "FAN"; action = "TOGGLE";
        } else if (lower.contains("light on") || lower.contains("turn on light") || lower.contains("light chalao") || lower.contains("batti chalao") || lower.contains("roshni chalao")) {
            device = "LIGHT"; action = "TOGGLE";
        } else if (lower.contains("light off") || lower.contains("turn off light") || lower.contains("light band") || lower.contains("batti band")) {
            device = "LIGHT"; action = "TOGGLE";
        } else if (lower.contains("ac on") || lower.contains("turn on ac") || lower.contains("ac chalao") || lower.contains("ac kholo")) {
            device = "AC"; action = "TOGGLE";
        } else if (lower.contains("ac off") || lower.contains("turn off ac") || lower.contains("ac band")) {
            device = "AC"; action = "TOGGLE";
        } else if (lower.contains("heater on") || lower.contains("turn on heater") || lower.contains("heater chalao")) {
            device = "HEATER"; action = "TOGGLE";
        } else if (lower.contains("heater off") || lower.contains("turn off heater") || lower.contains("heater band")) {
            device = "HEATER"; action = "TOGGLE";
        } else if (lower.contains("auto mode") || lower.contains("auto kar do") || lower.contains("automatic")) {
            device = "MODE"; action = "AUTO";
        } else if (lower.contains("manual mode") || lower.contains("manual kar do") || lower.contains("hath se")) {
            device = "MODE"; action = "MANUAL";
        } else if (lower.contains("all off") || lower.contains("turn off all") || lower.contains("sab band") || lower.contains("sab kuch band")) {
            stateStore.setAllOff();
            tvVoiceStatus.setText("Voice Command Executed: All devices turned off.");
            tvFeedback.setText("Voice Result: All devices turned OFF");
            return;
        }

        if (device != null && action != null) {
            CommandDispatcher.DispatchResult result = decisionEngine.dispatch(device, action, "VOICE");
            tvVoiceStatus.setText("Voice Command Result: " + result.message);
            tvFeedback.setText("Voice (" + device + "): " + result.message);
        } else {
            tvVoiceStatus.setText("Voice command not mapped. Try 'turn on light' or 'fan chalao'.");
            tvFeedback.setText("Voice Result: Command not recognized (" + text + ")");
        }
    }

    private void setupManualControls() {
        btnToggleModeManual.setOnClickListener(v -> stateStore.toggleAutoMode());

        btnManualLightToggle.setOnClickListener(v -> handleManualToggle("LIGHT"));
        btnManualFanToggle.setOnClickListener(v -> handleManualToggle("FAN"));
        btnManualAcToggle.setOnClickListener(v -> handleManualToggle("AC"));
        btnManualHeaterToggle.setOnClickListener(v -> handleManualToggle("HEATER"));
    }

    private void handleManualToggle(String device) {
        CommandDispatcher.DispatchResult result = decisionEngine.dispatch(device, "TOGGLE", "MANUAL");
        if (result.result == CommandDispatcher.ResultValue.BLOCKED) {
            tvFeedback.setText("Blocked: " + (result.message.contains("Interlock") ? "AC and Heater cannot run together." : result.message));
        } else {
            tvFeedback.setText("Manual (" + device + "): " + result.message);
        }
    }

    private void observeDeviceStates() {
        stateStore.getFanOn().observe(getViewLifecycleOwner(), on -> {
            updateDeviceStrip();
            updateManualUI();
        });
        stateStore.getLightOn().observe(getViewLifecycleOwner(), on -> {
            updateDeviceStrip();
            updateManualUI();
        });
        stateStore.getAcOn().observe(getViewLifecycleOwner(), on -> {
            updateDeviceStrip();
            updateManualUI();
        });
        stateStore.getHeaterOn().observe(getViewLifecycleOwner(), on -> {
            updateDeviceStrip();
            updateManualUI();
        });
        stateStore.getAutoMode().observe(getViewLifecycleOwner(), auto -> {
            boolean isAuto = Boolean.TRUE.equals(auto);
            updateDeviceStrip();
            tvModeChip.setText(isAuto ? "AUTO" : "MANUAL");
            btnToggleModeManual.setText(isAuto ? "AUTO" : "MANUAL");
            updateManualUI();
        });
    }

    private void updateManualUI() {
        boolean lightOn = stateStore.isLightOn();
        btnManualLightToggle.setText(lightOn ? "ON" : "OFF");
        btnManualLightToggle.setBackgroundResource(lightOn ? R.drawable.bg_pill_on_light : R.drawable.bg_pill_off_light);
        btnManualLightToggle.setTextColor(lightOn ? Color.WHITE : Color.parseColor("#5F6B76"));
        tvManualLightStatus.setText(lightOn ? stateStore.getLightBrightnessValue() + "%" : "OFF");

        boolean fanOn = stateStore.isFanOn();
        btnManualFanToggle.setText(fanOn ? "ON" : "OFF");
        btnManualFanToggle.setBackgroundResource(fanOn ? R.drawable.bg_pill_on_fan : R.drawable.bg_pill_off_light);
        btnManualFanToggle.setTextColor(fanOn ? Color.WHITE : Color.parseColor("#5F6B76"));
        tvManualFanStatus.setText(fanOn ? stateStore.getFanSpeedValue() : "OFF");

        boolean acOn = stateStore.isAcOn();
        btnManualAcToggle.setText(acOn ? "ON" : "OFF");
        btnManualAcToggle.setBackgroundResource(acOn ? R.drawable.bg_pill_on_light : R.drawable.bg_pill_off_light);
        btnManualAcToggle.setTextColor(acOn ? Color.WHITE : Color.parseColor("#5F6B76"));
        tvManualAcStatus.setText(acOn ? stateStore.getAcTempValue() + "°C" : "OFF");

        boolean heaterOn = stateStore.isHeaterOn();
        btnManualHeaterToggle.setText(heaterOn ? "ON" : "OFF");
        btnManualHeaterToggle.setBackgroundResource(heaterOn ? R.drawable.bg_pill_on_heater : R.drawable.bg_pill_off_light);
        btnManualHeaterToggle.setTextColor(heaterOn ? Color.WHITE : Color.parseColor("#5F6B76"));
        tvManualHeaterStatus.setText(heaterOn ? stateStore.getHeaterTempValue() + "°C" : "OFF");
    }

    private void checkCameraPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(requireContext(), "Camera permission is required for gesture control.", Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == PERMISSION_REQUEST_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSpeechRecognition();
            } else {
                Toast.makeText(requireContext(), "Microphone permission is required for voice control.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void setupHandLandmarker() {
        try {
            File modelFile = new File(requireContext().getFilesDir(), "hand_landmarker.task");
            if (!modelFile.exists()) {
                InputStream is = requireContext().getAssets().open("hand_landmarker.task");
                FileOutputStream fos = new FileOutputStream(modelFile);
                byte[] buffer = new byte[1024];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, read);
                }
                is.close();
                fos.close();
            }

            BaseOptions baseOptions = BaseOptions.builder().setModelAssetPath(modelFile.getAbsolutePath()).build();
            HandLandmarker.HandLandmarkerOptions options = HandLandmarker.HandLandmarkerOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setRunningMode(RunningMode.IMAGE)
                    .setNumHands(1)
                    .build();
            handLandmarker = HandLandmarker.createFromOptions(requireContext(), options);
        } catch (Exception e) {
            Log.e(TAG, "Error setting up HandLandmarker", e);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext());
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Error starting camera", e);
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void bindCameraUseCases() {
        if (cameraProvider == null) return;
        cameraProvider.unbindAll();

        CameraSelector cameraSelector = new CameraSelector.Builder().requireLensFacing(lensFacing).build();

        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, new ImageAnalysis.Analyzer() {
            @Override
            @ExperimentalGetImage
            public void analyze(@NonNull ImageProxy imageProxy) {
                processImageProxy(imageProxy);
            }
        });

        try {
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
            isCameraRunning = true;
            tvCameraChip.setText("Camera ON");
            tvCameraChip.setTextColor(Color.parseColor("#00C6FF"));
            btnToggleCamera.setText("Stop Gesture Control");
        } catch (Exception e) {
            Log.e(TAG, "Use case binding failed", e);
        }
    }

    @ExperimentalGetImage
    private void processImageProxy(ImageProxy imageProxy) {
        if (handLandmarker == null) {
            imageProxy.close();
            return;
        }

        @SuppressWarnings("UnsafeOptInUsageWarning")
        Image mediaImage = imageProxy.getImage();
        if (mediaImage != null) {
            MPImage mpImage = new BitmapImageBuilder(imageProxy.toBitmap()).build();
            HandLandmarkerResult result = handLandmarker.detect(mpImage);

            requireActivity().runOnUiThread(() -> {
                if (result != null && result.landmarks() != null && !result.landmarks().isEmpty()) {
                    overlayView.setResults(result, imageProxy.getWidth(), imageProxy.getHeight());
                    GestureClassifier.GestureType gesture = GestureClassifier.classify(result.landmarks().get(0));
                    handleGestureDetection(gesture);
                } else {
                    overlayView.setResults(null, 1, 1);
                    handleGestureDetection(GestureClassifier.GestureType.UNKNOWN);
                }
            });
        }
        imageProxy.close();
    }

    private void handleGestureDetection(GestureClassifier.GestureType gesture) {
        long now = System.currentTimeMillis();

        if (isCooldown) {
            if (now < cooldownEndTime) {
                tvDetectionStatus.setText("Cooldown...");
                holdProgressBar.setProgress(0);
                return;
            } else {
                isCooldown = false;
            }
        }

        if (gesture == GestureClassifier.GestureType.UNKNOWN) {
            tvDetectionStatus.setText("No hand detected");
            holdProgressBar.setProgress(0);
            currentHoldingGesture = GestureClassifier.GestureType.UNKNOWN;
            tvHoldInstruction.setText("Hold gesture for 1s to confirm");
            return;
        }

        GestureMapper.Command cmd = GestureMapper.map(gesture);
        if (cmd == null) {
            tvDetectionStatus.setText("Unrecognized gesture");
            holdProgressBar.setProgress(0);
            currentHoldingGesture = GestureClassifier.GestureType.UNKNOWN;
            return;
        }

        tvDetectionStatus.setText("Detected: " + cmd.description);

        if (gesture == currentHoldingGesture) {
            long elapsed = now - holdStartTime;
            int progress = (int) Math.min(100, (elapsed * 100) / holdDurationMs);
            holdProgressBar.setProgress(progress);

            if (elapsed >= holdDurationMs) {
                triggerCommand(cmd);
                isCooldown = true;
                cooldownEndTime = now + cooldownDurationMs;
                currentHoldingGesture = GestureClassifier.GestureType.UNKNOWN;
                holdProgressBar.setProgress(0);
            }
        } else {
            currentHoldingGesture = gesture;
            holdStartTime = now;
            holdProgressBar.setProgress(0);
        }
    }

    private void triggerCommand(GestureMapper.Command cmd) {
        try {
            Vibrator v = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    v.vibrate(100);
                }
            }
        } catch (Exception ignored) {}

        CommandDispatcher.DispatchResult res = decisionEngine.dispatch(cmd.device, cmd.action, "GESTURE");

        String colorHex = "#12263A";
        if (res.result == CommandDispatcher.ResultValue.EXECUTED) {
            colorHex = "#28A745";
        } else if (res.result == CommandDispatcher.ResultValue.BLOCKED) {
            colorHex = "#FFC107";
        } else {
            colorHex = "#DC3545";
        }

        tvFeedback.setText(res.message + (res.simulated ? " (Simulated)" : ""));
        tvFeedback.setTextColor(Color.parseColor(colorHex));
    }

    private void updateDeviceStrip() {
        String strip = String.format("Fan: %s | Light: %s | AC: %s | Heater: %s",
                stateStore.isFanOn() ? "ON" : "OFF",
                stateStore.isLightOn() ? "ON" : "OFF",
                stateStore.isAcOn() ? "ON" : "OFF",
                stateStore.isHeaterOn() ? "ON" : "OFF"
        );
        tvDeviceStrip.setText(strip);
    }

    private void stopCamera() {
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
        isCameraRunning = false;
        tvCameraChip.setText("Camera OFF");
        tvCameraChip.setTextColor(Color.parseColor("#6F7782"));
        btnToggleCamera.setText("Start Gesture Control");
        overlayView.setResults(null, 1, 1);
        tvDetectionStatus.setText("No hand detected");
        holdProgressBar.setProgress(0);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopCamera();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
            speechRecognizer = null;
        }
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        if (handLandmarker != null) {
            handLandmarker.close();
        }
    }
}
