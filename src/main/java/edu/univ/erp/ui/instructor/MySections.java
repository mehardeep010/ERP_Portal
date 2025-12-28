package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.instructor.InstructorSectionMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MySections extends JPanel {
    private InstructorDashboard parentDashboard;
    private DefaultTableModel tableModel;
    
    // Backend API
    private final InstructorSectionMgmtAPI sectionAPI = new InstructorSectionMgmtAPI();

    public MySections(InstructorDashboard parentDashboard, User user) {
        this.parentDashboard = parentDashboard;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("📚 My Assigned Sections");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        String[] columns = {"Section", "Course Title", "Room", "Enrolled", "Semester"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);

        add(new JScrollPane(table), BorderLayout.CENTER);
        
        JButton refreshBtn = new JButton("Refresh List");
        refreshBtn.addActionListener(e -> loadSections(user));
        add(refreshBtn, BorderLayout.SOUTH);

        loadSections(user);
    }

    private void loadSections(User user) {
        tableModel.setRowCount(0);
        ServiceResult<List<Section>> result = sectionAPI.getMySections(user);
        
        if (result.isSuccess()) {
            for (Section s : result.getData()) {
                tableModel.addRow(new Object[]{
                    s.getCourseCode(),      // 
                    s.getCourseTitle(),     // From JOIN in DAO
                    s.getRoom(),
                    s.getEnrollCount() + "/" + s.getCapacity(),
                    s.getSemester() + " " + s.getYear()
                });
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error: " + result.getMessage());
        }
    }
}