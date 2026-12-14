package com.classroom.booking.model;

/**
 * Metadata describing the configured classroom displayed on the dashboard and seat grid.
 */
public class ClassroomInfo {

    private final String name;
    private final String roomCode;
    private final String department;
    private final String college;
    private final int totalSeats;
    private final int seatsPerRow;

    public ClassroomInfo(String name,
                         String roomCode,
                         String department,
                         String college,
                         int totalSeats,
                         int seatsPerRow) {
        this.name = name;
        this.roomCode = roomCode;
        this.department = department;
        this.college = college;
        this.totalSeats = totalSeats;
        this.seatsPerRow = seatsPerRow;
    }

    public String getName() {
        return name;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getDepartment() {
        return department;
    }

    public String getCollege() {
        return college;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public int getTotalRows() {
        return (int) Math.ceil((double) totalSeats / Math.max(1, seatsPerRow));
    }
}
