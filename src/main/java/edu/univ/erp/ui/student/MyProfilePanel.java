package edu.univ.erp.ui.student;

import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.User;
import javax.swing.*;
import java.awt.*;

public class MyProfilePanel extends JPanel {
    private StudentDashboard parentDashboard;

    // Changed constructor to accept User object
    public MyProfilePanel(User user, StudentDashboard parentDashboard) {
        this.parentDashboard = parentDashboard;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titleLabel = new JLabel("👤 My Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        add(titleLabel, BorderLayout.NORTH);

        JPanel profilePanel = new JPanel(new GridLayout(6, 2, 15, 15));
        profilePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Profile Information"));

        // 1. Username 
        JLabel studentIdLabel = new JLabel("Username / ID:");
        studentIdLabel.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel studentIdValue = new JLabel(user.getUsername() + " (ID: " + user.getUserId() + ")");
        studentIdValue.setFont(new Font("Arial", Font.PLAIN, 13));
        profilePanel.add(studentIdLabel);
        profilePanel.add(studentIdValue);

        // 2. Role
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel roleValue = new JLabel(user.getRole());
        roleValue.setFont(new Font("Arial", Font.PLAIN, 13));
        profilePanel.add(roleLabel);
        profilePanel.add(roleValue);

        StudentDAO studentDAO = new StudentDAO(); // not API
        Student s = studentDAO.getStudentByUserId(user.getUserId());
        
        String name = (s != null) ? s.getName() : "Unknown";
        String branch = (s != null) ? s.getBranch() : "Unknown";
        
        // Placeholder Data
        addProfileRow(profilePanel, "Name:", name);
        addProfileRow(profilePanel, "Branch:", branch);
        
        addProfileRow(profilePanel, "Email:", user.getUsername() + "@univ.edu"); // Simulated
        addProfileRow(profilePanel, "Current Semester:", "MONSOON 2025");
        addProfileRow(profilePanel, "GPA:", "0.00 (See Grades)");

        add(profilePanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton changePassBtn = new JButton("🔐 Change Password");
        changePassBtn.addActionListener(e -> parentDashboard.showChangePasswordDialog());
        buttonPanel.add(changePassBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addProfileRow(JPanel panel, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel v = new JLabel(value);
        v.setFont(new Font("Arial", Font.PLAIN, 13));
        panel.add(l);
        panel.add(v);
    }
}