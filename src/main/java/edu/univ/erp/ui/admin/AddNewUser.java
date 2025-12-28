package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.UserMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Student;

import javax.swing.*;
import java.awt.*;
import java.time.Year;

public class AddNewUser extends JPanel {
    
    private final UserMgmtAPI userMgmtAPI = new UserMgmtAPI();

    public AddNewUser() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titleLabel = new JLabel("➕ Register New User");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 15, 15));
        formPanel.setBorder(BorderFactory.createTitledBorder("User Details"));

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        // This field captures Department (Instructor) or Branch (Student)
        JTextField deptField = new JTextField(); 

        int currentYear = java.time.Year.now().getValue();
        JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(currentYear, 2000, 2100, 1));

        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"Student", "Instructor", "Admin"});
        JPasswordField passField = new JPasswordField();
        JPasswordField confirmPassField = new JPasswordField();

        formPanel.add(new JLabel("Username:")); 
        formPanel.add(idField);
        formPanel.add(new JLabel("Full Name:")); 
        formPanel.add(nameField);
        formPanel.add(new JLabel("Department / Branch:")); 
        formPanel.add(deptField);
        formPanel.add(new JLabel("Role:"));
        formPanel.add(roleCombo);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passField);
        formPanel.add(new JLabel("Confirm Password:"));
        formPanel.add(confirmPassField);

        formPanel.add(new JLabel("Batch Year (Students):")); 
        formPanel.add(yearSpinner);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton registerBtn = new JButton("✓ Register User");
        JButton clearBtn = new JButton("✕ Clear Form");

        registerBtn.addActionListener(e -> {
            String username = idField.getText().trim();
            String name = nameField.getText().trim();
            String deptVal = deptField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();
            String pass = new String(passField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());

            if (username.isEmpty() || name.isEmpty() || pass.isEmpty() || deptVal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ All fields (including Dept/Branch) are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!pass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "❌ Passwords don't match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ServiceResult<Boolean> result;

            if ("Student".equals(role)) {
                Student s = new Student();
                s.setName(name);
                s.setRollNo(username); // Simple logic: RollNo = Username
                s.setBranch(deptVal);
                s.setProgram("B.Tech"); // Default
                s.setYear(Year.now().getValue());

                s.setYear((Integer) yearSpinner.getValue());
                
                result = userMgmtAPI.createStudent(username, pass, s);

            } else if ("Instructor".equals(role)) {
                Instructor i = new Instructor();
                i.setName(name);
                i.setDepartment(deptVal);
                result = userMgmtAPI.createInstructor(username, pass, i);

            } else {
                result = userMgmtAPI.createAdmin(username, pass);
            }

            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(this, "✓ " + result.getMessage());
                idField.setText(""); nameField.setText(""); deptField.setText("");
                passField.setText(""); confirmPassField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "❌ " + result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        clearBtn.addActionListener(e -> {
            idField.setText(""); nameField.setText(""); deptField.setText("");
            passField.setText(""); confirmPassField.setText("");
        });

        buttonPanel.add(registerBtn);
        buttonPanel.add(clearBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}