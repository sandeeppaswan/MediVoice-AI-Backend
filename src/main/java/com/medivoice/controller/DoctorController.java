package com.medivoice.controller;


import com.medivoice.model.Doctor;
import com.medivoice.repository.DoctorRepository;
import com.medivoice.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/doctors")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final AppointmentService appointmentService;

    @GetMapping
    public List<Doctor> getDoctor(){
       return doctorRepository.findAll();
    }

    @GetMapping("/{id}/slots")
    public List<String> getAvailableSlots(
            @PathVariable Long id,
            @RequestParam LocalDate date
            ){
        return appointmentService.getAvailableSlots(id ,date);
    }
    @GetMapping("/{id}")
    public Doctor getDoctor(@PathVariable Long
                            id){
        return doctorRepository.findById(id)
                .orElseThrow(() ->
        new ResponseStatusException( HttpStatus.NOT_FOUND,"Doctor not found")
                );
    }

    @GetMapping("/search/name")
    public List<Doctor> searchDoctorByName(
            @RequestParam String name){
        return doctorRepository.findByNameContainingIgnoreCase(name);
    }

    @GetMapping("/search/specialty")
    public List<Doctor> searchDoctorBySpecialty(
            @RequestParam String specialty){
        return doctorRepository.findBySpecialtyContainingIgnoreCase(specialty);
    }


}
