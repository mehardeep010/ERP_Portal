package edu.univ.erp.ui.student;

import edu.univ.erp.api.catalog.CatalogAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.student.RegistrationAPI;
import edu.univ.erp.api.types.SectionRow;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CourseCatalogPanel extends JPanel {
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private boolean isMaintenance;
    private StudentDashboard parentDashboard;

    // Backend APIs
    private final CatalogAPI catalogAPI = new CatalogAPI();
    private final RegistrationAPI registrationAPI = new RegistrationAPI();

    public CourseCatalogPanel(boolean isMaintenance, StudentDashboard parentDashboard) {
        this.isMaintenance = isMaintenance;
        this.parentDashboard = parentDashboard;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("📚 Course Catalog");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // Columns matches Partner's UI + Hidden ID column for logic
        // "Available" and "Status" are calculated from API data
        String[] columns = {"ID", "Code", "Title", "Credits", "Instructor", "Capacity", "Enrolled", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(25);
        courseTable.getTableHeader().setReorderingAllowed(false);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Hide the ID column (Index 0) but keep it for API calls
        courseTable.getColumnModel().getColumn(0).setMinWidth(0);
        courseTable.getColumnModel().getColumn(0).setMaxWidth(0);
        courseTable.getColumnModel().getColumn(0).setWidth(0);

        add(new JScrollPane(courseTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Register for Selected Course");
        
        // Disable button if maintenance mode is ON
        addBtn.setEnabled(!isMaintenance);
        addBtn.addActionListener(e -> handleRegisterCourse());
        
        JButton refreshBtn = new JButton("Refresh Catalog");
        refreshBtn.addActionListener(e -> loadCatalog());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(addBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Initial Load
        loadCatalog();
    }

    private void loadCatalog() {
        tableModel.setRowCount(0);
        
        // Hardcoded term for now, or could come from SystemSettings if API exposes it
        ServiceResult<List<SectionRow>> result = catalogAPI.getCatalog("MONSOON", 2025);

        if (result.isSuccess()) {
            for (SectionRow s : result.getData()) {
                int available = s.capacity - s.enrolled;
                // Assuming SectionRow has a 'credits' field added to backend as discussed
                // If not available yet, default to 4
                int credits = (s.credits > 0) ? s.credits : 4; 

                tableModel.addRow(new Object[]{
                    s.sectionId,       // Hidden ID
                    s.courseCode,
                    s.courseTitle,
                    credits,
                    s.instructorName,
                    s.capacity,
                    s.enrolled,
                    Math.max(0, available)
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error loading catalog: " + result.getMessage());
        }
    }

    private void handleRegisterCourse() {
        int row = courseTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course to register", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Extract Data from Table
        int sectionId = (Integer) tableModel.getValueAt(row, 0); 
        String courseCode = (String) tableModel.getValueAt(row, 1);
        String credits = tableModel.getValueAt(row, 3).toString();
        String instructor = (String) tableModel.getValueAt(row, 4);
        int available = (Integer) tableModel.getValueAt(row, 7);

        // 2. Pre-check: Capacity (Visual only, API does real check)
        if (available <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Sorry! Course " + courseCode + " is FULL.\n\nNo seats available.",
                    "Course Full",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. Confirm
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm Registration for " + courseCode + "?\n\n" +
                        "Credits: " + credits + "\n" +
                        "Instructor: " + instructor,
                "Confirm Registration",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            User user = parentDashboard.getCurrentUser();
            
            // 4. Call API
            // We pass "N/A" for RollNo because RegistrationAPI/StudentService 
            // looks up the Student Profile using the User ID.
            ServiceResult<String> result = registrationAPI.register(user, "N/A", sectionId);

            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(this,
                        "✓ Successfully registered for " + courseCode + "!",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                loadCatalog(); // Refresh to update enrollment counts
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌ " + result.getMessage(),
                        "Registration Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}