package com.medivoice.controller;

import com.medivoice.service.VoiceAssistantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/voice")
@CrossOrigin
public class VoiceAssistantController {

    private final VoiceAssistantService voiceAssistantService;

    public VoiceAssistantController(
            VoiceAssistantService voiceAssistantService) {
        this.voiceAssistantService = voiceAssistantService;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startAssistant() {

        String message = voiceAssistantService.startAssistant();

        return ResponseEntity.ok(Map.of(
                "message", message,
                "running", voiceAssistantService.isRunning()
        ));
    }

    @PostMapping("/stop")
    public ResponseEntity<Map<String, Object>> stopAssistant() {

        String message = voiceAssistantService.stopAssistant();

        return ResponseEntity.ok(Map.of(
                "message", message,
                "running", voiceAssistantService.isRunning()
        ));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {

        return ResponseEntity.ok(Map.of(
                "running", voiceAssistantService.isRunning()
        ));
    }
}
