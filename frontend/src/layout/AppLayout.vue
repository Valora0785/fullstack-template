<script setup>
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
import { useFundingWorkspace } from '../workspace/fundingWorkspace.js'

const {
  logoutMessage,
} = useFundingWorkspace()
</script>

<template>
  <AppHeader />
  <div class="system-layout">
    <AppSidebar />
    <div class="system-content">
      <p v-if="logoutMessage" role="status">{{ logoutMessage }}</p>
      <slot />
    </div>
  </div>
</template>
