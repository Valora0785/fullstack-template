package com.example.funding.project;

import com.example.funding.project.ProjectRepository.ProjectSummary;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProjectRepository {
    private final JdbcTemplate jdbcTemplate;

    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record ProjectSummary(long projectId, String name, List<String> roles) {}

    public boolean isGlobalAdmin(long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM app_user WHERE id = ? AND is_global_admin = TRUE",
                Integer.class, userId);
        return count != null && count > 0;
    }

    public boolean projectExists(long projectId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM research_project WHERE id = ?", Integer.class, projectId);
        return count != null && count > 0;
    }

    public List<ProjectSummary> findAllProjects() {
        return jdbcTemplate.query("SELECT id, name FROM research_project ORDER BY id",
                (rs, rowNum) -> new ProjectSummary(
                        rs.getLong("id"), rs.getString("name"), List.of()));
    }

    public int createProject(String name, long totalBudgetFen) {
        return jdbcTemplate.update("""
                INSERT INTO research_project (name, total_budget_fen, available_fen)
                VALUES (?, ?, ?)
                """, name, totalBudgetFen, totalBudgetFen);
    }

    public List<ProjectSummary> findProjectsForMember(long currentUserId) {
        String sql = """
            SELECT p.id, p.name,
                   (
                       SELECT GROUP_CONCAT(r.role_code ORDER BY r.role_code)
                       FROM project_role_assignment r
                       WHERE r.project_id = p.id AND r.user_id = m.user_id AND r.role_code <> 'ADMIN'
                   ) AS roles
            FROM research_project p
            JOIN project_member m ON m.project_id = p.id
            WHERE m.user_id = ?
            ORDER BY p.id
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    String roles = rs.getString("roles");
                    return new ProjectSummary(
                            rs.getLong("id"),
                            rs.getString("name"),
                            roles == null ? List.of() : List.of(roles.split(","))
                    );
                },
                currentUserId
        );
    }
}
