package com.classroom.booking.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Centralized exception handler translating domain and unexpected exceptions
 * into user-friendly error pages without exposing stack traces.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BookingException.class)
    public String handleBookingException(BookingException ex, HttpServletRequest request, Model model) {
        log.warn("Booking operation error on {}: {}", request.getRequestURI(), ex.getMessage());
        model.addAttribute("statusCode", ex.getHttpStatus().value());
        model.addAttribute("errorTitle", ex.getHttpStatus().getReasonPhrase());
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("requestPath", request.getRequestURI());
        model.addAttribute("activePage", "");
        return "error";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoResourceFoundException ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", HttpStatus.NOT_FOUND.value());
        model.addAttribute("errorTitle", "Page Not Found");
        model.addAttribute("errorMessage", "The requested page or resource could not be found.");
        model.addAttribute("requestPath", request.getRequestURI());
        model.addAttribute("activePage", "");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpectedException(Exception ex, HttpServletRequest request, Model model) {
        log.error("Unexpected error processing request {}", request.getRequestURI(), ex);
        model.addAttribute("statusCode", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("errorTitle", "Unexpected Application Error");
        model.addAttribute("errorMessage",
                "Something went wrong while processing your request. Please try again.");
        model.addAttribute("requestPath", request.getRequestURI());
        model.addAttribute("activePage", "");
        return "error";
    }
}
