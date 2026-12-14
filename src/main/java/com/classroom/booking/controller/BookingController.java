package com.classroom.booking.controller;

import com.classroom.booking.dto.BookingRequestDto;
import com.classroom.booking.dto.BookingResponseDto;
import com.classroom.booking.dto.CancelBookingRequestDto;
import com.classroom.booking.exception.BookingException;
import com.classroom.booking.model.BookingStatus;
import com.classroom.booking.service.BookingService;
import com.classroom.booking.service.SeatService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller handling classroom seat selection, student booking,
 * cancellation, confirmation receipts, and booking management.
 */
@Controller
public class BookingController {

    private static final List<String> DEPARTMENTS = List.of(
            "Information Science and Engineering (ISE)",
            "Computer Science and Engineering (CSE)",
            "Electronics and Communication Engineering (ECE)",
            "Electrical and Electronics Engineering (EEE)",
            "Mechanical Engineering (ME)",
            "Civil Engineering (CV)",
            "Artificial Intelligence and Machine Learning (AIML)"
    );

    private static final List<Integer> SEMESTERS = List.of(1, 2, 3, 4, 5, 6, 7, 8);

    private final BookingService bookingService;
    private final SeatService seatService;

    public BookingController(BookingService bookingService, SeatService seatService) {
        this.bookingService = bookingService;
        this.seatService = seatService;
    }

    @GetMapping("/seats")
    public String showSeatLayout(@RequestParam(name = "selected", required = false) String selectedSeat,
                                 Model model) {
        model.addAttribute("seats", seatService.getAllSeatsWithOccupancy());
        model.addAttribute("classroomInfo", seatService.getClassroomInfo());
        model.addAttribute("availableCount", seatService.countAvailableSeats());
        model.addAttribute("bookedCount", seatService.countBookedSeats());
        model.addAttribute("totalCount", seatService.countTotalSeats());
        model.addAttribute("preselectedSeat", selectedSeat != null ? selectedSeat.trim().toUpperCase() : "");
        model.addAttribute("activePage", "seats");
        return "seats";
    }

    @GetMapping("/book")
    public String showBookingForm(@RequestParam(name = "seat", required = false) String seatNumber,
                                  Model model) {
        BookingRequestDto form = new BookingRequestDto();
        if (seatNumber != null && !seatNumber.isBlank()) {
            form.setSeatNumber(seatNumber.trim().toUpperCase());
        }
        form.setDepartment(DEPARTMENTS.get(0));
        populateBookingFormModel(model, form);
        return "book";
    }

    @PostMapping("/book")
    public String submitBooking(@Valid @ModelAttribute("bookingRequest") BookingRequestDto bookingRequest,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateBookingFormModel(model, bookingRequest);
            model.addAttribute("errorMessage", "Please correct the highlighted validation errors below.");
            return "book";
        }

