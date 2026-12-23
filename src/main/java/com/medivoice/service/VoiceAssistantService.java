package com.medivoice.service;

import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
public class VoiceAssistantService {

    private Process voiceProcess;

    @Value("${voice.project-path}")
    private  String projectPath;

    @Value("${voice.python-path}")
    private  String pythonPath ;

    @Value("${voice.script-path}")
    private  String scriptPath;

    public synchronized String startAssistant() {

        if (voiceProcess != null && voiceProcess.isAlive()) {
            return "Voice assistant is already running.";
        }

        try {
            File projectFolder = new File(projectPath);

            File pythonFile = new File(pythonPath);
            File scriptFile = new File(scriptPath);

            if (!pythonFile.exists()) {
                return "Python executable not found: " + pythonPath;
            }

            if (!scriptFile.exists()) {
                return "Python script not found: " + scriptPath;
            }

            File logFile = new File(
                    projectFolder,
                    "voice_assistant_dashboard.log"
            );

            ProcessBuilder builder = new ProcessBuilder(
                    pythonPath,
                    "-u",
                    scriptPath
            );

            builder.directory(projectFolder);

            builder.redirectErrorStream(true);


// Enable UTF-8 for Hindi and other Unicode languages
            builder.environment().put("PYTHONIOENCODING", "utf-8");
            builder.environment().put("PYTHONUTF8", "1");

            builder.redirectOutput(
                    ProcessBuilder.Redirect.appendTo(logFile)
            );


            voiceProcess = builder.start();

            return "Voice assistant process started.";

        } catch (IOException e) {
            return "Failed to start voice assistant: " + e.getMessage();
        }
    }

    public synchronized String stopAssistant() {

        if (voiceProcess == null || !voiceProcess.isAlive()) {
            return "Voice assistant is not running.";
        }

        voiceProcess.destroy();

        try {
            if (!voiceProcess.waitFor(5, TimeUnit.SECONDS)) {
                voiceProcess.destroyForcibly();
            }
        } catch (InterruptedException e) {
            voiceProcess.destroyForcibly();
            Thread.currentThread().interrupt();
        }

        voiceProcess = null;

        return "Voice assistant stopped.";
    }

    public synchronized boolean isRunning() {
        return voiceProcess != null && voiceProcess.isAlive();
    }

    @PreDestroy
    public synchronized void shutdownAssistant() {

        if (voiceProcess != null && voiceProcess.isAlive()) {
            voiceProcess.destroy();

            try {
                if (!voiceProcess.waitFor(5, TimeUnit.SECONDS)) {
                    voiceProcess.destroyForcibly();
                }
            } catch (InterruptedException e) {
                voiceProcess.destroyForcibly();
                Thread.currentThread().interrupt();
            }

            voiceProcess = null;
        }
    }
}