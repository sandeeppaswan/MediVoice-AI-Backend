package com.medivoice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "appointment")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id",nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
    private Doctor doctor;

    private String patientName;
    private String phoneNumber;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String status;

    @Builder.Default
    @Column(nullable = false)
    private Boolean reminderSent = false;
    private LocalDateTime reminderSentAt;


}
