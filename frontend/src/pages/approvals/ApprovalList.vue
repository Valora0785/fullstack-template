<script setup>
import ApprovalForm from './ApprovalForm.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  selectedApprovalProject,
  pendingApplications,
  formatBudget,
  pendingApplicationsMessage,
} = useFundingWorkspace()
</script>

<template>
  <div
        v-if="selectedApprovalProject"
        class="application-table-wrap"
        tabindex="0"
        role="region"
        aria-label="审批申请表格"
    >
      <table class="application-table">
        <thead>
        <tr>
          <th scope="col">申请事项</th>
          <th scope="col">所属项目</th>
          <th scope="col" class="amount-cell">申请金额</th>
          <th scope="col">审批状态</th>
          <th scope="col">操作</th>
        </tr>
        </thead>

        <tbody>
        <tr
            v-for="application in pendingApplications"
            :key="application.applicationId"
            class="application-row"
        >
          <td>{{ application.purpose }}</td>
          <td>{{ selectedApprovalProject.name }}</td>
          <td class="amount-cell">{{ formatBudget(application.requestedFen) }}</td>
          <td>
  <span v-if="application.status === 'PENDING_L1'" class="status-badge status-badge--pending">
    待我审批
  </span>
            <span v-else-if="application.status === 'APPROVED'" class="status-badge status-badge--approved">
    已通过
  </span>
            <span v-else-if="application.status === 'REJECTED'" class="status-badge status-badge--rejected">
    已驳回
  </span>
            <span v-else>{{ application.status }}</span>
          </td>
          <td>
            <ApprovalForm :application="application" />
          </td>
        </tr>

        <tr v-if="pendingApplicationsMessage">
          <td colspan="5" role="status">{{ pendingApplicationsMessage }}</td>
        </tr>
        </tbody>
      </table>
    </div>
</template>
