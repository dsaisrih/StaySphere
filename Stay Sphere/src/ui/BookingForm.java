package ui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;

public class BookingForm extends JFrame {
    private int userId;
    private JSpinner checkinSpinner, checkoutSpinner;
    private JTextField guestsField;
    private JComboBox<String> roomBox;
    private JButton submitBtn, cancelBtn;

    public BookingForm(String email) {
        userId = getUserId(email);
        if (userId == -1) {
            JOptionPane.showMessageDialog(this, "❌ User not found for email: " + email);
            dispose();
            return;
        }

        setTitle("StaySphere - Book Your Stay");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(600, 600); // Bigger frame
        setLocationRelativeTo(null);
        setResizable(false);

        // ===== Background Panel with Gradient =====
        JPanel mainPanel = new JPanel() {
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
        mainPanel.setLayout(new BorderLayout());
        add(mainPanel);

        // ===== Card Panel =====
        RoundedPanel card = new RoundedPanel(25, new Color(255, 255, 255, 30));
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(520, 500));
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;

        // ===== Title =====
        JLabel titleLabel = new JLabel("Book Your Stay", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 220, 255));
        card.add(titleLabel, c);

        // ===== Check-in Date =====
        c.gridy++;
        JLabel checkinLbl = new JLabel("Check-in Date:");
        checkinLbl.setForeground(Color.WHITE);
        checkinLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        card.add(checkinLbl, c);

        c.gridy++;
        checkinSpinner = createDateSpinner();
        card.add(checkinSpinner, c);

        // ===== Check-out Date =====
        c.gridy++;
        JLabel checkoutLbl = new JLabel("Check-out Date:");
        checkoutLbl.setForeground(Color.WHITE);
        checkoutLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        card.add(checkoutLbl, c);

        c.gridy++;
        checkoutSpinner = createDateSpinner();
        card.add(checkoutSpinner, c);

        // ===== Room Type =====
        c.gridy++;
        JLabel roomLbl = new JLabel("Room Type:");
        roomLbl.setForeground(Color.WHITE);
        roomLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        card.add(roomLbl, c);

        c.gridy++;
        roomBox = new JComboBox<>(new String[]{"Single", "Double", "Suite"});
        styleCombo(roomBox);
        card.add(roomBox, c);

        // ===== Guests =====
        c.gridy++;
        JLabel guestsLbl = new JLabel("Number of Guests:");
        guestsLbl.setForeground(Color.WHITE);
        guestsLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        card.add(guestsLbl, c);

        c.gridy++;
        guestsField = createField("1");
        card.add(guestsField, c);

        // ===== Buttons =====
        c.gridy++;
        submitBtn = createButton("Book", new Color(0, 200, 255));
        cancelBtn = createButton("Cancel", new Color(220, 60, 60));
        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setOpaque(false);
        btnPanel.add(submitBtn);
        btnPanel.add(cancelBtn);
        card.add(btnPanel, c);

        mainPanel.add(card, BorderLayout.CENTER);

        submitBtn.addActionListener(e -> saveBooking());
        cancelBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    private JSpinner createDateSpinner() {
        Calendar calendar = Calendar.getInstance();
        SpinnerDateModel model = new SpinnerDateModel(calendar.getTime(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        return spinner;
    }

    private JTextField createField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setForeground(Color.WHITE);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 200, 255), 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) field.setText("");
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) field.setText(placeholder);
            }
        });
        return field;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        combo.setBackground(Color.WHITE);
        combo.setForeground(Color.BLACK);
    }

    private int getUserId(String email) {
        int id = -1;
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM users WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))"
            );
            ps.setString(1, email.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) id = rs.getInt("id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return id;
    }

    private int assignRoomNumber(String roomType) {
        int start = switch (roomType) {
            case "Single" -> 101;
            case "Double" -> 201;
            case "Suite" -> 301;
            default -> 101;
        };
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT room_number FROM bookings WHERE room_type=? ORDER BY room_number ASC"
            );
            ps.setString(1, roomType);
            ResultSet rs = ps.executeQuery();
            int roomNum = start;
            while (rs.next()) {
                int booked = rs.getInt("room_number");
                if (booked == roomNum) roomNum++;
            }
            return roomNum;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return start;
    }

    private void saveBooking() {
        try {
            LocalDate in = LocalDate.parse(new java.text.SimpleDateFormat("yyyy-MM-dd")
                    .format(((JSpinner.DefaultEditor) checkinSpinner.getEditor()).getTextField().getText()));
            LocalDate out = LocalDate.parse(new java.text.SimpleDateFormat("yyyy-MM-dd")
                    .format(((JSpinner.DefaultEditor) checkoutSpinner.getEditor()).getTextField().getText()));

            int guests = Integer.parseInt(guestsField.getText().trim());
            long days = ChronoUnit.DAYS.between(in, out);

            if (days <= 0) {
                JOptionPane.showMessageDialog(this, "⚠ Check-out must be after check-in");
                return;
            }

            String roomType = roomBox.getSelectedItem().toString();
            double rate = switch (roomType) {
                case "Single" -> 2000;
                case "Double" -> 3500;
                case "Suite" -> 6000;
                default -> 2000;
            };
            double price = rate * days * guests;

            int roomNumber = assignRoomNumber(roomType);

            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO bookings (user_id, room_type, room_number, check_in, check_out, guests, total_amount, status) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                );
                ps.setInt(1, userId);
                ps.setString(2, roomType);
                ps.setInt(3, roomNumber);
                ps.setString(4, in.toString());
                ps.setString(5, out.toString());
                ps.setInt(6, guests);
                ps.setDouble(7, price);
                ps.setString(8, "Pending");
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                    "✅ Booking successful!\nRoom: " + roomType +
                            "\nRoom Number: " + roomNumber +
                            "\nGuests: " + guests +
                            "\nNights: " + days +
                            "\nTotal Price: ₹" + price,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
}
