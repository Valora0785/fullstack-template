package com.example.funding.project;

import com.example.funding.project.ProjectMemberRepository.ProjectMember;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProjectMemberController {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository members;

    public ProjectMemberController(
            ProjectRepository projectRepository,
            ProjectMemberRepository members) {
        this.projectRepository = projectRepository;
        this.members = members;
    }

    @GetMapping("/api/projects/{projectId}/members")
    public ResponseEntity<List<ProjectMember>> getProjectMembers(
            @PathVariable("projectId") long projectId,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }

        boolean canReadMembers =
                projectRepository.isGlobalAdmin(currentUserId)
                        || members.hasProjectRole(projectId, currentUserId, "TEACHER")
                        || members.hasProjectRole(projectId, currentUserId, "FINANCE");

        if (!canReadMembers) {
            return ResponseEntity.status(403).build();
        }

        if (!projectRepository.projectExists(projectId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(members.findProjectMembers(projectId));
    }
}
