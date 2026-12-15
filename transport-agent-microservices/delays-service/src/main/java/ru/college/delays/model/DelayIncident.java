package ru.college.delays.model;

import java.time.Instant;

public class DelayIncident {
    private String incidentId;
    private String tripId;
    private String reason;
    private int delayMinutes;
    private DelayStatus status;
    private String idempotencyKey;
    private Instant updatedAt;

    public DelayIncident() {}

    public DelayIncident(String incidentId, String tripId, String reason, int delayMinutes, DelayStatus status, String idempotencyKey) {
        this.incidentId = incidentId;
        this.tripId = tripId;
        this.reason = reason;
        this.delayMinutes = delayMinutes;
        this.status = status;
        this.idempotencyKey = idempotencyKey;
        this.updatedAt = Instant.now();
    }

    public void transitionTo(DelayStatus nextStatus) {
        if (!this.status.canTransitionTo(nextStatus)) {
            throw new IllegalStateException("Запрещённый переход статуса из " + this.status + " в " + nextStatus);
        }
        this.status = nextStatus;
        this.updatedAt = Instant.now();
    }

    public String getIncidentId() { return incidentId; }
    public String getTripId() { return tripId; }
    public String getReason() { return reason; }
    public int getDelayMinutes() { return delayMinutes; }
    public DelayStatus getStatus() { return status; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Instant getUpdatedAt() { return updatedAt; }
}
