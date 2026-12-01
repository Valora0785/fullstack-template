<script setup>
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
  <div
      v-if="showSettlementResults"
      class="application-table-wrap"
      tabindex="0"
      role="region"
      aria-label="结算申请表格"
  >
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
              <span
                  class="status-badge"
                  :class="settlementStatusFilter === 'settled'
                  ? 'status-badge--approved'
                  : 'status-badge--pending'"
              >
                {{ settlementStatusFilter === 'settled' ? '已结算' : '待结算' }}
              </span>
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
  </div>
</template>
