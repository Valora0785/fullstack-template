package com.example.funding.admin;

import com.example.funding.project.ProjectMemberRepository;
import com.example.funding.project.ProjectRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminProjectMemberController {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository members;

    public AdminProjectMemberController(
            ProjectRepository projectRepository,
            ProjectMemberRepository members) {
        this.projectRepository = projectRepository;
        this.members = members;
    }

    public record AddProjectMemberRequest(Long userId) {}

    @PostMapping("/api/projects/{projectId}/members")
    public ResponseEntity<Void> addProjectMember(
            @PathVariable("projectId") long projectId,
            @RequestBody AddProjectMemberRequest body,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }

        if (!projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        if (!projectRepository.projectExists(projectId)) {
            return ResponseEntity.notFound().build();
        }

        Long memberUserId = body.userId();
        if (memberUserId == null || memberUserId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        try {
            int insertedRows = members.addProjectMember(projectId, memberUserId);
            if (insertedRows == 0) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(201).build();
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409).build();
        }
    }

    public record AssignProjectRoleRequest(String roleCode) {}

    @PostMapping("/api/projects/{projectId}/members/{memberUserId}/roles")
    public ResponseEntity<Void> assignProjectRole(
            @PathVariable("projectId") long projectId,
            @PathVariable("memberUserId") long memberUserId,
            @RequestBody AssignProjectRoleRequest body,
            HttpServletRequest request) {
        var session = request.getSession(false);
        Long currentUserId = session == null ? null : (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }

        if (!projectRepository.isGlobalAdmin(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        if (!projectRepository.projectExists(projectId)) {
            return ResponseEntity.notFound().build();
        }

        String roleCode = body.roleCode();
        if (memberUserId <= 0
                || (!"TEACHER".equals(roleCode) && !"FINANCE".equals(roleCode))) {
            return ResponseEntity.badRequest().build();
        }

        try {
            int insertedRows = members.assignProjectRole(projectId, memberUserId, roleCode);
            if (insertedRows == 0) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(201).build();
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409).build();
        }
    }
}
