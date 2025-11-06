package ui;

import db.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;

public class ServiceBookingForm extends JFrame {
    private int userId;
    private final HashMap<String, Double> servicePrices = new HashMap<>() {{
        put("Room Cleaning", 500.0);
        put("Breakfast", 300.0);
        put("Spa", 1200.0);
        put("Laundry", 400.0);
        put("Extra Bed", 800.0);
        put("Gym Access", 200.0);
        put("Pool Access", 250.0);
    }};

    public ServiceBookingForm(String email) {
        userId = getUserId(email);
        if (userId == -1) {
            JOptionPane.showMessageDialog(this, "❌ User not found for email: " + email);
            dispose();
            return;
        }

        setTitle("StaySphere - Book Services");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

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
        add(bg);

        // ===== Card Panel =====
        RoundedPanel card = new RoundedPanel(25, new Color(255, 255, 255, 30));
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(400, 350));
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(12, 12, 12, 12);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;

        // ===== Title =====
        JLabel title = new JLabel("Book a Service", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(0, 220, 255));
        card.add(title, c);

        // ===== Service Selection =====
        c.gridy++;
        JLabel serviceLbl = new JLabel("Select Service:");
        serviceLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        serviceLbl.setForeground(Color.WHITE);
        c.gridwidth = 1;
        card.add(serviceLbl, c);

        c.gridx = 1;
        JComboBox<String> serviceBox = new JComboBox<>(servicePrices.keySet().toArray(new String[0]));
        styleCombo(serviceBox);
        card.add(serviceBox, c);

        // ===== Quantity =====
        c.gridx = 0; c.gridy++;
        JLabel qtyLbl = new JLabel("Quantity:");
        qtyLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        qtyLbl.setForeground(Color.WHITE);
        card.add(qtyLbl, c);

        c.gridx = 1;
        JTextField qtyField = new JTextField("1");
        styleTextField(qtyField);
        card.add(qtyField, c);

        // ===== Price Label =====
        c.gridx = 0; c.gridy++;
        c.gridwidth = 2;
        JLabel priceLabel = new JLabel("Price per unit: ₹" + servicePrices.get(serviceBox.getSelectedItem()), JLabel.CENTER);
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceLabel.setForeground(new Color(0, 220, 255));
        card.add(priceLabel, c);

        serviceBox.addActionListener(e ->
                priceLabel.setText("Price per unit: ₹" + servicePrices.get(serviceBox.getSelectedItem()))
        );

        // ===== Book Button =====
        c.gridy++;
        JButton bookBtn = createStyledButton("Book Service", new Color(0, 200, 255), Color.BLACK);
        bookBtn.addActionListener(e -> saveService(
                serviceBox.getSelectedItem().toString(),
                qtyField.getText(),
                servicePrices.get(serviceBox.getSelectedItem())
        ));
        card.add(bookBtn, c);

        bg.add(card);
        setVisible(true);
    }

    private int getUserId(String email) {
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM users WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void saveService(String service, String qtyText, double pricePerUnit) {
        try {
            int qty = Integer.parseInt(qtyText);
            if (qty <= 0) throw new NumberFormatException();

            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps1 = con.prepareStatement(
                        "SELECT booking_id FROM bookings WHERE user_id=? ORDER BY booking_id DESC LIMIT 1");
                ps1.setInt(1, userId);
                ResultSet rs = ps1.executeQuery();
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this, "⚠️ Please book a room first!");
                    return;
                }

                int bookingId = rs.getInt("booking_id");
                double totalPrice = qty * pricePerUnit;

                PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO service_bookings (booking_id, service_name, quantity, price, status) VALUES (?, ?, ?, ?, ?)");
                ps2.setInt(1, bookingId);
                ps2.setString(2, service);
                ps2.setInt(3, qty);
                ps2.setDouble(4, totalPrice);
                ps2.setString(5, "Pending");
                ps2.executeUpdate();

                JOptionPane.showMessageDialog(this, "✅ Service booked!\nTotal Price: ₹" + totalPrice);
                dispose();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid quantity!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error booking service: " + e.getMessage());
        }
    }

    // ===== Helpers for styling =====
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 200, 255), 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        field.setBackground(new Color(255, 255, 255, 230));
        field.setForeground(Color.BLACK);
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        combo.setBackground(Color.WHITE);
        combo.setForeground(Color.BLACK);
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(bg.brighter()); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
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
}
