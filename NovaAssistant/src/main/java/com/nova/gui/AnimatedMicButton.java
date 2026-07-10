package com.nova.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Animated microphone button with pulse effect when listening
 */
public class AnimatedMicButton extends JButton {

    private static final Color COLOR_IDLE       = new Color(40, 55, 90);
    private static final Color COLOR_LISTENING  = new Color(0, 150, 255);
    private static final Color COLOR_BORDER_IDLE= new Color(60, 80, 130);
    private static final Color PULSE_COLOR      = new Color(0, 150, 255, 60);

    private boolean listening = false;
    private float pulseRadius = 0f;
    private float pulseAlpha = 0.6f;
    private Timer pulseTimer;

    public AnimatedMicButton() {
        super();
        setPreferredSize(new Dimension(56, 56));
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Click to start/stop voice input");

        // Hover effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { repaint(); }
        });
    }

    public void setListening(boolean listening) {
        this.listening = listening;
        if (listening) {
            startPulse();
        } else {
            stopPulse();
        }
        repaint();
    }

    private void startPulse() {
        pulseTimer = new Timer(true);
        pulseTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                pulseRadius += 1.2f;
                pulseAlpha = Math.max(0f, 0.6f - pulseRadius / 40f);
                if (pulseRadius > 40f) {
                    pulseRadius = 0f;
                    pulseAlpha = 0.6f;
                }
                SwingUtilities.invokeLater(() -> repaint());
            }
        }, 0, 30);
    }

    private void stopPulse() {
        if (pulseTimer != null) {
            pulseTimer.cancel();
            pulseTimer = null;
        }
        pulseRadius = 0f;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        int cy = h / 2;
        int r = Math.min(w, h) / 2 - 4;

        // Pulse ring when listening
        if (listening && pulseRadius > 0) {
            float pr = r + pulseRadius;
            Color pc = new Color(
                COLOR_LISTENING.getRed(),
                COLOR_LISTENING.getGreen(),
                COLOR_LISTENING.getBlue(),
                (int)(pulseAlpha * 180)
            );
            g2d.setColor(pc);
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawOval((int)(cx - pr), (int)(cy - pr), (int)(pr * 2), (int)(pr * 2));
        }

        // Button background
        if (listening) {
            RadialGradientPaint rg = new RadialGradientPaint(
                new Point2D.Float(cx, cy - r * 0.2f), r,
                new float[]{0f, 1f},
                new Color[]{new Color(30, 120, 220), new Color(0, 60, 180)}
            );
            g2d.setPaint(rg);
        } else {
            boolean hover = getModel().isRollover();
            Color bg = hover ? new Color(50, 70, 110) : COLOR_IDLE;
            g2d.setColor(bg);
        }
        g2d.fillOval(cx - r, cy - r, r * 2, r * 2);

        // Border
        g2d.setColor(listening ? COLOR_LISTENING : COLOR_BORDER_IDLE);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(cx - r, cy - r, r * 2, r * 2);

        // Microphone icon
        drawMicIcon(g2d, cx, cy, listening);

        g2d.dispose();
    }

    private void drawMicIcon(Graphics2D g2d, int cx, int cy, boolean active) {
        Color iconColor = active ? Color.WHITE : new Color(160, 180, 220);
        g2d.setColor(iconColor);
        g2d.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Mic body (rounded rectangle)
        int mw = 10, mh = 14;
        int mx = cx - mw / 2, my = cy - mh / 2 - 3;
        g2d.fillRoundRect(mx, my, mw, mh, mw, mw);
        g2d.setColor(active ? new Color(0, 60, 180) : new Color(30, 40, 70));
        // Interior cutout to look like mic
        g2d.fillRoundRect(mx + 3, my + 3, mw - 6, mh - 6, 4, 4);
        g2d.setColor(iconColor);

        // Arc below mic
        int arcX = cx - 11, arcY = cy + 3;
        g2d.drawArc(arcX, arcY - 9, 22, 18, 0, -180);

        // Stand line
        g2d.drawLine(cx, arcY + 9, cx, arcY + 14);
        g2d.drawLine(cx - 6, arcY + 14, cx + 6, arcY + 14);
    }
}
