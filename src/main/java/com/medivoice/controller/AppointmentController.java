package com.medivoice.controller;
import com.medivoice.dto.BookingRequest;
import com.medivoice.dto.CancelRequest;
import com.medivoice.model.Appointment;
import com.medivoice.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;

    @PostMapping
    public Appointment bookAppointments(
           @Valid @RequestBody BookingRequest request){
        return appointmentService.bookAppointment(request);
    }

    @GetMapping
    public List<Appointment> getAppointments(
            @RequestParam String phoneNumber
    ){
        return appointmentService.getAppointments(phoneNumber);
    }

    @PostMapping("/{id}/cancel")
    public Appointment cancelAppointment(
            @PathVariable Long id,
          @Valid  @RequestBody CancelRequest request
    ){
        return appointmentService.cancelAppointment(id,request);
    }

    @PutMapping("/{id}/reschedule")
    public Appointment rescheduleAppointment(
        @PathVariable Long id,
        @Valid @RequestBody
        com.medivoice.dto.RescheduleRequest request)
    {
        return appointmentService.rescheduleAppointment(id, request);
    }

    @PutMapping("/{id}/complete")
    public Appointment completeAppointment(
            @PathVariable Long id){
        return appointmentService.completeAppointment(id);
    }

    @GetMapping("/summary")
    public Map<String, Long> getAppointmentSummary() {
        return appointmentService.getAppointmentSummary();
    }

}
