package com.nova.voice;

import com.nova.command.CommandProcessor;
import com.nova.gui.NovaGUI;
import com.nova.logging.NovaLogger;
import com.nova.utils.ConfigManager;

import javax.sound.sampled.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;

/**
 * Voice Input Module
 * Records microphone audio and sends it to Google Speech-to-Text API
 * Falls back to simulation mode if API key not configured
 */
public class VoiceInput {

    private final NovaGUI gui;
    private final CommandProcessor processor;

    private TargetDataLine microphone;
    private Thread listeningThread;
    private volatile boolean listening = false;

    // Audio format for recording
    private static final AudioFormat AUDIO_FORMAT = new AudioFormat(
        AudioFormat.Encoding.PCM_SIGNED,
        16000,   // Sample rate
        16,      // Sample size (bits)
        1,       // Channels (mono)
        2,       // Frame size
        16000,   // Frame rate
        false    // Big endian
    );

    public VoiceInput(NovaGUI gui, CommandProcessor processor) {
        this.gui = gui;
        this.processor = processor;
    }

    /**
     * Start listening for voice input
     */
    public void startListening() {
        if (listening) return;

        String apiKey = ConfigManager.getInstance().get("google.speech.api.key", "");

        if (apiKey.isEmpty()) {
            // No API key: show dialog to type command
            NovaLogger.log("WARN", "No Google Speech API key configured. Using text input.");
            gui.displayCommand("⚠ No API key configured.\nPlease type your command below or go to Settings to add your Google Speech API key.");
            gui.displayResponse("To use voice input:\n1. Go to Settings (⚙)\n2. Enter your Google Speech-to-Text API key\n3. Click Save Settings\n\nYou can still use the text input field below!");
            return;
        }

        listening = true;
        listeningThread = new Thread(() -> {
            try {
                recordAndTranscribe(apiKey);
            } catch (Exception e) {
                NovaLogger.log("ERROR", "Voice input error: " + e.getMessage());
                gui.displayResponse("Voice input error: " + e.getMessage());
            } finally {
                listening = false;
            }
        });
        listeningThread.setDaemon(true);
        listeningThread.start();
    }

    /**
     * Stop listening
     */
    public void stopListening() {
        listening = false;
        if (microphone != null && microphone.isOpen()) {
            microphone.stop();
            microphone.close();
        }
        if (listeningThread != null) {
            listeningThread.interrupt();
        }
    }

    /**
     * Records 5 seconds of audio then sends to Google Speech API
     */
    private void recordAndTranscribe(String apiKey) throws Exception {
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, AUDIO_FORMAT);

        if (!AudioSystem.isLineSupported(info)) {
            gui.displayResponse("Microphone not supported on this system. Please use text input.");
            return;
        }

        microphone = (TargetDataLine) AudioSystem.getLine(info);
        microphone.open(AUDIO_FORMAT);
        microphone.start();

        gui.displayCommand("🎤 Recording... (5 seconds)");
        NovaLogger.log("INFO", "Recording audio...");

        // Record 5 seconds
        ByteArrayOutputStream audioBuffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        long startTime = System.currentTimeMillis();
        long maxDuration = 5000; // 5 seconds

        while (listening && (System.currentTimeMillis() - startTime) < maxDuration) {
            int bytesRead = microphone.read(chunk, 0, chunk.length);
            if (bytesRead > 0) {
                audioBuffer.write(chunk, 0, bytesRead);
            }
        }

        microphone.stop();
        microphone.close();

        if (!listening && audioBuffer.size() == 0) return;

        gui.displayCommand("🔄 Processing speech...");
        NovaLogger.log("INFO", "Audio recorded, sending to Speech API...");

        // Convert to FLAC format or send as LINEAR16
        byte[] audioData = audioBuffer.toByteArray();
        String transcription = callGoogleSpeechAPI(audioData, apiKey);

        if (transcription != null && !transcription.isEmpty()) {
            NovaLogger.log("INFO", "Transcribed: " + transcription);
            gui.processCommand(transcription);
        } else {
            gui.displayCommand("Could not understand audio. Please try again.");
            gui.displayResponse("Speech recognition returned no result. Please speak clearly and try again.");
        }
    }

    /**
     * Calls Google Cloud Speech-to-Text REST API
     */
    private String callGoogleSpeechAPI(byte[] audioData, String apiKey) throws Exception {
        String endpoint = "https://speech.googleapis.com/v1/speech:recognize?key=" + apiKey;

        // Build JSON request
        String audioBase64 = Base64.getEncoder().encodeToString(audioData);
        String requestBody = "{"
            + "\"config\": {"
            + "  \"encoding\": \"LINEAR16\","
            + "  \"sampleRateHertz\": 16000,"
            + "  \"languageCode\": \"en-US\","
            + "  \"enableAutomaticPunctuation\": true,"
            + "  \"model\": \"command_and_search\""
            + "},"
            + "\"audio\": {"
            + "  \"content\": \"" + audioBase64 + "\""
            + "}"
            + "}";

        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.getBytes("UTF-8"));
        }

        int responseCode = conn.getResponseCode();

        if (responseCode == 200) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return parseTranscription(response.toString());
            }
        } else {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()))) {
                StringBuilder error = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) error.append(line);
                NovaLogger.log("ERROR", "Speech API error " + responseCode + ": " + error);
            }
            throw new Exception("Speech API returned error code: " + responseCode);
        }
    }

    /**
     * Parse transcription from Google Speech API JSON response
     */
    private String parseTranscription(String json) {
        // Simple JSON parsing without external library
        int transcriptIdx = json.indexOf("\"transcript\"");
        if (transcriptIdx == -1) return "";

        int colonIdx = json.indexOf(":", transcriptIdx);
        int quoteStart = json.indexOf("\"", colonIdx + 1);
        int quoteEnd = json.indexOf("\"", quoteStart + 1);

        if (quoteStart == -1 || quoteEnd == -1) return "";
        return json.substring(quoteStart + 1, quoteEnd);
    }
}