        try {
            BookingResponseDto confirmation = bookingService.bookSeat(bookingRequest);
            redirectAttributes.addFlashAttribute("justBooked", true);
            return "redirect:/bookings/confirm/" + confirmation.getBookingReference();
        } catch (BookingException ex) {
            populateBookingFormModel(model, bookingRequest);
            model.addAttribute("errorMessage", ex.getMessage());
            return "book";
        }
    }

    @GetMapping("/bookings/confirm/{reference}")
    public String showBookingConfirmation(@PathVariable("reference") String reference, Model model) {
        BookingResponseDto booking = bookingService.getBookingByReference(reference);
        model.addAttribute("booking", booking);
        model.addAttribute("classroomInfo", seatService.getClassroomInfo());
        model.addAttribute("activePage", "book");
        return "booking-confirmation";
    }

    @GetMapping("/cancel")
    public String showCancelPage(@RequestParam(name = "identifier", required = false) String identifier,
                                 Model model) {
        CancelBookingRequestDto cancelRequest = new CancelBookingRequestDto();
        if (identifier != null && !identifier.isBlank()) {
            cancelRequest.setIdentifier(identifier.trim().toUpperCase());
            Optional<BookingResponseDto> preview = bookingService.findActiveBookingForPreview(identifier);
            preview.ifPresent(dto -> model.addAttribute("previewBooking", dto));
        }
        populateCancelModel(model, cancelRequest);
        return "cancel";
    }

    @PostMapping("/cancel/lookup")
    public String lookupForCancellation(@Valid @ModelAttribute("cancelRequest") CancelBookingRequestDto cancelRequest,
                                        BindingResult bindingResult,
                                        Model model) {
        populateCancelModel(model, cancelRequest);
        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Please enter a valid Booking Reference or Student USN.");
            return "cancel";
        }

        Optional<BookingResponseDto> preview = bookingService.findActiveBookingForPreview(cancelRequest.getIdentifier());
        if (preview.isPresent()) {
            model.addAttribute("previewBooking", preview.get());
        } else {
            model.addAttribute("errorMessage",
                    "No active confirmed booking found for '" + cancelRequest.getIdentifier().trim().toUpperCase() + "'.");
        }
        return "cancel";
    }

    @PostMapping("/cancel")
    public String processCancellation(@Valid @ModelAttribute("cancelRequest") CancelBookingRequestDto cancelRequest,
                                      BindingResult bindingResult,
                                      Model model) {
        if (bindingResult.hasErrors()) {
            populateCancelModel(model, cancelRequest);
            model.addAttribute("errorMessage", "Please enter a valid Booking Reference or Student USN.");
            return "cancel";
        }

        try {
            BookingResponseDto cancelled = bookingService.cancelBooking(cancelRequest.getIdentifier());
            model.addAttribute("cancelledBooking", cancelled);
            model.addAttribute("successMessage",
                    "Booking " + cancelled.getBookingReference() + " cancelled successfully. Seat "
                    + cancelled.getSeatNumber() + " is now available.");
            populateCancelModel(model, new CancelBookingRequestDto());
            return "cancel";
        } catch (BookingException ex) {
            populateCancelModel(model, cancelRequest);
            model.addAttribute("errorMessage", ex.getMessage());
            return "cancel";
        }
    }

    @GetMapping("/bookings")
    public String listBookings(@RequestParam(name = "name", required = false) String name,
                               @RequestParam(name = "usn", required = false) String usn,
                               @RequestParam(name = "status", required = false) BookingStatus status,
                               Model model) {
        List<BookingResponseDto> bookings = bookingService.searchBookings(name, usn, status);
        model.addAttribute("bookings", bookings);
        model.addAttribute("searchName", name != null ? name : "");
        model.addAttribute("searchUsn", usn != null ? usn : "");
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("stats", bookingService.getDashboardStats());
        model.addAttribute("activePage", "bookings");
        return "bookings";
    }

    @GetMapping("/bookings/{reference}")
    public String viewBookingDetails(@PathVariable("reference") String reference, Model model) {
        BookingResponseDto booking = bookingService.getBookingByReference(reference);
        model.addAttribute("booking", booking);
        model.addAttribute("classroomInfo", seatService.getClassroomInfo());
        model.addAttribute("activePage", "bookings");
        return "booking-details";
    }

    @PostMapping("/bookings/{reference}/cancel")
    public String cancelFromManagement(@PathVariable("reference") String reference,
                                       RedirectAttributes redirectAttributes) {
        try {
            BookingResponseDto cancelled = bookingService.cancelBooking(reference);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Booking " + cancelled.getBookingReference() + " cancelled. Seat "
                    + cancelled.getSeatNumber() + " is now available.");
        } catch (BookingException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/bookings";
    }

    private void populateBookingFormModel(Model model, BookingRequestDto form) {
        model.addAttribute("bookingRequest", form);
        model.addAttribute("availableSeats", seatService.getAvailableSeats());
        model.addAttribute("allSeats", seatService.getAllSeatsWithOccupancy());
        model.addAttribute("departments", DEPARTMENTS);
        model.addAttribute("semesters", SEMESTERS);
        model.addAttribute("classroomInfo", seatService.getClassroomInfo());
        model.addAttribute("activePage", "book");
    }

    private void populateCancelModel(Model model, CancelBookingRequestDto form) {
        model.addAttribute("cancelRequest", form);
        model.addAttribute("activeBookings", bookingService.searchBookings(null, null, BookingStatus.CONFIRMED));
        model.addAttribute("stats", bookingService.getDashboardStats());
        model.addAttribute("activePage", "cancel");
    }
}
