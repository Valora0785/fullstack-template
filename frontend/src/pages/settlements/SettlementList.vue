<script setup>
import ApplicationStatusBadge from '../../components/applications/ApplicationStatusBadge.vue'
import TableRegion from '../../components/shared/TableRegion.vue'
import SettlementForm from './SettlementForm.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  showSettlementResults,
  pendingSettlements,
  selectedSettlementProject,
  formatBudget,
  settlementStatusFilter,
  settlementActionMessage,
  pendingSettlementsMessage,
} = useFundingWorkspace()
</script>

<template>
  <TableRegion v-if="showSettlementResults" label="结算申请表格">
    <table class="application-table">
      <thead>
      <tr>
        <th scope="col">申请事项</th>
        <th scope="col">所属项目</th>
        <th scope="col" class="amount-cell">申请金额</th>
        <th scope="col" class="amount-cell">批准金额</th>
        <th scope="col">结算状态</th>
        <th scope="col">操作</th>
      </tr>
      </thead>
      <tbody>
      <tr
          v-for="application in pendingSettlements"
          :key="application.applicationId"
          class="application-row"
      >
        <td>{{ application.purpose }}</td>
        <td>{{ selectedSettlementProject.name }}</td>
        <td class="amount-cell">{{ formatBudget(application.requestedFen) }}</td>
        <td class="amount-cell">{{ formatBudget(application.approvedFen) }}</td>
        <td>
              <ApplicationStatusBadge
                  :tone="settlementStatusFilter === 'settled'
                  ? 'approved'
                  : 'pending'"
              >
                {{ settlementStatusFilter === 'settled' ? '已结算' : '待结算' }}
              </ApplicationStatusBadge>
        </td>
        <td>
          <SettlementForm
              v-if="settlementStatusFilter === 'pending' && application.approvedFen != null"
              :application="application"
          />
          <span v-else>—</span>
        </td>
      </tr>
      <tr v-if="settlementActionMessage">
        <td colspan="6" role="status">{{ settlementActionMessage }}</td>
      </tr>
      <tr v-if="pendingSettlementsMessage">
        <td colspan="6" role="status">{{ pendingSettlementsMessage }}</td>
      </tr>
      </tbody>
    </table>
  </TableRegion>
</template>
