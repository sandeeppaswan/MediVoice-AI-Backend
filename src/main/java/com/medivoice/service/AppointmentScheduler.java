package com.medivoice.service;
import com.medivoice.model.Appointment;
import com.medivoice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;


@Service
@Component
@RequiredArgsConstructor
public class AppointmentScheduler {
    private final AppointmentRepository appointmentRepository;
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void expireAppointments(){
        List<Appointment> appointments = appointmentRepository.findByStatus("BOOKED");
        LocalDateTime now =LocalDateTime.now();

        for( Appointment appointment : appointments){
            LocalDateTime appointmentEndTime = LocalDateTime.of(
                    appointment.getAppointmentDate(),
                    appointment.getAppointmentTime()
            ).plusMinutes(30);

            if(!appointmentEndTime.isAfter(now)){
                appointment.setStatus("EXPIRED");

                appointmentRepository.save(appointment);
            }
        }
    }
}
