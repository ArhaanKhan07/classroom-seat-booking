package com.classroom.booking.dto;

import com.classroom.booking.model.SeatStatus;

/**
 * View DTO representing a classroom seat along with active occupant metadata if booked.
 */
public class SeatDto {

    private final Long seatId;
    private final String seatNumber;
    private final SeatStatus status;
    private final String occupantName;
    private final String occupantUsn;
    private final String bookingReference;

    public SeatDto(Long seatId,
                   String seatNumber,
                   SeatStatus status,
                   String occupantName,
                   String occupantUsn,
                   String bookingReference) {
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.status = status;
        this.occupantName = occupantName;
        this.occupantUsn = occupantUsn;
        this.bookingReference = bookingReference;
    }

    public Long getSeatId() {
        return seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public String getOccupantName() {
        return occupantName;
    }

    public String getOccupantUsn() {
        return occupantUsn;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public boolean isAvailable() {
        return status == SeatStatus.AVAILABLE;
    }

    public boolean isBooked() {
        return status == SeatStatus.BOOKED;
    }
}
