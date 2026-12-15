package ru.college.delays.model;

public enum DelayStatus {
    REPORTED,
    VERIFIED,
    NOTIFIED,
    RESOLVED;

    public boolean canTransitionTo(DelayStatus next) {
        return switch (this) {
            case REPORTED -> next == VERIFIED;
            case VERIFIED -> next == NOTIFIED;
            case NOTIFIED -> next == RESOLVED;
            case RESOLVED -> false;
        };
    }
}
