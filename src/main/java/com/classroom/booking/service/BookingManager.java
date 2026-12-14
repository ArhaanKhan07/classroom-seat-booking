package com.classroom.booking.service;

import com.classroom.booking.dto.BookingRequestDto;
import com.classroom.booking.dto.BookingResponseDto;
import com.classroom.booking.entity.Booking;
import com.classroom.booking.entity.Seat;
import com.classroom.booking.entity.Student;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core domain manager responsible for seat availability checks, input/business rule
 * validation, concurrency-safe seat booking, and booking cancellation.
 */
@Component
public class BookingManager implements BookingOperations {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z.\\s'-]*$");
    private static final Pattern USN_PATTERN = Pattern.compile("^[A-Za-z0-9]{3,20}$");
    private static final DateTimeFormatter REF_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final SeatRepository seatRepository;
    private final StudentRepository studentRepository;
    private final BookingRepository bookingRepository;

    public BookingManager(SeatRepository seatRepository,
                          StudentRepository studentRepository,
                          BookingRepository bookingRepository) {
        this.seatRepository = seatRepository;
        this.studentRepository = studentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> getAvailableSeats() {
        return seatRepository.findByStatusOrderBySeatNumberAsc(SeatStatus.AVAILABLE);
    }

    @Override
    public void validateBookingOperation(BookingRequestDto request) {
        if (request == null) {
            throw new InvalidStudentDataException("Booking request cannot be null.");
        }

        String fullName = normalizeText(request.getFullName());
        if (fullName.isEmpty() || fullName.length() < 2 || fullName.length() > 100
                || !NAME_PATTERN.matcher(fullName).matches()) {
            throw new InvalidStudentDataException(
                    "Student full name is required (2-100 letters and spaces only).");
        }

        String usn = normalizeCode(request.getUsn());
        if (usn.isEmpty() || !USN_PATTERN.matcher(usn).matches()) {
            throw new InvalidStudentDataException(
                    "Valid alphanumeric USN / Student ID (3-20 characters, no spaces) is required.");
        }

        String department = normalizeText(request.getDepartment());
        if (department.isEmpty() || department.length() > 80) {
            throw new InvalidStudentDataException("Department is mandatory.");
        }

        Integer semester = request.getSemester();
        if (semester == null || semester < 1 || semester > 8) {
            throw new InvalidStudentDataException("Semester must be a valid value between 1 and 8.");
        }

        String seatNumber = normalizeCode(request.getSeatNumber());
        if (seatNumber.isEmpty()) {
            throw new InvalidStudentDataException("Please select a valid classroom seat.");
        }
    }

    /**
     * Books a seat atomically. Uses a per-USN synchronization guard plus a database
     * PESSIMISTIC_WRITE lock on the target Seat row so simultaneous requests cannot
     * double-book the same seat or create duplicate active bookings for the same student.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponseDto bookSeat(BookingRequestDto request) {
        validateBookingOperation(request);

        String normalizedName = normalizeText(request.getFullName());
        String normalizedUsn = normalizeCode(request.getUsn());
        String normalizedDept = normalizeText(request.getDepartment());
        Integer semester = request.getSemester();
        String normalizedSeat = normalizeCode(request.getSeatNumber());

        synchronized (normalizedUsn.intern()) {
            // 1. Lock the target seat row in the database to serialize concurrent bookings
            Seat seat = seatRepository.findBySeatNumberForUpdate(normalizedSeat)
                    .orElseThrow(() -> new SeatNotFoundException(normalizedSeat));

            // 2. Verify seat is available (prevent double booking)
            if (!seat.isAvailable()
                    || bookingRepository.existsBySeatSeatNumberIgnoreCaseAndBookingStatus(
                            normalizedSeat, BookingStatus.CONFIRMED)) {
                throw new SeatAlreadyBookedException(seat.getSeatNumber());
            }

            // 3. Verify student does not already hold an active confirmed booking
            Optional<Booking> existingActiveBooking = bookingRepository
                    .findDetailedByStudentUsnAndStatus(normalizedUsn, BookingStatus.CONFIRMED);
            if (existingActiveBooking.isPresent()) {
                throw new DuplicateStudentBookingException(
                        normalizedUsn,
                        existingActiveBooking.get().getSeat().getSeatNumber());
            }

            // 4. Retrieve or create the student entity safely
            Student student = studentRepository.findByUsnForUpdate(normalizedUsn)
                    .map(existing -> {
                        existing.setFullName(normalizedName);
                        existing.setDepartment(normalizedDept);
                        existing.setSemester(semester);
                        return studentRepository.save(existing);
                    })
                    .orElseGet(() -> studentRepository.saveAndFlush(
                            new Student(normalizedName, normalizedUsn, normalizedDept, semester)));

            // 5. Transition seat status to BOOKED and persist the new booking
            seat.markBooked();
            seatRepository.save(seat);

            String reference = generateUniqueReference();
            Booking booking = new Booking(
                    reference,
                    student,
                    seat,
                    LocalDateTime.now(),
                    BookingStatus.CONFIRMED
            );
            Booking savedBooking = bookingRepository.save(booking);
            return BookingResponseDto.fromEntity(savedBooking);
        }
    }

    /**
     * Cancels an active booking using either its Booking Reference or the student's USN.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponseDto cancelBooking(String identifier) {
        String normalizedIdentifier = normalizeCode(identifier);
        if (normalizedIdentifier.isEmpty()) {
            throw new InvalidCancellationException("Please provide a Booking Reference or Student USN.");
        }

        Booking booking = resolveBookingForCancellation(normalizedIdentifier);
        return performCancellation(booking);
    }

    /**
     * Cancels an active booking for a specific seat number.
     * Explicitly rejects cancellation when the seat is currently available (unbooked).
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponseDto cancelBookingBySeatNumber(String seatNumber) {
        String normalizedSeat = normalizeCode(seatNumber);
        if (normalizedSeat.isEmpty()) {
            throw new InvalidCancellationException("Seat number is required for cancellation.");
        }

        Seat seat = seatRepository.findBySeatNumberForUpdate(normalizedSeat)
                .orElseThrow(() -> new SeatNotFoundException(normalizedSeat));

        if (seat.isAvailable()) {
            throw new InvalidCancellationException(
                    "Seat " + seat.getSeatNumber() + " is currently available and cannot be cancelled.");
        }

        Booking activeBooking = bookingRepository.findAllDetailedByStatus(BookingStatus.CONFIRMED)
                .stream()
                .filter(b -> b.getSeat().getSeatNumber().equalsIgnoreCase(seat.getSeatNumber()))
                .findFirst()
                .orElseThrow(() -> new InvalidCancellationException(
                        "No active confirmed booking exists for seat " + seat.getSeatNumber() + "."));

        return performCancellation(activeBooking);
    }

    private Booking resolveBookingForCancellation(String normalizedIdentifier) {
        Optional<Booking> byReference = bookingRepository.findDetailedByBookingReference(normalizedIdentifier);
        if (byReference.isPresent()) {
            Booking booking = byReference.get();
            if (!booking.isConfirmed()) {
                throw new InvalidCancellationException(
                        "Booking " + booking.getBookingReference() + " has already been cancelled.");
            }
            return booking;
        }

        Optional<Booking> activeByUsn = bookingRepository
                .findDetailedByStudentUsnAndStatus(normalizedIdentifier, BookingStatus.CONFIRMED);
        if (activeByUsn.isPresent()) {
            return activeByUsn.get();
        }

        List<Booking> historicalByUsn = bookingRepository.findDetailedByStudentUsnOrderByDateDesc(normalizedIdentifier);
        if (!historicalByUsn.isEmpty()) {
            throw new InvalidCancellationException(
                    "Student USN " + normalizedIdentifier + " has no active booking to cancel.");
        }

        throw new BookingNotFoundException(
                "No booking found matching Booking Reference or Student USN '" + normalizedIdentifier + "'.");
    }

    private BookingResponseDto performCancellation(Booking booking) {
        Seat seat = seatRepository.findBySeatNumberForUpdate(booking.getSeat().getSeatNumber())
                .orElseThrow(() -> new SeatNotFoundException(booking.getSeat().getSeatNumber()));

        if (!booking.isConfirmed()) {
            throw new InvalidCancellationException(
                    "Booking " + booking.getBookingReference() + " is already cancelled.");
        }

        if (seat.isAvailable()) {
            throw new InvalidCancellationException(
                    "Seat " + seat.getSeatNumber() + " is currently unbooked and cannot be cancelled.");
        }

        booking.cancel();
        seat.markAvailable();
        seatRepository.save(seat);
        Booking updatedBooking = bookingRepository.save(booking);
        return BookingResponseDto.fromEntity(updatedBooking);
    }

    private String generateUniqueReference() {
        String datePart = LocalDateTime.now().format(REF_DATE_FORMAT);
        for (int attempt = 0; attempt < 20; attempt++) {
            int randomNum = ThreadLocalRandom.current().nextInt(1000, 10000);
            String candidate = "CSB-" + datePart + "-" + randomNum;
            if (bookingRepository.findDetailedByBookingReference(candidate).isEmpty()) {
                return candidate;
            }
        }
        return "CSB-" + datePart + "-" + (System.nanoTime() % 100000);
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    private String normalizeCode(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
