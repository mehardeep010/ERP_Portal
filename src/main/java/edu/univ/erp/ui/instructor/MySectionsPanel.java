package edu.univ.erp.ui.instructor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MySectionsPanel extends JPanel {
    private InstructorDashboard parentDashboard;

    public MySectionsPanel(InstructorDashboard parentDashboard) {
        this.parentDashboard = parentDashboard;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("📚 My Assigned Sections");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        String[] columns = {"Section", "Course", "Time", "Venue", "Enrolled Students"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tableModel.addRow(new Object[]{"CSE101-A", "Intro to Programming", "Mon/Wed 9AM", "LHC 101", 45});
        tableModel.addRow(new Object[]{"CSE101-B", "Intro to Programming", "Tue/Thu 2PM", "Tutorial Room 3", 38});
        tableModel.addRow(new Object[]{"MAT101-A", "Calculus I", "Mon/Wed 10AM", "LHC 102", 50});

        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }
}
