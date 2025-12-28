package edu.univ.erp.ui.student;

import edu.univ.erp.api.student.RegistrationAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.types.SectionRow;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyRegistrationsPanel extends JPanel {
    private JTable regTable;
    private DefaultTableModel tableModel;
    private boolean isMaintenance;
    private User currentUser;
    private JLabel infoLabel; // we can update it
    
    // Backend API
    private final RegistrationAPI registrationAPI = new RegistrationAPI();

    public MyRegistrationsPanel(boolean isMaintenance, User user) {
        this.isMaintenance = isMaintenance;
        this.currentUser = user;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("📋 My Registered Courses (Current Semester)");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        String[] columns = {"Course Code", "Title", "Credits", "Instructor", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        regTable = new JTable(tableModel);
        regTable.setRowHeight(25);
        regTable.getTableHeader().setReorderingAllowed(false);
        regTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(regTable), BorderLayout.CENTER);

        // Bottom Panel for Info + Button
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        
        infoLabel = new JLabel("Total Credits: -", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        infoLabel.setForeground(new Color(0, 100, 0));
        
        // Refresh
        JButton refreshBtn = new JButton("↻ Refresh List");
        refreshBtn.addActionListener(e -> loadRegistrations());
        // 

        bottomPanel.add(infoLabel, BorderLayout.CENTER);
        bottomPanel.add(refreshBtn, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);

        // Load Data
        loadRegistrations();
    }

    private void loadRegistrations() {
        if (currentUser == null) return;
        tableModel.setRowCount(0);

        ServiceResult<List<SectionRow>> result = registrationAPI.getRegistrations(currentUser);

        if (result.isSuccess()) {
            int totalCredits = 0;
            for (SectionRow row : result.getData()) {
                tableModel.addRow(new Object[]{
                    row.courseCode,
                    row.courseTitle,
                    row.credits,
                    row.instructorName,
                    "Active"
                });
                totalCredits += row.credits;
            }
            infoLabel.setText("Total Credits: " + totalCredits + " | To drop courses, use 'Add/Drop Courses' menu");
        } else {
            JOptionPane.showMessageDialog(this, "Error loading registrations: " + result.getMessage());
        }
    }
}