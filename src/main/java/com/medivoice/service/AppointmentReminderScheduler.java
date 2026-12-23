package com.medivoice.service;

import com.medivoice.model.Appointment;
import com.medivoice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;

@Service
@Component
@RequiredArgsConstructor
public class AppointmentReminderScheduler {
    private final AppointmentRepository appointmentRepository;
    private final Msg91SmsService msg91SmsService;
    @Scheduled(fixedRate = 60000)
    private void sendAppointmentReminders(){
        List<Appointment> appointments = appointmentRepository.findByStatusAndReminderSent(
                "BOOKED",false
        );

        LocalDateTime now = LocalDateTime.now();

        for(Appointment appointment : appointments){
            LocalDateTime appointmentDateTime =LocalDateTime.of(
                    appointment.getAppointmentDate(),
                    appointment.getAppointmentTime()
            );

            LocalDateTime reminderTime = appointmentDateTime.minusDays(1);

            if(!appointmentDateTime.isBefore(now) && !reminderTime.isAfter(now)){

                try{
                    boolean sent = msg91SmsService.sendAppointmentReminder(
                            appointment.getPhoneNumber(),appointment.getPatientName(),
                            appointment.getAppointmentDate().toString(),
                            appointment.getAppointmentTime().toString()
                        );
                    if(sent){
                        appointment.setReminderSent(true);

                        appointment.setReminderSentAt(now);
                        appointmentRepository.save(appointment);

                        System.out.println("SMS request accepted for appointment:"+appointment.getId());
                    }
                }catch (Exception e){
                    System.out.println("SMS reminder failed for appointment"+ appointment.getId()+":"+e.getMessage());
                }
//                System.out.println("APPOINTMENT REMINDER:" + appointment.getPatientName()+
//                       "| Phone:" + appointment.getPhoneNumber()+
//                        "| Appointment:" +appointmentDateTime
//                );
//                appointment.setReminderSent(true);
//                appointment.setReminderSentAt(now);
//
//                appointmentRepository.save(appointment);
            }
        }
    }

}