package com.example.funding.application.applicant;

import com.example.funding.application.ApplicationSummary;
import com.example.funding.application.applicant.ApplicantApplicationRepository.OwnApplication;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ApplicantApplicationRepository {
    private final JdbcTemplate jdbcTemplate;

    public ApplicantApplicationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int insertDraft(long projectId, long applicantId,
                           String purpose, long requestedFen) {
        return jdbcTemplate.update(
                "INSERT INTO funding_application " +
                        "(project_id, applicant_id, purpose, requested_fen) " +
                        "VALUES (?, ?, ?, ?)",
                projectId, applicantId, purpose, requestedFen
        );
    }

    public int updateOwnDraft(long projectId, long draftId, long currentUserId,
                              String purpose, long requestedFen) {
        String sql = """
            UPDATE funding_application a
            JOIN project_member m
              ON m.project_id = a.project_id
             AND m.user_id = a.applicant_id
            SET a.purpose = ?,
                a.requested_fen = ?
            WHERE a.id = ?
              AND a.project_id = ?
              AND a.applicant_id = ?
              AND a.status = 'DRAFT'
            """;

        return jdbcTemplate.update(
                sql,
                purpose,
                requestedFen,
                draftId,
                projectId,
                currentUserId
        );
    }

    public Optional<ApplicationSummary> findOwnDraftForUpdate(
            long projectId, long draftId, long currentUserId) {
        String sql = """
            SELECT a.id, a.applicant_id, a.purpose, a.requested_fen, a.status
            FROM funding_application a
            JOIN project_member m
              ON m.project_id = a.project_id
             AND m.user_id = a.applicant_id
            WHERE a.project_id = ?
              AND a.id = ?
              AND a.applicant_id = ?
              AND a.status = 'DRAFT'
            FOR UPDATE
            """;

        return jdbcTemplate.query(
                sql, ApplicationSummary::fromRow, projectId, draftId, currentUserId
        ).stream().findFirst();
    }

    public int markOwnDraftPending(long projectId, long draftId, long currentUserId) {
        String sql = """
            UPDATE funding_application a
            JOIN project_member m
              ON m.project_id = a.project_id
             AND m.user_id = a.applicant_id
            SET a.status = 'PENDING_L1'
            WHERE a.project_id = ?
              AND a.id = ?
              AND a.applicant_id = ?
              AND a.status = 'DRAFT'
            """;

        return jdbcTemplate.update(sql, projectId, draftId, currentUserId);
    }

    public Optional<Long> findOwnCancelableFrozenFenForUpdate(
            long projectId, long applicationId, long applicantId) {
        String sql = """
        SELECT CASE a.status
                   WHEN 'PENDING_L1' THEN a.requested_fen
                   WHEN 'APPROVED' THEN a.approved_fen
               END AS remaining_frozen_fen
        FROM funding_application a
        WHERE a.project_id = ?
          AND a.id = ?
          AND a.applicant_id = ?
          AND a.status IN ('PENDING_L1', 'APPROVED')
        FOR UPDATE
        """;

        return jdbcTemplate.query(
                sql, (rs, rowNum) -> rs.getLong("remaining_frozen_fen"),
                projectId, applicationId, applicantId
        ).stream().findFirst();
    }

    public int cancelOwnApplication(
            long projectId, long applicationId, long applicantId, String reason) {
        String sql = """
        UPDATE funding_application a
        JOIN project_member m
          ON m.project_id = a.project_id
         AND m.user_id = a.applicant_id
        SET a.status = 'CANCELED',
            a.cancellation_reason = ?
        WHERE a.project_id = ?
          AND a.id = ?
          AND a.applicant_id = ?
          AND a.status IN ('PENDING_L1', 'APPROVED')
        """;

        return jdbcTemplate.update(sql, reason, projectId, applicationId, applicantId);
    }

    public record OwnApplication(
            long applicationId, String purpose, long requestedFen,
            Long approvedFen, Long settledFen, String status,
            String rejectionReason, String cancellationReason
    ) {}

    public List<OwnApplication> findOwnApplications(long projectId, long currentUserId) {
        String sql = """
            SELECT id, purpose, requested_fen, approved_fen, settled_fen,
                   status, rejection_reason, cancellation_reason
            FROM funding_application
            WHERE project_id = ?
              AND applicant_id = ?
            ORDER BY id DESC
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new OwnApplication(
                        rs.getLong("id"),
                        rs.getString("purpose"),
                        rs.getLong("requested_fen"),
                        rs.getObject("approved_fen", Long.class),
                        rs.getObject("settled_fen", Long.class),
                        rs.getString("status"),
                        rs.getString("rejection_reason"),
                        rs.getString("cancellation_reason")
                ),
                projectId, currentUserId
        );
    }
}
