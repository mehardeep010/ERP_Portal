package edu.univ.erp.ui.student;

import edu.univ.erp.api.student.TimetableAPI;
import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.Map;

public class TimetablePanel extends JPanel {
    private JComboBox<String> semesterCombo;
    private JTable timetableTable;
    private DefaultTableModel tableModel;
    private boolean isMaintenance;
    private User currentUser;
    
    private final TimetableAPI timetableAPI = new TimetableAPI();
    
    // Store fetched data
    private Map<String, String[][]> semesterTimetables;

    public TimetablePanel(boolean isMaintenance, User user) {
        this.isMaintenance = isMaintenance;
        this.currentUser = user;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("📅 My Weekly Timetable");
        label.setFont(new Font("Arial", Font.BOLD, 18));

        // Top Panel: Semester Selector
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Select Semester:"));
        
        semesterCombo = new JComboBox<>();
        semesterCombo.addActionListener(e -> {
            String selected = (String) semesterCombo.getSelectedItem();
            if (selected != null) loadTimetableGrid(selected);
        });

        topPanel.add(semesterCombo);

        add(label, BorderLayout.NORTH);
        add(topPanel, BorderLayout.PAGE_START);

        // Table Setup
        String[] cols = {"Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        tableModel = new DefaultTableModel(new Object[0][6], cols);

        timetableTable = new JTable(tableModel) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        timetableTable.setRowHeight(40); // Slightly taller for readability
        timetableTable.getTableHeader().setReorderingAllowed(false);
        timetableTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // --- PARTNER'S CUSTOM RENDERER (Preserved) ---
        // Colors cells Blue if they have text (a class), White if empty
        timetableTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Column 0 is Time labels (keep white/gray). Columns 1-5 are days.
                if (column > 0 && value != null && !value.toString().isEmpty()) {
                    c.setBackground(new Color(52, 152, 219)); // Partner's Blue
                    c.setForeground(Color.WHITE);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                    setHorizontalAlignment(SwingConstants.CENTER);
                }
                return c;
            }
        });

        add(new JScrollPane(timetableTable), BorderLayout.CENTER);

        JLabel readonlyLabel = new JLabel("🔒 Timetable is READ-ONLY (managed by admin)", SwingConstants.CENTER);
        readonlyLabel.setForeground(Color.RED);
        readonlyLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        add(readonlyLabel, BorderLayout.SOUTH);

        // Initial Data Fetch
        fetchTimetableData();
    }

    private void fetchTimetableData() {
        if (currentUser == null) return;

        ServiceResult<Map<String, String[][]>> result = timetableAPI.getTimetable(currentUser);
        if (result.isSuccess()) {
            this.semesterTimetables = result.getData();
            
            semesterCombo.removeAllItems();
            for (String semester : semesterTimetables.keySet()) {
                semesterCombo.addItem(semester);
            }
            
            if (semesterCombo.getItemCount() > 0) {
                semesterCombo.setSelectedIndex(0);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Failed to load timetable: " + result.getMessage());
        }
    }

    private void loadTimetableGrid(String semester) {
        tableModel.setRowCount(0);
        if (semesterTimetables == null) return;
        
        String[][] data = semesterTimetables.get(semester);
        if (data != null) {
            for (String[] row : data) {
                tableModel.addRow(row);
            }
        }
    }
}