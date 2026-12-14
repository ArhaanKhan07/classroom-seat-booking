package com.classroom.booking.exception;

import org.springframework.http.HttpStatus;

/**
 * Base runtime exception for all classroom booking domain and validation errors.
 */
public abstract class BookingException extends RuntimeException {

    private final HttpStatus httpStatus;

    protected BookingException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
