<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  cancelOwnApplication,
  isSubmittingDraft,
} = useFundingWorkspace()

defineProps({
  application: { type: Object, required: true },
})
</script>

<template>
  <form
      class="action-form"
      @submit.prevent="cancelOwnApplication($event, application.applicationId)"
  >
    <label>
      取消原因
      <input
          name="cancellationReason"
          type="text"
          maxlength="200"
          required
          :disabled="isSubmittingDraft"
      />
    </label>
    <button type="submit" :disabled="isSubmittingDraft">取消申请</button>
  </form>
</template>
