package com.example.funding.project;

import com.example.funding.project.ProjectMemberRepository.ProjectMember;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProjectMemberRepository {
    private final JdbcTemplate jdbcTemplate;

    public ProjectMemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record ProjectMember(long userId, String username, List<String> roles) {}

    public List<ProjectMember> findProjectMembers(long projectId) {
        String sql = """
            SELECT m.user_id, u.username,
                   (
                       SELECT GROUP_CONCAT(r.role_code ORDER BY r.role_code)
                       FROM project_role_assignment r
                       WHERE r.project_id = m.project_id AND r.user_id = m.user_id AND r.role_code <> 'ADMIN'
                   ) AS roles
            FROM project_member m
            JOIN app_user u ON u.id = m.user_id
            WHERE m.project_id = ?
            ORDER BY m.user_id
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    String roles = rs.getString("roles");
                    return new ProjectMember(
                            rs.getLong("user_id"),
                            rs.getString("username"),
                            roles == null ? List.of() : List.of(roles.split(","))
                    );
                },
                projectId
        );
    }

    public int addProjectMember(long projectId, long memberUserId) {
        String sql = """
            INSERT INTO project_member (project_id, user_id)
            SELECT ?, u.id
            FROM app_user u
            WHERE u.id = ?
            """;

        return jdbcTemplate.update(sql, projectId, memberUserId);
    }

    public int assignProjectRole(long projectId, long memberUserId, String roleCode) {
        String sql = """
        INSERT INTO project_role_assignment (project_id, user_id, role_code)
        SELECT pm.project_id, pm.user_id, ?
        FROM project_member AS pm
        WHERE pm.project_id = ?
          AND pm.user_id = ?
        """;

        return jdbcTemplate.update(sql, roleCode, projectId, memberUserId);
    }

    public boolean hasProjectRole(long projectId, long userId, String roleCode) {
        String sql = """
            SELECT COUNT(*)
            FROM project_role_assignment
            WHERE project_id = ?
              AND user_id = ?
              AND role_code = ?
            """;

        Long count = jdbcTemplate.queryForObject(
                sql, Long.class, projectId, userId, roleCode
        );
        return count != null && count > 0;
    }

    public boolean hasEligibleApprover(long projectId, long applicantId) {
        String sql = """
            SELECT COUNT(*)
            FROM project_role_assignment r
            JOIN app_user u ON u.id = r.user_id
            WHERE r.project_id = ?
              AND r.role_code = 'TEACHER'
              AND r.user_id <> ?
              AND u.is_global_admin = FALSE
            """;

        Long count = jdbcTemplate.queryForObject(
                sql, Long.class, projectId, applicantId
        );
        return count != null && count > 0;
    }

    public boolean isProjectMember(long projectId, long userId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM project_member " +
                        "WHERE project_id = ? AND user_id = ?",
                Long.class,
                projectId, userId
        );

        return count != null && count > 0;
    }
}
