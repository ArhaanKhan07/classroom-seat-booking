package com.classroom.booking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when attempting to book a seat that is already occupied.
 */
public class SeatAlreadyBookedException extends BookingException {

    public SeatAlreadyBookedException(String seatNumber) {
        super("Seat " + seatNumber + " is already booked. Please choose another available seat.", HttpStatus.CONFLICT);
    }
}
