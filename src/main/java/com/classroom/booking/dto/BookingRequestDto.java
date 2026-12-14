package com.classroom.booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form-backing and API DTO for submitting a new classroom seat booking.
 */
public class BookingRequestDto {

    @NotBlank(message = "Student full name is required.")
    @Size(min = 2, max = 100, message = "Student full name must be between 2 and 100 characters.")
    @Pattern(regexp = "^[A-Za-z][A-Za-z.\\s'-]*$", message = "Student name must contain only letters, spaces, dots, hyphens, or apostrophes.")
    private String fullName;

    @NotBlank(message = "USN / Student ID is required.")
    @Size(min = 3, max = 20, message = "USN must be between 3 and 20 characters.")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "USN must be alphanumeric with no spaces or special characters.")
    private String usn;

    @NotBlank(message = "Department is mandatory.")
    @Size(max = 80, message = "Department name cannot exceed 80 characters.")
    private String department;

    @NotNull(message = "Semester is required.")
    @Min(value = 1, message = "Semester must be between 1 and 8.")
    @Max(value = 8, message = "Semester must be between 1 and 8.")
    private Integer semester;

    @NotBlank(message = "Please select a classroom seat.")
    @Pattern(regexp = "^[A-Za-z][0-9]{2,3}$", message = "Seat number must be in a valid format such as S01.")
    private String seatNumber;

    public BookingRequestDto() {
    }

    public BookingRequestDto(String fullName, String usn, String department, Integer semester, String seatNumber) {
        this.fullName = fullName;
        this.usn = usn;
        this.department = department;
        this.semester = semester;
        this.seatNumber = seatNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
}
