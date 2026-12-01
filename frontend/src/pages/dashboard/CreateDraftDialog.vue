<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  createDashboardDraft,
  projects,
  draftMessage,
  draftDialog,
  isCreatingDraft,
} = useFundingWorkspace()
</script>

<template>
  <dialog ref="draftDialog" class="draft-dialog" aria-labelledby="draft-dialog-title">
    <h3 id="draft-dialog-title">新建申请</h3>

    <form @submit.prevent="createDashboardDraft">
      <label>
        所属项目
        <select name="projectId" required>
          <option v-for="project in projects" :key="project.projectId" :value="project.projectId">
            {{ project.name }}
          </option>
        </select>
      </label>

      <label>
        申请事项
        <input name="purpose" required />
      </label>

      <label>
        申请金额（元）
        <input name="amount" type="number" min="0.01" step="0.01" required />
      </label>

      <p v-if="draftMessage" role="status">{{ draftMessage }}</p>

      <div class="button-group dialog-actions">
        <button type="button" @click="draftDialog.close()">关闭</button>
        <button type="submit" class="new-application-button" :disabled="isCreatingDraft">
          {{ isCreatingDraft ? '保存中…' : '保存草稿' }}
        </button>
      </div>
    </form>
  </dialog>
</template>
