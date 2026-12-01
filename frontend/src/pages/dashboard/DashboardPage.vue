<script setup>
import CreateDraftDialog from './CreateDraftDialog.vue'
import DashboardTodo from './DashboardTodo.vue'
import RecentApplications from './RecentApplications.vue'
import ProjectBudget from '../projects/ProjectBudget.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  canUseApplicationPages,
  projects,
  openDraftDialog,
  budgetProject,
  budgetProjectId,
  budgetMessage,
  projectsMessage,
} = useFundingWorkspace()
</script>

<template>
  <section>

    <div class="applications-header">
      <h2>工作台</h2>
      <button
          type="button"
          class="new-application-button"
          v-if="canUseApplicationPages"
          :disabled="!projects?.length"
          @click="openDraftDialog"
      >
        新建申请
      </button>
    </div>

    <CreateDraftDialog />
    <label v-if="(projects?.length ?? 0) > 1" class="budget-project-picker">
      统计范围
      <select :value="budgetProject?.projectId"
              @change="budgetProjectId = Number($event.target.value)">
        <option v-for="project in projects" :key="project.projectId" :value="project.projectId">
          {{ project.name }}
        </option>
      </select>
    </label>
    <p v-else-if="budgetProject">统计范围：{{ budgetProject.name }}</p>
    <p v-if="budgetMessage || !budgetProject" role="status">
      {{ budgetMessage || projectsMessage || '暂无所属项目，无法展示预算。' }}
    </p>
    <ProjectBudget />

    <DashboardTodo />

    <RecentApplications />
  </section>
</template>
