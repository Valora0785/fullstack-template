<script setup>
import { useFundingWorkspace } from '../workspace/fundingWorkspace.js'

const {
  currentUserLabel,
  logout,
} = useFundingWorkspace()
</script>

<template>
  <header class="system-header">
    <strong>科研项目经费管理</strong>

    <div class="system-header-user">
      <span>{{ currentUserLabel }}</span>
      <button type="button" @click="logout">退出登录</button>
    </div>
  </header>
</template>
