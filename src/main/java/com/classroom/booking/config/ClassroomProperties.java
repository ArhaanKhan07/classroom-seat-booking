package com.classroom.booking.config;

import com.classroom.booking.model.ClassroomInfo;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Externalized configuration properties for classroom capacity and metadata.
 */
@Component
@ConfigurationProperties(prefix = "classroom")
public class ClassroomProperties {

    private String name = "ISE Smart Classroom";
    private String roomCode = "ISE-204";
    private String department = "Information Science and Engineering (ISE)";
    private String college = "JNN College of Engineering, Shivamogga";
    private int totalSeats = 40;
    private int seatsPerRow = 8;
    private String seatPrefix = "S";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public void setSeatsPerRow(int seatsPerRow) {
        this.seatsPerRow = seatsPerRow;
    }

    public String getSeatPrefix() {
        return seatPrefix;
    }

    public void setSeatPrefix(String seatPrefix) {
        this.seatPrefix = seatPrefix;
    }

    public ClassroomInfo toClassroomInfo() {
        return new ClassroomInfo(name, roomCode, department, college, totalSeats, seatsPerRow);
    }
}
