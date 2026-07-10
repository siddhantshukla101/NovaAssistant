package com.nova.system;

import com.nova.logging.NovaLogger;

import java.io.*;

/**
 * Volume Controller Module
 * Controls Windows system volume using PowerShell/nircmd
 */
public class VolumeController {

    private int currentVolume = 50; // Estimated current volume

    /**
     * Increase volume by given percentage
     */
    public String increaseVolume(int amount) {
        try {
            // Use PowerShell to adjust volume
            int newVol = Math.min(100, currentVolume + amount);
            setVolumeInternal(newVol);
            currentVolume = newVol;
            NovaLogger.log("SYS", "Volume increased to " + newVol + "%");
            return "🔊 Volume increased to " + newVol + "%";
        } catch (Exception e) {
            // Fallback: use nircmd if available
            try {
                Runtime.getRuntime().exec("nircmd.exe changesysvolume 6553");
                currentVolume = Math.min(100, currentVolume + amount);
                return "🔊 Volume increased!";
            } catch (IOException ex) {
                return "❌ Could not change volume: " + e.getMessage();
            }
        }
    }

    /**
     * Decrease volume by given percentage
     */
    public String decreaseVolume(int amount) {
        try {
            int newVol = Math.max(0, currentVolume - amount);
            setVolumeInternal(newVol);
            currentVolume = newVol;
            NovaLogger.log("SYS", "Volume decreased to " + newVol + "%");
            return "🔉 Volume decreased to " + newVol + "%";
        } catch (Exception e) {
            return "❌ Could not change volume: " + e.getMessage();
        }
    }

    /**
     * Set volume to specific level (0-100)
     */
    public String setVolume(int level) {
        try {
            int clampedLevel = Math.max(0, Math.min(100, level));
            setVolumeInternal(clampedLevel);
            currentVolume = clampedLevel;
            NovaLogger.log("SYS", "Volume set to " + clampedLevel + "%");
            return "🔊 Volume set to " + clampedLevel + "%";
        } catch (Exception e) {
            return "❌ Could not set volume: " + e.getMessage();
        }
    }

    /**
     * Mute system volume
     */
    public String muteVolume() {
        try {
            runPowerShell("$obj = New-Object -ComObject WScript.Shell; $obj.SendKeys([char]173)");
            NovaLogger.log("SYS", "Volume muted");
            return "🔇 Volume muted!";
        } catch (Exception e) {
            return "❌ Could not mute: " + e.getMessage();
        }
    }

    /**
     * Unmute system volume
     */
    public String unmuteVolume() {
        try {
            runPowerShell("$obj = New-Object -ComObject WScript.Shell; $obj.SendKeys([char]173)");
            NovaLogger.log("SYS", "Volume unmuted");
            return "🔊 Volume unmuted!";
        } catch (Exception e) {
            return "❌ Could not unmute: " + e.getMessage();
        }
    }

    // ─── PRIVATE ─────────────────────────────────────────────────────────────

    /**
     * Set volume using PowerShell audio COM object
     * Maps 0-100 percentage to 0-65535 range
     */
    private void setVolumeInternal(int percent) throws Exception {
        // Method 1: Using Windows Audio API via PowerShell
        String script = String.format(
            "[Audio]::Volume = %.2f; " +
            "function Set-Volume { param($v); " +
            "$obj = new-object -com wscript.shell; " +
            "1..50 | %% { $obj.SendKeys([char]174) }; " +  // Mute all the way
            "1..([math]::Round($v/2)) | %% { $obj.SendKeys([char]175) }; }; " +
            "Set-Volume -v %d;",
            percent / 100.0, percent
        );

        // Simpler approach using nircmd-style PowerShell
        String simpleScript = String.format(
            "Add-Type -TypeDefinition @\"\n" +
            "using System.Runtime.InteropServices;\n" +
            "public class Audio {\n" +
            "    [DllImport(\"winmm.dll\")] public static extern int waveOutSetVolume(IntPtr hwo, uint dwVolume);\n" +
            "}\n" +
            "\"@ -Language CSharp;\n" +
            "# Volume level 0-%d out of 65535\n" +
            "[Audio]::waveOutSetVolume([IntPtr]::Zero, 0x%04x%04x);",
            100,
            (int)(percent / 100.0 * 65535),
            (int)(percent / 100.0 * 65535)
        );

        runPowerShell(simpleScript);
    }

    private void runPowerShell(String script) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
            "powershell", "-NonInteractive", "-Command", script
        );
        pb.redirectErrorStream(true);
        Process p = pb.start();
        p.waitFor();
    }
}
