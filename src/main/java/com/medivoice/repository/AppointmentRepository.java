package com.medivoice.repository;

import com.medivoice.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
@Repository
public interface AppointmentRepository extends JpaRepository <Appointment,Long> {
    List<Appointment> findByDoctor_IdAndAppointmentDateAndStatus(
            Long DoctorId,
            LocalDate appointmentDate,
            String status
    );
    List<Appointment>findByPhoneNumber(
            String phoneNumber
    );

    java.util.Optional<Appointment> findByIdAndPhoneNumber(
            Long id,
            String phoneNumber
    );
    List<Appointment> findByPhoneNumberAndStatus(
            String phoneNumber,
            String status
    );

    List<Appointment> findByStatus(String status);

    List<Appointment> findByStatusAndReminderSent(String status, Boolean reminderSent);

   //Dashboard statistics
    long count();
    long countByStatus(String status);
     long countByStatusIn(List<String> statuses);
}
