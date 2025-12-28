package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.instructor.GradingAPI;
import edu.univ.erp.api.instructor.InstructorSectionMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.util.*;
import java.util.List;

public class GradeStats extends JPanel {
    private InstructorDashboard parentDashboard;
    private JComboBox<String> sectionCombo;
    private DefaultTableModel tableModel;
    private JTable table;
    private User currentUser;
    
    // Map
    private Map<String, Integer> sectionMap = new HashMap<>();
    
    // APIs
    private final GradingAPI gradingAPI = new GradingAPI();
    private final InstructorSectionMgmtAPI sectionAPI = new InstructorSectionMgmtAPI();

    public GradeStats(InstructorDashboard parentDashboard, User user) {
        this.parentDashboard = parentDashboard;
        this.currentUser = user; 
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Panel: Section Selector
        JPanel topPanel = new JPanel();
        JLabel selectLabel = new JLabel("Select Section:");
        sectionCombo = new JComboBox<>();
        
        // Load sections
        loadSectionsIntoCombo();
        
        sectionCombo.addActionListener(e -> updateStatistics());

        topPanel.add(selectLabel);
        topPanel.add(sectionCombo);
        add(topPanel, BorderLayout.NORTH);

        // 2. Center Panel: Stats Table
        String[] columns = {"Metric", "Value"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Bottom Panel: Export
        JPanel buttonPanel = new JPanel();
        JButton exportBtn = new JButton("📊 Export Statistics");
        exportBtn.addActionListener(e -> exportStatistics());
        buttonPanel.add(exportBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Trigger initial load
        if (sectionCombo.getItemCount() > 0) {
            sectionCombo.setSelectedIndex(0);
        }
    }
    
    private void loadSectionsIntoCombo() {
        sectionCombo.removeAllItems();
        sectionMap.clear();
        
        ServiceResult<List<Section>> result = sectionAPI.getMySections(currentUser);
        if (result.isSuccess()) {
            for (Section s : result.getData()) {
                String displayName = s.getCourseCode() + " (" + s.getSemester() + ")";
                sectionCombo.addItem(displayName);
                sectionMap.put(displayName, s.getSectionId());
            }
        }
    }

    private void updateStatistics() {
        String name = (String) sectionCombo.getSelectedItem();
        if (name == null) return;
        Integer sectionId = sectionMap.get(name);
        
        ServiceResult<List<Enrollment>> result = gradingAPI.getStudentsInSection(currentUser, sectionId);
        
        if (result.isSuccess()) {
            List<Enrollment> students = result.getData();
            
            Double max = 0.0;
            Double min = 100.0; // Start high
            Double sum = 0.0;
            int count = 0;
            
            for (Enrollment e : students) {
                // Only count students who have a final mark
                if (e.getFinalMarks() != null) {
                    double val = e.getFinalMarks().doubleValue();
                    if (val > max) max = val;
                    if (val < min) min = val;
                    sum += val;
                    count++;
                }
            }
            
            // Handle empty class case
            double avg = (count > 0) ? (sum / count) : 0.0;
            if (count == 0) min = 0.0;

            tableModel.setRowCount(0);
            tableModel.addRow(new Object[]{"Maximum Score", String.format("%.2f", max)});
            tableModel.addRow(new Object[]{"Minimum Score", String.format("%.2f", min)});
            tableModel.addRow(new Object[]{"Average Score", String.format("%.2f", avg)});
            tableModel.addRow(new Object[]{"Total Graded", String.valueOf(count)});
            tableModel.addRow(new Object[]{"Total Enrolled", String.valueOf(students.size())});
        }
    }
    
    private void exportStatistics() {
        // Simple CSV Export Logic
        try {
            String sectionName = (String) sectionCombo.getSelectedItem();
            String fileName = "statistics_" + sectionName + ".csv";
            
            FileWriter writer = new FileWriter(fileName);
            writer.write(sectionName + " Statistics\n\n");
            
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                writer.write(tableModel.getValueAt(i, 0) + "," + tableModel.getValueAt(i, 1) + "\n");
            }
            writer.close();
            
            JOptionPane.showMessageDialog(this, "✓ Exported to " + fileName);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Export Failed: " + e.getMessage());
        }
    }
}