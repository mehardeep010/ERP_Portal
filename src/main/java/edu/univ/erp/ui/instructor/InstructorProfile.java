package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.instructor.InstructorSectionMgmtAPI;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.User;

import javax.swing.*;
import java.awt.*;

public class InstructorProfile extends JPanel {
    private InstructorDashboard parentDashboard;
    private final InstructorSectionMgmtAPI sectionAPI = new InstructorSectionMgmtAPI();

    public InstructorProfile(User user, InstructorDashboard parentDashboard) {
        this.parentDashboard = parentDashboard;
        
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titleLabel = new JLabel("👤 My Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        add(titleLabel, BorderLayout.NORTH);

        JPanel profilePanel = new JPanel(new GridLayout(5, 2, 15, 15));
        profilePanel.setBorder(BorderFactory.createTitledBorder("Instructor Information"));

        // 1. Load Real Data
        String name = "Loading...";
        String dept = "Loading...";
        
        ServiceResult<Instructor> result = sectionAPI.getInstructorProfile(user);
        if (result.isSuccess()) {
            Instructor i = result.getData();
            name = i.getName();
            dept = i.getDepartment();
        }

        // 2. Display Data
        addReadOnlyField(profilePanel, "User ID:", String.valueOf(user.getUserId()));
        addReadOnlyField(profilePanel, "Username:", user.getUsername());
        addReadOnlyField(profilePanel, "Name:", name);       // Real Data
        addReadOnlyField(profilePanel, "Department:", dept); // Real Data
        addReadOnlyField(profilePanel, "Office Hours:", "Mon 2-4 PM"); // Hardcoded (Not in DB yet)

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