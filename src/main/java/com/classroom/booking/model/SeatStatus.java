package com.classroom.booking.model;

/**
 * Represents the availability state of a classroom seat.
 */
public enum SeatStatus {
    AVAILABLE("Available"),
    BOOKED("Booked");

    private final String displayName;

    SeatStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
