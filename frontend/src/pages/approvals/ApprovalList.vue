<script setup>
import ApplicationStatusBadge from '../../components/applications/ApplicationStatusBadge.vue'
import TableRegion from '../../components/shared/TableRegion.vue'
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
  <TableRegion v-if="selectedApprovalProject" label="审批申请表格">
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
  <ApplicationStatusBadge v-if="application.status === 'PENDING_L1'" tone="pending">
    待我审批
  </ApplicationStatusBadge>
            <ApplicationStatusBadge v-else-if="application.status === 'APPROVED'" tone="approved">
    已通过
  </ApplicationStatusBadge>
            <ApplicationStatusBadge v-else-if="application.status === 'REJECTED'" tone="rejected">
    已驳回
  </ApplicationStatusBadge>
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
    </TableRegion>
</template>
