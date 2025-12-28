package edu.univ.erp.ui.instructor;

import javax.swing.*;
import java.awt.*;

public class StatsPanel extends JPanel {
    public StatsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("Class Statistics");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label, BorderLayout.NORTH);

        JTextArea area = new JTextArea(
                "Average Score (CSE101-A): 85\n" +
                        "Median Score (CSE101-A): 84\n" +
                        "Number of Students: 40\n\n" +
                        "Average Score (MAT201-B): 76\n" +
                        "Median Score (MAT201-B): 74\n" +
                        "Number of Students: 32"
        );
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 16));
        add(new JScrollPane(area), BorderLayout.CENTER);
    }
}
