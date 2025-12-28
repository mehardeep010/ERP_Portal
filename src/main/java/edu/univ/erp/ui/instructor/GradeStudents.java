package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.instructor.GradingAPI;
import edu.univ.erp.api.instructor.InstructorSectionMgmtAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GradeStudents extends JPanel {
    private InstructorDashboard parentDashboard;
    private User currentUser;
    
    private JComboBox<String> sectionCombo; 
    private Map<String, Integer> sectionMap = new HashMap<>(); 
    
    private DefaultTableModel tableModel;
    private JTable table;
    
    // RAM Storage for setup 
    private Map<String, String[]> componentMap = new HashMap<>();
    private Map<String, Double[]> weightageMap = new HashMap<>();
    
    // Map Table Row Index -> Enrollment ID (Primary Key)
    private Map<Integer, Integer> rowToEnrollmentId = new HashMap<>();
    
    private JButton enterScoresBtn;
    private String currentSectionName;
    
    // APIs
    private final GradingAPI gradingAPI = new GradingAPI();
    private final InstructorSectionMgmtAPI sectionAPI = new InstructorSectionMgmtAPI();

    public GradeStudents(InstructorDashboard parentDashboard, User user) {
        this.currentUser = user;
        this.parentDashboard = parentDashboard;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Panel: Section Selector
        JPanel topPanel = new JPanel();
        JLabel selectLabel = new JLabel("Select Section:");
        
        sectionCombo = new JComboBox<>();
        loadSectionsIntoCombo();
        
        sectionCombo.addActionListener(e -> {
            currentSectionName = (String) sectionCombo.getSelectedItem();
            loadSectionData();
        });

        topPanel.add(selectLabel);
        topPanel.add(sectionCombo);
        add(topPanel, BorderLayout.NORTH);

        // 2. Center Panel: Student Table
        String[] columns = {"Student ID", "Name", "Final Score", "Grade"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        
        // Disable column reordering (Partner's preference)
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JLabel("Grade Students"), BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // 3. Bottom Panel: Actions
        JPanel buttonPanel = new JPanel();
        JButton setupBtn = new JButton("Setup Grading Components");
        enterScoresBtn = new JButton("Enter Student Scores");
        JButton exportBtn = new JButton("Export to CSV");
        
        enterScoresBtn.setEnabled(false);

        setupBtn.addActionListener(e -> setupGradingComponents());
        enterScoresBtn.addActionListener(e -> enterScores());
        exportBtn.addActionListener(e -> exportToCSV());

        buttonPanel.add(setupBtn);
        buttonPanel.add(enterScoresBtn);
        buttonPanel.add(exportBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Trigger first load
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
                // Format: "CSE101 (MONSOON)"
                String displayName = s.getCourseCode() + " (" + s.getSemester() + ")";
                sectionCombo.addItem(displayName);
                sectionMap.put(displayName, s.getSectionId());
            }
        }
    }

    private void loadSectionData() {
        if (currentSectionName == null) return;
        Integer sectionId = sectionMap.get(currentSectionName);
        if (sectionId == null) return;
        
        if (!componentMap.containsKey(currentSectionName)) {
             // Fetch setup from DB
             Map<String, Double> dbConfig = gradingAPI.getGradingConfig(sectionId); 
             if (dbConfig != null && !dbConfig.isEmpty()) {
                 componentMap.put(currentSectionName, dbConfig.keySet().toArray(new String[0]));
                 weightageMap.put(currentSectionName, dbConfig.values().toArray(new Double[0]));
             }
        }

        tableModel.setRowCount(0);
        rowToEnrollmentId.clear();
        
        ServiceResult<List<Enrollment>> result = gradingAPI.getStudentsInSection(currentUser, sectionId);
        
        if (result.isSuccess()) {
            int rowIndex = 0;
            for (Enrollment e : result.getData()) {
                tableModel.addRow(new Object[]{
                    e.getStudentRoll(),
                    e.getStudentName(),
                    e.getFinalMarks(),
                    e.getGrade()
                });
                rowToEnrollmentId.put(rowIndex++, e.getEnrollmentId());
            }
            
            // Restore columns if components exist
            if (componentMap.containsKey(currentSectionName)) {
                updateTableColumns();
                enterScoresBtn.setEnabled(true);
                
            } else {
                tableModel.setColumnIdentifiers(new String[]{"Student ID", "Name", "Final Score", "Grade"});
                enterScoresBtn.setEnabled(false);
            }
        }
    }

    private void setupGradingComponents() {
        if (currentSectionName == null) return;

        // Maintenance Check
        if (parentDashboard.isMaintenanceMode()) {
            JOptionPane.showMessageDialog(this, "Cannot edit during maintenance mode!", "Maintenance", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Step 1: Count
        JPanel numPanel = new JPanel();
        JSpinner numSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        numPanel.add(new JLabel("Number of Components:"));
        numPanel.add(numSpinner);

        int result = JOptionPane.showConfirmDialog(this, numPanel, "Setup Grading Components - Step 1", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        int numComponents = (Integer) numSpinner.getValue();
        String[] components = new String[numComponents];
        Double[] weightages = new Double[numComponents];

        // Step 2: Names & Weights
        JPanel componentPanel = new JPanel(new GridLayout(numComponents, 2, 15, 15));
        componentPanel.setBorder(BorderFactory.createTitledBorder("Define Components and Weightages"));

        JTextField[] nameFields = new JTextField[numComponents];
        JTextField[] weightFields = new JTextField[numComponents];

        for (int i = 0; i < numComponents; i++) {
            nameFields[i] = new JTextField("Component " + (i + 1), 15);
            weightFields[i] = new JTextField(String.format("%.1f", 100.0 / numComponents), 10);

            componentPanel.add(new JLabel("Component " + (i + 1) + " Name:"));
            componentPanel.add(nameFields[i]);
            componentPanel.add(new JLabel("Weightage %:"));
            componentPanel.add(weightFields[i]);
        }

        result = JOptionPane.showConfirmDialog(this, componentPanel, "Setup Grading Components - Step 2", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        // Validation & Save
        double totalWeight = 0;
        try {
            for (int i = 0; i < numComponents; i++) {
                components[i] = nameFields[i].getText().trim();
                weightages[i] = Double.parseDouble(weightFields[i].getText());
                totalWeight += weightages[i];
            }

            if (Math.abs(totalWeight - 100.0) > 0.01) {
                JOptionPane.showMessageDialog(this, "Total weightage must equal 100%!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Save to memory map
            componentMap.put(currentSectionName, components);
            weightageMap.put(currentSectionName, weightages);

            updateTableColumns();
            enterScoresBtn.setEnabled(true);
            JOptionPane.showMessageDialog(this, "✓ Components set up successfully!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTableColumns() {
        String[] components = componentMap.getOrDefault(currentSectionName, new String[]{});

        String[] newColumns = new String[components.length + 3];
        newColumns[0] = "Student ID";
        newColumns[1] = "Name";
        for (int i = 0; i < components.length; i++) {
            newColumns[i + 2] = components[i] + " (out of 10)";
        }
        newColumns[components.length + 2] = "Grade";

        tableModel.setColumnIdentifiers(newColumns);
        loadSectionData(); // Refresh rows to match columns
    }

    private void enterScores() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] components = componentMap.getOrDefault(currentSectionName, new String[]{});
        Double[] weightages = weightageMap.getOrDefault(currentSectionName, new Double[]{});
        
        JPanel panel = new JPanel(new GridLayout(components.length + 1, 2, 15, 15)); // +1 row for Max Score
        panel.setBorder(BorderFactory.createTitledBorder("Enter Scores for " + tableModel.getValueAt(row, 1)));

        // 1. Add Max Score Field
        JTextField maxField = new JTextField("10.0");
        panel.add(new JLabel("Max Score (for all below):"));
        panel.add(maxField);

        JTextField[] scoreFields = new JTextField[components.length];
        for (int i = 0; i < components.length; i++) {
            scoreFields[i] = new JTextField("0.0", 10);
            panel.add(new JLabel(components[i] + ":"));
            panel.add(scoreFields[i]);
        }

        int result = JOptionPane.showConfirmDialog(this, panel, "Enter Student Scores", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Integer sectionId = sectionMap.get(currentSectionName);
            Integer enrollmentId = rowToEnrollmentId.get(row);
            
            try {
                // 2. Parse Max Score
                double maxScore = Double.parseDouble(maxField.getText());
                if (maxScore <= 0) throw new NumberFormatException("Max score must be positive");

                for (int i = 0; i < components.length; i++) {
                    double score = Double.parseDouble(scoreFields[i].getText());
                    
                    
                    gradingAPI.updateScore(currentUser, sectionId, enrollmentId, components[i], score, maxScore, weightages[i].intValue());
                    
                    // Update table cell
                    tableModel.setValueAt(String.format("%.2f", score), row, i + 2);
                }

                gradingAPI.computeFinals(currentUser, sectionId);
                loadSectionData();
                JOptionPane.showMessageDialog(this, "✓ Scores saved and grade calculated!");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportToCSV() {
        //  wrapped in try-catch
        try {
            StringBuilder csv = new StringBuilder();
            // Headers
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                csv.append(tableModel.getColumnName(i)).append(i < tableModel.getColumnCount() -1 ? "," : "");
            }
            csv.append("\n");
            // Rows
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    Object val = tableModel.getValueAt(i, j);
                    csv.append(val != null ? val.toString() : "").append(j < tableModel.getColumnCount() -1 ? "," : "");
                }
                csv.append("\n");
            }
            
            String fileName = "grades_" + System.currentTimeMillis() + ".csv";
            java.io.FileWriter writer = new java.io.FileWriter(fileName);
            writer.write(csv.toString());
            writer.close();
            JOptionPane.showMessageDialog(this, "Saved to " + fileName);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Export Failed: " + e.getMessage());
        }
    }
}