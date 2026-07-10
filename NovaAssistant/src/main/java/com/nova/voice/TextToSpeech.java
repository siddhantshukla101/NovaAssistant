package com.nova.voice;

import com.nova.logging.NovaLogger;
import com.nova.utils.ConfigManager;

/**
 * Text-to-Speech Module
 * Uses Windows built-in SAPI via PowerShell (no API key required)
 * Optional: Can be extended to use Google TTS API
 */
public class TextToSpeech {

    private boolean enabled;
    private volatile boolean speaking = false;
    private Process currentProcess;

    public TextToSpeech() {
        this.enabled = Boolean.parseBoolean(
            ConfigManager.getInstance().get("tts.enabled", "true")
        );
    }

    /**
     * Speak text using Windows SAPI (PowerShell method - no API needed)
     */
    public void speak(String text) {
        if (!enabled) return;
        if (text == null || text.trim().isEmpty()) return;

        // Clean text for speech (remove emojis and special chars)
        String cleanText = text
            .replaceAll("[🎤🤖📁🌐🔊📅🕐⚙◉◈●✕]", "")
            .replaceAll("[⚠⚡]", "")
            .replaceAll("\\s+", " ")
            .trim();

        if (cleanText.isEmpty()) return;

        // Stop any ongoing speech
        stopSpeaking();

        speaking = true;
        NovaLogger.log("INFO", "TTS: " + cleanText.substring(0, Math.min(50, cleanText.length())) + "...");

        try {
            speakWithWindowsSAPI(cleanText);
        } catch (Exception e) {
            NovaLogger.log("WARN", "TTS failed: " + e.getMessage());
            // Try fallback
            try {
                speakWithPowerShell(cleanText);
            } catch (Exception ex) {
                NovaLogger.log("ERROR", "All TTS methods failed: " + ex.getMessage());
            }
        } finally {
            speaking = false;
        }
    }

    /**
     * Primary: Use Windows SAPI via PowerShell (works on all Windows systems)
     */
    private void speakWithWindowsSAPI(String text) throws Exception {
        // Escape single quotes in the text
        String escapedText = text.replace("'", "''");

        String command = String.format(
            "powershell -Command \"Add-Type -AssemblyName System.Speech; " +
            "$synth = New-Object System.Speech.Synthesis.SpeechSynthesizer; " +
            "$synth.Rate = 0; " +
            "$synth.Volume = 80; " +
            "$synth.Speak('%s');\"",
            escapedText
        );

        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", command);
        pb.redirectErrorStream(true);
        currentProcess = pb.start();
        currentProcess.waitFor();
    }

    /**
     * Fallback: Use mshta VBScript trick
     */
    private void speakWithPowerShell(String text) throws Exception {
        String escapedText = text.replace("\"", "").replace("'", "").substring(0, Math.min(200, text.length()));

        String script = String.format(
            "powershell -Command \"$synth = New-Object -ComObject SAPI.SpVoice; $synth.Speak(\\\"%s\\\");\"",
            escapedText
        );

        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", script);
        pb.redirectErrorStream(true);
        currentProcess = pb.start();
        currentProcess.waitFor();
    }

    /**
     * Stop current speech
     */
    public void stopSpeaking() {
        speaking = false;
        if (currentProcess != null && currentProcess.isAlive()) {
            currentProcess.destroyForcibly();
        }
    }

    public boolean isSpeaking() { return speaking; }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        ConfigManager.getInstance().set("tts.enabled", String.valueOf(enabled));
    }
}
