package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public abstract class DashboardBase extends JFrame {
    protected JPanel sidebar;
    protected JPanel mainPanel;
    protected JButton btnLogout;

    public DashboardBase(String title) {
        setTitle("StaySphere - " + title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(10, 1, 10, 10));
        sidebar.setBackground(new Color(45, 52, 54));
        sidebar.setPreferredSize(new Dimension(200, 0));

        btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());

        add(sidebar, BorderLayout.WEST);

        // Main panel
        mainPanel = new JPanel(new CardLayout());
        add(mainPanel, BorderLayout.CENTER);
    }

    protected void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginPage().setVisible(true);
        }
    }

    protected JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(new Color(99, 110, 114));
        button.setForeground(Color.WHITE);
        return button;
    }
}
