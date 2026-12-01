<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  updateOwnDraft,
  isSubmittingDraft,
} = useFundingWorkspace()

defineProps({
  application: { type: Object, required: true },
})
</script>

<template>
  <details>
    <summary>编辑草稿</summary>
    <form class="action-form"
          @submit.prevent="updateOwnDraft($event, application.applicationId)">
      <label>
        用途
        <input name="purpose" type="text" :value="application.purpose"
               maxlength="200" required :disabled="isSubmittingDraft" />
      </label>
      <label>
        申请金额（元）
        <input name="amount" type="number" :value="(application.requestedFen / 100).toFixed(2)"
               min="0.01" step="0.01" required :disabled="isSubmittingDraft" />
      </label>
      <button type="submit" :disabled="isSubmittingDraft">保存修改</button>
    </form>
  </details>
</template>
