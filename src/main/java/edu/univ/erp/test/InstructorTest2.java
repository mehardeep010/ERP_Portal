// import edu.univ.erp.api.instructor.GradingAPI;
// import edu.univ.erp.domain.User;
// import edu.univ.erp.service.InstructorService;
// import edu.univ.erp.data.EnrollmentDAO;
// import edu.univ.erp.domain.Enrollment;

// public class InstructorTest2 {
//     public static void main(String[] args) {
//         System.out.println("--- Starting Grading Test ---");

//         // 1. Setup: Mimic a logged-in Instructor
//         User sambuddho = new User(2, "sambuddho", User.ROLE_INSTRUCTOR, "ACTIVE");
        
//         // 2. Initialize API
//         GradingAPI gradingAPI = new GradingAPI();
//         InstructorService service = new InstructorService();
//         EnrollmentDAO dao = new EnrollmentDAO();

//         int sectionId = 1; // Java Section
//         int enrollmentId = 1; // Kushagra in Java

//         try {
//             // TEST A: Save a Score
//             System.out.println("\n[Test 1] Saving Midterm Grade...");
//             // Score: 25/30, Weight: 30%
//             var result = gradingAPI.updateScore(sambuddho, sectionId, enrollmentId, "Midterm", 25.0, 30.0, 30);
//             System.out.println("Result: " + result.getMessage());

//             // TEST B: Save another Score
//             System.out.println("\n[Test 2] Saving Quiz Grade...");
//             // Score: 9/10, Weight: 10%
//             gradingAPI.updateScore(sambuddho, sectionId, enrollmentId, "Quiz 1", 9.0, 10.0, 10);
            
//             // TEST C: Compute Final Grade
//             System.out.println("\n[Test 3] Computing Final Grades...");
//             service.computeFinalGrades(sambuddho, sectionId);
            
//             // TEST D: Verify Result
//             // Fetch the student again to see if 'finalMarks' and 'grade' updated
//             Enrollment e = dao.getEnrolledStudents(sectionId).get(0); 
//             System.out.println("Student: " + e.getStudentRoll());
//             System.out.println("Final Marks: " + e.getFinalMarks()); // Should be approx 25 + 9 = 34.0 (normalized)
//             System.out.println("Final Letter: " + e.getGrade());

//         } catch (Exception e) {
//             e.printStackTrace();
//         }
//     }
// }