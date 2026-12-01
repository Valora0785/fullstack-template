<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  login,
  loginMessage,
  isLoggingIn,
} = useFundingWorkspace()
</script>

<template>
  <form @submit.prevent="login" class="login-card">
    <h1 class="login-title">科研经费管理系统</h1>
    <p role="status">{{ loginMessage }}</p>
    <label>
      用户名
      <input name="username" autocomplete="username" required />
    </label>

    <label>
      密码
      <input name="password" type="password" autocomplete="current-password" required />
    </label>

    <button type="submit" :disabled="isLoggingIn">
      {{ isLoggingIn ? '登录中…' : '登录' }}
    </button>
  </form>
</template>
