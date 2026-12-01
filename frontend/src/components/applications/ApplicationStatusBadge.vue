<script setup>
defineProps({
  tone: { type: String, required: true },
})
</script>

<template>
  <span class="status-badge" :class="`status-badge--${tone}`"><slot /></span>
</template>
