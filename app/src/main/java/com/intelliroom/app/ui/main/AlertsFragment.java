package com.intelliroom.app.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.intelliroom.app.R;
import com.intelliroom.app.data.AlertStore;
import com.intelliroom.app.model.SafetyAlert;

import java.util.ArrayList;
import java.util.List;

public class AlertsFragment extends Fragment implements AlertsAdapter.OnAlertActionListener {

    private enum FilterMode { ALL, CRITICAL, WARNING }

    private final AlertStore alertStore = AlertStore.getInstance();

    private TextView tvBellBadge;
    private ImageView ivBuzzerStatusIcon;
    private TextView tvBuzzerSubtext;
    private TextView tvHeaderBuzzerChip;
    private Button btnSilenceBuzzer;

    // Prominent Critical Alert Hero Card
    private LinearLayout cardCriticalHero;
    private TextView tvHeroTitle;
    private TextView tvHeroTime;
    private TextView tvHeroSeverityChip;
    private TextView tvHeroDescription;
    private TextView tvHeroBuzzerStatus;
    private Button btnHeroDismiss;

    // Filter Chips
    private TextView chipFilterAll;
    private TextView chipFilterCritical;
    private TextView chipFilterWarning;

    // History & Empty State
    private RecyclerView rvAlertsHistory;
    private TextView tvEmptyState;
    private AlertsAdapter alertsAdapter;

