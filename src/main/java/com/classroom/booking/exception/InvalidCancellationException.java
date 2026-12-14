package com.classroom.booking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a cancellation is attempted on an unbooked seat or already-cancelled booking.
 */
public class InvalidCancellationException extends BookingException {

    public InvalidCancellationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
