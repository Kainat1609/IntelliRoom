package com.intelliroom.app.ui.main;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.intelliroom.app.R;
import com.intelliroom.app.model.SafetyAlert;

import java.util.ArrayList;
import java.util.List;

public class AlertsAdapter extends RecyclerView.Adapter<AlertsAdapter.AlertViewHolder> {

    public interface OnAlertActionListener {
        void onAcknowledge(SafetyAlert alert);
    }

    private final List<SafetyAlert> alertsList = new ArrayList<>();
    private final OnAlertActionListener actionListener;

    public AlertsAdapter(OnAlertActionListener actionListener) {
        this.actionListener = actionListener;
    }

    public void setAlerts(List<SafetyAlert> alerts) {
        this.alertsList.clear();
        if (alerts != null) {
            this.alertsList.addAll(alerts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alert, parent, false);
        return new AlertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        SafetyAlert alert = alertsList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvAlertTitle.setText(alert.getTitle());
        holder.tvAlertTime.setText(alert.getFormattedDateTime());
        holder.tvAlertDescription.setText(alert.getDescription());

        // Severity Styling
        if (alert.getSeverity() == SafetyAlert.Severity.CRITICAL) {
            holder.tvSeverityChip.setText("Critical");
            holder.tvSeverityChip.setBackgroundResource(R.drawable.bg_chip_critical);
            holder.tvSeverityChip.setTextColor(Color.parseColor("#D32F2F"));
            holder.ivAlertIcon.setImageResource(R.drawable.ic_gas_leak);
            if (!alert.isAcknowledged()) {
                holder.cardContainer.setBackgroundResource(R.drawable.bg_card_critical);
            } else {
                holder.cardContainer.setBackgroundResource(R.drawable.bg_card);
            }
        } else if (alert.getSeverity() == SafetyAlert.Severity.WARNING) {
            holder.tvSeverityChip.setText("Warning");
            holder.tvSeverityChip.setBackgroundResource(R.drawable.bg_chip_warning);
            holder.tvSeverityChip.setTextColor(Color.parseColor("#F57C00"));
            holder.ivAlertIcon.setImageResource(R.drawable.ic_warning_triangle);
            if (!alert.isAcknowledged()) {
                holder.cardContainer.setBackgroundResource(R.drawable.bg_card_warning);
            } else {
                holder.cardContainer.setBackgroundResource(R.drawable.bg_card);
            }
        } else {
            holder.tvSeverityChip.setText("Resolved");
            holder.tvSeverityChip.setBackgroundResource(R.drawable.bg_chip_resolved);
            holder.tvSeverityChip.setTextColor(Color.parseColor("#388E3C"));
            holder.ivAlertIcon.setImageResource(R.drawable.ic_check_circle);
            holder.cardContainer.setBackgroundResource(R.drawable.bg_card_resolved);
        }

        // Status Chip
        if (alert.isAcknowledged()) {
            holder.tvStatusChip.setText("Acknowledged");
            holder.tvStatusChip.setBackgroundResource(R.drawable.bg_chip_resolved);
            holder.tvStatusChip.setTextColor(Color.parseColor("#388E3C"));
        } else {
            holder.tvStatusChip.setText(alert.getStatus());
            if (alert.getSeverity() == SafetyAlert.Severity.CRITICAL) {
                holder.tvStatusChip.setBackgroundResource(R.drawable.bg_chip_critical);
                holder.tvStatusChip.setTextColor(Color.parseColor("#D32F2F"));
            } else {
                holder.tvStatusChip.setBackgroundResource(R.drawable.bg_chip_warning);
                holder.tvStatusChip.setTextColor(Color.parseColor("#F57C00"));
            }
        }

        // Buzzer Badge
        if (alert.isBuzzerActive() && !alert.isAcknowledged()) {
            holder.tvBuzzerBadge.setVisibility(View.VISIBLE);
            holder.tvBuzzerBadge.setText("Buzzer: Active 🔔");
            holder.tvBuzzerBadge.setBackgroundResource(R.drawable.bg_chip_buzzer_active);
            holder.tvBuzzerBadge.setTextColor(Color.WHITE);
        } else {
            holder.tvBuzzerBadge.setVisibility(View.VISIBLE);
            holder.tvBuzzerBadge.setText("Buzzer: Inactive");
            holder.tvBuzzerBadge.setBackgroundResource(R.drawable.bg_chip_buzzer_inactive);
            holder.tvBuzzerBadge.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }

        // Acknowledge / Dismiss Button
        if (alert.isAcknowledged()) {
            holder.btnAcknowledge.setText("Dismissed");
            holder.btnAcknowledge.setEnabled(false);
            holder.btnAcknowledge.setAlpha(0.6f);
        } else {
            holder.btnAcknowledge.setText("Dismiss");
            holder.btnAcknowledge.setEnabled(true);
            holder.btnAcknowledge.setAlpha(1.0f);
            holder.btnAcknowledge.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onAcknowledge(alert);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return alertsList.size();
    }

    static class AlertViewHolder extends RecyclerView.ViewHolder {
        LinearLayout cardContainer;
        ImageView ivAlertIcon;
        TextView tvAlertTitle;
        TextView tvAlertTime;
        TextView tvSeverityChip;
        TextView tvAlertDescription;
        TextView tvBuzzerBadge;
        TextView tvStatusChip;
        Button btnAcknowledge;

        AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            cardContainer = itemView.findViewById(R.id.cardContainer);
            ivAlertIcon = itemView.findViewById(R.id.ivAlertIcon);
            tvAlertTitle = itemView.findViewById(R.id.tvAlertTitle);
            tvAlertTime = itemView.findViewById(R.id.tvAlertTime);
            tvSeverityChip = itemView.findViewById(R.id.tvSeverityChip);
            tvAlertDescription = itemView.findViewById(R.id.tvAlertDescription);
            tvBuzzerBadge = itemView.findViewById(R.id.tvBuzzerBadge);
            tvStatusChip = itemView.findViewById(R.id.tvStatusChip);
            btnAcknowledge = itemView.findViewById(R.id.btnAcknowledge);
        }
    }
}
