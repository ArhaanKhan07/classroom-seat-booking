package com.classroom.booking.dto;

import com.classroom.booking.entity.Booking;
import com.classroom.booking.model.BookingStatus;
import java.time.LocalDateTime;

/**
 * Read-only view DTO combining booking, student, and seat details.
 */
public class BookingResponseDto {

    private final Long id;
    private final String bookingReference;
    private final String studentName;
    private final String usn;
    private final String department;
    private final Integer semester;
    private final String seatNumber;
    private final LocalDateTime bookingDate;
    private final BookingStatus bookingStatus;

    public BookingResponseDto(Long id,
                              String bookingReference,
                              String studentName,
                              String usn,
                              String department,
                              Integer semester,
                              String seatNumber,
                              LocalDateTime bookingDate,
                              BookingStatus bookingStatus) {
        this.id = id;
        this.bookingReference = bookingReference;
        this.studentName = studentName;
        this.usn = usn;
        this.department = department;
        this.semester = semester;
        this.seatNumber = seatNumber;
        this.bookingDate = bookingDate;
        this.bookingStatus = bookingStatus;
    }

    public static BookingResponseDto fromEntity(Booking booking) {
        return new BookingResponseDto(
                booking.getId(),
                booking.getBookingReference(),
                booking.getStudent().getFullName(),
                booking.getStudent().getUsn(),
                booking.getStudent().getDepartment(),
                booking.getStudent().getSemester(),
                booking.getSeat().getSeatNumber(),
                booking.getBookingDate(),
                booking.getBookingStatus()
        );
    }

    public Long getId() {
        return id;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getUsn() {
        return usn;
    }

    public String getDepartment() {
        return department;
    }

    public Integer getSemester() {
        return semester;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public boolean isConfirmed() {
        return bookingStatus == BookingStatus.CONFIRMED;
    }
}
