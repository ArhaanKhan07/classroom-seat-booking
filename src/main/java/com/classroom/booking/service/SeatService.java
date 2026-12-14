package com.classroom.booking.service;

import com.classroom.booking.config.ClassroomProperties;
import com.classroom.booking.dto.SeatDto;
import com.classroom.booking.entity.Booking;
import com.classroom.booking.entity.Seat;
import com.classroom.booking.model.BookingStatus;
import com.classroom.booking.model.ClassroomInfo;
import com.classroom.booking.model.SeatStatus;
import com.classroom.booking.repository.BookingRepository;
import com.classroom.booking.repository.SeatRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for querying classroom seat layout, availability, and occupancy details.
 */
@Service
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final ClassroomProperties classroomProperties;

    public SeatService(SeatRepository seatRepository,
                       BookingRepository bookingRepository,
                       ClassroomProperties classroomProperties) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.classroomProperties = classroomProperties;
    }

    /**
     * Returns all seats ordered by seat number, enriched with active occupant info if booked.
     */
    public List<SeatDto> getAllSeatsWithOccupancy() {
        List<Seat> seats = seatRepository.findAllByOrderBySeatNumberAsc();
        Map<String, Booking> activeBookingsBySeat = bookingRepository
                .findAllDetailedByStatus(BookingStatus.CONFIRMED)
                .stream()
                .collect(Collectors.toMap(
                        booking -> booking.getSeat().getSeatNumber().toUpperCase(),
                        booking -> booking,
                        (first, second) -> first
                ));

        return seats.stream()
                .map(seat -> {
                    Booking activeBooking = activeBookingsBySeat.get(seat.getSeatNumber().toUpperCase());
                    if (activeBooking != null && seat.isBooked()) {
                        return new SeatDto(
                                seat.getSeatId(),
                                seat.getSeatNumber(),
                                seat.getStatus(),
                                activeBooking.getStudent().getFullName(),
                                activeBooking.getStudent().getUsn(),
                                activeBooking.getBookingReference()
                        );
                    }
                    return new SeatDto(
                            seat.getSeatId(),
                            seat.getSeatNumber(),
                            seat.getStatus(),
                            null,
                            null,
                            null
                    );
                })
                .toList();
    }

    public List<Seat> getAvailableSeats() {
        return seatRepository.findByStatusOrderBySeatNumberAsc(SeatStatus.AVAILABLE);
    }

    public Optional<Seat> findBySeatNumber(String seatNumber) {
        if (seatNumber == null || seatNumber.isBlank()) {
            return Optional.empty();
        }
        return seatRepository.findBySeatNumberIgnoreCase(seatNumber.trim());
    }

    public long countTotalSeats() {
        return seatRepository.count();
    }

    public long countAvailableSeats() {
        return seatRepository.countByStatus(SeatStatus.AVAILABLE);
    }

    public long countBookedSeats() {
        return seatRepository.countByStatus(SeatStatus.BOOKED);
    }

    public ClassroomInfo getClassroomInfo() {
        return classroomProperties.toClassroomInfo();
    }
}
