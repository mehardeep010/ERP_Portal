package edu.univ.erp.test;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.instructor.InstructorSectionMgmtAPI;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;
import java.util.List;

public class InstructorTest {
    public static void main(String[] args) {
        System.out.println("--- Testing Instructor API ---");

        // 1. Simulate a logged-in Instructor (We manually create the User object)
        User mockInstructor = new User();
        mockInstructor.setUserId(2); // Must match the ID in your DB
        mockInstructor.setUsername("prof_dave");
        mockInstructor.setRole(User.ROLE_INSTRUCTOR);

        // 2. Call the API
        InstructorSectionMgmtAPI api = new InstructorSectionMgmtAPI();
        ServiceResult<List<Section>> result = api.getMySections(mockInstructor);

        // 3. Print Results
        if (result.isSuccess()) {
            List<Section> sections = result.getData();
            System.out.println("Success! Found " + sections.size() + " sections:");
            for (Section s : sections) {
                System.out.println(" - " + s.getCourseTitle() + " (" + s.getSemester() + ")");
            }
        } else {
            System.err.println("Failed: " + result.getMessage());
        }
    }
}