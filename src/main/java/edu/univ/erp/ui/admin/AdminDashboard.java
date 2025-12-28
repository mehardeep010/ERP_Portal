package edu.univ.erp.ui.admin;

import edu.univ.erp.api.auth.AuthAPI;
import edu.univ.erp.api.maintenance.MaintenanceAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.User;
import edu.univ.erp.ui.auth.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.util.Stack;

public class AdminDashboard extends JFrame {
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private User currentUser;
    private Stack<String> navigationStack = new Stack<>();
    private JButton backButton;
    private JLabel maintenanceStatusLabel;

    private final MaintenanceAPI maintenanceAPI = new MaintenanceAPI();
    private final AuthAPI authAPI = new AuthAPI();

    public AdminDashboard(User user) {
        this.currentUser = user;

        setTitle("Admin Dashboard - " + user.getUsername());
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JMenuBar menuBar = new JMenuBar();

        backButton = new JButton("← Back");
        backButton.setEnabled(false);
        backButton.addActionListener(e -> goBack());
        menuBar.add(backButton);

        // USERS MENU
        JMenu usersMenu = new JMenu("Users");
        JMenuItem manageStudents = new JMenuItem("Manage Students");
        JMenuItem manageInstructors = new JMenuItem("Manage Instructors");
        JMenuItem addNewUser = new JMenuItem("Add New User");
        usersMenu.add(manageStudents);
        usersMenu.add(manageInstructors);
        usersMenu.add(addNewUser);

        // COURSES MENU
        JMenu coursesMenu = new JMenu("Courses");
        JMenuItem manageCourses = new JMenuItem("Manage Courses");
        JMenuItem manageSections = new JMenuItem("Manage Sections");
        coursesMenu.add(manageCourses);
        coursesMenu.add(manageSections);

        // SYSTEM MENU
        JMenu systemMenu = new JMenu("System");
        JMenuItem addDropDates = new JMenuItem("Set Add/Drop Dates");
        JMenuItem maintenanceToggle = new JMenuItem("Toggle Maintenance");
        systemMenu.add(addDropDates);
        systemMenu.add(maintenanceToggle);

        JMenu profileMenu = new JMenu("My Profile");
        JMenuItem viewProfile = new JMenuItem("View Profile");
        profileMenu.add(viewProfile);

        JMenu accountMenu = new JMenu("Account");
        JMenuItem logout = new JMenuItem("Logout");
        accountMenu.add(logout);

        menuBar.add(usersMenu);
        menuBar.add(coursesMenu);
        menuBar.add(systemMenu);
        menuBar.add(profileMenu);
        menuBar.add(accountMenu);
        setJMenuBar(menuBar);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize Panels
        // Note: Constructors for these will be updated next
        mainPanel.add(new ManageStudentsPanel(), "STUDENTS");
        mainPanel.add(new ManageInstructorPanel(), "INSTRUCTORS");
        mainPanel.add(new AddNewUser(), "ADDUSER");
        mainPanel.add(new ManageCoursesPanel(), "COURSES");
        mainPanel.add(new ManageSectionsPanel(), "SECTIONS");
        mainPanel.add(new AddDropDates(), "DATES");
        mainPanel.add(new AdminProfile(currentUser.getUsername(), this), "PROFILE");

        // Action Listeners
        manageStudents.addActionListener(e -> navigateTo("STUDENTS"));
        manageInstructors.addActionListener(e -> navigateTo("INSTRUCTORS"));
        addNewUser.addActionListener(e -> navigateTo("ADDUSER"));
        manageCourses.addActionListener(e -> navigateTo("COURSES"));
        manageSections.addActionListener(e -> navigateTo("SECTIONS"));
        addDropDates.addActionListener(e -> navigateTo("DATES"));
        
        maintenanceToggle.addActionListener(e -> {
            boolean current = maintenanceAPI.isMaintenanceMode();
            maintenanceAPI.toggleMaintenance(!current);
            updateMaintenanceStatus();
            JOptionPane.showMessageDialog(this, "Maintenance Mode: " + (!current ? "ON" : "OFF"));
        });

        viewProfile.addActionListener(e -> navigateTo("PROFILE"));
        logout.addActionListener(e -> {
            authAPI.logout();
            dispose();
            new LoginFrame();
        });

        JPanel wrapperPanel = new JPanel(new BorderLayout());
        maintenanceStatusLabel = new JLabel();
        updateMaintenanceStatus();
        wrapperPanel.add(maintenanceStatusLabel, BorderLayout.NORTH);
        wrapperPanel.add(mainPanel, BorderLayout.CENTER);

        setContentPane(wrapperPanel);
        setVisible(true);
        navigateTo("STUDENTS");
    }

    private void navigateTo(String panelName) {
        navigationStack.push(panelName);
        backButton.setEnabled(navigationStack.size() > 1);
        cardLayout.show(mainPanel, panelName);
    }

    private void goBack() {
        if (!navigationStack.isEmpty()) navigationStack.pop();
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
        boolean isMaintenance = maintenanceAPI.isMaintenanceMode();
        if (isMaintenance) {
            maintenanceStatusLabel.setText("🔴 MAINTENANCE MODE ACTIVE - System Locked");
            maintenanceStatusLabel.setBackground(new Color(255, 200, 200));
        } else {
            maintenanceStatusLabel.setText("🟢 System ONLINE");
            maintenanceStatusLabel.setBackground(new Color(200, 255, 200));
        }
        maintenanceStatusLabel.setOpaque(true);
        maintenanceStatusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        maintenanceStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        maintenanceStatusLabel.setPreferredSize(new Dimension(0, 40));
    }

    public void showChangePasswordDialog() {
    JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
    JPasswordField oldPass = new JPasswordField();
    JPasswordField newPass = new JPasswordField();
    JPasswordField confirmPass = new JPasswordField();

    panel.add(new JLabel("Old Password:")); panel.add(oldPass);
    panel.add(new JLabel("New Password:")); panel.add(newPass);
    panel.add(new JLabel("Confirm Password:")); panel.add(confirmPass);

    int result = JOptionPane.showConfirmDialog(this, panel, "Change Password", JOptionPane.OK_CANCEL_OPTION);
    if (result == JOptionPane.OK_OPTION) {
        String oldP = new String(oldPass.getPassword());
        String newP = new String(newPass.getPassword());
        String confirmP = new String(confirmPass.getPassword());

        if (oldP.isEmpty() || newP.isEmpty()) return;
        if (!newP.equals(confirmP)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        ServiceResult<Boolean> res = authAPI.changePassword(currentUser.getUserId(), oldP, newP);
        if (res.isSuccess()) {
            JOptionPane.showMessageDialog(this, "✓ Password Changed Successfully");
        } else {
            JOptionPane.showMessageDialog(this, "❌ " + res.getMessage());
        }
    }
}
}