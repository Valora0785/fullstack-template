<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  formatBudget,
  budget,
} = useFundingWorkspace()
</script>

<template>
  <div class="budget-grid">
    <div class="budget-card">
      <p>总预算</p>
      <strong class="budget-amount">{{ formatBudget(budget?.totalBudgetFen) }}</strong>
    </div>

    <div class="budget-card budget-card--available">
      <p>可用预算</p>
      <strong class="budget-amount">{{ formatBudget(budget?.availableFen) }}</strong>
    </div>

    <div class="budget-card">
      <p>冻结金额</p>
      <strong class="budget-amount">{{ formatBudget(budget?.frozenFen) }}</strong>
    </div>

    <div class="budget-card">
      <p>已使用金额</p>
      <strong class="budget-amount">{{ formatBudget(budget?.usedFen) }}</strong>
    </div>
  </div>
</template>
