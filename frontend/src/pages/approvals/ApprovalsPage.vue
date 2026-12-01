<script setup>
import ApprovalList from './ApprovalList.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  approvalProjectSearch,
  approvalStatusFilter,
  selectedApprovalProject,
  isLoadingApprovals,
  isApproving,
  openPendingApprovals,
  matchingApprovalProjects,
} = useFundingWorkspace()
</script>

<template>
  <section>
        <h2>待我审批</h2>

        <div class="filter-bar">
          <label>
            搜索项目
            <input
                v-model="approvalProjectSearch"
                type="search"
                placeholder="输入项目名称"
            />
          </label>

          <label>
            审批状态
            <select
                v-model="approvalStatusFilter"
                :disabled="!selectedApprovalProject || isLoadingApprovals || isApproving"
                @change="openPendingApprovals(selectedApprovalProject)"
            >
              <option value="PENDING_L1">待我审批</option>
              <option value="APPROVED">项目内已通过（待结算）</option>
              <option value="REJECTED">项目内已驳回</option>
            </select>
          </label>

          <label>
            所属项目
            <select
                :value="selectedApprovalProject?.projectId ?? ''"
                :disabled="!matchingApprovalProjects.length || isLoadingApprovals || isApproving"
                @change="openPendingApprovals(
    matchingApprovalProjects.find(project => project.projectId === Number($event.target.value))
  )"
            >
              <option value="" disabled>
                {{ matchingApprovalProjects.length ? '请选择项目' : '没有匹配的审批项目' }}
              </option>
              <option
                  v-for="project in matchingApprovalProjects"
                  :key="project.projectId"
                  :value="project.projectId"
              >
                {{ project.name }}
              </option>
            </select>
          </label>
        </div>

        <ApprovalList />
      </section>
</template>
