package ui;

import javax.swing.*;
import java.awt.*;

public class FadePanel extends JPanel {
    private float alpha = 0f; // transparency

    public FadePanel() {
        setOpaque(false);
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public float getAlpha() {
        return alpha;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        // Example: gradient background with transparency
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setPaint(new GradientPaint(0, 0, new Color(0, 50, 140),
                getWidth(), getHeight(), new Color(5, 10, 40)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Draw centered text/logo
        g2.setFont(new Font("Segoe UI", Font.BOLD, 64));
        g2.setColor(new Color(0, 220, 255, (int)(alpha * 255)));
        String text = "StaySphere";
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = (getHeight() / 2) + (fm.getAscent() / 2);
        g2.drawString(text, x, y);

        g2.dispose();
    }
}
