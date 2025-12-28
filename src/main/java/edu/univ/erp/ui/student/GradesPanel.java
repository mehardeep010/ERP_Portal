package edu.univ.erp.ui.student;

import edu.univ.erp.api.reports.TranscriptAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.types.StudentGradeRow;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GradesPanel extends JPanel {
    private JComboBox<String> semesterCombo;
    private JTable gradesTable;
    private DefaultTableModel tableModel;
    private JLabel sgpaLabel;
    private boolean isMaintenance;
    private User currentUser;

    private final TranscriptAPI transcriptAPI = new TranscriptAPI();
    
    // RAM cache to allow fast filtering without re-querying DB
    private List<StudentGradeRow> allRecords = new ArrayList<>();

    public GradesPanel(boolean isMaintenance, User user) {
        this.isMaintenance = isMaintenance;
        this.currentUser = user;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("📊 My Grades - Semester Wise");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        // 1. Selector Panel
        JPanel selectorPanel = new JPanel();
        selectorPanel.add(new JLabel("Select Semester:"));
        
        semesterCombo = new JComboBox<>();
        semesterCombo.addActionListener(e -> filterGradesBySemester());
        selectorPanel.add(semesterCombo);

        JButton downloadBtn = new JButton("📥 Download Transcript");
        downloadBtn.setEnabled(!isMaintenance);
        downloadBtn.addActionListener(e -> downloadTranscript());
        selectorPanel.add(downloadBtn);

        // Layout Top
        add(titleLabel, BorderLayout.NORTH);
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(selectorPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.PAGE_START);

        // 2. Table Setup (Matches Partner's Design)
        String[] columns = {"Subject", "Component", "Score", "Grade"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        gradesTable = new JTable(tableModel);
        gradesTable.setRowHeight(25);
        gradesTable.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(gradesTable), BorderLayout.CENTER);

        // 3. Footer Summary
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Semester Summary"));
        
        sgpaLabel = new JLabel("SGPA: -");
        sgpaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        summaryPanel.add(sgpaLabel);
        
        // Placeholder for credits calc (could be implemented if Course data is rich enough)
        summaryPanel.add(new JLabel("Credits Earned: -")); 
        
        add(summaryPanel, BorderLayout.SOUTH);

        // 4. Initial Fetch
        fetchAndPopulate();
    }

    private void fetchAndPopulate() {
        if (currentUser == null) return;

        // Uses the NEW API method that queries the 'grades' table
        ServiceResult<List<StudentGradeRow>> result = transcriptAPI.viewDetailedGrades(currentUser);
        
        if (result.isSuccess()) {
            this.allRecords = result.getData();
            
            // Logic: Populate dropdown with unique semesters found in data
            semesterCombo.removeAllItems();
            List<String> semesters = allRecords.stream()
                .map(r -> r.getSemester() + " " + r.getYear())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
            
            for(String sem : semesters) {
                semesterCombo.addItem(sem);
            }
            
            // Auto-select first item
            if (semesterCombo.getItemCount() > 0) {
                semesterCombo.setSelectedIndex(0);
            }
        }
    }

    private void filterGradesBySemester() {
        String selectedSem = (String) semesterCombo.getSelectedItem();
        if (selectedSem == null) return;

        tableModel.setRowCount(0);

        for (StudentGradeRow row : allRecords) {
            String rowSem = row.getSemester() + " " + row.getYear();
            
            if (rowSem.equals(selectedSem)) {
                // Format: "25.00 / 30.00"
                String scoreStr = String.format("%.2f / %.2f", row.getScore(), row.getMaxScore());
                
                // Show Final Grade if available (e.g. "A"), else "-"
                String gradeDisplay = (row.getFinalGradeLetter() != null) ? row.getFinalGradeLetter() : "-";

                tableModel.addRow(new Object[]{
                    row.getCourseCode(),
                    row.getComponent(), // Fetched from 'grades' table
                    scoreStr,
                    gradeDisplay
                });
            }
        }
    }

    private void downloadTranscript() {
        try {
            String downloadDir = System.getProperty("user.home") + File.separator + "Downloads";
            String fileName = "Transcript_" + currentUser.getUsername() + ".txt";
            File file = new File(downloadDir, fileName);

            FileWriter writer = new FileWriter(file);
            writer.write("OFFICIAL TRANSCRIPT\n");
            writer.write("Student: " + currentUser.getUsername() + "\n");
            writer.write("--------------------------------------------------\n");
            writer.write(String.format("%-10s %-20s %-15s %s\n", "Code", "Component", "Score", "Final Grade"));
            
            for (StudentGradeRow row : allRecords) {
                writer.write(String.format("%-10s %-20s %-15s %s\n", 
                    row.getCourseCode(), 
                    row.getComponent(), 
                    row.getScore(), 
                    row.getFinalGradeLetter()));
            }
            writer.close();
            JOptionPane.showMessageDialog(this, "Saved to " + file.getAbsolutePath());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}