package com.classroom.booking.dto;

import com.classroom.booking.model.ClassroomInfo;
import java.util.List;

/**
 * Aggregated metrics and recent activity displayed on the main dashboard.
 */
public class DashboardStatsDto {

    private final long totalSeats;
    private final long availableSeats;
    private final long bookedSeats;
    private final double bookingPercentage;
    private final long totalBookingsCount;
    private final long cancelledBookingsCount;
    private final List<BookingResponseDto> recentBookings;
    private final ClassroomInfo classroomInfo;

    public DashboardStatsDto(long totalSeats,
                             long availableSeats,
                             long bookedSeats,
                             double bookingPercentage,
                             long totalBookingsCount,
                             long cancelledBookingsCount,
                             List<BookingResponseDto> recentBookings,
                             ClassroomInfo classroomInfo) {
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.bookedSeats = bookedSeats;
        this.bookingPercentage = bookingPercentage;
        this.totalBookingsCount = totalBookingsCount;
        this.cancelledBookingsCount = cancelledBookingsCount;
        this.recentBookings = recentBookings;
        this.classroomInfo = classroomInfo;
    }

    public long getTotalSeats() {
        return totalSeats;
    }

    public long getAvailableSeats() {
        return availableSeats;
    }

    public long getBookedSeats() {
        return bookedSeats;
    }

    public double getBookingPercentage() {
        return bookingPercentage;
    }

    public long getTotalBookingsCount() {
        return totalBookingsCount;
    }

    public long getCancelledBookingsCount() {
        return cancelledBookingsCount;
    }

    public List<BookingResponseDto> getRecentBookings() {
        return recentBookings;
    }

    public ClassroomInfo getClassroomInfo() {
        return classroomInfo;
    }
}
