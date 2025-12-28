package edu.univ.erp.ui.admin;

import javax.swing.*;
import java.awt.*;

public class AdminProfile extends JPanel {
    private AdminDashboard parentDashboard;

    public AdminProfile(String username, AdminDashboard parentDashboard) {
        this.parentDashboard = parentDashboard;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titleLabel = new JLabel("👤 My Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        add(titleLabel, BorderLayout.NORTH);

        JPanel profilePanel = new JPanel(new GridLayout(6, 2, 15, 15));
        profilePanel.setBorder(BorderFactory.createTitledBorder("Admin Information"));

        addReadOnlyField(profilePanel, "Admin ID:", "admin1");
        addReadOnlyField(profilePanel, "Name:", "System Administrator");
        addReadOnlyField(profilePanel, "Email:", "admin@university.edu");
        addReadOnlyField(profilePanel, "Department:", "Administration");
        addReadOnlyField(profilePanel, "Role:", "Administrator");
        addReadOnlyField(profilePanel, "Access Level:", "Full System Access");

        add(profilePanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton changePassBtn = new JButton("🔐 Change Password");
        changePassBtn.addActionListener(e -> parentDashboard.showChangePasswordDialog());
        buttonPanel.add(changePassBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addReadOnlyField(JPanel panel, String labelText, String value) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        valueLabel.setOpaque(true);
        valueLabel.setBackground(new Color(240, 240, 240));
        valueLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(label);
        panel.add(valueLabel);
    }
}
