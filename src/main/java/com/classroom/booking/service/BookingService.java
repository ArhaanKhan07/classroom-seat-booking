package com.classroom.booking.service;

import com.classroom.booking.dto.BookingRequestDto;
import com.classroom.booking.dto.BookingResponseDto;
import com.classroom.booking.dto.DashboardStatsDto;
import com.classroom.booking.entity.Booking;
import com.classroom.booking.exception.BookingNotFoundException;
import com.classroom.booking.model.BookingStatus;
import com.classroom.booking.repository.BookingRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service facade coordinating booking operations, search/filter queries,
 * and dashboard statistics aggregation.
 */
@Service
public class BookingService {

    private static final int RECENT_BOOKINGS_LIMIT = 6;

    private final BookingManager bookingManager;
    private final BookingRepository bookingRepository;
    private final SeatService seatService;

    public BookingService(BookingManager bookingManager,
                          BookingRepository bookingRepository,
                          SeatService seatService) {
        this.bookingManager = bookingManager;
        this.bookingRepository = bookingRepository;
        this.seatService = seatService;
    }

    public BookingResponseDto bookSeat(BookingRequestDto request) {
        return bookingManager.bookSeat(request);
    }

    public BookingResponseDto cancelBooking(String identifier) {
        return bookingManager.cancelBooking(identifier);
    }

    public BookingResponseDto cancelBookingBySeatNumber(String seatNumber) {
        return bookingManager.cancelBookingBySeatNumber(seatNumber);
    }

    @Transactional(readOnly = true)
    public BookingResponseDto getBookingByReference(String reference) {
        String trimmed = reference == null ? "" : reference.trim();
        return bookingRepository.findDetailedByBookingReference(trimmed)
                .map(BookingResponseDto::fromEntity)
                .orElseThrow(() -> new BookingNotFoundException(
                        "Booking with reference '" + trimmed + "' was not found."));
    }

    /**
     * Looks up an active confirmed booking by Booking Reference or Student USN
     * for previewing before cancellation.
     */
    @Transactional(readOnly = true)
    public Optional<BookingResponseDto> findActiveBookingForPreview(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String trimmed = identifier.trim();
        Optional<Booking> byRef = bookingRepository.findDetailedByBookingReference(trimmed)
                .filter(Booking::isConfirmed);
        if (byRef.isPresent()) {
            return byRef.map(BookingResponseDto::fromEntity);
        }
        return bookingRepository.findDetailedByStudentUsnAndStatus(trimmed, BookingStatus.CONFIRMED)
                .map(BookingResponseDto::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<BookingResponseDto> searchBookings(String studentName, String usn, BookingStatus status) {
        String nameFilter = normalizeFilter(studentName);
        String usnFilter = normalizeFilter(usn);
        return bookingRepository.searchDetailedBookings(nameFilter, usnFilter, status)
                .stream()
                .map(BookingResponseDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getDashboardStats() {
        long totalSeats = seatService.countTotalSeats();
        long availableSeats = seatService.countAvailableSeats();
        long bookedSeats = seatService.countBookedSeats();

        double bookingPercentage = totalSeats > 0
                ? Math.round((bookedSeats * 1000.0) / totalSeats) / 10.0
                : 0.0;

        long confirmedCount = bookingRepository.countByBookingStatus(BookingStatus.CONFIRMED);
        long cancelledCount = bookingRepository.countByBookingStatus(BookingStatus.CANCELLED);

        List<BookingResponseDto> recentBookings = bookingRepository
                .findAllDetailedOrderByBookingDateDesc()
                .stream()
                .limit(RECENT_BOOKINGS_LIMIT)
                .map(BookingResponseDto::fromEntity)
                .toList();

        return new DashboardStatsDto(
                totalSeats,
                availableSeats,
                bookedSeats,
                bookingPercentage,
                confirmedCount + cancelledCount,
                cancelledCount,
                recentBookings,
                seatService.getClassroomInfo()
        );
    }

    private String normalizeFilter(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
