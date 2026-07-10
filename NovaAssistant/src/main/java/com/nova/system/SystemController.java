package com.nova.system;

import com.nova.logging.NovaLogger;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;

/**
 * System Controller Module
 * Executes real system-level commands on Windows
 */
public class SystemController {

    /**
     * Open a Windows application by executable name
     */
    public String openApplication(String appName) {
        try {
            String command = switch (appName.toLowerCase()) {
                case "chrome"       -> findChrome();
                case "firefox"      -> "firefox";
                case "notepad"      -> "notepad.exe";
                case "calculator"   -> "calc.exe";
                case "explorer"     -> "explorer.exe";
                case "taskmgr"      -> "taskmgr.exe";
                case "paint"        -> "mspaint.exe";
                case "winword"      -> "winword.exe";
                case "excel"        -> "excel.exe";
                case "powerpnt"     -> "powerpnt.exe";
                case "cmd"          -> "cmd.exe";
                case "vlc"          -> findVLC();
                case "spotify"      -> findSpotify();
                case "code"         -> "code.exe";
                default             -> appName;
            };

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.inheritIO();
            pb.start();

            String displayName = appName.substring(0, 1).toUpperCase() + appName.substring(1);
            NovaLogger.log("SYS", "Opened: " + appName);
            return "✅ Opening " + displayName + "...";

        } catch (IOException e) {
            NovaLogger.log("ERROR", "Could not open " + appName + ": " + e.getMessage());
            return "❌ Could not open " + appName + ". Make sure it's installed.\nError: " + e.getMessage();
        }
    }

