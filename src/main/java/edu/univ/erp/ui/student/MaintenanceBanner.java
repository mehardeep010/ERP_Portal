package edu.univ.erp.ui.student;

import javax.swing.*;
import java.awt.*;

public class MaintenanceBanner extends JPanel {
    public MaintenanceBanner() {
        setBackground(new Color(255, 235, 59));
        JLabel label = new JLabel("🔴 SYSTEM UNDER MAINTENANCE: All pages are view-only. No edits allowed.", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(Color.BLACK);
        setLayout(new BorderLayout());
        add(label, BorderLayout.CENTER);
        setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(255, 140, 0)));
        setPreferredSize(new Dimension(0, 50));
    }
}
