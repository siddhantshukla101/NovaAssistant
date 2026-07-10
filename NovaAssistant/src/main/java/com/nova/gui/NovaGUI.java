package com.nova.gui;

import com.nova.command.CommandProcessor;
import com.nova.logging.NovaLogger;
import com.nova.utils.ConfigManager;
import com.nova.voice.TextToSpeech;
import com.nova.voice.VoiceInput;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Nova Assistant GUI - Modern Dark Theme
 * Built with Java Swing
 */
public class NovaGUI extends JFrame {

    // Color Palette - Deep Space Dark Theme
    private static final Color BG_PRIMARY    = new Color(10, 12, 20);
    private static final Color BG_SECONDARY  = new Color(16, 20, 35);
    private static final Color BG_CARD       = new Color(22, 28, 48);
    private static final Color ACCENT_BLUE   = new Color(0, 150, 255);
    private static final Color ACCENT_CYAN   = new Color(0, 220, 255);
    private static final Color ACCENT_PURPLE = new Color(120, 80, 255);
    private static final Color TEXT_PRIMARY  = new Color(220, 230, 255);
    private static final Color TEXT_SECONDARY= new Color(120, 140, 180);
    private static final Color SUCCESS_GREEN = new Color(0, 200, 120);
    private static final Color WARNING_AMBER = new Color(255, 180, 0);
    private static final Color ERROR_RED     = new Color(255, 70, 70);
    private static final Color BORDER_COLOR  = new Color(40, 55, 90);

    // Components
    private JTextPane commandArea;
    private JTextPane responseArea;
    private AnimatedMicButton micButton;
    private StatusPanel statusPanel;
    private JTextField textInputField;
    private JLabel clockLabel;
    private JPanel waveformPanel;

    // Modules
    private VoiceInput voiceInput;
    private CommandProcessor commandProcessor;
    private TextToSpeech tts;

    // State
    private boolean isListening = false;
    private boolean isDarkTheme = true;
    private Timer clockTimer;

    public NovaGUI() {
        super("Nova — AI Assistant");
        initModules();
        initUI();
        startClock();
        showWelcome();
    }

    private void initModules() {
        commandProcessor = new CommandProcessor(this);
        tts = new TextToSpeech();
        voiceInput = new VoiceInput(this, commandProcessor);
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(960, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setBackground(BG_PRIMARY);

        // Custom title bar close handling
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });

