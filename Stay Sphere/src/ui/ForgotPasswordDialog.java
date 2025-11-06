package ui;

import services.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ForgotPasswordDialog extends JDialog {

    public ForgotPasswordDialog(JFrame parent) {
        super(parent, "Forgot Password", true);
        setSize(500, 350);
        setLocationRelativeTo(parent);
        setUndecorated(true);

        // ===== Gradient Background Panel =====
        JPanel bg = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 120, 220),
                        0, h, new Color(0, 200, 255));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);
                g2.dispose();
            }
        };
        bg.setLayout(new GridBagLayout());
        bg.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(bg);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(12, 12, 12, 12);
        c.fill = GridBagConstraints.HORIZONTAL;

        // ===== Labels & Fields =====
        JLabel header = new JLabel("Reset Your Password", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        bg.add(header, c);

        JLabel emailLbl = new JLabel("Email:");
        emailLbl.setForeground(Color.WHITE);
        emailLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 1;
        bg.add(emailLbl, c);

        JTextField emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        emailField.setPreferredSize(new Dimension(250, 30)); // bigger field
        c.gridx = 1;
        c.gridy = 1;
        bg.add(emailField, c);

        JLabel newPassLbl = new JLabel("New Password:");
        newPassLbl.setForeground(Color.WHITE);
        newPassLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        c.gridx = 0;
        c.gridy = 2;
        bg.add(newPassLbl, c);

        JPasswordField newPassField = new JPasswordField();
        newPassField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        newPassField.setPreferredSize(new Dimension(250, 30)); // bigger field
        c.gridx = 1;
        c.gridy = 2;
        bg.add(newPassField, c);

        // ===== Buttons =====
        JButton resetBtn = new JButton("Reset Password");
        styleButton(resetBtn, new Color(0, 80, 200));
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        bg.add(resetBtn, c);

        JButton cancelBtn = new JButton("Cancel");
        styleButton(cancelBtn, new Color(200, 50, 50));
        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        bg.add(cancelBtn, c);

        // ===== Button Actions =====
        resetBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String newPass = new String(newPassField.getPassword()).trim();
            if (email.isEmpty() || newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }
            try {
                UserService us = new UserService();
                if (us.resetPassword(email, newPass)) {
                    JOptionPane.showMessageDialog(this, "✅ Password reset successfully!");
                    dispose();
                } else JOptionPane.showMessageDialog(this, "❌ Email not found!");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        cancelBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    // ===== Button Styling =====
    private void styleButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ForgotPasswordDialog(null));
    }
}
