package com.example.funding.application.approval;

import com.example.funding.application.ApplicationSummary;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ApprovalRepository {
    private final JdbcTemplate jdbcTemplate;

    public ApprovalRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int approvePendingApplication(long projectId, long applicationId, long teacherId) {
        return approvePendingApplication(projectId, applicationId, teacherId, null);
    }

    public Optional<Long> findPendingRequestedFenForUpdate(
            long projectId, long applicationId, long teacherId) {
        String sql = """
            SELECT a.requested_fen
            FROM funding_application a
            WHERE a.project_id = ?
              AND a.id = ?
              AND a.status = 'PENDING_L1'
              AND a.applicant_id <> ?
            FOR UPDATE
            """;

        return jdbcTemplate.query(
                sql, (rs, rowNum) -> rs.getLong("requested_fen"),
                projectId, applicationId, teacherId
        ).stream().findFirst();
    }

    public int approvePendingApplication(
            long projectId, long applicationId, long teacherId, Long approvedFen) {
        String sql = """
            UPDATE funding_application a
            JOIN project_role_assignment r
              ON r.project_id = a.project_id
             AND r.user_id = ?
             AND r.role_code = 'TEACHER'
            SET a.status = 'APPROVED',
                a.approved_fen = COALESCE(?, a.requested_fen)
            WHERE a.project_id = ?
              AND a.id = ?
              AND a.status = 'PENDING_L1'
              AND a.applicant_id <> ?
              AND COALESCE(?, a.requested_fen) BETWEEN 1 AND a.requested_fen
            """;

        return jdbcTemplate.update(
                sql, teacherId, approvedFen, projectId, applicationId, teacherId, approvedFen
        );
    }

    public int rejectPendingApplication(
            long projectId, long applicationId, long teacherId, String reason) {
        String sql = """
        UPDATE funding_application a
        JOIN project_role_assignment r
          ON r.project_id = a.project_id
         AND r.user_id = ?
         AND r.role_code = 'TEACHER'
        SET a.status = 'REJECTED',
            a.rejection_reason = ?
        WHERE a.project_id = ?
          AND a.id = ?
          AND a.status = 'PENDING_L1'
          AND a.applicant_id <> ?
        """;

        return jdbcTemplate.update(
                sql, teacherId, reason, projectId, applicationId, teacherId
        );
    }

    public List<ApplicationSummary> findPendingApplicationsForTeacher(
            long projectId, long currentUserId) {
        String sql = """
            SELECT id, applicant_id, purpose, requested_fen, status
            FROM funding_application
            WHERE project_id = ?
              AND status = 'PENDING_L1'
              AND applicant_id <> ?
            ORDER BY id
            """;

        return jdbcTemplate.query(
                sql, ApplicationSummary::fromRow, projectId, currentUserId
        );
    }
}
