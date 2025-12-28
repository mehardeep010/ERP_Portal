package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.CourseMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date; // Added for Time Spinners
import java.util.List;

public class ManageSectionsPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable table;
    
    private final CourseMgmtAPI courseAPI = new CourseMgmtAPI();

    public ManageSectionsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("🏫 Manage Sections (Active Semester)");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        String[] columns = {"ID", "Course", "Title", "Instructor", "Room", "Cap"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        
        // Hide ID Column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton refreshBtn = new JButton("↻ Refresh List");
        JButton addBtn = new JButton("➕ Create Section");

        refreshBtn.addActionListener(e -> loadSections());
        addBtn.addActionListener(e -> showCreateSectionDialog());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(addBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        loadSections();
    }

    private void loadSections() {
        tableModel.setRowCount(0);
        ServiceResult<List<Section>> result = courseAPI.getAllSections();
        
        if (result.isSuccess()) {
            for (Section s : result.getData()) {
                tableModel.addRow(new Object[]{
                    s.getSectionId(),
                    s.getCourseCode(),
                    s.getCourseTitle(),
                    s.getInstructorName(),
                    s.getRoom(),
                    s.getCapacity()
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, 
                "Unable to load sections.\nSystem says: " + result.getMessage(), 
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCreateSectionDialog() {
        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        
        JTextField courseField = new JTextField();
        JTextField extField = new JTextField("A");
        JTextField instrField = new JTextField();
        JTextField roomField = new JTextField();
        JSpinner capSpinner = new JSpinner(new SpinnerNumberModel(40, 1, 200, 1));
        
        // Schedule Inputs
        String[] days = {"MON", "TUE", "WED", "THU", "FRI"};
        JComboBox<String> dayCombo = new JComboBox<>(days);
        
        JSpinner startSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "HH:mm");
        startSpinner.setEditor(startEditor);
        startSpinner.setValue(new Date());

        JSpinner endSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "HH:mm");
        endSpinner.setEditor(endEditor);
        endSpinner.setValue(new Date());

        JLabel termLabel = new JLabel("MONSOON 2025"); 

        panel.add(new JLabel("Course Code (e.g. CSE101):")); panel.add(courseField);
        panel.add(new JLabel("Section Code (e.g. A):"));    panel.add(extField);
        panel.add(new JLabel("Instructor ID (Optional):"));   panel.add(instrField);
        panel.add(new JLabel("Room:"));                       panel.add(roomField);
        panel.add(new JLabel("Capacity:"));                   panel.add(capSpinner);
        
        panel.add(new JLabel("Class Day:"));                  panel.add(dayCombo);
        panel.add(new JLabel("Start Time:"));                 panel.add(startSpinner);
        panel.add(new JLabel("End Time:"));                   panel.add(endSpinner);
        
        panel.add(new JLabel("Term:"));                       panel.add(termLabel);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create New Section", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String code = courseField.getText().trim();
            String ext = extField.getText().trim();
            String room = roomField.getText().trim();
            String instrStr = instrField.getText().trim();
            int cap = (Integer) capSpinner.getValue();
            
            String day = (String) dayCombo.getSelectedItem();
            Date sDate = (Date) startSpinner.getValue();
            Date eDate = (Date) endSpinner.getValue();
            
            // Format Time
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss");
            String startTimeStr = sdf.format(sDate);
            String endTimeStr = sdf.format(eDate);

            if (code.isEmpty() || room.isEmpty() || ext.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Missing Information:\nPlease enter Course Code, Section Code, and Room.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int instrId = 0;
                if (!instrStr.isEmpty()) {
                    instrId = Integer.parseInt(instrStr);
                }

                // Call API
                ServiceResult<String> res = courseAPI.createSection(
                    code, ext, instrId, room, cap, "MONSOON", 2025,
                    day, startTimeStr, endTimeStr
                );
                
                if (res.isSuccess()) {
                    JOptionPane.showMessageDialog(this, "✓ Section " + code + "-" + ext + " created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadSections();
                } else {
                    // Friendly failure message
                    String errorMsg = res.getMessage();
                    if(errorMsg.contains("Integrity constraint")) {
                        errorMsg = "Course Code '" + code + "' does not exist or Section '" + ext + "' is duplicate.";
                    }
                    JOptionPane.showMessageDialog(this, "❌ Creation Failed:\n" + errorMsg, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "⚠️ Invalid Instructor ID.\nPlease enter a number or leave it empty.", "Input Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}