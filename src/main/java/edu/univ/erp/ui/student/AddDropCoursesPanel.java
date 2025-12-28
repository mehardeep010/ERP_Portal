package edu.univ.erp.ui.student;

import edu.univ.erp.api.maintenance.MaintenanceAPI;
import edu.univ.erp.api.student.RegistrationAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.types.SectionRow;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class AddDropCoursesPanel extends JPanel {
    private JTable coursesTable;
    private DefaultTableModel tableModel;
    private boolean isMaintenance;
    private User currentUser;

    // Backend APIs
    private final RegistrationAPI registrationAPI = new RegistrationAPI();
    private final MaintenanceAPI maintenanceAPI = new MaintenanceAPI();

    public AddDropCoursesPanel(boolean isMaintenance, User user) {
        this.isMaintenance = isMaintenance;
        this.currentUser = user;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("📝 Add/Drop Courses");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titleLabel, BorderLayout.WEST);

        // 1. Fetch Deadline from Backend
        LocalDate deadlineDate = maintenanceAPI.getAddDropDeadline();
        boolean deadlinePassed = LocalDate.now().isAfter(deadlineDate);

        // 2. Deadline Label Logic
        JLabel deadlineLabel;
        if (deadlinePassed) {
            deadlineLabel = new JLabel(" Add/Drop Deadline Passed! (Was: " + deadlineDate + ")");
            deadlineLabel.setForeground(Color.RED);
            deadlineLabel.setFont(new Font("Arial", Font.BOLD, 12));
        } else {
            deadlineLabel = new JLabel(" Deadline: " + deadlineDate);
            deadlineLabel.setForeground(new Color(0, 100, 0)); // Dark Green
            deadlineLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        }
        topPanel.add(deadlineLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // 3. Table Setup (Matches Partner's Columns + Hidden ID)
        String[] columns = {"ID", "Course Code", "Title", "Credits", "Status", "Action"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        coursesTable = new JTable(tableModel);
        coursesTable.setRowHeight(25);
        coursesTable.getTableHeader().setReorderingAllowed(false);
        coursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Hide ID Column
        coursesTable.getColumnModel().getColumn(0).setMinWidth(0);
        coursesTable.getColumnModel().getColumn(0).setMaxWidth(0);
        coursesTable.getColumnModel().getColumn(0).setWidth(0);

        add(new JScrollPane(coursesTable), BorderLayout.CENTER);

        // 4. Buttons
        JPanel buttonPanel = new JPanel();
        JButton dropBtn = new JButton("Drop Selected Course");

        // Logic: Disabled if Maintenance OR Deadline Passed
        boolean isDisabled = isMaintenance || deadlinePassed;
        dropBtn.setEnabled(!isDisabled);
        dropBtn.addActionListener(e -> handleDropCourse(deadlinePassed));

        buttonPanel.add(dropBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Initial Load
        loadRegisteredCourses();
    }

    private void loadRegisteredCourses() {
        if (currentUser == null) return;
        tableModel.setRowCount(0);

        // Reuse the API method we made for MyRegistrationsPanel
        ServiceResult<List<SectionRow>> result = registrationAPI.getRegistrations(currentUser);

        if (result.isSuccess()) {
            for (SectionRow row : result.getData()) {
                tableModel.addRow(new Object[]{
                    row.sectionId,      // Hidden
                    row.courseCode,
                    row.courseTitle,
                    row.credits,
                    "Registered",
                    "DROP"              // Visual hint
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + result.getMessage());
        }
    }

    private void handleDropCourse(boolean deadlinePassed) {
        // Redundant check for safety
        if (deadlinePassed) {
            JOptionPane.showMessageDialog(this,
                    "Cannot drop course - Deadline has Passed!\n\nContact department for special approval.",
                    "Deadline Passed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int row = coursesTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course to drop", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Extract Data
        int sectionId = (Integer) tableModel.getValueAt(row, 0);
        String courseCode = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm DROP for " + courseCode + "?\n\n" +
                        "This action cannot be undone.",
                "Confirm Drop",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Call API
            ServiceResult<String> result = registrationAPI.drop(currentUser, "N/A", sectionId);

            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(this,
                        "✓ Course " + courseCode + " dropped successfully!",
                        "Drop Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                loadRegisteredCourses(); // Refresh list
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌ " + result.getMessage(),
                        "Drop Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}