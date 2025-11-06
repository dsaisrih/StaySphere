package ui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.util.Collections;

public class BookingHistory extends JPanel {
    private final String email;
    private JLabel totalLabel;
    private DefaultTableModel model;
    private JTable table;
    private int userId;

    public BookingHistory(String email) {
        this.email = email;
        setLayout(new BorderLayout());
        setOpaque(false);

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
        bg.setLayout(new BorderLayout());
        add(bg, BorderLayout.CENTER);

        // ===== Card Panel =====
        RoundedPanel card = new RoundedPanel(25, new Color(255, 255, 255, 30));
        card.setLayout(new BorderLayout(20, 20));
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        bg.add(card, BorderLayout.CENTER);

        // ===== Title =====
        JLabel title = new JLabel("Booking & Service History", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(0, 220, 255));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        card.add(title, BorderLayout.NORTH);

        // ===== Table setup =====
        String[] columns = {"Type", "Room No.", "Service ID", "Item", "Quantity/Nights", "Price (₹)", "Date", "Status", "Feedback"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // Only Feedback column interactive
            }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setRowHeight(36);
        table.setSelectionBackground(new Color(0, 200, 255));
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(180, 180, 180));
        table.setOpaque(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(new Color(0, 70, 130));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        card.add(scrollPane, BorderLayout.CENTER);

        // ===== Total Label =====
        totalLabel = new JLabel("Total Bill: ₹0.00", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 10));
        card.add(totalLabel, BorderLayout.SOUTH);

        // ===== Load Bookings =====
        userId = getUserId(email);
        double totalBill = 0;
        if (userId != -1) {
            totalBill += loadRoomBookings(model, userId);
            totalBill += loadServiceBookings(model, userId);
        }
        totalLabel.setText(String.format("Total Bill: ₹%.2f", totalBill));

        // ===== Add click listener to Feedback column =====
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int col = table.columnAtPoint(evt.getPoint());
                int row = table.rowAtPoint(evt.getPoint());
                if (col == 8) { // Feedback column clicked
                    String type = (String) table.getValueAt(row, 0);
                    int id = (int) (type.equals("Room Booking") ? table.getValueAt(row, 2) : table.getValueAt(row, 2));
                    if (type.equals("Room Booking")) giveRoomFeedback(id);
                    else giveServiceFeedback(id);
                }
            }
        });
    }

    private int getUserId(String email) {
        int id = -1;
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM users WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))"
            );
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) id = rs.getInt("id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return id;
    }

    private double loadRoomBookings(DefaultTableModel model, int userId) {
        double subtotal = 0;
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT booking_id, room_type, room_number, guests, total_amount, check_in, status, feedback, rating " +
                            "FROM bookings WHERE user_id=? ORDER BY booking_id DESC"
            );
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                subtotal += rs.getDouble("total_amount");
                Object feedback = rs.getObject("feedback");
                Object rating = rs.getObject("rating");
                String feedbackText = (feedback != null ? feedback.toString() : "") +
                        (rating != null ? " (" + rating + "★)" : "");
                Object[] row = {
                        "Room Booking",
                        rs.getInt("room_number"),
                        rs.getInt("booking_id"),
                        rs.getString("room_type"),
                        rs.getInt("guests"),
                        rs.getDouble("total_amount"),
                        rs.getDate("check_in"),
                        rs.getString("status"),
                        feedbackText
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load room bookings", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return subtotal;
    }

    private double loadServiceBookings(DefaultTableModel model, int userId) {
        double subtotal = 0;
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT s.service_booking_id, s.service_name, s.quantity, s.price, s.status, b.check_in, s.feedback, s.rating " +
                            "FROM service_bookings s " +
                            "JOIN bookings b ON s.booking_id = b.booking_id " +
                            "WHERE b.user_id=? ORDER BY s.service_booking_id DESC"
            );
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                subtotal += rs.getDouble("price");
                Object feedback = rs.getObject("feedback");
                Object rating = rs.getObject("rating");
                String feedbackText = (feedback != null ? feedback.toString() : "") +
                        (rating != null ? " (" + rating + "★)" : "");

                Object[] row = {
                        "Service Booking",
                        "—",
                        rs.getInt("service_booking_id"),
                        rs.getString("service_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getDate("check_in"),
                        rs.getString("status"),
                        feedbackText
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load service bookings", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return subtotal;
    }

    private void giveRoomFeedback(int bookingId) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        JTextField feedbackField = new JTextField();
        JPanel ratingPanel = new JPanel();
        ButtonGroup group = new ButtonGroup();
        for (int i = 1; i <= 5; i++) {
            JRadioButton star = new JRadioButton(String.valueOf(i));
            group.add(star);
            ratingPanel.add(star);
        }
        panel.add(new JLabel("Enter room feedback:"));
        panel.add(feedbackField);
        panel.add(new JLabel("Rate your stay:"));
        panel.add(ratingPanel);

        int result = JOptionPane.showConfirmDialog(this, panel, "Room Feedback", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String feedback = feedbackField.getText();
            int rating = 0;
            for (AbstractButton b : Collections.list(group.getElements())) {
                if (b.isSelected()) rating = Integer.parseInt(b.getText());
            }

            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE bookings SET feedback=?, rating=?, status='Checked Out' WHERE booking_id=?"
                );
                ps.setString(1, feedback);
                ps.setInt(2, rating);
                ps.setInt(3, bookingId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Feedback & rating saved!");
                refreshTable();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void giveServiceFeedback(int serviceBookingId) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        JTextField feedbackField = new JTextField();
        JPanel ratingPanel = new JPanel();
        ButtonGroup group = new ButtonGroup();
        for (int i = 1; i <= 5; i++) {
            JRadioButton star = new JRadioButton(String.valueOf(i));
            group.add(star);
            ratingPanel.add(star);
        }
        panel.add(new JLabel("Enter service feedback:"));
        panel.add(feedbackField);
        panel.add(new JLabel("Rate the service:"));
        panel.add(ratingPanel);

        int result = JOptionPane.showConfirmDialog(this, panel, "Service Feedback", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String feedback = feedbackField.getText();
            int rating = 0;
            for (AbstractButton b : Collections.list(group.getElements())) {
                if (b.isSelected()) rating = Integer.parseInt(b.getText());
            }

            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE service_bookings SET feedback=?, rating=?, status='Completed' WHERE service_booking_id=?"
                );
                ps.setString(1, feedback);
                ps.setInt(2, rating);
                ps.setInt(3, serviceBookingId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Feedback & rating saved!");
                refreshTable();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        double totalBill = 0;
        if (userId != -1) {
            totalBill += loadRoomBookings(model, userId);
            totalBill += loadServiceBookings(model, userId);
        }
        totalLabel.setText(String.format("Total Bill: ₹%.2f", totalBill));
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
