package ui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class CustomerDashboard extends JFrame {

    private final String email;

    public CustomerDashboard(String email) {
        this.email = email;

        setTitle("StaySphere - Customer Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setResizable(true);

        // ===== Main Gradient Background =====
        JPanel bg = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(5, 10, 40),
                        0, getHeight(), new Color(0, 60, 150));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        // ===== Fetch customer name =====
        String customerName = getCustomerName(email);

        // ===== Top Panel (Welcome) =====
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, " + customerName);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 36));
        welcome.setForeground(new Color(0, 220, 255));
        welcome.setBorder(new EmptyBorder(20, 20, 20, 20));
        topPanel.add(welcome);

        // ===== Center Panel (Buttons) =====
        JPanel centerPanel = new JPanel(new GridLayout(6, 1, 20, 20));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(50, 300, 50, 300));

        JButton bookBtn = createRoundedButton("Book Stay", new Color(0, 120, 255));
        JButton profileBtn = createRoundedButton("Profile", new Color(0, 180, 200));
        JButton bookingHistoryBtn = createRoundedButton("Booking History", new Color(0, 150, 255));
        JButton servicesBtn = createRoundedButton("Services", new Color(0, 200, 120));
        JButton extendBtn = createRoundedButton("Extend Checkout (1 Day)", new Color(0, 180, 100));
        JButton logoutBtn = createRoundedButton("Logout", new Color(220, 50, 50));

        centerPanel.add(bookBtn);
        centerPanel.add(profileBtn);
        centerPanel.add(bookingHistoryBtn);
        centerPanel.add(servicesBtn);
        centerPanel.add(extendBtn);
        centerPanel.add(logoutBtn);

        // ===== Button Actions =====
        bookBtn.addActionListener(e -> new BookingForm(email));
        profileBtn.addActionListener(e -> showProfile());
        bookingHistoryBtn.addActionListener(e -> showBookingHistory());
        servicesBtn.addActionListener(e -> new ServiceBookingForm(email));
        extendBtn.addActionListener(e -> extendCheckout());
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        bg.add(topPanel, BorderLayout.NORTH);
        bg.add(centerPanel, BorderLayout.CENTER);

        setContentPane(bg);
        setVisible(true);
    }

    // ===== Fetch customer name =====
    private String getCustomerName(String email) {
        String name = "Guest";
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT name FROM users WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) name = rs.getString("name");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return name;
    }

    // ===== Create styled rounded buttons =====
    private JButton createRoundedButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setUI(new RoundedButtonUI(color));
        return btn;
    }

    // ===== Show attractive profile page =====
    private void showProfile() {
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Profile not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String name = rs.getString("name");
            String phone = rs.getString("phone");
            String role = rs.getString("role");

            // ===== Profile Frame =====
            JFrame profileFrame = new JFrame("My Profile");
            profileFrame.setSize(450, 350);
            profileFrame.setLocationRelativeTo(this);
            profileFrame.setResizable(false);

            // Gradient background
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

            // Rounded card panel
            JPanel card = new RoundedPanel(25, new Color(255, 255, 255, 50));
            card.setLayout(new GridBagLayout());
            card.setPreferredSize(new Dimension(380, 280));
            card.setBorder(new EmptyBorder(20, 20, 20, 20));

            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(10, 10, 10, 10);
            c.anchor = GridBagConstraints.CENTER;
            c.gridx = 0; c.gridy = 0;

            JLabel title = new JLabel("👤 My Profile");
            title.setFont(new Font("Segoe UI", Font.BOLD, 24));
            title.setForeground(new Color(0, 220, 255));
            card.add(title, c);

            c.anchor = GridBagConstraints.WEST;
            c.gridy++;
            JLabel nameLbl = new JLabel("Name: " + name);
            nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            nameLbl.setForeground(Color.WHITE);
            card.add(nameLbl, c);

            c.gridy++;
            JLabel emailLbl = new JLabel("Email: " + email);
            emailLbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            emailLbl.setForeground(Color.WHITE);
            card.add(emailLbl, c);

            c.gridy++;
            JLabel phoneLbl = new JLabel("Phone: " + phone);
            phoneLbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            phoneLbl.setForeground(Color.WHITE);
            card.add(phoneLbl, c);

            c.gridy++;
            JLabel roleLbl = new JLabel("Role: " + role);
            roleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            roleLbl.setForeground(Color.WHITE);
            card.add(roleLbl, c);

            c.gridy++;
            JButton closeBtn = new JButton("Close");
            closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            closeBtn.setForeground(Color.WHITE);
            closeBtn.setBackground(new Color(220, 50, 50));
            closeBtn.setFocusPainted(false);
            closeBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
            closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            closeBtn.addActionListener(e -> profileFrame.dispose());
            card.add(closeBtn, c);

            bg.add(card);
            profileFrame.setContentPane(bg);
            profileFrame.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load profile!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== Show booking history =====
    private void showBookingHistory() {
        JFrame historyFrame = new JFrame("Booking History");
        historyFrame.setSize(800, 500);
        historyFrame.setLocationRelativeTo(this);
        historyFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        historyFrame.setResizable(true);

        BookingHistory historyPanel = new BookingHistory(email);
        historyFrame.add(historyPanel);

        historyFrame.setVisible(true);
    }

    // ===== Get available room automatically =====
    private String getAvailableRoom(String roomType) {
        int start, end;
        switch (roomType) {
            case "Single" -> { start = 101; end = 110; }
            case "Double" -> { start = 201; end = 210; }
            case "Suite" -> { start = 301; end = 310; }
            default -> { start = 101; end = 110; }
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            for (int room = start; room <= end; room++) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT COUNT(*) FROM bookings WHERE room_number = ? AND check_out >= CURDATE()");
                ps.setString(1, String.valueOf(room));
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    return String.valueOf(room);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "000"; // fallback if all rooms occupied
    }

    // ===== Extend checkout =====
    private void extendCheckout() {
        try (Connection con = DatabaseConnection.getConnection()) {

            String fetchQuery = """
                    SELECT booking_id, check_out, room_type, guests, total_amount
                    FROM bookings
                    WHERE user_id = (SELECT id FROM users WHERE email = ?)
                    ORDER BY booking_id DESC
                    LIMIT 1
                    """;
            PreparedStatement ps = con.prepareStatement(fetchQuery);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "No active booking found to extend.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int bookingId = rs.getInt("booking_id");
            LocalDate oldCheckout = rs.getDate("check_out").toLocalDate();
            String roomType = rs.getString("room_type");
            int guests = rs.getInt("guests");
            double oldTotal = rs.getDouble("total_amount");

            LocalDate newCheckout = oldCheckout.plusDays(1);

            // Daily rates
            double dailyRate = switch (roomType) {
                case "Single" -> 100.0;
                case "Double" -> 180.0;
                case "Suite" -> 300.0;
                default -> 100.0;
            };

            double extraCost = dailyRate * guests;
            double newTotal = oldTotal + extraCost;

            String roomNumber = getAvailableRoom(roomType);

            String updateQuery = """
                    UPDATE bookings
                    SET check_out = ?, total_amount = ?, room_number = ?
                    WHERE booking_id = ?
                    """;
            PreparedStatement upd = con.prepareStatement(updateQuery);
            upd.setDate(1, java.sql.Date.valueOf(newCheckout));
            upd.setDouble(2, newTotal);
            upd.setString(3, roomNumber);
            upd.setInt(4, bookingId);

            int rows = upd.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                        "<html><h3>Checkout Extended Successfully!</h3>" +
                                "<b>Room Number:</b> " + roomNumber + "<br>" +
                                "<b>Extra Cost:</b> ₹" + extraCost + "<br>" +
                                "<b>New Total:</b> ₹" + newTotal + "<br>" +
                                "<b>New Checkout Date:</b> " + newCheckout + "</html>",
                        "Extension Confirmed", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update booking record.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to extend checkout: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== Rounded Panel for modern UI =====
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
