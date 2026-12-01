package com.example.funding.application.settlement;

import com.example.funding.project.ProjectBudgetRepository;
import com.example.funding.project.ProjectMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettlementService {
    private final SettlementRepository applications;
    private final ProjectMemberRepository members;
    private final ProjectBudgetRepository budget;

    public SettlementService(
            SettlementRepository applications,
            ProjectMemberRepository members,
            ProjectBudgetRepository budget) {
        this.applications = applications;
        this.members = members;
        this.budget = budget;
    }

    public enum SettlementResult {
        SETTLED,
        FORBIDDEN,
        APPLICATION_NOT_FOUND
    }

    @Transactional
    public SettlementResult settleApplication(
            long projectId, long applicationId, long financeUserId, long settledFen) {
        if (projectId <= 0 || applicationId <= 0 || financeUserId <= 0 || settledFen < 0) {
            throw new IllegalArgumentException("编号必须为正数，结算金额不能为负数");
        }

        if (!members.hasProjectRole(projectId, financeUserId, "FINANCE")) {
            return SettlementResult.FORBIDDEN;
        }

        var approvedAmount = applications.findApprovedFenForUpdate(projectId, applicationId);
        if (approvedAmount.isEmpty()) {
            return SettlementResult.APPLICATION_NOT_FOUND;
        }

        long approvedFen = approvedAmount.get();
        if (settledFen > approvedFen) {
            throw new IllegalArgumentException("结算金额不能超过批准金额");
        }

        int updatedRows = applications.settleApprovedApplication(
                projectId, applicationId, financeUserId, settledFen
        );
        if (updatedRows == 0) {
            return SettlementResult.APPLICATION_NOT_FOUND;
        }


        if (budget.settleFrozenBudget(projectId, approvedFen, settledFen) != 1) {
            throw new IllegalStateException("结算预算失败");
        }

        return SettlementResult.SETTLED;
    }
}
