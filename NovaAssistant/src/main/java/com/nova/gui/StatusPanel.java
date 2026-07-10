package com.nova.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Status indicator panel showing current Nova state
 */
public class StatusPanel extends JPanel {

    public enum Status {
        IDLE("IDLE", new Color(80, 100, 140), "●"),
        LISTENING("LISTENING", new Color(0, 200, 120), "◉"),
        PROCESSING("PROCESSING", new Color(255, 180, 0), "◈"),
        SPEAKING("SPEAKING", new Color(0, 150, 255), "◎"),
        ERROR("ERROR", new Color(255, 70, 70), "✕");

        final String label;
        final Color color;
        final String icon;

        Status(String label, Color color, String icon) {
            this.label = label;
            this.color = color;
            this.icon = icon;
        }
    }

    private Status currentStatus = Status.IDLE;
    private float dotAlpha = 1.0f;
    private boolean dotIncreasing = false;
    private Timer blinkTimer;

    public StatusPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(0, 36));
        setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        startBlinkTimer();
    }

    public void setStatus(Status status) {
        this.currentStatus = status;
        dotAlpha = 1.0f;
        SwingUtilities.invokeLater(this::repaint);
    }

    private void startBlinkTimer() {
        blinkTimer = new Timer(true);
        blinkTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (currentStatus == Status.LISTENING || currentStatus == Status.PROCESSING) {
                    if (dotIncreasing) {
                        dotAlpha += 0.06f;
                        if (dotAlpha >= 1.0f) { dotAlpha = 1.0f; dotIncreasing = false; }
                    } else {
                        dotAlpha -= 0.06f;
                        if (dotAlpha <= 0.3f) { dotAlpha = 0.3f; dotIncreasing = true; }
                    }
                    SwingUtilities.invokeLater(() -> repaint());
                }
            }
        }, 0, 50);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int h = getHeight();
        int y = h / 2;

        // Background pill
        Color pillBg = new Color(
            currentStatus.color.getRed(),
            currentStatus.color.getGreen(),
            currentStatus.color.getBlue(), 20
        );
        g2d.setColor(pillBg);
        g2d.fillRoundRect(0, 4, 180, h - 8, 12, 12);

        // Border
        Color pillBorder = new Color(
            currentStatus.color.getRed(),
            currentStatus.color.getGreen(),
            currentStatus.color.getBlue(), 60
        );
        g2d.setColor(pillBorder);
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawRoundRect(0, 4, 180, h - 8, 12, 12);

        // Dot
        Color dotColor = new Color(
            currentStatus.color.getRed(),
            currentStatus.color.getGreen(),
            currentStatus.color.getBlue(),
            (int)(dotAlpha * 255)
        );
        g2d.setColor(dotColor);
        g2d.fillOval(12, y - 5, 10, 10);

        // Label
        g2d.setColor(currentStatus.color);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2d.drawString("NOVA  —  " + currentStatus.label, 28, y + 5);

        // Right side: hint text
        g2d.setColor(new Color(80, 100, 140));
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        String hint = switch (currentStatus) {
            case IDLE -> "Say 'Hey Nova' or click mic";
            case LISTENING -> "Speak your command...";
            case PROCESSING -> "Thinking...";
            case SPEAKING -> "Nova is responding...";
            case ERROR -> "Something went wrong";
        };
        g2d.drawString(hint, 200, y + 4);

        g2d.dispose();
    }
}
