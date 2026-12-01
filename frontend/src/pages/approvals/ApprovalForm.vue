<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  approvalStatusFilter,
  approveApplication,
  isApproving,
  rejectApplication,
} = useFundingWorkspace()

defineProps({
  application: { type: Object, required: true },
})
</script>

<template>
  <form
      v-if="approvalStatusFilter === 'PENDING_L1' && application.status === 'PENDING_L1'"
      class="action-form"
      @submit.prevent="approveApplication($event, application.applicationId)"
  >
    <label>
      批准金额（元）
      <input
          name="approvedAmount"
          type="number"
          min="0.01"
          :max="application.requestedFen / 100"
          step="0.01"
          required
      />
    </label>
    <button type="submit" :disabled="isApproving">批准</button>
  </form>
  <form
      v-if="approvalStatusFilter === 'PENDING_L1' && application.status === 'PENDING_L1'"
      class="action-form"
      @submit.prevent="rejectApplication($event, application.applicationId)"
  >
    <label>
      驳回原因
      <input name="rejectionReason" type="text" required :disabled="isApproving" />
    </label>
    <button type="submit" :disabled="isApproving">驳回</button>
  </form>
  <span v-else>—</span>
</template>
