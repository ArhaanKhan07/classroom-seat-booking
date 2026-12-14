package com.classroom.booking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when no booking record matches the given booking reference or student USN.
 */
public class BookingNotFoundException extends BookingException {

    public BookingNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
