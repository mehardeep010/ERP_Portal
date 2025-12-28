package edu.univ.erp.ui.admin;

import javax.swing.*;
import java.awt.*;

public class MaintenanceBanner extends JPanel {
    public MaintenanceBanner() {
        setBackground(new Color(255, 235, 59)); // Bright yellow
        JLabel notice = new JLabel(" System Under Maintenance: Student/Instructor pages are view-only", SwingConstants.CENTER);
        notice.setForeground(Color.BLACK);
        notice.setFont(new Font("Arial", Font.BOLD, 16));
        setLayout(new BorderLayout());
        add(notice, BorderLayout.CENTER);
        setBorder(BorderFactory.createMatteBorder(0,0,2,0, new Color(255, 193, 7)));
    }
}
