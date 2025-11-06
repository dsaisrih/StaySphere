package ui;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set system look & feel (optional)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Launch splash screen
        SwingUtilities.invokeLater(() -> new StaySphereIntro());
    }
}
