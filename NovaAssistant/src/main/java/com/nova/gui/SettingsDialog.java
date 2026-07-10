package com.nova.gui;

import com.nova.utils.ConfigManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Settings dialog for Nova configuration
 */
public class SettingsDialog extends JDialog {

    private static final Color BG      = new Color(16, 20, 35);
    private static final Color CARD    = new Color(22, 28, 48);
    private static final Color BORDER  = new Color(40, 55, 90);
    private static final Color TEXT    = new Color(200, 215, 255);
    private static final Color ACCENT  = new Color(0, 150, 255);

    private JTextField apiKeyField;
    private JTextField openaiKeyField;
    private JSlider volumeSlider;
    private JCheckBox wakeWordCheck;
    private JCheckBox ttsCheck;
    private JComboBox<String> voiceCombo;

    public SettingsDialog(JFrame parent) {
        super(parent, "Nova Settings", true);
        setSize(480, 520);
        setLocationRelativeTo(parent);
        setBackground(BG);
        setResizable(false);
        initUI();
        loadCurrentSettings();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel title = new JLabel("⚙  Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);

        // API Keys section
        content.add(createSection("API Configuration", new JComponent[]{
            createLabeledField("Google Speech API Key:", apiKeyField = createTextField()),
            createLabeledField("OpenAI API Key (optional):", openaiKeyField = createTextField())
        }));

        content.add(Box.createVerticalStrut(12));

        // TTS section
        ttsCheck = new JCheckBox("Enable Text-to-Speech");
        styleCheckBox(ttsCheck);
        voiceCombo = new JComboBox<>(new String[]{"Microsoft David", "Microsoft Zira", "System Default"});
        voiceCombo.setBackground(CARD);
        voiceCombo.setForeground(TEXT);
        voiceCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        content.add(createSection("Voice Output", new JComponent[]{
            ttsCheck,
            createLabeledField("Voice:", voiceCombo)
        }));

        content.add(Box.createVerticalStrut(12));

        // Wake word
        wakeWordCheck = new JCheckBox("Enable Wake Word Detection ('Hey Nova')");
        styleCheckBox(wakeWordCheck);

        content.add(createSection("Listening", new JComponent[]{wakeWordCheck}));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(BG);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton cancelBtn = createButton("Cancel", false);
        JButton saveBtn   = createButton("Save Settings", true);

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> saveSettings());

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);

        main.add(title, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private JPanel createSection(String title, JComponent[] components) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD);
        panel.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(ACCENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setBackground(CARD);
        for (JComponent c : components) {
            fieldsPanel.add(c);
            fieldsPanel.add(Box.createVerticalStrut(6));
        }

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(fieldsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createLabeledField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBackground(CARD);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(140, 160, 200));
        lbl.setPreferredSize(new Dimension(180, 28));

        panel.add(lbl, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setBackground(new Color(14, 18, 32));
        field.setForeground(TEXT);
        field.setCaretColor(ACCENT);
        field.setFont(new Font("Consolas", Font.PLAIN, 12));
        field.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    private void styleCheckBox(JCheckBox cb) {
        cb.setBackground(CARD);
        cb.setForeground(TEXT);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setFocusPainted(false);
    }

    private JButton createButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(130, 36));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (primary) {
            btn.setBackground(ACCENT);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(CARD);
            btn.setForeground(TEXT);
        }
        return btn;
    }

    private void loadCurrentSettings() {
        ConfigManager cfg = ConfigManager.getInstance();
        apiKeyField.setText(cfg.get("google.speech.api.key", ""));
        openaiKeyField.setText(cfg.get("openai.api.key", ""));
        ttsCheck.setSelected(Boolean.parseBoolean(cfg.get("tts.enabled", "true")));
        wakeWordCheck.setSelected(Boolean.parseBoolean(cfg.get("wake.word.enabled", "false")));
    }

    private void saveSettings() {
        ConfigManager cfg = ConfigManager.getInstance();
        cfg.set("google.speech.api.key", apiKeyField.getText());
        cfg.set("openai.api.key", openaiKeyField.getText());
        cfg.set("tts.enabled", String.valueOf(ttsCheck.isSelected()));
        cfg.set("wake.word.enabled", String.valueOf(wakeWordCheck.isSelected()));
        cfg.saveConfig();
        JOptionPane.showMessageDialog(this, "Settings saved successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
