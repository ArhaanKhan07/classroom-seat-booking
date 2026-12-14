package com.classroom.booking.controller;

import com.classroom.booking.dto.DashboardStatsDto;
import com.classroom.booking.service.BookingService;
import com.classroom.booking.service.SeatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Controller serving the dashboard overview and live statistics endpoints.
 */
@Controller
public class DashboardController {

    private final BookingService bookingService;
    private final SeatService seatService;

    public DashboardController(BookingService bookingService, SeatService seatService) {
        this.bookingService = bookingService;
        this.seatService = seatService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", bookingService.getDashboardStats());
        model.addAttribute("seats", seatService.getAllSeatsWithOccupancy());
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }

    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public DashboardStatsDto getLiveStats() {
        return bookingService.getDashboardStats();
    }
}
