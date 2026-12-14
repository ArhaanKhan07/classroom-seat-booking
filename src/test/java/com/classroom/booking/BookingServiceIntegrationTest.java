package com.classroom.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.classroom.booking.dto.BookingRequestDto;
import com.classroom.booking.dto.BookingResponseDto;
import com.classroom.booking.dto.DashboardStatsDto;
import com.classroom.booking.entity.Seat;
import com.classroom.booking.exception.BookingNotFoundException;
import com.classroom.booking.exception.DuplicateStudentBookingException;
import com.classroom.booking.exception.InvalidCancellationException;
import com.classroom.booking.exception.InvalidStudentDataException;
import com.classroom.booking.exception.SeatAlreadyBookedException;
import com.classroom.booking.exception.SeatNotFoundException;
import com.classroom.booking.model.BookingStatus;
import com.classroom.booking.model.SeatStatus;
import com.classroom.booking.repository.BookingRepository;
import com.classroom.booking.repository.SeatRepository;
import com.classroom.booking.repository.StudentRepository;
import com.classroom.booking.service.BookingManager;
import com.classroom.booking.service.BookingService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingManager bookingManager;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SeatRepository seatRepository;

    @BeforeEach
    void resetDatabaseState() {
        bookingRepository.deleteAll();
        studentRepository.deleteAll();
        List<Seat> seats = seatRepository.findAll();
        seats.forEach(Seat::markAvailable);
        seatRepository.saveAll(seats);
    }

    @Test
    @DisplayName("1. Should initialize 40 seats and successfully book an available seat")
    void shouldBookAvailableSeatSuccessfully() {
        assertThat(seatRepository.count()).isEqualTo(40);

        BookingRequestDto request = new BookingRequestDto(
                "Arhaan Khan", "4JN25IS021", "Information Science and Engineering (ISE)", 3, "S05");

        BookingResponseDto response = bookingService.bookSeat(request);

        assertThat(response.getBookingReference()).startsWith("CSB-");
        assertThat(response.getStudentName()).isEqualTo("Arhaan Khan");
        assertThat(response.getUsn()).isEqualTo("4JN25IS021");
        assertThat(response.getSeatNumber()).isEqualTo("S05");
        assertThat(response.getBookingStatus()).isEqualTo(BookingStatus.CONFIRMED);

        Seat seat = seatRepository.findBySeatNumberIgnoreCase("S05").orElseThrow();
        assertThat(seat.getStatus()).isEqualTo(SeatStatus.BOOKED);
    }

    @Test
    @DisplayName("2. Should prevent booking an already-booked seat")
    void shouldRejectBookingAlreadyBookedSeat() {
        bookingService.bookSeat(new BookingRequestDto(
                "Arhaan Khan", "4JN25IS021", "ISE", 3, "S10"));

        BookingRequestDto secondStudentRequest = new BookingRequestDto(
                "Aditi", "4JN25IS006", "ISE", 3, "S10");

        assertThatThrownBy(() -> bookingService.bookSeat(secondStudentRequest))
                .isInstanceOf(SeatAlreadyBookedException.class)
                .hasMessageContaining("S10");
    }

    @Test
    @DisplayName("3. Should cancel an active booking successfully by reference and by USN")
    void shouldCancelBookingSuccessfully() {
        BookingResponseDto firstBooking = bookingService.bookSeat(new BookingRequestDto(
                "Ankitha", "4JN25IS019", "ISE", 3, "S12"));

        BookingResponseDto cancelledByRef = bookingService.cancelBooking(firstBooking.getBookingReference());
        assertThat(cancelledByRef.getBookingStatus()).isEqualTo(BookingStatus.CANCELLED);

        BookingResponseDto secondBooking = bookingService.bookSeat(new BookingRequestDto(
                "Ankitha", "4JN25IS019", "ISE", 3, "S15"));
        BookingResponseDto cancelledByUsn = bookingService.cancelBooking("4JN25IS019");
        assertThat(cancelledByUsn.getBookingReference()).isEqualTo(secondBooking.getBookingReference());
        assertThat(cancelledByUsn.getBookingStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    @DisplayName("4. Should reject cancelling an unbooked seat or unknown booking")
    void shouldRejectCancellingUnbookedSeat() {
        assertThatThrownBy(() -> bookingManager.cancelBookingBySeatNumber("S20"))
                .isInstanceOf(InvalidCancellationException.class)
                .hasMessageContaining("available");

        assertThatThrownBy(() -> bookingService.cancelBooking("CSB-NONEXISTENT"))
                .isInstanceOf(BookingNotFoundException.class);
    }

    @Test
    @DisplayName("5. Should reject invalid student information and unknown seat numbers")
    void shouldRejectInvalidStudentInformation() {
        BookingRequestDto blankName = new BookingRequestDto("   ", "4JN25IS021", "ISE", 3, "S01");
        assertThatThrownBy(() -> bookingService.bookSeat(blankName))
                .isInstanceOf(InvalidStudentDataException.class);

        BookingRequestDto invalidUsn = new BookingRequestDto("Arhaan", "4J!", "ISE", 3, "S01");
        assertThatThrownBy(() -> bookingService.bookSeat(invalidUsn))
                .isInstanceOf(InvalidStudentDataException.class);

        BookingRequestDto missingDept = new BookingRequestDto("Arhaan", "4JN25IS021", "", 3, "S01");
        assertThatThrownBy(() -> bookingService.bookSeat(missingDept))
                .isInstanceOf(InvalidStudentDataException.class);

        BookingRequestDto invalidSemester = new BookingRequestDto("Arhaan", "4JN25IS021", "ISE", 9, "S01");
        assertThatThrownBy(() -> bookingService.bookSeat(invalidSemester))
                .isInstanceOf(InvalidStudentDataException.class);

        BookingRequestDto unknownSeat = new BookingRequestDto("Arhaan", "4JN25IS021", "ISE", 3, "S99");
        assertThatThrownBy(() -> bookingService.bookSeat(unknownSeat))
                .isInstanceOf(SeatNotFoundException.class);
    }

    @Test
    @DisplayName("6. Should prevent duplicate active booking for the same student USN")
    void shouldPreventDuplicateActiveStudentBooking() {
        bookingService.bookSeat(new BookingRequestDto(
                "Aditi", "4JN25IS006", "ISE", 3, "S03"));

        BookingRequestDto secondSeatSameStudent = new BookingRequestDto(
                "Aditi", "4JN25IS006", "ISE", 3, "S04");

        assertThatThrownBy(() -> bookingService.bookSeat(secondSeatSameStudent))
                .isInstanceOf(DuplicateStudentBookingException.class)
                .hasMessageContaining("4JN25IS006")
                .hasMessageContaining("S03");
    }

    @Test
    @DisplayName("7. Should make seat available again after cancellation and allow re-booking")
    void shouldRestoreSeatAvailabilityAfterCancellation() {
        BookingResponseDto booked = bookingService.bookSeat(new BookingRequestDto(
                "Arhaan Khan", "4JN25IS021", "ISE", 3, "S07"));

        assertThat(bookingManager.getAvailableSeats())
                .extracting(Seat::getSeatNumber)
                .doesNotContain("S07");

        bookingService.cancelBooking(booked.getBookingReference());

        Seat releasedSeat = seatRepository.findBySeatNumberIgnoreCase("S07").orElseThrow();
        assertThat(releasedSeat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(bookingManager.getAvailableSeats())
                .extracting(Seat::getSeatNumber)
                .contains("S07");

        BookingResponseDto rebooked = bookingService.bookSeat(new BookingRequestDto(
                "Ankitha", "4JN25IS019", "ISE", 3, "S07"));
        assertThat(rebooked.getBookingStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    @DisplayName("8. Should update dashboard statistics accurately after booking and cancellation")
    void shouldUpdateDashboardStatisticsAccurately() {
        DashboardStatsDto initialStats = bookingService.getDashboardStats();
        assertThat(initialStats.getTotalSeats()).isEqualTo(40);
        assertThat(initialStats.getAvailableSeats()).isEqualTo(40);
        assertThat(initialStats.getBookedSeats()).isEqualTo(0);
        assertThat(initialStats.getBookingPercentage()).isEqualTo(0.0);

        BookingResponseDto b1 = bookingService.bookSeat(new BookingRequestDto(
                "Arhaan Khan", "4JN25IS021", "ISE", 3, "S01"));
        bookingService.bookSeat(new BookingRequestDto(
                "Aditi", "4JN25IS006", "ISE", 3, "S02"));

        DashboardStatsDto afterTwoBookings = bookingService.getDashboardStats();
        assertThat(afterTwoBookings.getAvailableSeats()).isEqualTo(38);
        assertThat(afterTwoBookings.getBookedSeats()).isEqualTo(2);
        assertThat(afterTwoBookings.getBookingPercentage()).isEqualTo(5.0);
        assertThat(afterTwoBookings.getRecentBookings()).hasSize(2);

        bookingService.cancelBooking(b1.getBookingReference());

        DashboardStatsDto afterCancel = bookingService.getDashboardStats();
        assertThat(afterCancel.getAvailableSeats()).isEqualTo(39);
        assertThat(afterCancel.getBookedSeats()).isEqualTo(1);
        assertThat(afterCancel.getBookingPercentage()).isEqualTo(2.5);
        assertThat(afterCancel.getCancelledBookingsCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("9. Should prevent double booking under concurrent simultaneous requests for the same seat")
    void shouldPreventConcurrentDoubleBooking() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startGate = new CountDownLatch(1);

        Callable<Boolean> bookAttempt1 = () -> {
            startGate.await();
            try {
                bookingService.bookSeat(new BookingRequestDto("Student One", "4JN25IS101", "ISE", 3, "S25"));
                return true;
            } catch (SeatAlreadyBookedException ex) {
                return false;
            }
        };

        Callable<Boolean> bookAttempt2 = () -> {
            startGate.await();
            try {
                bookingService.bookSeat(new BookingRequestDto("Student Two", "4JN25IS102", "ISE", 3, "S25"));
                return true;
            } catch (SeatAlreadyBookedException ex) {
                return false;
            }
        };

        List<Future<Boolean>> futures = new ArrayList<>();
        futures.add(pool.submit(bookAttempt1));
        futures.add(pool.submit(bookAttempt2));
        startGate.countDown();

        int successCount = 0;
        for (Future<Boolean> future : futures) {
            if (Boolean.TRUE.equals(future.get())) {
                successCount++;
            }
        }
        pool.shutdown();

        assertThat(successCount).isEqualTo(1);
        assertThat(bookingRepository.countByBookingStatus(BookingStatus.CONFIRMED)).isEqualTo(1);
    }
}
