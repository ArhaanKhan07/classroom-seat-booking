package com.classroom.booking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a student already holds an active confirmed booking.
 */
public class DuplicateStudentBookingException extends BookingException {

    public DuplicateStudentBookingException(String usn, String existingSeatNumber) {
        super("Student with USN " + usn + " already has an active booking for seat "
                + existingSeatNumber + ". Cancel the existing booking before booking a new seat.",
              HttpStatus.CONFLICT);
    }
}
