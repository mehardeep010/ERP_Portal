package edu.univ.erp.ui.instructor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EnterGradesPanel extends JPanel {
    private JTable gradesTable;
    private DefaultTableModel tableModel;

    public EnterGradesPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel label = new JLabel("Enter Grades");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Name", "Quiz 1", "Quiz 2", "Final", "Total"};//TO EXTEND
        tableModel = new DefaultTableModel(columns, 0);

        gradesTable = new JTable(tableModel);
        gradesTable.setRowHeight(25);

        //FIRST 2 NON EDITABLE
        //REST CAN BE DONE
        for(int i=0; i<2; i++)
            tableModel.addColumn(columns[i]);
        for(int i=2; i<columns.length; i++)
            tableModel.addColumn(columns[i]);

        tableModel.addRow(new Object[]{"S1001", "MDSify", 90, 85, 0, 0});
        tableModel.addRow(new Object[]{"S1002", "kushagra258", 88, 80, 0, 0});

        add(new JScrollPane(gradesTable), BorderLayout.CENTER);

        JButton calcButton = new JButton("Calculate Totals");
        calcButton.addActionListener(e -> {
            //ALL THE EXCEL BACKEND LOGIC
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                try {
                    int q1 = Integer.parseInt(tableModel.getValueAt(r,2).toString());
                    int q2 = Integer.parseInt(tableModel.getValueAt(r,3).toString());
                    int fin = Integer.parseInt(tableModel.getValueAt(r,4).toString());
                    tableModel.setValueAt(q1+q2+fin, r,5);
                } catch (Exception ignored) {}
            }
        });
        add(calcButton, BorderLayout.SOUTH);
    }
}
