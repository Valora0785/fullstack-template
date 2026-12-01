package com.example.funding.application.settlement;

import com.example.funding.application.settlement.SettlementRepository.PendingSettlement;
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
public class SettlementController {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository members;
    private final SettlementRepository applications;
    private final SettlementService settlement;

    public SettlementController(
            ProjectRepository projectRepository,
            ProjectMemberRepository members,
            SettlementRepository applications,
            SettlementService settlement) {
        this.projectRepository = projectRepository;
        this.members = members;
        this.applications = applications;
        this.settlement = settlement;
    }

    @GetMapping("/api/projects/{projectId}/applications/pending-settlement")
    public ResponseEntity<List<PendingSettlement>> getPendingSettlements(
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

        if (!members.hasProjectRole(projectId, currentUserId, "FINANCE")) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(
                this.applications.findPendingSettlementsByProject(projectId)
        );
    }

    public record SettleApplicationRequest(Long settledFen) {}

    @PostMapping("/api/projects/{projectId}/applications/{applicationId}/settle")
    public ResponseEntity<Void> settleApplication(
            @PathVariable("projectId") long projectId,
            @PathVariable("applicationId") long applicationId,
            @RequestBody(required = false) SettleApplicationRequest body,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        if (projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        if (body == null || body.settledFen() == null) {
            return ResponseEntity.badRequest().build();
        }

        SettlementService.SettlementResult result;
        try {
            result = settlement.settleApplication(
                    projectId, applicationId, currentUserId, body.settledFen()
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        return switch (result) {
            case SETTLED -> ResponseEntity.noContent().build();
            case FORBIDDEN -> ResponseEntity.status(403).build();
            case APPLICATION_NOT_FOUND -> ResponseEntity.notFound().build();
        };
    }
}
