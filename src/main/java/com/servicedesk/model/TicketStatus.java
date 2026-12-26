package com.servicedesk.model;

public enum TicketStatus {
    OPEN, IN_PROGRESS, RESOLVED, CLOSED;

    public boolean canMoveTo(TicketStatus next) {
        if (next == null) return false;
        if (this == next) return true;
        return switch (this) {
            case OPEN -> next == IN_PROGRESS;
            case IN_PROGRESS -> next == RESOLVED || next == OPEN;
            case RESOLVED -> next == CLOSED || next == IN_PROGRESS;
            case CLOSED -> false;
        };
    }

    public boolean canEdit() {
        return this == OPEN || this == IN_PROGRESS;
    }
}
