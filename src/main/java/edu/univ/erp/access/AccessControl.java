package edu.univ.erp.access;

import edu.univ.erp.domain.User;
import edu.univ.erp.domain.Section;

/**
 * THE BOUNCER: Centralized logic for "Who is allowed to do what?"
 */
public class AccessControl {

    public static boolean isAdmin(User user) {
        return user != null && User.ROLE_ADMIN.equals(user.getRole());
    }

    public static boolean isInstructor(User user) {
        return user != null && User.ROLE_INSTRUCTOR.equals(user.getRole());
    }

    public static boolean isStudent(User user) {
        return user != null && User.ROLE_STUDENT.equals(user.getRole());
    }

    /**
     * Checks if an instructor is allowed to edit a specific section.
     */
    public static boolean canEditSection(User instructor, Section section) {
        if (!isInstructor(instructor)) return false;
        // Logic: Instructor ID must match Section's Instructor ID
        return section.getInstructorId() == instructor.getUserId();
    }

    /**
     * Checks if a student can view their own data.
     */
    // public static boolean canViewStudentData(User currentUser, String targetStudentRoll) {
    //     if (isAdmin(currentUser)) return true;
    //     // Logic: If student, they can only view if it's their own roll number
    //     // This requires mapping UserID to RollNo (usually handled in Service)
    //     return true; // Placeholder
    // }
}