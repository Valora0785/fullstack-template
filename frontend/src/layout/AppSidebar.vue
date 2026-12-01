<script setup>
import { useFundingWorkspace } from '../workspace/fundingWorkspace.js'

const {
  activePage,
  isFinanceOnly,
  isGlobalAdmin,
  canUseApplicationPages,
  openOwnApplications,
  approvalProject,
  isApproving,
  openPendingApprovals,
  settlementProject,
  openPendingSettlements,
} = useFundingWorkspace()
</script>

<template>
  <nav class="main-nav" aria-label="主导航">
    <small>首页</small>
    <button
        type="button"
        :aria-current="activePage === 'dashboard' ? 'page' : null"
        @click="activePage = 'dashboard'"
    >
      工作台
    </button>

    <template v-if="!isFinanceOnly">
      <small>项目管理</small>
      <button
          type="button"
          :aria-current="['projects', 'project-members'].includes(activePage) ? 'page' : null"
          @click="activePage = 'projects'"
      >
        {{ isGlobalAdmin ? '全部项目' : '我的项目' }}
      </button>
    </template>

    <small v-if="!isGlobalAdmin">经费业务</small>
    <button
        v-if="canUseApplicationPages"
        type="button"
        :aria-current="activePage === 'own-applications' ? 'page' : null"
        @click="openOwnApplications()"
    >
      我的申请
    </button>

    <button
        v-if="approvalProject"
        type="button"
        :disabled="isApproving"
        :aria-current="activePage === 'approvals' ? 'page' : null"
        @click="openPendingApprovals()"
    >
      待我审批
    </button>

    <button
        v-if="settlementProject"
        type="button"
        :aria-current="activePage === 'settlements' ? 'page' : null"
        @click="openPendingSettlements()"
    >
      待结算
    </button>
  </nav>
</template>
