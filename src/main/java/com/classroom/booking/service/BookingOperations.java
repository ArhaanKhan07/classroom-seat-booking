package com.classroom.booking.service;

import com.classroom.booking.dto.BookingRequestDto;
import com.classroom.booking.dto.BookingResponseDto;
import com.classroom.booking.entity.Seat;
import java.util.List;

/**
 * Abstraction defining core classroom seat booking and cancellation operations.
 */
public interface BookingOperations {

    /**
     * Returns all seats currently marked as available.
     */
    List<Seat> getAvailableSeats();

    /**
     * Validates business and input rules for a booking request.
     */
    void validateBookingOperation(BookingRequestDto request);

    /**
     * Books an available seat for a student inside an atomic database transaction.
     */
    BookingResponseDto bookSeat(BookingRequestDto request);

    /**
     * Cancels an existing confirmed booking identified by booking reference or student USN.
     */
    BookingResponseDto cancelBooking(String identifier);
}
