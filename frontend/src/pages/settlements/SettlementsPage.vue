<script setup>
import SettlementList from './SettlementList.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  settlementProjectSearch,
  settlementStatusFilter,
  showSettlementResults,
  isLoadingSettlements,
  isSettling,
  openPendingSettlements,
  selectedSettlementProject,
  matchingSettlementProjects,
} = useFundingWorkspace()
</script>

<template>
  <section>
        <h2>待结算</h2>

        <div class="filter-bar">
          <label>
            搜索项目
            <input
                v-model="settlementProjectSearch"
                type="search"
                placeholder="输入项目名称"
            />
          </label>

          <label>
            结算状态
            <select
                v-model="settlementStatusFilter"
                :disabled="!showSettlementResults || isLoadingSettlements || isSettling"
                @change="openPendingSettlements(selectedSettlementProject)"
            >
              <option value="pending">待结算</option>
              <option value="settled">已结算</option>
            </select>
          </label>

          <label>
            所属项目
            <select
                :value="showSettlementResults ? selectedSettlementProject.projectId : ''"
                :disabled="!matchingSettlementProjects.length || isLoadingSettlements || isSettling"
                @change="openPendingSettlements(
    matchingSettlementProjects.find(project => project.projectId === Number($event.target.value))
  )"
            >
              <option value="" disabled>
                {{ matchingSettlementProjects.length ? '请选择项目' : '没有匹配的财务项目' }}
              </option>
              <option
                  v-for="project in matchingSettlementProjects"
                  :key="project.projectId"
                  :value="project.projectId"
              >
                {{ project.name }}
              </option>
            </select>
          </label>
        </div>

        <SettlementList />
      </section>
</template>
