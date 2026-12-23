package com.medivoice.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;


import java.time.LocalDate;
import java.time.LocalTime;
public record RescheduleRequest (
    @NotNull
    String phoneNumber,

        @NotNull
        @FutureOrPresent
    LocalDate appointmentDate,
    @NotNull
    LocalTime appointmentTime,
    @NotNull
    Boolean rescheduleConfirmed
    ){
}
