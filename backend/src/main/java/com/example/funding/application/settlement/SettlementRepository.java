package com.example.funding.application.settlement;

import com.example.funding.application.settlement.SettlementRepository.PendingSettlement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SettlementRepository {
    private final JdbcTemplate jdbcTemplate;

    public SettlementRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Long> findApprovedFenForUpdate(long projectId, long applicationId) {
        String sql = """
        SELECT a.approved_fen
        FROM funding_application a
        WHERE a.project_id = ?
          AND a.id = ?
          AND a.status = 'APPROVED'
        FOR UPDATE
        """;

        return jdbcTemplate.query(
                sql, (rs, rowNum) -> rs.getLong("approved_fen"),
                projectId, applicationId
        ).stream().findFirst();
    }

    public int settleApprovedApplication(
            long projectId, long applicationId, long financeUserId, long settledFen) {
        String sql = """
        UPDATE funding_application a
        JOIN project_role_assignment r
          ON r.project_id = a.project_id
         AND r.user_id = ?
         AND r.role_code = 'FINANCE'
        SET a.status = 'SETTLED',
            a.settled_fen = ?
        WHERE a.project_id = ?
          AND a.id = ?
          AND a.status = 'APPROVED'
        """;

        return jdbcTemplate.update(sql, financeUserId, settledFen, projectId, applicationId);
    }

    public record PendingSettlement(
            long applicationId, long applicantId, String purpose,
            long requestedFen, long approvedFen
    ) {}

    public List<PendingSettlement> findPendingSettlementsByProject(long projectId) {
        String sql = """
            SELECT id, applicant_id, purpose, requested_fen, approved_fen
            FROM funding_application
            WHERE project_id = ?
              AND status = 'APPROVED'
            ORDER BY id
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new PendingSettlement(
                        rs.getLong("id"),
                        rs.getLong("applicant_id"),
                        rs.getString("purpose"),
                        rs.getLong("requested_fen"),
                        rs.getLong("approved_fen")
                ),
                projectId
        );
    }
}