    /**
     * Run a URI or ms-settings command
     */
    public String runCommand(String command) {
        try {
            Desktop.getDesktop().browse(new java.net.URI(command));
            return "✅ Opened: " + command;
        } catch (Exception e) {
            try {
                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + command);
                return "✅ Executed: " + command;
            } catch (IOException ex) {
                return "❌ Failed to execute: " + ex.getMessage();
            }
        }
    }

    /**
     * Shutdown or restart the system with confirmation dialog
     */
    public String shutdownSystem(boolean restart) {
        String action = restart ? "restart" : "shutdown";
        String actionUpper = restart ? "Restart" : "Shutdown";

        int choice = JOptionPane.showConfirmDialog(
            null,
            "Are you sure you want to " + action + " your computer?\n\nAll unsaved work will be lost!",
            "⚠ Confirm " + actionUpper,
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                String flag = restart ? "/r" : "/s";
                Runtime.getRuntime().exec("shutdown.exe " + flag + " /t 5");
                NovaLogger.log("SYS", "System " + action + " initiated");
                return "⚡ System will " + action + " in 5 seconds. Save your work!";
            } catch (IOException e) {
                return "❌ Failed to " + action + ": " + e.getMessage();
            }
        }
        return "↩ " + actionUpper + " cancelled.";
    }

    /**
     * Lock the screen
     */
    public String lockScreen() {
        try {
            Runtime.getRuntime().exec("rundll32.exe user32.dll,LockWorkStation");
            NovaLogger.log("SYS", "Screen locked");
            return "🔒 Screen locked!";
        } catch (IOException e) {
            return "❌ Could not lock screen: " + e.getMessage();
        }
    }

    /**
     * Put system to sleep
     */
    public String sleepSystem() {
        try {
            Runtime.getRuntime().exec("rundll32.exe powrprof.dll,SetSuspendState 0,1,0");
            return "😴 Going to sleep...";
        } catch (IOException e) {
            return "❌ Could not sleep: " + e.getMessage();
        }
    }

    /**
     * Sign out current user
     */
    public String signOut() {
        int choice = JOptionPane.showConfirmDialog(null,
            "Sign out of Windows?", "Confirm Sign Out",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                Runtime.getRuntime().exec("shutdown.exe /l");
                return "👋 Signing out...";
            } catch (IOException e) {
                return "❌ Could not sign out: " + e.getMessage();
            }
        }
        return "↩ Sign out cancelled.";
    }

    /**
     * Get battery status using PowerShell
     */
    public String getBatteryStatus() {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "powershell", "-Command",
                "Get-WmiObject -Class Win32_Battery | Select-Object EstimatedChargeRemaining, BatteryStatus"
            );
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String output = readOutput(p);

            if (output.isEmpty() || output.contains("no instances")) {
                return "🔌 No battery found. This appears to be a desktop computer.";
            }

            // Parse output
            String[] lines = output.split("\n");
            for (String line : lines) {
                if (line.trim().matches("\\d+.*")) {
                    String[] parts = line.trim().split("\\s+");
                    if (parts.length >= 1) {
                        String percent = parts[0];
                        return "🔋 Battery: " + percent + "% charged";
                    }
                }
            }
            return "🔋 Battery information retrieved. Check system tray for details.";
        } catch (Exception e) {
            return "❌ Could not get battery info: " + e.getMessage();
        }
    }

    /**
     * Get local IP address
     */
    public String getIPAddress() {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            String hostname = localHost.getHostName();
            String ip = localHost.getHostAddress();
            return "🌐 Your IP Address: " + ip + "\n   Hostname: " + hostname;
        } catch (Exception e) {
            return "❌ Could not get IP address: " + e.getMessage();
        }
    }

    /**
     * Get basic system information
     */
    public String getSystemInfo() {
        String os = System.getProperty("os.name");
        String version = System.getProperty("os.version");
        String arch = System.getProperty("os.arch");
        String user = System.getProperty("user.name");
        String javaVersion = System.getProperty("java.version");

        long totalMemory = Runtime.getRuntime().totalMemory() / (1024 * 1024);
        long freeMemory = Runtime.getRuntime().freeMemory() / (1024 * 1024);
        long usedMemory = totalMemory - freeMemory;

        int processors = Runtime.getRuntime().availableProcessors();

        return String.format("""
            💻 System Information:
            
            OS: %s %s (%s)
            User: %s
            Java: %s
            
            CPU Cores: %d
            Memory Used: %d MB
            Memory Total: %d MB
            """, os, version, arch, user, javaVersion, processors, usedMemory, totalMemory);
    }

    /**
     * Get disk space information
     */
    public String getDiskSpace() {
        StringBuilder sb = new StringBuilder("💾 Disk Space:\n\n");
        File[] roots = File.listRoots();
        for (File root : roots) {
            long total = root.getTotalSpace() / (1024 * 1024 * 1024);
            long free  = root.getFreeSpace()  / (1024 * 1024 * 1024);
            long used  = total - free;
            if (total > 0) {
                sb.append(String.format("Drive %s: %d GB used / %d GB total (%d GB free)\n",
                    root.getAbsolutePath(), used, total, free));
            }
        }
        return sb.toString();
    }

    /**
     * Get running processes using tasklist
     */
    public String getRunningProcesses() {
        try {
            ProcessBuilder pb = new ProcessBuilder("tasklist.exe", "/fo", "csv", "/nh");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String output = readOutput(p);

            String[] lines = output.split("\n");
            StringBuilder sb = new StringBuilder("📋 Top Running Processes:\n\n");
            int count = 0;
            for (String line : lines) {
                if (count >= 15) break;
                if (line.contains(",")) {
                    String[] parts = line.replace("\"", "").split(",");
                    if (parts.length >= 2) {
                        sb.append(String.format("%-30s  PID: %s\n", parts[0], parts[1]));
                        count++;
                    }
                }
            }
            sb.append("\n...and ").append(lines.length - 15).append(" more processes.");
            return sb.toString();
        } catch (Exception e) {
            return "❌ Could not get processes: " + e.getMessage();
        }
    }

    /**
     * Take a screenshot
     */
    public String takeScreenshot() {
        try {
            Robot robot = new Robot();
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            Rectangle screenRect = new Rectangle(screenSize);
            BufferedImage screenshot = robot.createScreenCapture(screenRect);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "Nova_Screenshot_" + timestamp + ".png";
            Path desktopPath = Paths.get(System.getProperty("user.home"), "Desktop", filename);

            ImageIO.write(screenshot, "PNG", desktopPath.toFile());
            NovaLogger.log("SYS", "Screenshot saved: " + desktopPath);
            return "📸 Screenshot saved to Desktop!\nFile: " + filename;
        } catch (Exception e) {
            return "❌ Could not take screenshot: " + e.getMessage();
        }
    }

    // ─── PRIVATE HELPERS ─────────────────────────────────────────────────────

    private String findChrome() {
        String[] paths = {
            "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
            "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
            System.getenv("LOCALAPPDATA") + "\\Google\\Chrome\\Application\\chrome.exe"
        };
        for (String path : paths) {
            if (new File(path).exists()) return path;
        }
        return "chrome"; // Try PATH
    }

    private String findVLC() {
        String[] paths = {
            "C:\\Program Files\\VideoLAN\\VLC\\vlc.exe",
            "C:\\Program Files (x86)\\VideoLAN\\VLC\\vlc.exe"
        };
        for (String path : paths) {
            if (new File(path).exists()) return path;
        }
        return "vlc";
    }

    private String findSpotify() {
        String spotifyPath = System.getenv("APPDATA") + "\\Spotify\\Spotify.exe";
        if (new File(spotifyPath).exists()) return spotifyPath;
        return "spotify";
    }

    private String readOutput(Process process) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
}
