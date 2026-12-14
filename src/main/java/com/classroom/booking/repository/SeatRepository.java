package com.classroom.booking.repository;

import com.classroom.booking.entity.Seat;
import com.classroom.booking.model.SeatStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for managing classroom Seat entities.
 */
@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findAllByOrderBySeatNumberAsc();

    List<Seat> findByStatusOrderBySeatNumberAsc(SeatStatus status);

    Optional<Seat> findBySeatNumberIgnoreCase(String seatNumber);

    /**
     * Acquires a pessimistic database write lock on the requested seat row
     * to prevent concurrent double-booking race conditions.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE UPPER(s.seatNumber) = UPPER(:seatNumber)")
    Optional<Seat> findBySeatNumberForUpdate(@Param("seatNumber") String seatNumber);

    long countByStatus(SeatStatus status);
}
