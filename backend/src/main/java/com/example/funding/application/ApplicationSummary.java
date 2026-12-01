package com.example.funding.application;

import java.sql.ResultSet;
import java.sql.SQLException;

public record ApplicationSummary(
            long applicationId, long applicantId, String purpose,
            long requestedFen, String status
    ) {
    public static ApplicationSummary fromRow(ResultSet rs, int rowNum)
            throws SQLException {
        return new ApplicationSummary(
                rs.getLong("id"),
                rs.getLong("applicant_id"),
                rs.getString("purpose"),
                rs.getLong("requested_fen"),
                rs.getString("status")
        );
    }
}
