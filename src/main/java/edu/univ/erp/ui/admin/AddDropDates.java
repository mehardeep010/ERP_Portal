package edu.univ.erp.ui.admin;

import edu.univ.erp.api.maintenance.MaintenanceAPI;
import edu.univ.erp.api.common.ServiceResult;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;


public class AddDropDates extends JPanel {
    
    private final MaintenanceAPI maintenanceAPI = new MaintenanceAPI();

    public AddDropDates() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titleLabel = new JLabel("Set Add/Drop Period");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add/Drop Dates"));

        // 
        JLabel startLabel = new JLabel("Start Date:");
        JSpinner startSpinner = new JSpinner(new SpinnerDateModel());
        startSpinner.setEditor(new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd"));
        // Set current value from API
        startSpinner.setValue(java.sql.Date.valueOf(maintenanceAPI.getAddDropStartDate()));

        JLabel endLabel = new JLabel("End Date:");
        JSpinner endSpinner = new JSpinner(new SpinnerDateModel());
        endSpinner.setEditor(new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd"));
        // Set current value from API
        endSpinner.setValue(java.sql.Date.valueOf(maintenanceAPI.getAddDropDeadline()));
        // 

        JLabel statusLabel = new JLabel("Current Status:");
        JLabel statusValue = new JLabel(maintenanceAPI.getAddDropStatus());
        statusValue.setFont(new Font("Arial", Font.BOLD, 12));
        statusValue.setForeground(new Color(0, 100, 0));

        formPanel.add(startLabel);
        formPanel.add(startSpinner); // 
        formPanel.add(endLabel);
        formPanel.add(endSpinner);   // 
        formPanel.add(statusLabel);
        formPanel.add(statusValue);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton setBtn = new JButton("✓ Set Dates");
        JButton resetBtn = new JButton("↻ Refresh");

        setBtn.addActionListener(e -> {
            try {
                // --
                java.util.Date sDate = (java.util.Date) startSpinner.getValue();
                java.util.Date eDate = (java.util.Date) endSpinner.getValue();
                
                LocalDate startDate = new java.sql.Date(sDate.getTime()).toLocalDate();
                LocalDate endDate = new java.sql.Date(eDate.getTime()).toLocalDate();
                // --

                if (startDate.isAfter(endDate)) {
                    JOptionPane.showMessageDialog(this, "Start date must be before end date!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                maintenanceAPI.setAddDropDates(startDate, endDate);
                statusValue.setText(maintenanceAPI.getAddDropStatus());
                JOptionPane.showMessageDialog(this, "✓ Dates updated!");
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving dates: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ...  resetBtn logic        
        buttonPanel.add(setBtn);
        buttonPanel.add(resetBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}