        // Main layout
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BG_PRIMARY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // ─── HEADER ──────────────────────────────────────────────────────────────

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 18, 35),
                        getWidth(), 0, new Color(20, 15, 40));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                // Bottom border line
                g2d.setColor(BORDER_COLOR);
                g2d.setStroke(new BasicStroke(1f));
                g2d.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 70));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        // Left: Logo + Name
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        // Nova orb icon
        JLabel orbLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Outer glow
                g2d.setColor(new Color(0, 150, 255, 40));
                g2d.fillOval(2, 2, 36, 36);
                // Main orb
                RadialGradientPaint rg = new RadialGradientPaint(
                    new Point2D.Float(20, 18), 16,
                    new float[]{0f, 0.6f, 1f},
                    new Color[]{new Color(100, 200, 255), new Color(0, 120, 255), new Color(60, 0, 180)}
                );
                g2d.setPaint(rg);
                g2d.fillOval(4, 4, 32, 32);
                // Highlight
                g2d.setColor(new Color(255, 255, 255, 80));
                g2d.fillOval(10, 8, 10, 6);
            }
        };
        orbLabel.setPreferredSize(new Dimension(40, 40));

        JPanel namePanel = new JPanel(new GridLayout(2, 1, 0, 0));
        namePanel.setOpaque(false);

        JLabel nameLabel = new JLabel("NOVA");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("AI Voice Assistant");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(TEXT_SECONDARY);

        namePanel.add(nameLabel);
        namePanel.add(subtitleLabel);

        leftPanel.add(orbLabel);
        leftPanel.add(namePanel);

        // Right: Clock + Theme toggle
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        clockLabel = new JLabel("00:00:00");
        clockLabel.setFont(new Font("Consolas", Font.PLAIN, 14));
        clockLabel.setForeground(TEXT_SECONDARY);

        JButton themeBtn = createIconButton("◐", "Toggle Theme");
        themeBtn.addActionListener(e -> toggleTheme());

        JButton settingsBtn = createIconButton("⚙", "Settings");
        settingsBtn.addActionListener(e -> showSettings());

        rightPanel.add(clockLabel);
        rightPanel.add(themeBtn);
        rightPanel.add(settingsBtn);

        header.add(leftPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    // ─── CENTER ───────────────────────────────────────────────────────────────

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BG_PRIMARY);
        center.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 10, 0);

        // Status panel
        statusPanel = new StatusPanel();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1; gbc.weighty = 0;
        gbc.gridwidth = 2;
        center.add(statusPanel, gbc);

        // Waveform panel
        waveformPanel = createWaveformPanel();
        gbc.gridy = 1;
        gbc.weighty = 0;
        gbc.ipady = 45;
        center.add(waveformPanel, gbc);
        gbc.ipady = 0;

        // Two columns: command + response
        gbc.gridy = 2;
        gbc.weighty = 1;
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.weightx = 0.45;
        gbc.insets = new Insets(0, 0, 10, 8);
        center.add(createCommandPanel(), gbc);

        gbc.gridx = 1; gbc.weightx = 0.55;
        gbc.insets = new Insets(0, 8, 10, 0);
        center.add(createResponsePanel(), gbc);

        return center;
    }

    private JPanel createWaveformPanel() {
        JPanel panel = new JPanel() {
            private float[] bars = new float[40];
            private Timer animTimer;
            private boolean animating = false;

            {
                setBackground(BG_CARD);
                setBorder(new CompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(8, 15, 8, 15)
                ));
                animTimer = new Timer();
                animTimer.scheduleAtFixedRate(new TimerTask() {
                    @Override
                    public void run() {
                        if (animating) {
                            for (int i = 0; i < bars.length; i++) {
                                bars[i] = (float)(Math.random() * 0.8 + 0.05);
                            }
                            repaint();
                        }
                    }
                }, 0, 80);
            }

            public void setAnimating(boolean a) { this.animating = a; if (!a) { java.util.Arrays.fill(bars, 0.15f); repaint(); } }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth() - 30;
                int h = getHeight() - 16;
                int barW = Math.max(2, w / bars.length - 2);
                int gap = (w - barW * bars.length) / (bars.length + 1);

                for (int i = 0; i < bars.length; i++) {
                    int barH = (int)(h * bars[i]);
                    int x = gap + i * (barW + gap);
                    int y = (h - barH) / 2 + 8;

                    float t = (float) i / bars.length;
                    Color c = interpolateColor(ACCENT_BLUE, ACCENT_PURPLE, t);
                    Color cAlpha = new Color(c.getRed(), c.getGreen(), c.getBlue(), animating ? 200 : 80);
                    g2d.setColor(cAlpha);
                    g2d.fillRoundRect(x + 15, y, barW, barH, barW, barW);
                }
            }
        };
        panel.setName("waveform");
        return panel;
    }

    private JPanel createCommandPanel() {
        JPanel panel = createCardPanel("🎤  YOU SAID");

        commandArea = new JTextPane();
        commandArea.setBackground(new Color(14, 18, 32));
        commandArea.setForeground(ACCENT_CYAN);
        commandArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        commandArea.setEditable(false);
        commandArea.setCaretColor(ACCENT_CYAN);
        commandArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        StyledDocument doc = commandArea.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_LEFT);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);

        JScrollPane scroll = new JScrollPane(commandArea);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scroll.setBackground(new Color(14, 18, 32));
        scroll.getViewport().setBackground(new Color(14, 18, 32));
        scroll.getVerticalScrollBar().setBackground(BG_CARD);

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createResponsePanel() {
        JPanel panel = createCardPanel("🤖  NOVA SAYS");

        responseArea = new JTextPane();
        responseArea.setBackground(new Color(12, 16, 28));
        responseArea.setForeground(new Color(180, 230, 180));
        responseArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        responseArea.setEditable(false);
        responseArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(responseArea);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scroll.setBackground(new Color(12, 16, 28));
        scroll.getViewport().setBackground(new Color(12, 16, 28));
        scroll.getVerticalScrollBar().setBackground(BG_CARD);

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(BG_CARD);
        panel.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(TEXT_SECONDARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        panel.add(titleLabel, BorderLayout.NORTH);
        return panel;
    }

    // ─── BOTTOM ───────────────────────────────────────────────────────────────

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(15, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(BG_SECONDARY);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.setColor(BORDER_COLOR);
                g2d.drawLine(0, 0, getWidth(), 0);
            }
        };
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 20, 15, 20));

        // Left: Text input
        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setOpaque(false);

        textInputField = new JTextField();
        textInputField.setBackground(BG_CARD);
        textInputField.setForeground(TEXT_PRIMARY);
        textInputField.setCaretColor(ACCENT_CYAN);
        textInputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textInputField.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        textInputField.putClientProperty("JTextField.placeholderText", "Type a command or ask Nova anything...");

        textInputField.addActionListener(e -> handleTextCommand());

        JButton sendBtn = new JButton("SEND") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PURPLE);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        sendBtn.setPreferredSize(new Dimension(80, 38));
        sendBtn.setBorderPainted(false);
        sendBtn.setContentAreaFilled(false);
        sendBtn.setFocusPainted(false);
        sendBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendBtn.addActionListener(e -> handleTextCommand());

        inputPanel.add(textInputField, BorderLayout.CENTER);
        inputPanel.add(sendBtn, BorderLayout.EAST);

        // Center: Mic button
        micButton = new AnimatedMicButton();
        micButton.addActionListener(e -> toggleListening());

        // Right: Quick action buttons
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        quickPanel.setOpaque(false);

        String[][] quickCmds = {
            {"🕐", "What time is it?"},
            {"📁", "Open File Explorer"},
            {"🌐", "Open Chrome"},
            {"🔊", "Increase volume"},
            {"📅", "What is today's date?"}
        };

        for (String[] cmd : quickCmds) {
            JButton btn = createQuickButton(cmd[0], cmd[1]);
            quickPanel.add(btn);
        }

        bottom.add(inputPanel, BorderLayout.CENTER);
        bottom.add(micButton, BorderLayout.WEST);
        bottom.add(quickPanel, BorderLayout.EAST);

        return bottom;
    }

    // ─── COMPONENTS ──────────────────────────────────────────────────────────

    private JButton createIconButton(String icon, String tooltip) {
        JButton btn = new JButton(icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2d.setColor(new Color(255, 255, 255, 20));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                }
                g2d.setFont(getFont());
                g2d.setColor(TEXT_SECONDARY);
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setPreferredSize(new Dimension(32, 32));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setToolTipText(tooltip);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createQuickButton(String icon, String command) {
        JButton btn = new JButton(icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover()
                    ? new Color(ACCENT_BLUE.getRed(), ACCENT_BLUE.getGreen(), ACCENT_BLUE.getBlue(), 50)
                    : new Color(255, 255, 255, 8);
                g2d.setColor(bg);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2d.setColor(BORDER_COLOR);
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2d.setColor(TEXT_PRIMARY);
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        btn.setPreferredSize(new Dimension(38, 38));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setToolTipText(command);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> processCommand(command));
        return btn;
    }

    // ─── ACTIONS ─────────────────────────────────────────────────────────────

    public void toggleListening() {
        if (!isListening) {
            startListening();
        } else {
            stopListening();
        }
    }

    public void startListening() {
        isListening = true;
        micButton.setListening(true);
        statusPanel.setStatus(StatusPanel.Status.LISTENING);
        setWaveformActive(true);
        displayCommand("Listening...");
        NovaLogger.log("INFO", "Voice input started");
        voiceInput.startListening();
    }

    public void stopListening() {
        isListening = false;
        micButton.setListening(false);
        statusPanel.setStatus(StatusPanel.Status.IDLE);
        setWaveformActive(false);
        voiceInput.stopListening();
        NovaLogger.log("INFO", "Voice input stopped");
    }

    private void handleTextCommand() {
        String text = textInputField.getText().trim();
        if (!text.isEmpty()) {
            textInputField.setText("");
            processCommand(text);
        }
    }

    public void processCommand(String command) {
        displayCommand(command);
        statusPanel.setStatus(StatusPanel.Status.PROCESSING);
        setWaveformActive(false);

        // Process on background thread
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                return commandProcessor.process(command);
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    displayResponse(response);
                    statusPanel.setStatus(StatusPanel.Status.IDLE);
                    // Speak response in background
                    new Thread(() -> tts.speak(response)).start();
                } catch (Exception e) {
                    displayResponse("Error processing command: " + e.getMessage());
                    statusPanel.setStatus(StatusPanel.Status.IDLE);
                }
            }
        };
        worker.execute();
    }

    public void displayCommand(String text) {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = commandArea.getStyledDocument();
                doc.remove(0, doc.getLength());
                SimpleAttributeSet attrs = new SimpleAttributeSet();
                StyleConstants.setForeground(attrs, ACCENT_CYAN);
                StyleConstants.setFontSize(attrs, 14);
                StyleConstants.setFontFamily(attrs, "Segoe UI");
                doc.insertString(0, text, attrs);
            } catch (BadLocationException ignored) {}
        });
    }

    public void displayResponse(String text) {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = responseArea.getStyledDocument();
                doc.remove(0, doc.getLength());
                SimpleAttributeSet attrs = new SimpleAttributeSet();
                StyleConstants.setForeground(attrs, new Color(180, 230, 180));
                StyleConstants.setFontSize(attrs, 14);
                StyleConstants.setFontFamily(attrs, "Segoe UI");
                doc.insertString(0, text, attrs);
            } catch (BadLocationException ignored) {}
        });
    }

    private void setWaveformActive(boolean active) {
        if (waveformPanel instanceof JPanel) {
            // Trigger animation through custom property
            waveformPanel.putClientProperty("animating", active);
            // Hack to call setAnimating via reflection workaround — invoke repaint
            waveformPanel.repaint();
        }
    }

    private void startClock() {
        clockTimer = new Timer(true);
        clockTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                SwingUtilities.invokeLater(() -> clockLabel.setText(time));
            }
        }, 0, 1000);
    }

    private void showWelcome() {
        SwingUtilities.invokeLater(() -> {
            displayResponse("Hello! I'm Nova, your AI assistant.\n\nYou can:\n• Click the mic button to speak\n• Type a command below\n• Click quick action buttons\n\nTry: \"What time is it?\" or \"Open Chrome\"");
            statusPanel.setStatus(StatusPanel.Status.IDLE);
        });
        new Thread(() -> tts.speak("Hello! I'm Nova, your AI assistant. I'm ready to help you.")).start();
    }

    private void toggleTheme() {
        isDarkTheme = !isDarkTheme;
        // Theme switching logic can be expanded
        displayResponse("Theme toggle: Dark/Light mode switching is in development.");
    }

    private void showSettings() {
        SettingsDialog dialog = new SettingsDialog(this);
        dialog.setVisible(true);
    }

    private void handleExit() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to exit Nova?",
            "Exit Nova",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (clockTimer != null) clockTimer.cancel();
            if (voiceInput != null) voiceInput.stopListening();
            tts.speak("Goodbye! Have a great day!");
            try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
            System.exit(0);
        }
    }

    // ─── UTILITY ─────────────────────────────────────────────────────────────

    private Color interpolateColor(Color c1, Color c2, float t) {
        int r = (int)(c1.getRed()   + t * (c2.getRed()   - c1.getRed()));
        int g = (int)(c1.getGreen() + t * (c2.getGreen() - c1.getGreen()));
        int b = (int)(c1.getBlue()  + t * (c2.getBlue()  - c1.getBlue()));
        return new Color(Math.min(255, r), Math.min(255, g), Math.min(255, b));
    }
}
