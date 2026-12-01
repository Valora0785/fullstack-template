package com.example.funding.application.approval;

import com.example.funding.application.ApplicationSummary;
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
public class ApprovalController {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository members;
    private final ApprovalRepository applications;
    private final ApprovalService approval;

    public ApprovalController(
            ProjectRepository projectRepository,
            ProjectMemberRepository members,
            ApprovalRepository applications,
            ApprovalService approval) {
        this.projectRepository = projectRepository;
        this.members = members;
        this.applications = applications;
        this.approval = approval;
    }

    @GetMapping("/api/projects/{projectId}/applications/pending")
    public ResponseEntity<List<ApplicationSummary>> getPendingApplications(
            @PathVariable("projectId") long projectId,
            HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(401).build();
        }

        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        if (projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        if (!members.hasProjectRole(projectId, currentUserId, "TEACHER")) {
            return ResponseEntity.status(403).build();
        }

        var applications = this.applications.findPendingApplicationsForTeacher(
                projectId, currentUserId
        );
        return ResponseEntity.ok(applications);
    }

    public record ApproveApplicationRequest(Long approvedFen) {}

    @PostMapping("/api/projects/{projectId}/applications/{applicationId}/approve")
    public ResponseEntity<Void> approveApplication(
            @PathVariable("projectId") long projectId,
            @PathVariable("applicationId") long applicationId,
            @RequestBody(required = false) ApproveApplicationRequest body,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        if (projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        ApprovalService.ApprovalResult result;
        if (body != null && body.approvedFen() == null) {
            return ResponseEntity.badRequest().build();
        }
        Long approvedFen = body == null ? null : body.approvedFen();
        try {
            result = approval.approveApplication(
                    projectId, applicationId, currentUserId, approvedFen
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        return switch (result) {
            case APPROVED -> ResponseEntity.noContent().build();
            case FORBIDDEN -> ResponseEntity.status(403).build();
            case APPLICATION_NOT_FOUND -> ResponseEntity.notFound().build();
        };
    }

    public record RejectApplicationRequest(String reason) {}

    @PostMapping("/api/projects/{projectId}/applications/{applicationId}/reject")
    public ResponseEntity<Void> rejectApplication(
            @PathVariable("projectId") long projectId,
            @PathVariable("applicationId") long applicationId,
            @RequestBody(required = false) RejectApplicationRequest body,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        if (projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }


        ApprovalService.RejectionResult result;
        try {
            result = approval.rejectApplication(
                    projectId, applicationId, currentUserId, body == null ? null : body.reason()
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        return switch (result) {
            case REJECTED -> ResponseEntity.noContent().build();
            case FORBIDDEN -> ResponseEntity.status(403).build();
            case APPLICATION_NOT_FOUND -> ResponseEntity.notFound().build();
        };
    }
}
