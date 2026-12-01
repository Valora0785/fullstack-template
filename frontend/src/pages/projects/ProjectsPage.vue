<script setup>
import CreateProjectDialog from './CreateProjectDialog.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  isGlobalAdmin,
  openCreateProjectDialog,
  myProjectSearch,
  projectsMessage,
  projects,
  matchingMyProjects,
  canUseApplicationPages,
  isSubmittingDraft,
  openOwnApplications,
  isApproving,
  openPendingApprovals,
  openPendingSettlements,
  isManagingMembers,
  openProjectMembers,
} = useFundingWorkspace()
</script>

<template>
  <section>
    <div class="applications-header">
      <h2>{{ isGlobalAdmin ? '全部项目' : '我的项目' }}</h2>
      <button v-if="isGlobalAdmin" type="button" class="new-application-button"
              @click="openCreateProjectDialog">新建项目</button>
    </div>

    <CreateProjectDialog />

    <div class="filter-bar">
      <label>
        搜索项目
        <input v-model="myProjectSearch" type="search" placeholder="输入项目名称" />
      </label>
    </div>

    <p v-if="projectsMessage" role="status">{{ projectsMessage }}</p>
    <p v-else-if="!projects?.length">暂无所属项目</p>
    <p v-else-if="!matchingMyProjects.length">没有匹配的项目。</p>
    <div
        v-else
        class="application-table-wrap"
        tabindex="0"
        role="region"
        aria-label="我的项目表格"
    >
      <table class="application-table">
        <thead>
        <tr>
          <th scope="col">项目编号</th>
          <th scope="col">项目名称</th>
          <th scope="col">操作</th>
        </tr>
        </thead>

        <tbody>
        <tr
            v-for="project in matchingMyProjects"
            :key="project.projectId"
            class="application-row"
        >
          <td>{{ project.projectId }}</td>
          <td>{{ project.name }}</td>
          <td>
            <div class="button-group">
              <button
                  v-if="canUseApplicationPages"
                  type="button"
                  :disabled="isSubmittingDraft"
                  @click="openOwnApplications(project.projectId)"
              >
                查看我的申请
              </button>

              <button
                  v-if="project.roles?.includes('TEACHER')"
                  type="button"
                  :disabled="isApproving"
                  @click="openPendingApprovals(project)"
              >
                查看待审批
              </button>

              <button
                  v-if="project.roles?.includes('FINANCE')"
                  type="button"
                  @click="openPendingSettlements(project)"
              >
                查看待结算
              </button>

              <button
                  v-if="isGlobalAdmin"
                  type="button"
                  :disabled="isManagingMembers"
                  @click="openProjectMembers(project)"
              >
                成员管理
              </button>
            </div>
          </td>
        </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
