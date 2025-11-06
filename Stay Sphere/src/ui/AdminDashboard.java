package ui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private JTable customerTable;
    private DefaultTableModel customerModel;

    public AdminDashboard(String adminEmail) {
        setTitle("StaySphere - Admin Dashboard (" + adminEmail + ")");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ===== Main Gradient Panel (LoginPage Dark Theme) =====
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(5, 10, 40),
                        0, getHeight(), new Color(0, 60, 100));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== Top Panel =====
        JPanel topPanel = new RoundedPanel(25, new Color(0, 0, 50, 220));
        topPanel.setLayout(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Admin Dashboard", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(0, 220, 255));
        topPanel.add(title, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        buttonPanel.add(createStyledButton("Assign to Staff", new Color(0, 220, 150), Color.BLACK, e -> openAssignDialog()));
        buttonPanel.add(createStyledButton("Register Staff", new Color(0, 200, 255), Color.BLACK, e -> openStaffRegistration()));
        buttonPanel.add(createStyledButton("Logout", new Color(255, 80, 80), Color.WHITE, e -> {
            dispose();
            new LoginPage();
        }));

        topPanel.add(buttonPanel, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ===== Tabs =====
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // Customer Requests Table
        customerTable = new JTable();
        customerModel = new DefaultTableModel();
        customerTable.setModel(customerModel);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        customerTable.setRowHeight(28);
        customerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        customerTable.getTableHeader().setBackground(new Color(0, 80, 180));
        customerTable.getTableHeader().setForeground(new Color(0, 220, 255));
        setTableStyle(customerTable);

        tabs.addTab("Customer Requests", new JScrollPane(customerTable));
        tabs.addTab("Staff Assignments", new JScrollPane(new JTable()));

        mainPanel.add(tabs, BorderLayout.CENTER);

        // Tab listener
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 0) loadCustomerRequests();
            else loadStaffAssignments();
        });

        loadCustomerRequests();

        setContentPane(mainPanel);
        setVisible(true);
    }

    // ===== Table Styling (Dark theme with visible text) =====
    private void setTableStyle(JTable table) {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++)
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(20, 40, 80) : new Color(15, 30, 70));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(new Color(0, 100, 200));
                    c.setForeground(Color.WHITE);
                }

                if (col == 5) { // Status column
                    String status = value.toString();
                    if (status.equalsIgnoreCase("Pending")) c.setForeground(Color.ORANGE);
                    else if (status.equalsIgnoreCase("Completed")) c.setForeground(new Color(0, 220, 0));
                }
                return c;
            }
        });
    }

    private JButton createStyledButton(String text, Color bg, Color fg, java.awt.event.ActionListener al) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(al);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(bg.brighter()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(bg); }
        });
        return btn;
    }

    // ===== Mask names like V*****t =====
    private String maskName(String name) {
        if (name == null || name.length() <= 2) return name;
        int mid = name.length() - 2;
        StringBuilder sb = new StringBuilder();
        sb.append(name.charAt(0));
        for (int i = 0; i < mid; i++) sb.append("*");
        sb.append(name.charAt(name.length() - 1));
        return sb.toString();
    }

    // ===== Load customer requests =====
    private void loadCustomerRequests() {
        customerModel.setRowCount(0);
        customerModel.setColumnIdentifiers(new String[]{"Booking ID", "Customer", "Email", "Service", "Room", "Status"});
        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = """
                    SELECT b.booking_id, u.name, u.email, sb.service_name, b.room_number, sb.status
                    FROM bookings b
                    JOIN users u ON b.user_id = u.id
                    JOIN service_bookings sb ON b.booking_id = sb.booking_id
                    WHERE sb.assigned_staff_email IS NULL OR sb.assigned_staff_email=''
                    ORDER BY b.booking_id DESC
                    """;
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                customerModel.addRow(new Object[]{
                        rs.getInt("booking_id"),
                        maskName(rs.getString("name")),
                        rs.getString("email"),
                        rs.getString("service_name"),
                        rs.getString("room_number"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error loading requests: " + e.getMessage());
        }
    }

    // ===== Load staff assignments =====
    private void loadStaffAssignments() {
        DefaultTableModel staffModel = new DefaultTableModel();
        staffModel.setColumnIdentifiers(new String[]{"Staff Email", "Service", "Customer", "Status"});
        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = """
                    SELECT sb.assigned_staff_email, sb.service_name, u.name AS customer_name, sb.status
                    FROM service_bookings sb
                    JOIN bookings b ON sb.booking_id = b.booking_id
                    JOIN users u ON b.user_id = u.id
                    WHERE sb.assigned_staff_email IS NOT NULL
                    ORDER BY sb.service_booking_id DESC
                    """;
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                staffModel.addRow(new Object[]{
                        rs.getString("assigned_staff_email"),
                        rs.getString("service_name"),
                        maskName(rs.getString("customer_name")),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error loading staff assignments: " + e.getMessage());
        }

        JTable staffTable = new JTable(staffModel);
        staffTable.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        staffTable.setRowHeight(28);
        staffTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        staffTable.getTableHeader().setBackground(new Color(0, 80, 180));
        staffTable.getTableHeader().setForeground(new Color(0, 220, 255));
        setTableStyle(staffTable);
        ((JTabbedPane) getContentPane().getComponent(1)).setComponentAt(1, new JScrollPane(staffTable));
    }

    // ===== Assign Service to Staff =====
    private void openAssignDialog() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a service first.");
            return;
        }

        int bookingId = (int) customerModel.getValueAt(selectedRow, 0);
        String serviceName = customerModel.getValueAt(selectedRow, 3).toString();

        JDialog dialog = new JDialog(this, "Assign to Staff", true);
        dialog.setSize(400, 250);
        dialog.setLayout(new GridBagLayout());
        dialog.setLocationRelativeTo(this);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        dialog.add(new JLabel("Select Staff:"), c);

        JComboBox<String> staffBox = new JComboBox<>();
        c.gridx = 1;
        dialog.add(staffBox, c);

        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT email FROM users WHERE role='staff'");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) staffBox.addItem(rs.getString("email"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, "Error loading staff list: " + e.getMessage());
            return;
        }

        JButton assignBtn = createStyledButton("Assign", new Color(0, 200, 255), Color.BLACK, e -> {
            String selectedStaff = (String) staffBox.getSelectedItem();
            if (selectedStaff == null) return;

            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement("""
                        UPDATE service_bookings
                        SET assigned_staff_email=?, status='Pending'
                        WHERE booking_id=? AND service_name=?
                        """);
                ps.setString(1, selectedStaff);
                ps.setInt(2, bookingId);
                ps.setString(3, serviceName);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(dialog, "✅ Assigned to " + selectedStaff);
                dialog.dispose();
                loadCustomerRequests();
                loadStaffAssignments();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "❌ Error: " + ex.getMessage());
            }
        });

        c.gridx = 0; c.gridy = 1; c.gridwidth = 2;
        dialog.add(assignBtn, c);

        dialog.setVisible(true);
    }

    // ===== Staff Registration =====
    private void openStaffRegistration() {
        JDialog dialog = new JDialog(this, "Register Staff", true);
        dialog.setSize(400, 400);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        JButton reg = createStyledButton("Register", new Color(0, 200, 255), Color.BLACK, e -> {
            if (!new String(pass.getPassword()).equals(new String(confirm.getPassword()))) {
                JOptionPane.showMessageDialog(dialog, "Passwords don't match.");
                return;
            }

            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement("INSERT INTO users(name,email,password,role) VALUES(?,?,?,'staff')");
                ps.setString(1, name.getText());
                ps.setString(2, email.getText());
                ps.setString(3, new String(pass.getPassword()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "✅ Staff registered successfully!");
                dialog.dispose();
                loadStaffAssignments();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "❌ Error: " + ex.getMessage());
            }
        });

        dialog.add(new JLabel("Name:")); dialog.add(name);
        dialog.add(new JLabel("Email:")); dialog.add(email);
        dialog.add(new JLabel("Password:")); dialog.add(pass);
        dialog.add(new JLabel("Confirm Password:")); dialog.add(confirm);
        dialog.add(new JLabel()); dialog.add(reg);

        dialog.setVisible(true);
    }

    // ===== Rounded Panel =====
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        public RoundedPanel(int radius, Color bgColor) { this.radius = radius; this.bgColor = bgColor; setOpaque(false); }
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
        SwingUtilities.invokeLater(() -> new AdminDashboard("admin@example.com"));
    }
}
