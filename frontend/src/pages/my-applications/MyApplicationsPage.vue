<script setup>
import EditDraftForm from './EditDraftForm.vue'
import CancelApplicationForm from './CancelApplicationForm.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  projectsMessage,
  projects,
  ownApplicationsProjectId,
  isLoadingOwnApplications,
  isSubmittingDraft,
  openOwnApplications,
  ownApplications,
  formatBudget,
  ownApplicationStatusLabels,
  submitOwnDraft,
  ownApplicationsMessage,
} = useFundingWorkspace()
</script>

<template>
  <section>
    <h2>我的申请</h2>

    <p v-if="projectsMessage" role="status">{{ projectsMessage }}</p>
    <p v-else-if="!projects?.length">暂无所属项目，无法查看申请。</p>

    <div v-else class="filter-bar">
      <label>
        所属项目
        <select
            :value="ownApplicationsProjectId"
            :disabled="isLoadingOwnApplications || isSubmittingDraft"
            @change="openOwnApplications(Number($event.target.value))"
        >
          <option v-for="project in projects" :key="project.projectId" :value="project.projectId">
            {{ project.name }}
          </option>
        </select>
      </label>
    </div>

    <div v-if="projects?.length" class="application-table-wrap"
         tabindex="0" role="region" aria-label="我的申请表格">
      <table class="application-table">
        <thead>
        <tr>
          <th scope="col">申请事项</th>
          <th scope="col" class="amount-cell">申请金额</th>
          <th scope="col" class="amount-cell">批准金额</th>
          <th scope="col" class="amount-cell">实际结算金额</th>
          <th scope="col">申请状态</th>
          <th scope="col">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="application in ownApplications"
            :key="application.applicationId" class="application-row">
          <td>{{ application.purpose }}</td>
          <td class="amount-cell">{{ formatBudget(application.requestedFen) }}</td>
          <td class="amount-cell">
            {{ application.approvedFen == null ? '—' : formatBudget(application.approvedFen) }}
          </td>
          <td class="amount-cell">
            {{ application.settledFen == null ? '尚未结算' : formatBudget(application.settledFen) }}
          </td>
          <td>
              <span v-if="application.status === 'PENDING_L1'"
                    class="status-badge status-badge--pending">待审批</span>
            <span v-else-if="['APPROVED', 'SETTLED'].includes(application.status)"
                  class="status-badge status-badge--approved">
                {{ ownApplicationStatusLabels[application.status] }}
              </span>
            <span v-else-if="application.status === 'REJECTED'"
                  class="status-badge status-badge--rejected">已驳回</span>
            <span v-else-if="['CANCELED', 'CANCELLED'].includes(application.status)"
                  class="status-badge status-badge--canceled">已取消</span>
            <span v-else>{{ ownApplicationStatusLabels[application.status] ?? application.status }}</span>
          </td>
          <td>
            <template v-if="application.status === 'DRAFT'">
              <EditDraftForm :application="application" />
              <button type="button" :disabled="isSubmittingDraft"
                      @click="submitOwnDraft(application.applicationId)">
                提交申请
              </button>
            </template>
            <CancelApplicationForm
                v-else-if="['PENDING_L1', 'APPROVED'].includes(application.status)"
                :application="application"
            />
            <span v-else>—</span>
          </td>
        </tr>
        <tr v-if="ownApplicationsMessage">
          <td colspan="6" role="status">{{ ownApplicationsMessage }}</td>
        </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
