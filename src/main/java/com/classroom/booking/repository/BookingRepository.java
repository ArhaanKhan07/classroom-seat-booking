package com.classroom.booking.repository;

import com.classroom.booking.entity.Booking;
import com.classroom.booking.model.BookingStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for managing Booking transactions and queries.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b JOIN FETCH b.student s JOIN FETCH b.seat st "
         + "WHERE UPPER(b.bookingReference) = UPPER(:reference)")
    Optional<Booking> findDetailedByBookingReference(@Param("reference") String reference);

    @Query("SELECT b FROM Booking b JOIN FETCH b.student s JOIN FETCH b.seat st "
         + "WHERE UPPER(s.usn) = UPPER(:usn) AND b.bookingStatus = :status")
    Optional<Booking> findDetailedByStudentUsnAndStatus(@Param("usn") String usn,
                                                        @Param("status") BookingStatus status);

    @Query("SELECT b FROM Booking b JOIN FETCH b.student s JOIN FETCH b.seat st "
         + "WHERE UPPER(s.usn) = UPPER(:usn) ORDER BY b.bookingDate DESC")
    List<Booking> findDetailedByStudentUsnOrderByDateDesc(@Param("usn") String usn);

    @Query("SELECT b FROM Booking b JOIN FETCH b.student s JOIN FETCH b.seat st "
         + "WHERE b.bookingStatus = :status")
    List<Booking> findAllDetailedByStatus(@Param("status") BookingStatus status);

    @Query("SELECT b FROM Booking b JOIN FETCH b.student s JOIN FETCH b.seat st "
         + "ORDER BY b.bookingDate DESC")
    List<Booking> findAllDetailedOrderByBookingDateDesc();

    @Query("SELECT b FROM Booking b JOIN FETCH b.student s JOIN FETCH b.seat st "
         + "WHERE (:name IS NULL OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :name, '%'))) "
         + "AND (:usn IS NULL OR LOWER(s.usn) LIKE LOWER(CONCAT('%', :usn, '%'))) "
         + "AND (:status IS NULL OR b.bookingStatus = :status) "
         + "ORDER BY b.bookingDate DESC")
    List<Booking> searchDetailedBookings(@Param("name") String name,
                                         @Param("usn") String usn,
                                         @Param("status") BookingStatus status);

    boolean existsBySeatSeatNumberIgnoreCaseAndBookingStatus(String seatNumber, BookingStatus bookingStatus);

    boolean existsByStudentUsnIgnoreCaseAndBookingStatus(String usn, BookingStatus bookingStatus);

    long countByBookingStatus(BookingStatus bookingStatus);
}
