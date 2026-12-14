package com.classroom.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form-backing DTO for cancelling an existing seat booking by Booking Reference or Student USN.
 */
public class CancelBookingRequestDto {

    @NotBlank(message = "Please enter a Booking Reference or Student USN.")
    @Size(min = 3, max = 30, message = "Identifier must be between 3 and 30 characters.")
    private String identifier;

    public CancelBookingRequestDto() {
    }

    public CancelBookingRequestDto(String identifier) {
        this.identifier = identifier;
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
}
