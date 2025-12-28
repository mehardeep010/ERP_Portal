package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.UserMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Instructor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageInstructorPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable table;
    private final UserMgmtAPI userMgmtAPI = new UserMgmtAPI();

    public ManageInstructorPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("👨‍🏫 Manage Instructors");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        // Added Hidden "Username" column at end for API calls
        String[] columns = {"User ID", "Name", "Department", "Status", "Username"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        
        // Hide Username column
        table.getColumnModel().getColumn(4).setMinWidth(0);
        table.getColumnModel().getColumn(4).setMaxWidth(0);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton viewBtn = new JButton("👁️ View");
        JButton unlockBtn = new JButton("🔓 Unlock");
        JButton deleteBtn = new JButton("🗑️ Delete");
        JButton refreshBtn = new JButton("↻ Refresh");
        
        viewBtn.addActionListener(e -> viewInstructorDetails());
        unlockBtn.addActionListener(e -> unlockInstructor());
        deleteBtn.addActionListener(e -> deleteInstructor());
        refreshBtn.addActionListener(e -> loadInstructors());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(unlockBtn);
        buttonPanel.add(deleteBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        loadInstructors();
    }
    
    private void loadInstructors() {
        tableModel.setRowCount(0);
        ServiceResult<List<Instructor>> result = userMgmtAPI.getAllInstructors();
        if (result.isSuccess()) {
            for (Instructor i : result.getData()) {
                tableModel.addRow(new Object[]{
                    i.getUserId(),
                    i.getName(),
                    i.getDepartment(),
                    i.getStatus(),
                    i.getUsername() // Hidden
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error: " + result.getMessage());
        }
    }

    private void viewInstructorDetails() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        JOptionPane.showMessageDialog(this, 
            "Name: " + tableModel.getValueAt(row, 1) + "\nDept: " + tableModel.getValueAt(row, 2), 
            "Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void unlockInstructor() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an instructor", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String username = (String) tableModel.getValueAt(row, 4); // Hidden col
        String status = (String) tableModel.getValueAt(row, 3);

        if (!"LOCKED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Account is not locked.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Unlock " + username + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            userMgmtAPI.unlockUser(username);
            loadInstructors();
            JOptionPane.showMessageDialog(this, "Unlocked!");
        }
    }

    private void deleteInstructor() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an instructor", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String username = (String) tableModel.getValueAt(row, 4); // Hidden col
        
        if (JOptionPane.showConfirmDialog(this, "Delete " + username + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            userMgmtAPI.deleteUser(username);
            loadInstructors();
            JOptionPane.showMessageDialog(this, "Deleted!");
        }
    }
}