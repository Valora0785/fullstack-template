<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  approvalProject,
  settlementProject,
  isLoadingApprovals,
  isApproving,
  openDashboardApprovals,
  isLoadingSettlements,
  isSettling,
  openDashboardSettlements,
} = useFundingWorkspace()
</script>

<template>
  <section v-if="approvalProject || settlementProject" class="budget-breakdown">
    <div class="applications-header">
      <h3>待办</h3>

      <div class="button-group">
        <button
            v-if="approvalProject"
            type="button"
            class="new-application-button"
            :disabled="isLoadingApprovals || isApproving"
            @click="openDashboardApprovals"
        >
          待我审批
        </button>

        <button
            v-if="settlementProject"
            type="button"
            class="new-application-button"
            :disabled="isLoadingSettlements || isSettling"
            @click="openDashboardSettlements"
        >
          待结算
        </button>
      </div>
    </div>
  </section>
</template>
