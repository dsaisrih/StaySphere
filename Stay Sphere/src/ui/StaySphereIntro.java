package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class StaySphereIntro extends JFrame {

    private IntroPanel introPanel;
    private static boolean loginShown = false;

    public StaySphereIntro() {
        setUndecorated(true);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        introPanel = new IntroPanel();
        getContentPane().add(introPanel);

        setVisible(true);
        startFadeIn();
    }

    private void startFadeIn() {
        int delay = 15; // smoother steps
        int steps = 80; // ~1.2 seconds
        Timer timer = new Timer(delay, null);
        timer.addActionListener(new ActionListener() {
            int count = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                count++;
                float progress = Math.min(1f, (float) count / steps);
                introPanel.setAlpha(easeInOut(progress));
                introPanel.setScale(0.8f + 0.2f * progress); // scale logo/text
                introPanel.repaint();

                if (progress >= 1f) {
                    ((Timer) e.getSource()).stop();
                    new Timer(2000, ev -> startFadeOut()).start(); // hold 2s
                }
            }
        });
        timer.start();
    }

    private void startFadeOut() {
        int delay = 15;
        int steps = 80;
        Timer timer = new Timer(delay, null);
        timer.addActionListener(new ActionListener() {
            int count = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                count++;
                float progress = Math.min(1f, (float) count / steps);
                introPanel.setAlpha(1f - easeInOut(progress));
                introPanel.setScale(1f - 0.2f * progress);
                introPanel.repaint();

                if (progress >= 1f) {
                    ((Timer) e.getSource()).stop();
                    dispose();
                    if (!loginShown) {
                        loginShown = true;
                        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
                    }
                }
            }
        });
        timer.start();
    }

    // Smooth ease in-out function
    private float easeInOut(float t) {
        return (float) (-0.5 * (Math.cos(Math.PI * t) - 1));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StaySphereIntro::new);
    }

    // ===== Inner panel with gradient + scaling text/logo =====
    static class IntroPanel extends JPanel {
        private float alpha = 0f;
        private float scale = 0.8f;

        public void setAlpha(float alpha) { this.alpha = alpha; }
        public float getAlpha() { return alpha; }

        public void setScale(float scale) { this.scale = scale; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Gradient background
            Color c1 = new Color(0, 30, 80);
            Color c2 = new Color(0, 150, 255);
            GradientPaint gp = new GradientPaint(0, 0, c1, 0, getHeight(), c2);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Title text with scaling and alpha
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            String title = "StaySphere";
            Font font = new Font("Segoe UI", Font.BOLD, (int) (64 * scale));
            g2.setFont(font);

            // Glow effect
            g2.setColor(new Color(0, 220, 255));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(title)) / 2;
            int y = getHeight() / 2 + fm.getAscent() / 2;

            g2.drawString(title, x, y);
            g2.dispose();
        }
    }
}
