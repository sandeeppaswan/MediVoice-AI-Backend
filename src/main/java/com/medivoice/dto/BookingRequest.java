package com.medivoice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class BookingRequest {
    @NotNull(message = "Doctor ID is required")
    @Positive(message = "Doctor ID must be positive")
    private Long doctorId;

    @NotBlank(message = "Patient name is required")
    @Size(min = 2,max = 100,message = "Patient name must be between 2 and 100 characters")
    private String patientName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "[0-9]{10,15}",message = "Phone number must contain 10 to 15 digits")
    private String phoneNumber;

    @NotNull(message ="Appointment date is required")
    @FutureOrPresent(message = "Appointment date cannot be in the past")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    private LocalTime appointmentTime;

    private boolean phoneNumberConfirmed;
}
