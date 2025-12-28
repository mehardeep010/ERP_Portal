package edu.univ.erp.api.instructor;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;
import edu.univ.erp.service.InstructorService;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InstructorSectionMgmtAPI {
    private static final Logger logger = LoggerFactory.getLogger(InstructorSectionMgmtAPI.class);
    private final InstructorService instructorService = new InstructorService();

    public ServiceResult<edu.univ.erp.domain.Instructor> getInstructorProfile(User user) {
        try {
            edu.univ.erp.domain.Instructor profile = instructorService.getProfile(user.getUserId());
            if (profile != null) {
                // Inject auth details into the domain object for UI convenience
                profile.setUsername(user.getUsername());
                profile.setStatus(user.getStatus());
                return ServiceResult.success("Loaded", profile);
            }
            return ServiceResult.error("Profile not found");
        } catch (Exception e) {
            return ServiceResult.error(e.getMessage());
        }
    }

    public ServiceResult<List<Section>> getMySections(User instructor) {
        try {
            // Call Service (Logic + Security)
            List<Section> sections = instructorService.getMySections(instructor);
            return ServiceResult.success("Sections loaded", sections);

        } catch (Exception e) {
            logger.error("Failed to load sections for user {}", instructor.getUsername(), e);
            return ServiceResult.error(e.getMessage());
        }
    }
}