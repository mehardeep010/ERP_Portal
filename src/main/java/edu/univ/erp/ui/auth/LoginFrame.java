package edu.univ.erp.ui.auth;

import javax.swing.*;
import java.awt.*;

// Backend Imports
import edu.univ.erp.api.auth.AuthAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.maintenance.MaintenanceAPI;
import edu.univ.erp.domain.User;

// UI Imports
import edu.univ.erp.ui.student.StudentDashboard;
import edu.univ.erp.ui.instructor.InstructorDashboard;
import edu.univ.erp.ui.admin.AdminDashboard;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JLabel messageLabel;
    
    // Backend APIs
    private final AuthAPI authAPI = new AuthAPI();
    private final MaintenanceAPI maintenanceAPI = new MaintenanceAPI();

    public LoginFrame() {
        setTitle("IIIT-D ERP - Login");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // Main panel with blue background
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(52, 152, 219));
        mainPanel.setLayout(new GridBagLayout());

        // Center card panel
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setLayout(new GridBagLayout());
        cardPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        cardPanel.setPreferredSize(new Dimension(500, 450));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("IIITD ERP System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(52, 152, 219));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        cardPanel.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Please login to continue");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        cardPanel.add(subtitleLabel, gbc);

        // Username Label
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        cardPanel.add(userLabel, gbc);

        // Username Field
        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 13));
        usernameField.setPreferredSize(new Dimension(250, 35));
        gbc.gridx = 1;
        cardPanel.add(usernameField, gbc);

        // Password Label
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        cardPanel.add(passLabel, gbc);

        // Password Field
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 13));
        passwordField.setPreferredSize(new Dimension(250, 35));
        gbc.gridx = 1;
        cardPanel.add(passwordField, gbc);

        // Role Label
        gbc.gridy = 4;
        gbc.gridx = 0;
        JLabel roleLabel = new JLabel("Login as:");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        cardPanel.add(roleLabel, gbc);

        // Role Combo
        roleCombo = new JComboBox<>(new String[]{"Student", "Instructor", "Admin"});
        roleCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        roleCombo.setPreferredSize(new Dimension(250, 35));
        gbc.gridx = 1;
        cardPanel.add(roleCombo, gbc);

        // Login Button
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JButton loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setBackground(new Color(52, 152, 219));
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(300, 45));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 2));
        loginButton.addActionListener(e -> handleLogin());
        cardPanel.add(loginButton, gbc);

        // Message Label
        gbc.gridy = 6;
        messageLabel = new JLabel("");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        messageLabel.setForeground(Color.RED);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(messageLabel, gbc);

        // Add card to main panel
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainPanel.add(cardPanel, mainGbc);

        setContentPane(mainPanel);
        setVisible(true);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String selectedRole = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both username and password");
            return;
        }

        ServiceResult<User> result = authAPI.login(username, password);

        if (result.isSuccess()) {
            User user = result.getData();

            // STRICT CHECK: Fail if selected role doesn't match actual role
            if (selectedRole != null && !selectedRole.equalsIgnoreCase(user.getRole())) {
                authAPI.logout(); // Immediate logout
                JOptionPane.showMessageDialog(this, "Incorrect username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean isMaintenance = maintenanceAPI.isMaintenanceMode();

            if (User.ROLE_STUDENT.equalsIgnoreCase(user.getRole())) {
                new StudentDashboard(user);
            } else if (User.ROLE_INSTRUCTOR.equalsIgnoreCase(user.getRole())) {
                new InstructorDashboard(user);
            } else if (User.ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
                new AdminDashboard(user);
            } else {
                messageLabel.setText("❌ Unknown Role Configured");
                return;
            }
            dispose();

        } else {
            String msg = result.getMessage();
    messageLabel.setText(msg);
    passwordField.setText("");

    // Show only ONE dialog
    if (msg.contains("LOCKED")) {
        JOptionPane.showMessageDialog(this, msg, "Account Locked", JOptionPane.ERROR_MESSAGE);
    } else {
        JOptionPane.showMessageDialog(this, msg, "Login Failed", JOptionPane.WARNING_MESSAGE);
    }
        }
    }
}