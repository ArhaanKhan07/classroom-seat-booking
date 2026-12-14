package com.classroom.booking.config;

import com.classroom.booking.entity.Seat;
import com.classroom.booking.model.SeatStatus;
import com.classroom.booking.repository.SeatRepository;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Initializes the classroom with configured seats (S01..S40) on first startup.
 * Existing seats and booking records are preserved across application restarts.
 */
@Component
public class SeatDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeatDataInitializer.class);

    private final SeatRepository seatRepository;
    private final ClassroomProperties classroomProperties;

    public SeatDataInitializer(SeatRepository seatRepository, ClassroomProperties classroomProperties) {
        this.seatRepository = seatRepository;
        this.classroomProperties = classroomProperties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        long existingCount = seatRepository.count();
        if (existingCount > 0) {
            log.info("Detected {} existing classroom seats in database. Skipping initial seed.", existingCount);
            return;
        }

        int totalSeats = classroomProperties.getTotalSeats();
        String prefix = classroomProperties.getSeatPrefix();
        List<Seat> initialSeats = new ArrayList<>(totalSeats);

        for (int i = 1; i <= totalSeats; i++) {
            String seatNumber = String.format("%s%02d", prefix, i);
            initialSeats.add(new Seat(seatNumber, SeatStatus.AVAILABLE));
        }

        seatRepository.saveAll(initialSeats);
        log.info("Initialized {} classroom seats ({}01 to {}{}).",
                totalSeats, prefix, prefix, String.format("%02d", totalSeats));
    }
}
