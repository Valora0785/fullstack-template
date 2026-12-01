package com.example.funding.project;

import com.example.funding.project.ProjectBudgetRepository.ProjectBudget;
import com.example.funding.project.ProjectRepository.ProjectSummary;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProjectController {
    private final ProjectRepository projectRepository;
    private final ProjectBudgetRepository budget;

    public ProjectController(ProjectRepository projectRepository, ProjectBudgetRepository budget) {
        this.projectRepository = projectRepository;
        this.budget = budget;
    }

    @GetMapping("/api/projects/me")
    public ResponseEntity<List<ProjectSummary>> getMyProjects(
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId =
                session == null ? null : (Long) session.getAttribute("userId");

        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(
                projectRepository.isGlobalAdmin(currentUserId)
                        ? projectRepository.findAllProjects()
                        : projectRepository.findProjectsForMember(currentUserId)
        );
    }

    @GetMapping("/api/projects/{projectId}/budget")
    public ResponseEntity<ProjectBudget> getBudget(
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

        boolean admin = projectRepository.isGlobalAdmin(currentUserId);
        var budget = admin ? this.budget.findBudgetForAdmin(projectId)
                : this.budget.findBudgetForMember(projectId, currentUserId);
        if (budget.isEmpty()) {
            return ResponseEntity.status(admin ? 404 : 403).build();
        }

        return ResponseEntity.ok(budget.get());
    }
}
