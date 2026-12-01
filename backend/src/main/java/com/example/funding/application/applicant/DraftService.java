package com.example.funding.application.applicant;

import com.example.funding.project.ProjectBudgetRepository;
import com.example.funding.project.ProjectMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DraftService {
    private final ApplicantApplicationRepository applications;
    private final ProjectMemberRepository members;
    private final ProjectBudgetRepository budget;

    public DraftService(
            ApplicantApplicationRepository applications,
            ProjectMemberRepository members,
            ProjectBudgetRepository budget) {
        this.applications = applications;
        this.members = members;
        this.budget = budget;
    }

    public int saveDraft(long projectId, long currentUserId,
                         String purpose, long requestedFen) {
        validateDraftFields(projectId, currentUserId, purpose, requestedFen);

        if (!members.isProjectMember(projectId, currentUserId)) {
            throw new ProjectMembershipRequiredException();
        }

        return applications.insertDraft(
                projectId, currentUserId, purpose, requestedFen
        );
    }

    public int updateOwnDraft(long projectId, long draftId, long currentUserId,
                              String purpose, long requestedFen) {
        validateDraftFields(projectId, currentUserId, purpose, requestedFen);

        if (draftId <= 0) {
            throw new IllegalArgumentException("草稿编号必须为正数");
        }

        return applications.updateOwnDraft(
                projectId, draftId, currentUserId, purpose, requestedFen
        );
    }

    public enum SubmitResult {
        SUBMITTED,
        DRAFT_NOT_FOUND,
        INSUFFICIENT_BUDGET,
        NO_ELIGIBLE_APPROVER
    }

    @Transactional
    public SubmitResult submitOwnDraft(long projectId, long draftId, long currentUserId) {
        if (projectId <= 0 || draftId <= 0 || currentUserId <= 0) {
            throw new IllegalArgumentException("项目、草稿和用户编号必须为正数");
        }

        var lockedDraft = applications.findOwnDraftForUpdate(projectId, draftId, currentUserId);
        if (lockedDraft.isEmpty()) {
            return SubmitResult.DRAFT_NOT_FOUND;
        }

        var draft = lockedDraft.get();
        if (draft.purpose().isBlank() || draft.requestedFen() <= 0) {
            throw new IllegalArgumentException("提交时用途不能为空，申请金额必须大于 0");
        }

        if (!members.hasEligibleApprover(projectId, currentUserId)) {
            return SubmitResult.NO_ELIGIBLE_APPROVER;
        }

        int frozenRows = budget.freezeBudget(projectId, draft.requestedFen());
        if (frozenRows == 0) {
            return SubmitResult.INSUFFICIENT_BUDGET;
        }

        int updatedRows = applications.markOwnDraftPending(projectId, draftId, currentUserId);
        if (updatedRows != 1) {
            throw new IllegalStateException("提交草稿时预期更新一行");
        }

        return SubmitResult.SUBMITTED;
    }

    private void validateDraftFields(long projectId, long currentUserId,
                                     String purpose, long requestedFen) {
        if (projectId <= 0 || currentUserId <= 0) {
            throw new IllegalArgumentException("项目和用户编号必须为正数");
        }

        if (purpose == null) {
            throw new IllegalArgumentException("草稿用途不能为null，可以为空字符串");
        }

        if (purpose.codePointCount(0, purpose.length()) > 200) {
            throw new IllegalArgumentException("用途不能超过200个字符");
        }

        if (requestedFen < 0) {
            throw new IllegalArgumentException("草稿金额不能为负数");
        }
    }
}
