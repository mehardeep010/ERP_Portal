package edu.univ.erp.api.catalog;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.types.SectionRow;
import edu.univ.erp.domain.Section;
import edu.univ.erp.service.StudentService;

import java.util.ArrayList;
import java.util.List;

public class CatalogAPI {
    private StudentService studentService = new StudentService();

    /**
     * Returns list of sections for the UI Catalog Table.
     */
    public ServiceResult<List<SectionRow>> getCatalog(String semester, int year) {
        // Logic: Call service -> Convert List<Section> to List<SectionRow>
        // List<Section> rawSections = studentService.getAvailableSections(semester, year);
        // List<SectionRow> rows = convert(rawSections);
        try {
            List<Section> rawSections = studentService.getAvailableSections(semester, year);
            List<SectionRow> rows = new ArrayList<>();

            for (Section s : rawSections) {
                SectionRow row = new SectionRow();
                row.sectionId = s.getSectionId();

                String fullCode = s.getCourseCode();
                if (s.getSectionTitleExt() != null && !s.getSectionTitleExt().isEmpty()) {
                    fullCode += "-" + s.getSectionTitleExt();
                }
                row.courseCode = fullCode;
                
                row.courseTitle = s.getCourseTitle(); // Populated by DAO
                row.instructorName = s.getInstructorName(); // Populated by DAO
                row.room = s.getRoom();
                row.capacity = s.getCapacity();
                row.enrolled = s.getEnrollCount();
                // Note: Schedule logic can be added here if you fetch schedule table
                
                rows.add(row);
            }
            return ServiceResult.success("Catalog Loaded", rows);
            
        } catch (Exception e) {
            return ServiceResult.error("Failed to load catalog: " + e.getMessage());
        }
    }
}