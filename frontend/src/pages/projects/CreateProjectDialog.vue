<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  isGlobalAdmin,
  guardProjectDialog,
  createProject,
  isCreatingProject,
  createProjectMessage,
  createProjectDialog,
} = useFundingWorkspace()
</script>

<template>
  <dialog v-if="isGlobalAdmin" ref="createProjectDialog" class="draft-dialog"
          aria-labelledby="create-project-title" @cancel="guardProjectDialog">
    <h3 id="create-project-title">新建项目</h3>
    <form @submit.prevent="createProject">
      <label>
        项目名称
        <input name="name" maxlength="200" required :disabled="isCreatingProject" />
      </label>
      <label>
        初始预算（元）
        <input name="budget" type="number" min="0" step="0.01" required
               :disabled="isCreatingProject" />
      </label>
      <p v-if="createProjectMessage" role="status">{{ createProjectMessage }}</p>
      <div class="button-group dialog-actions">
        <button type="button" :disabled="isCreatingProject"
                @click="createProjectDialog.close()">关闭</button>
        <button type="submit" :disabled="isCreatingProject">
          {{ isCreatingProject ? '创建中…' : '创建项目' }}
        </button>
      </div>
    </form>
  </dialog>
</template>
