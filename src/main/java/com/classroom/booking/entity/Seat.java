package com.classroom.booking.entity;

import com.classroom.booking.model.SeatStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * Entity representing an individual physical seat in the classroom (e.g., S01 to S40).
 */
@Entity
@Table(
    name = "SEAT",
    indexes = {
        @Index(name = "idx_seat_number", columnList = "seat_number", unique = true),
        @Index(name = "idx_seat_status", columnList = "status")
    }
)
public class Seat extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long seatId;

    @Column(name = "seat_number", nullable = false, unique = true, length = 10)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SeatStatus status;

    public Seat() {
    }

    public Seat(String seatNumber, SeatStatus status) {
        this.seatNumber = seatNumber;
        this.status = status;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return this.status == SeatStatus.AVAILABLE;
    }

    public boolean isBooked() {
        return this.status == SeatStatus.BOOKED;
    }

    public void markBooked() {
        this.status = SeatStatus.BOOKED;
    }

    public void markAvailable() {
        this.status = SeatStatus.AVAILABLE;
    }
}
