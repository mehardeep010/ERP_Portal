package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.CourseMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Course;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageCoursesPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable table;
    private final CourseMgmtAPI courseAPI = new CourseMgmtAPI();

    public ManageCoursesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("📚 Manage Courses (Catalog Definitions)");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        String[] columns = {"Code", "Title", "Credits", "Department"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("➕ Add New Course");
        JButton refreshBtn = new JButton("↻ Refresh");

        addBtn.addActionListener(e -> showAddCourseDialog());
        refreshBtn.addActionListener(e -> loadCourses());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(addBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        loadCourses();
    }
    
    private void loadCourses() {
        tableModel.setRowCount(0);
        ServiceResult<List<Course>> result = courseAPI.getAllCourses();
        if (result.isSuccess()) {
            for (Course c : result.getData()) {
                tableModel.addRow(new Object[]{c.getCode(), c.getTitle(), c.getCredits(), c.getDepartment()});
            }
        }
    }

    private void showAddCourseDialog() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        
        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        JSpinner creditsSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 10, 1));
        
        // REPURPOSED: UI label said "Instructor", but DB needs "Department" for a Course.
        JTextField deptField = new JTextField(); 
        
        // DISABLED: UI had "Capacity", but that belongs to Sections.
        JLabel capLabel = new JLabel("N/A (Set in Sections)");
        capLabel.setForeground(Color.GRAY);

        panel.add(new JLabel("Course Code (e.g. CSE101):"));
        panel.add(codeField);
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Credits:"));
        panel.add(creditsSpinner);
        panel.add(new JLabel("Department:")); // Corrected Label
        panel.add(deptField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capLabel);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Course", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String code = codeField.getText().trim();
            String title = titleField.getText().trim();
            int credits = (Integer) creditsSpinner.getValue();
            String dept = deptField.getText().trim();

            if (code.isEmpty() || title.isEmpty() || dept.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Code, Title and Department are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ServiceResult<String> createResult = courseAPI.createCourse(code, title, credits, dept);
            if (createResult.isSuccess()) {
                JOptionPane.showMessageDialog(this, "✓ " + createResult.getMessage());
                loadCourses();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error: " + createResult.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}