package com.example.funding.application.history;

import com.example.funding.application.ApplicationSummary;
import com.example.funding.project.ProjectMemberRepository;
import com.example.funding.project.ProjectRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationHistoryController {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository members;
    private final ApplicationHistoryRepository applications;

    public ApplicationHistoryController(
            ProjectRepository projectRepository,
            ProjectMemberRepository members,
            ApplicationHistoryRepository applications) {
        this.projectRepository = projectRepository;
        this.members = members;
        this.applications = applications;
    }

    @GetMapping("/api/projects/{projectId}/applications")
    public ResponseEntity<List<ApplicationSummary>> getSubmittedApplications(
            @PathVariable("projectId") long projectId,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        if (projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        boolean canReadApplications =
                members.hasProjectRole(projectId, currentUserId, "TEACHER")
                        || members.hasProjectRole(projectId, currentUserId, "FINANCE");
        if (!canReadApplications) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(
                this.applications.findSubmittedApplicationsByProject(projectId)
        );
    }
}
