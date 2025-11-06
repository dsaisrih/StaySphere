package ui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StaffDashboard extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private String staffEmail;

    public StaffDashboard(String staffEmail) {
        this.staffEmail = staffEmail;

        setTitle("StaySphere - Staff Dashboard");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ===== Gradient Background =====
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 50, 120),
                        0, h, new Color(0, 150, 220));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);
                g2.dispose();
            }
        };
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== Top Panel =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel title = new JLabel("Assigned Service Bookings", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        topPanel.add(title, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutBtn.setBackground(new Color(255, 80, 80));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage();
        });
        topPanel.add(logoutBtn, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ===== Table Setup =====
        model = new DefaultTableModel(
                new String[]{"Service ID", "Booking ID", "Customer", "Service", "Room", "Quantity", "Price", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 7; // Only status editable
            }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        table.setFillsViewportHeight(true);

        // Center align numeric columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        // Alternating row colors and status coloring
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Alternating row background
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(220, 240, 255) : new Color(200, 225, 255));
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(new Color(0, 150, 255));
                    c.setForeground(Color.WHITE);
                }

                // Status coloring
                if (column == 7) {
                    String status = value.toString();
                    if (status.equalsIgnoreCase("Pending")) {
                        c.setForeground(Color.RED.darker());
                    } else if (status.equalsIgnoreCase("Completed")) {
                        c.setForeground(new Color(0, 128, 0)); // Green
                    }
                    if (isSelected) {
                        c.setForeground(Color.WHITE);
                    }
                }

                return c;
            }
        });

        // Status dropdown editor
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "Completed"});
        table.getColumnModel().getColumn(7).setCellEditor(new DefaultCellEditor(statusBox));

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== Bottom Panel =====
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        bottomPanel.setOpaque(false);

        JButton refreshBtn = new JButton("🔄 Refresh");
        styleButton(refreshBtn, new Color(0, 180, 255));

        JButton updateBtn = new JButton("💾 Update Status");
        styleButton(updateBtn, new Color(0, 120, 255));

        refreshBtn.addActionListener(e -> loadAssignedBookings());
        updateBtn.addActionListener(e -> updateStatus());

        bottomPanel.add(refreshBtn);
        bottomPanel.add(updateBtn);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        loadAssignedBookings();
        setVisible(true);
    }

    private void styleButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
    }

    private void loadAssignedBookings() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = """
                    SELECT sb.service_booking_id, sb.booking_id, u.name AS customer_name,
                           sb.service_name, b.room_number, sb.quantity, sb.price, sb.status
                    FROM service_bookings sb
                    JOIN bookings b ON sb.booking_id = b.booking_id
                    JOIN users u ON b.user_id = u.id
                    WHERE sb.assigned_staff_email = ?
                    ORDER BY sb.service_booking_id DESC
                    """;
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, staffEmail);
            ResultSet rs = ps.executeQuery();

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                model.addRow(new Object[]{
                        rs.getInt("service_booking_id"),
                        rs.getInt("booking_id"),
                        maskName(rs.getString("customer_name")),
                        rs.getString("service_name"),
                        rs.getString("room_number"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getString("status")
                });
            }

            if (!hasData) {
                JOptionPane.showMessageDialog(this, "No services assigned yet!", "Info", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error loading assigned bookings: " + e.getMessage());
        }
    }

    private void updateStatus() {
        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "UPDATE service_bookings SET status=? WHERE service_booking_id=? AND assigned_staff_email=?";
            PreparedStatement ps = con.prepareStatement(sql);

            for (int i = 0; i < model.getRowCount(); i++) {
                ps.setString(1, model.getValueAt(i, 7).toString());
                ps.setInt(2, Integer.parseInt(model.getValueAt(i, 0).toString()));
                ps.setString(3, staffEmail);
                ps.addBatch();
            }

            ps.executeBatch();
            JOptionPane.showMessageDialog(this, "✅ Service statuses updated successfully!");
            loadAssignedBookings(); // Refresh to update colors
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error updating statuses: " + e.getMessage());
        }
    }

    private String maskName(String name) {
        if (name == null || name.length() <= 2) return name;
        int middleLength = name.length() - 2;
        StringBuilder masked = new StringBuilder();
        masked.append(name.charAt(0));
        for (int i = 0; i < middleLength; i++) masked.append("*");
        masked.append(name.charAt(name.length() - 1));
        return masked.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StaffDashboard("staff@example.com"));
    }
}
