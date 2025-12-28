package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.UserMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageStudentsPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable table;
    
    private final UserMgmtAPI userMgmtAPI = new UserMgmtAPI();

    public ManageStudentsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("👥 Manage Students");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        String[] columns = {"Roll No", "Name", "Program", "Branch", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton viewBtn = new JButton("👁️ View Details");
        JButton unlockBtn = new JButton("🔓 Unlock Account");
        JButton deleteBtn = new JButton("🗑️ Delete Student");
        JButton refreshBtn = new JButton("↻ Refresh");
        
        viewBtn.addActionListener(e -> viewStudentDetails());
        unlockBtn.addActionListener(e -> unlockStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        refreshBtn.addActionListener(e -> loadStudents());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(unlockBtn);
        buttonPanel.add(deleteBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        loadStudents();
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        ServiceResult<List<Student>> result = userMgmtAPI.getAllStudents();
        
        if (result.isSuccess()) {
            for (Student s : result.getData()) {
                tableModel.addRow(new Object[]{
                    s.getRollNo(),
                    s.getName(),
                    s.getProgram(),
                    s.getBranch(),
                    s.getStatus()
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error: " + result.getMessage());
        }
    }

    private void viewStudentDetails() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rollNo = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        JOptionPane.showMessageDialog(this, "Student: " + name + "\nRoll No: " + rollNo, "Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void unlockStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to unlock", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String rollNo = (String) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 4);

        if (!"LOCKED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "This account is not locked.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Unlock account for " + rollNo + "?", "Confirm Unlock", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            ServiceResult<String> result = userMgmtAPI.unlockUser(rollNo);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(this, "✓ Account Unlocked!");
                loadStudents(); // Refresh table to see status change
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error: " + result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to delete", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String rollNo = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "⚠️ PERMANENTLY DELETE student " + rollNo + "?\nThis will remove all their enrollments and grades.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            ServiceResult<String> result = userMgmtAPI.deleteUser(rollNo);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(this, "✓ Student Deleted!");
                loadStudents();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error: " + result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}