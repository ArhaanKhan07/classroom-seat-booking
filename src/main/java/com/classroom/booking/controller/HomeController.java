package com.classroom.booking.controller;

import com.classroom.booking.service.BookingService;
import com.classroom.booking.service.SeatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller handling the root home entry route and project information page.
 */
@Controller
public class HomeController {

    private final BookingService bookingService;
    private final SeatService seatService;

    public HomeController(BookingService bookingService, SeatService seatService) {
        this.bookingService = bookingService;
        this.seatService = seatService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("stats", bookingService.getDashboardStats());
        model.addAttribute("seats", seatService.getAllSeatsWithOccupancy());
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("classroomInfo", seatService.getClassroomInfo());
        model.addAttribute("activePage", "about");
        return "about";
    }
}
