<script setup>
defineProps({
  label: { type: String, required: true },
})
</script>

<template>
  <div class="application-table-wrap" tabindex="0" role="region" :aria-label="label">
    <slot />
  </div>
</template>
