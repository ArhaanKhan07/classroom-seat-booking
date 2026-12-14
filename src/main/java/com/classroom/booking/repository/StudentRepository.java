package com.classroom.booking.repository;

import com.classroom.booking.entity.Student;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for managing Student records.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUsnIgnoreCase(String usn);

    /**
     * Acquires a pessimistic database write lock on an existing student record
     * to prevent concurrent duplicate active bookings by the same USN.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT st FROM Student st WHERE UPPER(st.usn) = UPPER(:usn)")
    Optional<Student> findByUsnForUpdate(@Param("usn") String usn);
}
