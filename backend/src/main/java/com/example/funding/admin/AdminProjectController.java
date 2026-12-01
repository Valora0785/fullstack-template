package com.example.funding.admin;

import com.example.funding.project.ProjectRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminProjectController {
    private final ProjectRepository projectRepository;

    public AdminProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public record CreateProjectRequest(String name, Long totalBudgetFen) {}

    @PostMapping("/api/projects")
    public ResponseEntity<Void> createProject(
            HttpServletRequest request,
            @RequestBody CreateProjectRequest body) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        if (!projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        String name = body.name() == null ? "" : body.name().strip();
        Long budget = body.totalBudgetFen();
        if (name.isBlank() || name.codePointCount(0, name.length()) > 200
                || budget == null || budget < 0) {
            return ResponseEntity.badRequest().build();
        }

        if (projectRepository.createProject(name, budget) != 1) {
            throw new IllegalStateException("创建项目时预期写入一行");
        }
        return ResponseEntity.status(201).build();
    }
}
