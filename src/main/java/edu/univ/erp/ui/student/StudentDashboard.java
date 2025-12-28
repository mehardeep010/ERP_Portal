package edu.univ.erp.ui.student;

import edu.univ.erp.api.auth.AuthAPI;
import edu.univ.erp.api.maintenance.MaintenanceAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.User;
import edu.univ.erp.ui.auth.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.util.Stack;

public class StudentDashboard extends JFrame {
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private User currentUser;
    private Stack<String> navigationStack = new Stack<>();
    private JButton backButton;

    // Backend APIs
    private final AuthAPI authAPI = new AuthAPI();
    private final MaintenanceAPI maintenanceAPI = new MaintenanceAPI();
    
    public StudentDashboard(User user) {
        this.currentUser = user;
        
        // Fetch status from API
        boolean isMaintenance = maintenanceAPI.isMaintenanceMode();

        setTitle("Student Dashboard - " + user.getUsername());
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JMenuBar menuBar = new JMenuBar();

        backButton = new JButton("← Back");
        backButton.setEnabled(false);
        backButton.addActionListener(e -> goBack());
        menuBar.add(backButton);

        // --- COURSES MENU ---
        JMenu coursesMenu = new JMenu("Courses");
        JMenuItem browseCourses = new JMenuItem("Browse Catalog");
        JMenuItem myRegistrations = new JMenuItem("My Registrations");
        JMenuItem addDropCourses = new JMenuItem("Add/Drop Courses");
        coursesMenu.add(browseCourses);
        coursesMenu.add(myRegistrations);
        coursesMenu.add(addDropCourses);

        // --- GRADES MENU ---
        JMenu gradesMenu = new JMenu("Grades");
        JMenuItem viewGrades = new JMenuItem("View Grades (Semester-wise)");
        gradesMenu.add(viewGrades);

        // --- SCHEDULE MENU ---
        JMenu scheduleMenu = new JMenu("Schedule");
        JMenuItem viewTimetable = new JMenuItem("View Timetable");
        scheduleMenu.add(viewTimetable);

        // --- PROFILE MENU ---
        JMenu profileMenu = new JMenu("My Profile");
        JMenuItem viewProfile = new JMenuItem("View Profile");
        profileMenu.add(viewProfile);

        // --- ACCOUNT MENU ---
        JMenu accountMenu = new JMenu("Account");
        JMenuItem logout = new JMenuItem("Logout");
        accountMenu.add(logout);

        menuBar.add(coursesMenu);
        menuBar.add(gradesMenu);
        menuBar.add(scheduleMenu);
        menuBar.add(profileMenu);
        menuBar.add(accountMenu);
        setJMenuBar(menuBar);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize Panels with Current User context
        // Constructors in next steps
        mainPanel.add(new CourseCatalogPanel(isMaintenance, this), "CATALOG");
        mainPanel.add(new MyRegistrationsPanel(isMaintenance, currentUser), "REGS");
        mainPanel.add(new AddDropCoursesPanel(isMaintenance, currentUser), "ADD/DROP");
        mainPanel.add(new GradesPanel(isMaintenance, currentUser), "GRADES");
        mainPanel.add(new TimetablePanel(isMaintenance, currentUser), "TIMETABLE");
        mainPanel.add(new MyProfilePanel(currentUser, this), "PROFILE");

        // Navigation Actions
        browseCourses.addActionListener(e -> navigateTo("CATALOG"));
        myRegistrations.addActionListener(e -> navigateTo("REGS"));
        addDropCourses.addActionListener(e -> navigateTo("ADD/DROP"));
        viewGrades.addActionListener(e -> navigateTo("GRADES"));
        viewTimetable.addActionListener(e -> navigateTo("TIMETABLE"));
        viewProfile.addActionListener(e -> navigateTo("PROFILE"));
        
        logout.addActionListener(e -> {
            authAPI.logout();
            dispose();
            new LoginFrame();
        });

        JPanel wrapperPanel = new JPanel(new BorderLayout());
        if (isMaintenance) {
            wrapperPanel.add(new MaintenanceBanner(), BorderLayout.NORTH);
        }
        wrapperPanel.add(mainPanel, BorderLayout.CENTER);

        setContentPane(wrapperPanel);
        setVisible(true);
        navigateTo("CATALOG");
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

    public void showChangePasswordDialog() {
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
                JOptionPane.showMessageDialog(this, "New passwords don't match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Call API
            ServiceResult<Boolean> changeResult = authAPI.changePassword(currentUser.getUserId(), oldP, newP);

            if (changeResult.isSuccess()) {
                JOptionPane.showMessageDialog(this,
                        "✓ Password changed successfully!\n\nPlease login again.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "❌ " + changeResult.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Helper for child panels to get User
    public User getCurrentUser() {
        return currentUser;
    }
}