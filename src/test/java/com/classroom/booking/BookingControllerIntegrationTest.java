package com.classroom.booking;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.classroom.booking.entity.Seat;
import com.classroom.booking.repository.BookingRepository;
import com.classroom.booking.repository.SeatRepository;
import com.classroom.booking.repository.StudentRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SeatRepository seatRepository;

    @BeforeEach
    void resetDatabase() {
        bookingRepository.deleteAll();
        studentRepository.deleteAll();
        List<Seat> seats = seatRepository.findAll();
        seats.forEach(Seat::markAvailable);
        seatRepository.saveAll(seats);
    }

    @Test
    @DisplayName("Should render all 7 UI pages successfully")
    void shouldRenderAllUiPages() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CLASSROOM SEAT BOOKING SYSTEM")));

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Classroom Operations Dashboard")));

        mockMvc.perform(get("/seats"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("S40")));

        mockMvc.perform(get("/book"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Student Seat Booking")));

        mockMvc.perform(get("/cancel"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cancel Seat Booking")));

        mockMvc.perform(get("/bookings"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Booking Management")));

        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Arhaan Khan")));
    }

    @Test
    @DisplayName("Should submit booking form via POST and redirect to confirmation")
    void shouldSubmitBookingViaWebForm() throws Exception {
        mockMvc.perform(post("/book")
                        .param("fullName", "Arhaan Khan")
                        .param("usn", "4JN25IS021")
                        .param("department", "Information Science and Engineering (ISE)")
                        .param("semester", "3")
                        .param("seatNumber", "S08"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/bookings/confirm/CSB-*"));
    }

    @Test
    @DisplayName("Should return validation error message on invalid form submission")
    void shouldShowValidationErrorsOnInvalidForm() throws Exception {
        mockMvc.perform(post("/book")
                        .param("fullName", "")
                        .param("usn", "")
                        .param("department", "")
                        .param("semester", "12")
                        .param("seatNumber", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Please correct the highlighted validation errors")));
    }
}
