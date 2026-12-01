package com.example.funding.application.history;

import com.example.funding.application.ApplicationSummary;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ApplicationHistoryRepository {
    private final JdbcTemplate jdbcTemplate;

    public ApplicationHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ApplicationSummary> findSubmittedApplicationsByProject(long projectId) {
        String sql = """
                SELECT id, applicant_id, purpose, requested_fen, status
                FROM funding_application
                WHERE project_id = ?
                  AND status <> 'DRAFT'
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, ApplicationSummary::fromRow, projectId);
    }
}
