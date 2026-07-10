package com.nova;

import com.nova.gui.NovaGUI;
import com.nova.logging.NovaLogger;
import com.nova.utils.ConfigManager;

import javax.swing.*;

/**
 * Nova AI Assistant - Main Entry Point
 * A voice-controlled AI assistant for Windows
 */
public class Main {

    public static void main(String[] args) {
        // Initialize logger first
        NovaLogger.initialize();
        NovaLogger.log("INFO", "Nova Assistant starting up...");

        // Load configuration
        ConfigManager.getInstance().loadConfig();

        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            NovaLogger.log("WARN", "Could not set system look and feel: " + e.getMessage());
        }

        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                NovaGUI gui = new NovaGUI();
                gui.setVisible(true);
                NovaLogger.log("INFO", "Nova GUI launched successfully");
            } catch (Exception e) {
                NovaLogger.log("ERROR", "Failed to launch GUI: " + e.getMessage());
                JOptionPane.showMessageDialog(null,
                    "Failed to start Nova Assistant: " + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
