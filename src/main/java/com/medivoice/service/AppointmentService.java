package com.medivoice.service;

import com.medivoice.dto.BookingRequest;
import com.medivoice.dto.CancelRequest;
import com.medivoice.model.Appointment;
import com.medivoice.model.Doctor;
import com.medivoice.repository.AppointmentRepository;
import com.medivoice.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;

    private final DoctorRepository doctorRepository;

    private static final DateTimeFormatter TIME_FORMAT=
            DateTimeFormatter.ofPattern("h:mma", Locale.ENGLISH);

//    public AppointmentService(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository){this.appointmentRepository=appointmentRepository; this.doctorRepository=doctorRepository;}

    public List<String>getAvailableSlots(Long doctorId, LocalDate date) {
        if(date == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Appointment date is required");
        }
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new
                        ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Date cannot be in the past");
        }

        String[] times =
                doctor.getAvailableTime().split("-");
        if (times.length != 2) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Invalid doctor availability format");
        }

        LocalTime start = LocalTime.parse(times[0].trim(), TIME_FORMAT);
        LocalTime end = LocalTime.parse(times[1].trim(), TIME_FORMAT);
        List<Appointment> booked = appointmentRepository
                .findByDoctor_IdAndAppointmentDateAndStatus(doctorId, date, "BOOKED");

        List<LocalTime> bookedTimes =
                booked.stream().map(Appointment::getAppointmentTime).toList();
        java.util.ArrayList<String> available = new java.util.ArrayList<>();
        for (LocalTime slot = start;
             !slot.plusMinutes(30).isAfter(end);
             slot = slot.plusMinutes(30)) {
            if (!bookedTimes.contains(slot) && (!date.equals(LocalDate.now())
                    || slot.isAfter(LocalTime.now()))) {
                available.add(slot.format(TIME_FORMAT));
            }
        }
        return available;
    }
@Transactional
    public Appointment bookAppointment(BookingRequest request){

        if(request.getDoctorId() == null
                ||request.getAppointmentDate() == null
                ||request.getAppointmentTime() == null
                ||request.getPatientName() == null
                ||request.getPatientName().isBlank()
                || request.getPhoneNumber() == null
                ||!request.getPhoneNumber().matches("[0-9]{10,15}")

        ){
          throw new ResponseStatusException(
                  HttpStatus.BAD_REQUEST,"Please provide valid booking details");
        }

        if(!request.isPhoneNumberConfirmed()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"Phone number conformation is required");
        }

        Doctor doctor= doctorRepository.findByIdForUpdate(request.getDoctorId())
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,"Doctor not found"));

        List<String> availableSlots = getAvailableSlots(
                request.getDoctorId(),
                request.getAppointmentDate());

        String requestTime = request.getAppointmentTime().format(TIME_FORMAT);

        if(!availableSlots.contains(requestTime)){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,"This appointment slot is unavailable");
        }
        Appointment appointment =  Appointment.builder()
                .doctor(doctor)
                .patientName(request.getPatientName())
                .phoneNumber(request.getPhoneNumber())
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .status("BOOKED")
                .build();

        return appointmentRepository.save(appointment);
}

public List<Appointment> getAppointments(String phoneNumber) {
    if (phoneNumber == null
     ||!phoneNumber.matches("[0-9]{10,15}")){
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,"Invalid phone number");
    }
     return appointmentRepository.findByPhoneNumber(phoneNumber);
}

public Appointment cancelAppointment(
        Long appointmentId, CancelRequest request
){
        if(request.getPhoneNumber() == null
        || !request.getPhoneNumber().matches("[0-9]{10,15}")){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"Invalid Phone number");
        }
        if(!request.isCancellationConfirmed()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"Cancellation confirmation is required");
        }

        Appointment appointment =appointmentRepository.findById(appointmentId)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,"Appointment not found"));

        if(!appointment.getPhoneNumber().equals(request.getPhoneNumber())){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,"Phone number does not match");
        }
        if(!appointment.getStatus().equals("BOOKED")){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,"Appointment is not active");
        }
        appointment.setStatus("CANCELLED");
        return
                appointmentRepository.save(appointment);
        }

    @Transactional
    public Appointment rescheduleAppointment(
            Long appointmentId,
            com.medivoice.dto.RescheduleRequest request
    ) {

        if (request.phoneNumber()== null
                || !request.phoneNumber().matches("[0-9]{10,15}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid phone number");
        }

        if (!Boolean.TRUE.equals(request.rescheduleConfirmed())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Rescheduling confirmation is required");
        }

        Appointment appointment = appointmentRepository
                .findByIdAndPhoneNumber(appointmentId, request.phoneNumber())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Appointment not found"));

        if (!"BOOKED".equals(appointment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only booked appointments can be rescheduled");
        }

        Doctor doctor = doctorRepository.findByIdForUpdate(
                appointment.getDoctor().getId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor not found"));

        List<String> availableSlots = getAvailableSlots(
                doctor.getId(),
                request.appointmentDate()
        );

        String requestedTime = request.appointmentTime().format(TIME_FORMAT);

        if (!availableSlots.contains(requestedTime)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This appointment slot is unavailable");
        }

        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setAppointmentTime(request.appointmentTime());

        return appointmentRepository.save(appointment);
    }

        public Appointment completeAppointment(Long appointmentId){
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,"Appointment not found"));

        if(!"BOOKED".equals(appointment.getStatus())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Only booked appointments can be completed" );

        }
            appointment.setStatus("COMPLETED");
        return appointmentRepository.save(appointment);

        }

    // Dashboard appointment statistics
    public Map<String, Long> getAppointmentSummary() {

        long totalAppointments = appointmentRepository.count();

        long bookedAppointments =
                appointmentRepository.countByStatus("BOOKED");

        long cancelledAppointments =
                appointmentRepository.countByStatus("CANCELLED");

        return Map.of(
                "totalAppointments", totalAppointments,
                "bookedAppointments", bookedAppointments,
                "cancelledAppointments", cancelledAppointments
        );
    }

}