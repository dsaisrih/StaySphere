package ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedButtonUI extends BasicButtonUI {
    private Color backgroundColor;

    public RoundedButtonUI(Color bgColor) {
        this.backgroundColor = bgColor;
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        AbstractButton b = (AbstractButton) c;
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = b.getWidth();
        int height = b.getHeight();

        // Button background
        g2.setColor(backgroundColor);
        g2.fill(new RoundRectangle2D.Double(0, 0, width, height, 20, 20));

        // Button text
        FontMetrics fm = g2.getFontMetrics();
        Rectangle r = new Rectangle(0,0,width,height);
        String text = b.getText();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        g2.setColor(b.getForeground());
        g2.drawString(text, (r.width - textWidth)/2, (r.height + textHeight)/2 - 3);

        g2.dispose();
    }
}
