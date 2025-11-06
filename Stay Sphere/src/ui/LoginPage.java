package ui;

import db.DatabaseConnection;
import security.AuditLogger;
import services.UserService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class LoginPage extends JFrame {

    private JTextField emailField;
    private JPasswordField passField;
    private JComboBox<String> roleBox;

    public LoginPage() {
        setTitle("StaySphere - Secure Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // ===== Background Panel with Gradient =====
        JPanel bg = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 25, 70),
                        0, getHeight(), new Color(0, 100, 200));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bg.setLayout(new GridBagLayout());

        // ===== Card Panel =====
        JPanel card = new RoundedPanel(30, new Color(255, 255, 255, 30));
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(500, 450));
        card.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(12, 12, 12, 12);
        c.fill = GridBagConstraints.HORIZONTAL;

        // ===== Title =====
        JLabel title = new JLabel("StaySphere", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 52));
        title.setForeground(new Color(0, 220, 255));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        card.add(title, c);

        // ===== Email =====
        c.gridwidth = 1; c.anchor = GridBagConstraints.WEST; c.gridy = 1; c.gridx = 0;
        JLabel emailLbl = new JLabel("Email:");
        emailLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        emailLbl.setForeground(Color.WHITE);
        card.add(emailLbl, c);

        c.gridx = 1;
        emailField = new JTextField();
        styleTextField(emailField);
        card.add(emailField, c);

        // ===== Password =====
        c.gridy = 2; c.gridx = 0;
        JLabel passLbl = new JLabel("Password:");
        passLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        passLbl.setForeground(Color.WHITE);
        card.add(passLbl, c);

        c.gridx = 1;
        passField = new JPasswordField();
        styleTextField(passField);
        passField.setEchoChar('•');
        card.add(passField, c);

        // ===== Show / Forgot Password =====
        JPanel smallPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        smallPanel.setOpaque(false);

        JCheckBox showPass = new JCheckBox("Show Password");
        showPass.setForeground(Color.WHITE);
        showPass.setOpaque(false);
        showPass.addActionListener(e -> passField.setEchoChar(showPass.isSelected() ? (char) 0 : '•'));
        smallPanel.add(showPass);

        JButton forgotBtn = new JButton("Forgot Password?");
        styleLinkButton(forgotBtn);
        forgotBtn.addActionListener(e -> new ForgotPasswordDialog(this));
        smallPanel.add(forgotBtn);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        card.add(smallPanel, c);

        // ===== Role Selection =====
        c.gridwidth = 1; c.gridy = 4; c.gridx = 0;
        JLabel roleLbl = new JLabel("Role:");
        roleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        roleLbl.setForeground(Color.WHITE);
        card.add(roleLbl, c);

        c.gridx = 1;
        roleBox = new JComboBox<>(new String[]{"Customer", "Staff", "Admin"});
        styleCombo(roleBox);
        card.add(roleBox, c);

        // ===== Buttons =====
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        btnPanel.setOpaque(false);
        JButton loginBtn = createStyledButton("Login", new Color(0, 200, 255), Color.BLACK);
        JButton registerBtn = createStyledButton("Register (Customer)", new Color(0, 150, 255), Color.WHITE);
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        c.gridx = 0; c.gridy = 5; c.gridwidth = 2;
        card.add(btnPanel, c);

        bg.add(card);
        setContentPane(bg);

        // ===== Listeners =====
        loginBtn.addActionListener(e -> authenticate());
        registerBtn.addActionListener(e -> new RegisterPage());

        setVisible(true);
    }

    // ===== Styling Helpers =====
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 200, 255), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        field.setBackground(new Color(255, 255, 255, 240));
        field.setForeground(Color.BLACK);
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        combo.setBackground(Color.WHITE);
        combo.setForeground(Color.BLACK);
    }

    private void styleLinkButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(new Color(180, 210, 255));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    // ===== Authentication =====
    private void authenticate() {
        String email = emailField.getText().trim();
        String pass = new String(passField.getPassword()).trim();
        String role = roleBox.getSelectedItem() != null ? roleBox.getSelectedItem().toString().toLowerCase() : "";

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password.");
            return;
        }

        try {
            UserService us = new UserService();
            if (!us.userExists(email, role)) {
                JOptionPane.showMessageDialog(this, "User not found.");
                return;
            }
            if (!us.verifyPassword(email, pass)) {
                JOptionPane.showMessageDialog(this, "Incorrect password.");
                return;
            }

            // ===== OTP verification =====
            String otp = String.valueOf(100000 + new Random().nextInt(900000));
            System.out.println("OTP for " + email + ": " + otp); // For testing
            OTPDialog otpDlg = new OTPDialog(this, otp);
            otpDlg.setVisible(true);
            if (!otpDlg.isVerified()) return;

            new OTPSuccessDialog(this);

            AuditLogger.log(email, "Logged in as " + role);

            switch (role) {
                case "customer" -> new CustomerDashboard(email);
                case "staff" -> new StaffDashboard(email);
                case "admin" -> new AdminDashboard(email);
            }
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage());
        }
    }

    // ===== OTP Dialog =====
    static class OTPDialog extends JDialog {
        private boolean verified = false;
        private int timeLeft = 60;
        private final JLabel timerLabel = new JLabel("01:00", JLabel.CENTER);
        private Timer timer;

        OTPDialog(JFrame parent, String otp) {
            super(parent, "OTP Verification", true);
            setSize(400, 280);
            setLocationRelativeTo(parent);
            setUndecorated(true);
            setLayout(new GridBagLayout());

            JPanel bg = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    GradientPaint gp = new GradientPaint(0, 0, new Color(0, 25, 70),
                            0, getHeight(), new Color(0, 100, 200));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            };
            bg.setLayout(new GridBagLayout());
            add(bg);

            JPanel card = new RoundedPanel(25, new Color(255, 255, 255, 30));
            card.setLayout(new GridBagLayout());
            card.setPreferredSize(new Dimension(350, 220));
            card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(10, 10, 10, 10);
            c.fill = GridBagConstraints.HORIZONTAL;

            JLabel title = new JLabel("🔒 OTP Verification", JLabel.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 22));
            title.setForeground(new Color(0, 220, 255));
            c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
            card.add(title, c);

            JLabel info = new JLabel("Enter the 6-digit OTP", JLabel.CENTER);
            info.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            info.setForeground(new Color(180, 210, 255));
            c.gridy = 1;
            card.add(info, c);

            JTextField otpField = new JTextField();
            otpField.setFont(new Font("Segoe UI", Font.BOLD, 28));
            otpField.setHorizontalAlignment(JTextField.CENTER);
            otpField.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 255), 2));
            otpField.setBackground(new Color(255, 255, 255, 240));
            otpField.setForeground(Color.BLACK);
            c.gridy = 2;
            card.add(otpField, c);

            timerLabel.setFont(new Font("Consolas", Font.BOLD, 18));
            timerLabel.setForeground(new Color(255, 220, 100));
            timerLabel.setHorizontalAlignment(JLabel.CENTER);
            c.gridy = 3;
            card.add(timerLabel, c);

            JButton verifyBtn = createStyledButton("✅ Verify", new Color(0, 200, 255), Color.BLACK);
            JButton cancelBtn = createStyledButton("✖ Cancel", new Color(220, 60, 60), Color.WHITE);
            JPanel btnPanel = new JPanel(new FlowLayout());
            btnPanel.setOpaque(false);
            btnPanel.add(verifyBtn);
            btnPanel.add(cancelBtn);
            c.gridy = 4;
            card.add(btnPanel, c);

            bg.add(card);

            // ===== Timer logic =====
            timer = new Timer(1000, e -> {
                if (timeLeft <= 0) {
                    ((Timer) e.getSource()).stop();
                    JOptionPane.showMessageDialog(this, "OTP expired. Please try again.");
                    dispose();
                } else {
                    timeLeft--;
                    int min = timeLeft / 60;
                    int sec = timeLeft % 60;
                    timerLabel.setText(String.format("%02d:%02d", min, sec));
                    timerLabel.setForeground(timeLeft < 10 ? Color.RED : new Color(255, 220, 100));
                }
            });
            timer.start();

            verifyBtn.addActionListener(e -> {
                if (otpField.getText().trim().equals(otp)) {
                    verified = true;
                    timer.stop(); // stop timer on success
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Incorrect OTP. Please try again.");
                }
            });

            cancelBtn.addActionListener(e -> {
                timer.stop();
                dispose();
            });
        }

        private JButton createStyledButton(String text, Color bg, Color fg) {
            JButton btn = new JButton(text);
            btn.setBackground(bg);
            btn.setForeground(fg);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
                public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
            });
            return btn;
        }

        public boolean isVerified() { return verified; }
    }

    // ===== OTP Success Dialog =====
    static class OTPSuccessDialog extends JDialog {
        OTPSuccessDialog(JFrame parent) {
            super(parent, "OTP Verified", true);
            setSize(400, 220);
            setLocationRelativeTo(parent);
            setUndecorated(true);
            setLayout(new GridBagLayout());

            JPanel bg = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    GradientPaint gp = new GradientPaint(0, 0, new Color(0, 100, 0),
                            0, getHeight(), new Color(0, 200, 0));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            };
            bg.setLayout(new GridBagLayout());
            add(bg);

            JPanel card = new RoundedPanel(25, new Color(255, 255, 255, 20));
            card.setLayout(new GridBagLayout());
            card.setPreferredSize(new Dimension(350, 180));
            card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(10, 10, 10, 10);
            c.fill = GridBagConstraints.HORIZONTAL;

            JLabel icon = new JLabel("✅", JLabel.CENTER);
            icon.setFont(new Font("Segoe UI", Font.PLAIN, 50));
            c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
            card.add(icon, c);

            JLabel message = new JLabel("OTP VERIFIED SUCCESSFULLY!", JLabel.CENTER);
            message.setFont(new Font("Segoe UI", Font.BOLD, 18));
            message.setForeground(Color.WHITE);
            c.gridy = 1;
            card.add(message, c);

            JButton okBtn = new JButton("OK");
            okBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            okBtn.setBackground(new Color(0, 150, 0));
            okBtn.setForeground(Color.WHITE);
            okBtn.setFocusPainted(false);
            okBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
            okBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            okBtn.addActionListener(e -> dispose());
            okBtn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { okBtn.setBackground(new Color(0, 180, 0)); }
                public void mouseExited(MouseEvent e) { okBtn.setBackground(new Color(0, 150, 0)); }
            });

            JPanel btnPanel = new JPanel(new FlowLayout());
            btnPanel.setOpaque(false);
            btnPanel.add(okBtn);

            c.gridy = 2;
            card.add(btnPanel, c);
            bg.add(card);

            setVisible(true);
        }
    }

    // ===== Rounded Panel =====
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
