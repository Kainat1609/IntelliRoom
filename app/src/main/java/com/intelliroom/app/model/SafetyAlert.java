package com.intelliroom.app.model;

import android.text.format.DateFormat;

import java.util.Date;
import java.util.Objects;

public class SafetyAlert {

    public enum Severity {
        CRITICAL,
        WARNING,
        RESOLVED
    }

    private final String id;
    private final String title;
    private final String description;
    private final Severity severity;
    private String status;
    private final long timestamp;
    private boolean buzzerActive;
    private boolean isAcknowledged;
    private final String type;

    public SafetyAlert(String id, String title, String description, Severity severity, String status, long timestamp, boolean buzzerActive, boolean isAcknowledged, String type) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.status = status;
        this.timestamp = timestamp;
        this.buzzerActive = buzzerActive;
        this.isAcknowledged = isAcknowledged;
        this.type = type;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Severity getSeverity() { return severity; }
    public String getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
    public boolean isBuzzerActive() { return buzzerActive; }
    public boolean isAcknowledged() { return isAcknowledged; }
    public String getType() { return type; }

    public void setBuzzerActive(boolean active) { this.buzzerActive = active; }
    public void setAcknowledged(boolean acknowledged) {
        this.isAcknowledged = acknowledged;
        if (acknowledged) {
            this.buzzerActive = false;
            this.status = "Acknowledged";
        }
    }

    public String getFormattedDateTime() {
        return DateFormat.format("MMM dd, yyyy • hh:mm a", new Date(timestamp)).toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SafetyAlert alert = (SafetyAlert) o;
        return timestamp == alert.timestamp &&
                buzzerActive == alert.buzzerActive &&
                isAcknowledged == alert.isAcknowledged &&
                Objects.equals(id, alert.id) &&
                Objects.equals(title, alert.title) &&
                Objects.equals(description, alert.description) &&
                severity == alert.severity &&
                Objects.equals(status, alert.status) &&
                Objects.equals(type, alert.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, severity, status, timestamp, buzzerActive, isAcknowledged, type);
    }
}
