package com.nova.logging;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;

/**
 * Nova Logger - writes logs to file and console
 */
public class NovaLogger {

    private static PrintWriter logWriter;
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void initialize() {
        try {
            Path logDir = Paths.get("logs");
            Files.createDirectories(logDir);

            String logFile = "logs/nova_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".log";

            logWriter = new PrintWriter(new FileWriter(logFile, true), true);
            log("INFO", "=== Nova Assistant Started ===");
        } catch (IOException e) {
            System.err.println("Could not create log file: " + e.getMessage());
        }
    }

    public static void log(String level, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logLine = String.format("[%s] [%s] %s", timestamp, level, message);

        System.out.println(logLine);
        if (logWriter != null) {
            logWriter.println(logLine);
        }
    }

    public static void close() {
        if (logWriter != null) {
            log("INFO", "=== Nova Assistant Stopped ===");
            logWriter.close();
        }
    }
}
