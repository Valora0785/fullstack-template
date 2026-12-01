package com.example.funding.application.applicant;

import com.example.funding.application.applicant.ApplicantApplicationRepository.OwnApplication;
import com.example.funding.project.ProjectMemberRepository;
import com.example.funding.project.ProjectRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MyApplicationController {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository members;
    private final ApplicantApplicationRepository applications;
    private final CancellationService cancellation;

    public MyApplicationController(
            ProjectRepository projectRepository,
            ProjectMemberRepository members,
            ApplicantApplicationRepository applications,
            CancellationService cancellation) {
        this.projectRepository = projectRepository;
        this.members = members;
        this.applications = applications;
        this.cancellation = cancellation;
    }

    @GetMapping("/api/projects/{projectId}/applications/me")
    public ResponseEntity<List<OwnApplication>> getOwnApplications(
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

        if (!members.isProjectMember(projectId, currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(
                this.applications.findOwnApplications(projectId, currentUserId)
        );
    }

    public record CancelApplicationRequest(String reason) {}

    @PostMapping("/api/projects/{projectId}/applications/{applicationId}/cancel")
    public ResponseEntity<Void> cancelOwnApplication(
            @PathVariable("projectId") long projectId,
            @PathVariable("applicationId") long applicationId,
            @RequestBody(required = false) CancelApplicationRequest body,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        if (projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        try {
            String reason = body == null ? null : body.reason();
            var result = cancellation.cancelOwnApplication(
                    projectId, applicationId, currentUserId, reason
            );

            return switch (result) {
                case CANCELED -> ResponseEntity.noContent().build();
                case FORBIDDEN -> ResponseEntity.status(403).build();
                case APPLICATION_NOT_FOUND -> ResponseEntity.notFound().build();
            };
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
