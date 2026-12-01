<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  canUseApplicationPages,
  budgetProject,
  openOwnApplications,
  recentApplicationsMessage,
  projectsMessage,
  recentOwnApplications,
  formatBudget,
  ownApplicationStatusLabels,
} = useFundingWorkspace()
</script>

<template>
  <section v-if="canUseApplicationPages" class="budget-breakdown">
    <div class="applications-header">
      <h3>最近经费申请</h3>
      <button
          type="button"
          class="new-application-button"
          :disabled="!budgetProject"
          @click="openOwnApplications(budgetProject.projectId)"
      >
        查看我的申请
      </button>
    </div>

    <p v-if="budgetProject">所属项目：{{ budgetProject.name }}</p>

    <p v-if="recentApplicationsMessage || !budgetProject" role="status">
      {{ recentApplicationsMessage || projectsMessage || '暂无所属项目，无法展示申请。' }}
    </p>

    <ul v-if="recentOwnApplications.length">
      <li v-for="application in recentOwnApplications" :key="application.applicationId">
        {{ application.purpose }} · {{ formatBudget(application.requestedFen) }}
        · {{ ownApplicationStatusLabels[application.status] ?? application.status }}
      </li>
    </ul>
  </section>
</template>
