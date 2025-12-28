package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.auth.AuthAPI;
import edu.univ.erp.api.maintenance.MaintenanceAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.User;
import edu.univ.erp.ui.auth.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.util.Stack;

public class InstructorDashboard extends JFrame {
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private User currentUser;
    private Stack<String> navigationStack = new Stack<>();
    private JButton backButton;
    private JLabel maintenanceStatusLabel;

    // Backend APIs
    private final MaintenanceAPI maintenanceAPI = new MaintenanceAPI();
    private final AuthAPI authAPI = new AuthAPI();

    public InstructorDashboard(User user) {
        this.currentUser = user;

        setTitle("Instructor Dashboard - " + user.getUsername());
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JMenuBar menuBar = new JMenuBar();

        // BACK BUTTON
        backButton = new JButton("← Back");
        backButton.setEnabled(false);
        backButton.addActionListener(e -> goBack());
        menuBar.add(backButton);

        // SECTIONS MENU
        JMenu sectionsMenu = new JMenu("My Sections");
        JMenuItem viewSections = new JMenuItem("View Assigned Sections");
        sectionsMenu.add(viewSections);

        // GRADING MENU
        JMenu gradingMenu = new JMenu("Grading");
        JMenuItem gradeStudents = new JMenuItem("Grade Students");
        JMenuItem gradeStats = new JMenuItem("Grade Statistics");
        gradingMenu.add(gradeStudents);
        gradingMenu.add(gradeStats);

        // PROFILE MENU
        JMenu profileMenu = new JMenu("My Profile");
        JMenuItem viewProfile = new JMenuItem("View Profile");
        profileMenu.add(viewProfile);

        // ACCOUNT MENU
        JMenu accountMenu = new JMenu("Account");
        JMenuItem logout = new JMenuItem("Logout");
        accountMenu.add(logout);

        menuBar.add(sectionsMenu);
        menuBar.add(gradingMenu);
        menuBar.add(profileMenu);
        menuBar.add(accountMenu);
        setJMenuBar(menuBar);

        // MAIN PANEL
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize Panels with Current User context
        // NOTE: We will update the constructors for these panels in subsequent steps.
        mainPanel.add(new MySections(this, currentUser), "SECTIONS");
        mainPanel.add(new GradeStudents(this, currentUser), "GRADING");
        mainPanel.add(new GradeStats(this, currentUser), "STATS");
        mainPanel.add(new InstructorProfile(currentUser, this), "PROFILE");

        // MENU ACTIONS
        viewSections.addActionListener(e -> navigateTo("SECTIONS"));
        gradeStudents.addActionListener(e -> navigateTo("GRADING"));
        gradeStats.addActionListener(e -> navigateTo("STATS"));
        viewProfile.addActionListener(e -> navigateTo("PROFILE"));
        
        logout.addActionListener(e -> {
            authAPI.logout();
            dispose();
            new LoginFrame();
        });

        // WRAPPER WITH MAINTENANCE BANNER
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        maintenanceStatusLabel = new JLabel();
        updateMaintenanceStatus();
        wrapperPanel.add(maintenanceStatusLabel, BorderLayout.NORTH);
        wrapperPanel.add(mainPanel, BorderLayout.CENTER);

        setContentPane(wrapperPanel);
        setVisible(true);
        navigateTo("SECTIONS");
    }

    private void navigateTo(String panelName) {
        navigationStack.push(panelName);
        backButton.setEnabled(navigationStack.size() > 1);
        cardLayout.show(mainPanel, panelName);
    }

    private void goBack() {
        if (!navigationStack.isEmpty()) {
            navigationStack.pop();
        }
        if (!navigationStack.isEmpty()) {
            String previous = navigationStack.pop();
            navigationStack.push(previous);
            backButton.setEnabled(navigationStack.size() > 1);
            cardLayout.show(mainPanel, previous);
        } else {
            backButton.setEnabled(false);
        }
    }

    private void updateMaintenanceStatus() {
        boolean isMaint = maintenanceAPI.isMaintenanceMode();
        if (isMaint) {
            maintenanceStatusLabel.setText("🔴 MAINTENANCE MODE - Editing disabled");
            maintenanceStatusLabel.setBackground(new Color(255, 200, 200));
        } else {
            maintenanceStatusLabel.setText("🟢 System ONLINE - Normal operations");
            maintenanceStatusLabel.setBackground(new Color(200, 255, 200));
        }
        maintenanceStatusLabel.setOpaque(true);
        maintenanceStatusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        maintenanceStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        maintenanceStatusLabel.setPreferredSize(new Dimension(0, 40));
    }

    public void showChangePasswordDialog() {
        // Reuse UI logic, call AuthAPI
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        JPasswordField oldPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();
        JPasswordField confirmPass = new JPasswordField();

        panel.add(new JLabel("Old Password:"));
        panel.add(oldPass);
        panel.add(new JLabel("New Password:"));
        panel.add(newPass);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPass);

        int result = JOptionPane.showConfirmDialog(this, panel, "Change Password", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String oldP = new String(oldPass.getPassword());
            String newP = new String(newPass.getPassword());
            String confirmP = new String(confirmPass.getPassword());

            if (oldP.isEmpty() || newP.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!newP.equals(confirmP)) {
                JOptionPane.showMessageDialog(this, "Passwords don't match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ServiceResult<Boolean> changeResult = authAPI.changePassword(currentUser.getUserId(), oldP, newP);
            
            if (changeResult.isSuccess()) {
                JOptionPane.showMessageDialog(this, "✓ Password changed!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "❌ " + changeResult.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Helper for child panels
    public boolean isMaintenanceMode() {
        return maintenanceAPI.isMaintenanceMode();
    }
}