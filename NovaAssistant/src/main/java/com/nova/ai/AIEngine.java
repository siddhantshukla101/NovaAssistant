package com.nova.ai;

import com.nova.logging.NovaLogger;
import com.nova.utils.ConfigManager;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * AI Engine Module
 * Handles intelligent responses using OpenAI API or built-in NLP fallback
 */
public class AIEngine {

    private static final String OPENAI_ENDPOINT = "https://api.openai.com/v1/chat/completions";
    private static final String NOVA_SYSTEM_PROMPT =
        "You are Nova, a helpful AI assistant for Windows. " +
        "You help users with system tasks, answer questions, and provide information. " +
        "Keep responses concise and clear (2-4 sentences max). " +
        "If asked to perform system tasks, explain what the user should do or say. " +
        "Be friendly and professional.";

    /**
     * Query the AI engine with a user message
     */
    public String query(String userMessage) {
        String openAIKey = ConfigManager.getInstance().get("openai.api.key", "");

        if (!openAIKey.isEmpty()) {
            try {
                return queryOpenAI(userMessage, openAIKey);
            } catch (Exception e) {
                NovaLogger.log("WARN", "OpenAI query failed, using fallback: " + e.getMessage());
                return getBuiltInResponse(userMessage);
            }
        }

        return getBuiltInResponse(userMessage);
    }

    /**
     * Call OpenAI Chat Completions API
     */
    private String queryOpenAI(String message, String apiKey) throws Exception {
        URL url = new URL(OPENAI_ENDPOINT);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(30000);

        // Escape the message for JSON
        String escapedMessage = message.replace("\\", "\\\\").replace("\"", "\\\"")
            .replace("\n", "\\n").replace("\r", "\\r");
        String escapedPrompt = NOVA_SYSTEM_PROMPT.replace("\"", "\\\"");

        String requestBody = String.format("""
            {
              "model": "gpt-3.5-turbo",
              "messages": [
                {"role": "system", "content": "%s"},
                {"role": "user", "content": "%s"}
              ],
              "max_tokens": 200,
              "temperature": 0.7
            }
            """, escapedPrompt, escapedMessage);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.getBytes(StandardCharsets.UTF_8));
        }

        int statusCode = conn.getResponseCode();

        if (statusCode == 200) {
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return parseOpenAIResponse(response.toString());
            }
        } else {
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getErrorStream()))) {
                StringBuilder error = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) error.append(line);
                NovaLogger.log("ERROR", "OpenAI error " + statusCode + ": " + error);
            }
            throw new Exception("OpenAI API error: " + statusCode);
        }
    }

    /**
     * Parse OpenAI response JSON to extract content
     */
    private String parseOpenAIResponse(String json) {
        int contentIdx = json.indexOf("\"content\"");
        if (contentIdx == -1) return "I couldn't get a response from the AI.";

        int colonIdx = json.indexOf(":", contentIdx);
        int quoteStart = json.indexOf("\"", colonIdx + 1);
        int quoteEnd = quoteStart;

        // Find end of string (handling escape sequences)
        while (true) {
            quoteEnd = json.indexOf("\"", quoteEnd + 1);
            if (quoteEnd == -1) break;
            // Check if it's escaped
            int backslashes = 0;
            int i = quoteEnd - 1;
            while (i >= 0 && json.charAt(i) == '\\') { backslashes++; i--; }
            if (backslashes % 2 == 0) break;
        }

        if (quoteStart == -1 || quoteEnd == -1) return "Could not parse AI response.";

        return json.substring(quoteStart + 1, quoteEnd)
            .replace("\\n", "\n")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\");
    }

    /**
     * Built-in NLP fallback responses when no API key is configured
     */
    private String getBuiltInResponse(String message) {
        String lower = message.toLowerCase();

        // General knowledge responses
        if (lower.contains("capital of india")) return "🇮🇳 The capital of India is New Delhi.";
        if (lower.contains("capital of")) {
            return "I can answer that! To get AI-powered responses for general questions, add your OpenAI API key in Settings (⚙). For now, try searching Google: just say 'Search for " + message + "'";
        }
        if (lower.contains("who is") || lower.contains("what is") || lower.contains("how to") || lower.contains("why")) {
            return "💡 Great question! I can search the web for that.\n\nSay: \"Search for " + message + "\"\n\nOr add an OpenAI API key in Settings for AI-powered answers!";
        }
        if (lower.contains("translate") || lower.contains("translation")) {
            return "For translations, try Google Translate!\nSay: \"Open website translate.google.com\"";
        }
        if (lower.contains("news") || lower.contains("headlines")) {
            return browserSuggestion("https://news.google.com", "Google News");
        }
        if (lower.contains("music") || lower.contains("song") || lower.contains("play")) {
            return "🎵 For music, I can open Spotify or YouTube!\nSay: \"Open Spotify\" or \"Search YouTube for [song name]\"";
        }
        if (lower.contains("email") || lower.contains("mail")) {
            return browserSuggestion("https://mail.google.com", "Gmail");
        }

        // Default suggestion
        return String.format("""
            🤔 I'm not sure how to handle "%s"
            
            Here are some things you can try:
            • Say "Search for %s" to search Google
            • Add an OpenAI API key in Settings (⚙) for smarter responses
            • Say "Help" to see all available commands
            """, message, message);
    }

    private String browserSuggestion(String url, String name) {
        return "🌐 I can open " + name + " for you!\nSay: \"Open website " + url + "\"";
    }
}
