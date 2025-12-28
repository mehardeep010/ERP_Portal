package edu.univ.erp.api.student;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.data.EnrollmentDAO;
import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.domain.SectionSchedule;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimetableAPI {
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private StudentDAO studentDAO = new StudentDAO();

    public ServiceResult<Map<String, String[][]>> getTimetable(User user) {
        try {
            // Get Student
            Student student = studentDAO.getStudentByUserId(user.getUserId());
            if (student == null) return ServiceResult.error("Student not found");

            List<SectionSchedule> rawData = enrollmentDAO.getStudentSchedule(student.getRollNo());
            
            // Transform to Grid 
            String[] timeSlots = {"09:00 - 10:00", "10:00 - 11:00", "11:00 - 12:00", 
                                  "12:00 - 13:00", "14:00 - 15:00", "15:00 - 16:00", "16:00 - 17:00"};
            
            String[][] grid = new String[timeSlots.length][6];
            
            // Fill Time Column
            for(int i=0; i<timeSlots.length; i++) {
                grid[i][0] = timeSlots[i]; // Column 0 is Label
                for(int j=1; j<6; j++) grid[i][j] = ""; // Empty others
            }

            // Fill Cells
            for (SectionSchedule item : rawData) {
                int colIndex = getDayColumnIndex(item.getDay());
                int rowIndex = getTimeRowIndex(item.getStartTime().toString(), timeSlots);
                
                if (colIndex != -1 && rowIndex != -1) {
                    grid[rowIndex][colIndex] = item.getCourseCode();
                }
            }

            // Wrap in Map 
            Map<String, String[][]> result = new HashMap<>();
            result.put("Current Semester", grid);
            
            return ServiceResult.success("Loaded", result);

        } catch (Exception e) {
            return ServiceResult.error("Error: " + e.getMessage());
        }
    }

    private int getDayColumnIndex(String day) {
        switch (day.toUpperCase()) {
            case "MON": return 1;
            case "TUE": return 2;
            case "WED": return 3;
            case "THU": return 4;
            case "FRI": return 5;
            default: return -1;
        }
    }

    private int getTimeRowIndex(String dbTime, String[] slots) {
        // Simple string matching 
        String shortTime = dbTime.substring(0, 5); // "09:00"
        for (int i = 0; i < slots.length; i++) {
            if (slots[i].startsWith(shortTime)) return i;
        }
        return -1;
    }
}