<script setup>
const search = defineModel({ type: String, required: true })
</script>

<template>
  <label>
    搜索项目
    <input v-model="search" type="search" placeholder="输入项目名称" />
  </label>
</template>
