package com.medivoice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

@Service
public class Msg91SmsService {
    @Value("${msg91.authkey}")
    private String authKey;
    @Value("${msg91.template-id:}")
    private String templateId;

    @Value("${msg91.mock-mode:true}")
    private boolean mockMode;



    private final RestClient restClient = RestClient.create();

    public boolean sendAppointmentReminder(
            String phoneNumber,
            String patientName,
            String appointmentDate,
            String appointmentTime
    ) {
        if (mockMode) {
            System.out.println("========== DEMO SMS ==========");
            System.out.println("To: " + phoneNumber);
            System.out.println("Hello " + patientName +
                    ", your appointment is scheduled for " +
                    appointmentDate + " at " + appointmentTime);
            System.out.println("SIMULATION ONLY - No real SMS sent.");
            System.out.println("==============================");

            return true;
        }

        if (templateId == null || templateId.isBlank()) {
            System.out.println("MSG91 template ID is not configured.");
            return false;
        }


        // Convert the phone number to India's international format.
        String mobile = phoneNumber.replaceAll("[^0-9]", "");

        if (mobile.length() == 10) {
            mobile = "91" + mobile;
        } else if (!(mobile.length() == 12 && mobile.startsWith("91"))) {
            throw new IllegalArgumentException("Invalid Indian mobile number.");
        }

        // Prepare the SMS request body.
        Map<String, Object> recipient = Map.of(
                "mobiles", mobile,
                "VAR1", patientName,
                "VAR2", appointmentDate,
                "VAR3", appointmentTime
        );

        Map<String, Object> requestBody = Map.of(
                "template_id", templateId,
                "short_url", "0",
                "recipients", List.of(recipient)
        );

        // Send the request to MSG91.
        String response = restClient.post()
                .uri("https://control.msg91.com/api/v5/flow")
                .header("authkey", authKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        System.out.println("MSG91 response: " + response);

     return true;
    }

}
