package com.example.funding.project;

import com.example.funding.project.ProjectBudgetRepository.ProjectBudget;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProjectBudgetRepository {
    private final JdbcTemplate jdbcTemplate;

    public ProjectBudgetRepository(JdbcTemplate jdbcTemplate) {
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

    public Optional<ProjectBudget> findBudgetForAdmin(long projectId) {
        return jdbcTemplate.query("""
                SELECT id, name, total_budget_fen, available_fen, frozen_fen, used_fen
                FROM research_project WHERE id = ?
                """, (rs, rowNum) -> new ProjectBudget(
                rs.getLong("id"), rs.getString("name"), rs.getLong("total_budget_fen"),
                rs.getLong("available_fen"), rs.getLong("frozen_fen"), rs.getLong("used_fen")
        ), projectId).stream().findFirst();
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
