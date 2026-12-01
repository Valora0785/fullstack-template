package com.example.funding.application.approval;

import com.example.funding.project.ProjectBudgetRepository;
import com.example.funding.project.ProjectMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprovalService {
    private final ApprovalRepository applications;
    private final ProjectMemberRepository members;
    private final ProjectBudgetRepository budget;

    public ApprovalService(
            ApprovalRepository applications,
            ProjectMemberRepository members,
            ProjectBudgetRepository budget) {
        this.applications = applications;
        this.members = members;
        this.budget = budget;
    }

    public enum ApprovalResult {
        APPROVED,
        FORBIDDEN,
        APPLICATION_NOT_FOUND
    }

    @Transactional
    public ApprovalResult approveApplication(long projectId, long applicationId, long teacherId) {
        return approveApplication(projectId, applicationId, teacherId, null);
    }

    @Transactional
    public ApprovalResult approveApplication(
            long projectId, long applicationId, long teacherId, Long approvedFen) {
        if (projectId <= 0 || applicationId <= 0 || teacherId <= 0) {
            throw new IllegalArgumentException("项目、申请和教师编号必须为正数");
        }

        if (!members.hasProjectRole(projectId, teacherId, "TEACHER")) {
            return ApprovalResult.FORBIDDEN;
        }

        var requestedAmount = applications.findPendingRequestedFenForUpdate(
                projectId, applicationId, teacherId
        );
        if (requestedAmount.isEmpty()) {
            return ApprovalResult.APPLICATION_NOT_FOUND;
        }

        long requestedFen = requestedAmount.get();
        long effectiveApprovedFen = approvedFen == null ? requestedFen : approvedFen;
        if (effectiveApprovedFen <= 0 || effectiveApprovedFen > requestedFen) {
            throw new IllegalArgumentException("批准金额必须大于 0 且不能超过申请金额");
        }

        int updatedRows = applications.approvePendingApplication(
                projectId, applicationId, teacherId, effectiveApprovedFen
        );
        if (updatedRows == 0) {
            return ApprovalResult.APPLICATION_NOT_FOUND;
        }

        long releaseFen = requestedFen - effectiveApprovedFen;
        if (releaseFen > 0 && budget.releaseFrozenBudget(projectId, releaseFen) != 1) {
            throw new IllegalStateException("退回冻结预算失败");
        }

        return ApprovalResult.APPROVED;
    }

    public enum RejectionResult {
        REJECTED,
        FORBIDDEN,
        APPLICATION_NOT_FOUND
    }

    @Transactional
    public RejectionResult rejectApplication(
            long projectId, long applicationId, long teacherId, String reason) {
        if (projectId <= 0 || applicationId <= 0 || teacherId <= 0) {
            throw new IllegalArgumentException("项目、申请和教师编号必须为正数");
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("拒绝原因不能为空");
        }

        String normalizedReason = reason.strip();
        if (normalizedReason.codePointCount(0, normalizedReason.length()) > 200) {
            throw new IllegalArgumentException("拒绝原因不能超过 200 字符");
        }

        if (!members.hasProjectRole(projectId, teacherId, "TEACHER")) {
            return RejectionResult.FORBIDDEN;
        }

        var requestedAmount = applications.findPendingRequestedFenForUpdate(
                projectId, applicationId, teacherId
        );
        if (requestedAmount.isEmpty()) {
            return RejectionResult.APPLICATION_NOT_FOUND;
        }

        int updatedRows = applications.rejectPendingApplication(
                projectId, applicationId, teacherId, normalizedReason
        );
        if (updatedRows == 0) {
            return RejectionResult.APPLICATION_NOT_FOUND;
        }

        if (budget.releaseFrozenBudget(projectId, requestedAmount.get()) != 1) {
            throw new IllegalStateException("退回冻结预算失败");
        }

        return RejectionResult.REJECTED;
    }
}
