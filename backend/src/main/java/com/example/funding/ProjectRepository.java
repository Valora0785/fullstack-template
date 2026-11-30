package com.example.funding;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class ProjectRepository {
    private final JdbcTemplate jdbcTemplate;

    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record ProjectBudget(
            long projectId,
            String name,
            long totalBudgetFen,
            long availableFen,
            long frozenFen,
            long usedFen
    ) {}

    public Optional<ProjectBudget> findBudgetForMember(
            long projectId, long currentUserId) {
        String sql = """
                SELECT p.id, p.name, p.total_budget_fen,
                       p.available_fen, p.frozen_fen, p.used_fen
                FROM research_project p
                JOIN project_member m ON m.project_id = p.id
                WHERE m.project_id = ?
                  AND m.user_id = ?
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new ProjectBudget(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getLong("total_budget_fen"),
                        rs.getLong("available_fen"),
                        rs.getLong("frozen_fen"),
                        rs.getLong("used_fen")
                ),
                projectId,
                currentUserId
        ).stream().findFirst();
    }

    public record ProjectMember(long userId, String username) {}
    public record ProjectSummary(long projectId, String name, List<String> roles) {}

    public List<ProjectSummary> findProjectsForMember(long currentUserId) {
        String sql = """
            SELECT p.id, p.name,
                   (
                       SELECT GROUP_CONCAT(r.role_code ORDER BY r.role_code)
                       FROM project_role_assignment r
                       WHERE r.project_id = p.id AND r.user_id = m.user_id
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
    public List<ProjectMember> findProjectMembers(long projectId) {
        String sql = """
            SELECT m.user_id, u.username
            FROM project_member m
            JOIN app_user u ON u.id = m.user_id
            WHERE m.project_id = ?
            ORDER BY m.user_id
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new ProjectMember(
                        rs.getLong("user_id"),
                        rs.getString("username")
                ),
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
            FROM project_role_assignment
            WHERE project_id = ?
              AND role_code = 'TEACHER'
              AND user_id <> ?
            """;

        Long count = jdbcTemplate.queryForObject(
                sql, Long.class, projectId, applicantId
        );
        return count != null && count > 0;
    }

    public int freezeBudget(long projectId, long amountFen) {
        if (amountFen <= 0) {
            throw new IllegalArgumentException("冻结金额必须大于 0");
        }

        String sql = """
            UPDATE research_project
            SET available_fen = available_fen - ?,
                frozen_fen = frozen_fen + ?
            WHERE id = ?
              AND available_fen >= ?
            """;

        return jdbcTemplate.update(sql, amountFen, amountFen, projectId, amountFen);
    }

    public int releaseFrozenBudget(long projectId, long amountFen) {
        if (amountFen <= 0) {
            throw new IllegalArgumentException("退回金额必须大于 0");
        }

        String sql = """
            UPDATE research_project
            SET available_fen = available_fen + ?,
                frozen_fen = frozen_fen - ?
            WHERE id = ?
              AND frozen_fen >= ?
            """;

        return jdbcTemplate.update(sql, amountFen, amountFen, projectId, amountFen);
    }

    public int settleFrozenBudget(long projectId, long approvedFen, long settledFen) {
        long releaseFen = approvedFen - settledFen;
        String sql = """
        UPDATE research_project
        SET frozen_fen = frozen_fen - ?,
            used_fen = used_fen + ?,
            available_fen = available_fen + ?
        WHERE id = ?
          AND frozen_fen >= ?
        """;

        return jdbcTemplate.update(
                sql, approvedFen, settledFen, releaseFen, projectId, approvedFen
        );
    }

}