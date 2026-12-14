package com.classroom.booking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a requested seat number does not exist in the classroom.
 */
public class SeatNotFoundException extends BookingException {

    public SeatNotFoundException(String seatNumber) {
        super("Seat '" + seatNumber + "' does not exist in this classroom.", HttpStatus.NOT_FOUND);
    }
}
