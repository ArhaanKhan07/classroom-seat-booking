package com.classroom.booking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when student registration or booking input violates validation rules.
 */
public class InvalidStudentDataException extends BookingException {

    public InvalidStudentDataException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
