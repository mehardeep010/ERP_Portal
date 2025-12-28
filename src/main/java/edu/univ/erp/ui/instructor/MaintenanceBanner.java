package edu.univ.erp.ui.instructor;

import javax.swing.*;
import java.awt.*;

public class MaintenanceBanner extends JPanel {
    public MaintenanceBanner() {
        setBackground(new Color(255, 235, 59));
        JLabel label = new JLabel(" System Under Maintenance: Student/Instructor pages are view-only", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(Color.BLACK);
        setLayout(new BorderLayout());
        add(label, BorderLayout.CENTER);
        setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(255, 193, 7)));
    }
}