    private FilterMode currentFilter = FilterMode.ALL;
    private List<SafetyAlert> currentFullList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alerts, container, false);

        initViews(view);
        setupRecyclerView();
        setupListeners(view);
        observeAlertData();

        return view;
    }

    private void initViews(View view) {
        tvBellBadge = view.findViewById(R.id.tvBellBadge);
        ivBuzzerStatusIcon = view.findViewById(R.id.ivBuzzerStatusIcon);
        tvBuzzerSubtext = view.findViewById(R.id.tvBuzzerSubtext);
        tvHeaderBuzzerChip = view.findViewById(R.id.tvHeaderBuzzerChip);
        btnSilenceBuzzer = view.findViewById(R.id.btnSilenceBuzzer);

        cardCriticalHero = view.findViewById(R.id.cardCriticalHero);
        tvHeroTitle = view.findViewById(R.id.tvHeroTitle);
        tvHeroTime = view.findViewById(R.id.tvHeroTime);
        tvHeroSeverityChip = view.findViewById(R.id.tvHeroSeverityChip);
        tvHeroDescription = view.findViewById(R.id.tvHeroDescription);
        tvHeroBuzzerStatus = view.findViewById(R.id.tvHeroBuzzerStatus);
        btnHeroDismiss = view.findViewById(R.id.btnHeroDismiss);

        chipFilterAll = view.findViewById(R.id.chipFilterAll);
        chipFilterCritical = view.findViewById(R.id.chipFilterCritical);
        chipFilterWarning = view.findViewById(R.id.chipFilterWarning);

        rvAlertsHistory = view.findViewById(R.id.rvAlertsHistory);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
    }

    private void setupRecyclerView() {
        alertsAdapter = new AlertsAdapter(this);
        rvAlertsHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvAlertsHistory.setAdapter(alertsAdapter);
    }

    private void setupListeners(View view) {
        // Bell Header
        view.findViewById(R.id.btnBellHeader).setOnClickListener(v -> {
            int unack = alertStore.getUnacknowledgedCount();
            Toast.makeText(requireContext(), unack + " unacknowledged safety alert(s)", Toast.LENGTH_SHORT).show();
        });

        // Buzzer Controls
        btnSilenceBuzzer.setOnClickListener(v -> {
            alertStore.silenceBuzzer();
            Toast.makeText(requireContext(), "Hardware buzzer silenced", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.btnAcknowledgeAll).setOnClickListener(v -> {
            alertStore.acknowledgeAllAlerts();
            Toast.makeText(requireContext(), "All alerts acknowledged & dismissed", Toast.LENGTH_SHORT).show();
        });

        // FR-45 Safety Condition Simulations
        view.findViewById(R.id.btnSimulateGas).setOnClickListener(v -> {
            alertStore.generateGasLeakageAlert();
            Toast.makeText(requireContext(), "FR-45: Gas leakage alert generated & buzzer activated!", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.btnSimulateTemp).setOnClickListener(v -> {
            alertStore.generateHighTempAlert();
            Toast.makeText(requireContext(), "FR-45: High temperature warning generated!", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.btnSimulateSmoke).setOnClickListener(v -> {
            alertStore.generateSmokeAlert();
            Toast.makeText(requireContext(), "FR-45: Smoke hazard alert generated!", Toast.LENGTH_SHORT).show();
        });

        // Filter Chips
        chipFilterAll.setOnClickListener(v -> setFilter(FilterMode.ALL));
        chipFilterCritical.setOnClickListener(v -> setFilter(FilterMode.CRITICAL));
        chipFilterWarning.setOnClickListener(v -> setFilter(FilterMode.WARNING));
    }

    private void observeAlertData() {
        // Observe alerts
        alertStore.getAlertsLiveData().observe(getViewLifecycleOwner(), alerts -> {
            currentFullList = alerts != null ? alerts : new ArrayList<>();
            updateBellBadge();
            updateHeroCard();
            applyFilterAndSubmit();
        });

        // Observe hardware buzzer state (FR-47)
        alertStore.getBuzzerLiveData().observe(getViewLifecycleOwner(), active -> {
            boolean isBuzzerOn = Boolean.TRUE.equals(active);
            if (isBuzzerOn) {
                tvHeaderBuzzerChip.setText("ACTIVE 🔔");
                tvHeaderBuzzerChip.setBackgroundResource(R.drawable.bg_chip_buzzer_active);
                ivBuzzerStatusIcon.setImageResource(R.drawable.ic_buzzer);
                tvBuzzerSubtext.setText("Buzzer Triggered • Emergency Alarm Active");
                btnSilenceBuzzer.setEnabled(true);
                btnSilenceBuzzer.setAlpha(1.0f);
            } else {
                tvHeaderBuzzerChip.setText("INACTIVE 🔕");
                tvHeaderBuzzerChip.setBackgroundResource(R.drawable.bg_chip_buzzer_inactive);
                ivBuzzerStatusIcon.setImageResource(R.drawable.ic_buzzer_off);
                tvBuzzerSubtext.setText("Connected • Normal Standby Mode");
                btnSilenceBuzzer.setEnabled(false);
                btnSilenceBuzzer.setAlpha(0.5f);
            }
        });
    }

    private void updateBellBadge() {
        int unack = alertStore.getUnacknowledgedCount();
        if (unack > 0) {
            tvBellBadge.setVisibility(View.VISIBLE);
            tvBellBadge.setText(String.valueOf(unack));
        } else {
            tvBellBadge.setVisibility(View.GONE);
        }
    }

    private void updateHeroCard() {
        SafetyAlert heroAlert = alertStore.getActiveCriticalAlert();
        if (heroAlert != null) {
            cardCriticalHero.setVisibility(View.VISIBLE);
            tvHeroTitle.setText(heroAlert.getTitle());
            tvHeroTime.setText(heroAlert.getFormattedDateTime());
            tvHeroDescription.setText(heroAlert.getDescription());
            tvHeroSeverityChip.setText("Critical");

            if (heroAlert.isBuzzerActive() && alertStore.isBuzzerActive()) {
                tvHeroBuzzerStatus.setVisibility(View.VISIBLE);
                tvHeroBuzzerStatus.setText("Buzzer: Active 🔔");
                tvHeroBuzzerStatus.setBackgroundResource(R.drawable.bg_chip_buzzer_active);
            } else {
                tvHeroBuzzerStatus.setVisibility(View.VISIBLE);
                tvHeroBuzzerStatus.setText("Buzzer: Silenced");
                tvHeroBuzzerStatus.setBackgroundResource(R.drawable.bg_chip_buzzer_inactive);
            }

            btnHeroDismiss.setOnClickListener(v -> {
                alertStore.acknowledgeAlert(heroAlert.getId());
                Toast.makeText(requireContext(), "Alert acknowledged & dismissed", Toast.LENGTH_SHORT).show();
            });
        } else {
            cardCriticalHero.setVisibility(View.GONE);
        }
    }

    private void setFilter(FilterMode mode) {
        currentFilter = mode;
        chipFilterAll.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        chipFilterCritical.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        chipFilterWarning.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);

        // Highlight selected chip
        chipFilterAll.setBackgroundResource(mode == FilterMode.ALL ? R.drawable.bg_button : R.drawable.bg_card);
        chipFilterAll.setTextColor(getResources().getColor(mode == FilterMode.ALL ? R.color.white : R.color.text_secondary, null));

        chipFilterCritical.setBackgroundResource(mode == FilterMode.CRITICAL ? R.drawable.bg_button : R.drawable.bg_card);
        chipFilterCritical.setTextColor(getResources().getColor(mode == FilterMode.CRITICAL ? R.color.white : R.color.text_secondary, null));

        chipFilterWarning.setBackgroundResource(mode == FilterMode.WARNING ? R.drawable.bg_button : R.drawable.bg_card);
        chipFilterWarning.setTextColor(getResources().getColor(mode == FilterMode.WARNING ? R.color.white : R.color.text_secondary, null));

        applyFilterAndSubmit();
    }

    private void applyFilterAndSubmit() {
        List<SafetyAlert> filtered = new ArrayList<>();
        for (SafetyAlert alert : currentFullList) {
            if (currentFilter == FilterMode.ALL) {
                filtered.add(alert);
            } else if (currentFilter == FilterMode.CRITICAL && alert.getSeverity() == SafetyAlert.Severity.CRITICAL) {
                filtered.add(alert);
            } else if (currentFilter == FilterMode.WARNING && alert.getSeverity() == SafetyAlert.Severity.WARNING) {
                filtered.add(alert);
            }
        }

        alertsAdapter.setAlerts(filtered);
        if (filtered.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvAlertsHistory.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvAlertsHistory.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onAcknowledge(SafetyAlert alert) {
        alertStore.acknowledgeAlert(alert.getId());
        Toast.makeText(requireContext(), alert.getTitle() + " dismissed", Toast.LENGTH_SHORT).show();
    }
}
