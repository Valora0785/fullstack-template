<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  settleApplication,
  isSettling,
} = useFundingWorkspace()

defineProps({
  application: { type: Object, required: true },
})
</script>

<template>
  <form
      class="action-form"
      @submit.prevent="settleApplication($event, application)"
  >
    <label>
      实际金额（元）
      <input
          name="settledAmount"
          type="number"
          min="0"
          :max="application.approvedFen / 100"
          step="0.01"
          required
          :disabled="isSettling"
      />
    </label>
    <button type="submit" :disabled="isSettling">
      {{ isSettling ? '结算中…' : '确认结算' }}
    </button>
  </form>
</template>
