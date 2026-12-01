<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  saveProjectMember,
  isManagingMembers,
} = useFundingWorkspace()

defineProps({
  member: { type: Object, required: true },
})
</script>

<template>
  <form class="action-form" @submit.prevent="saveProjectMember($event, member.userId)">
    <label>
      角色
      <select name="roleCode" required :disabled="isManagingMembers">
        <option value="" selected disabled>请选择</option>
        <option value="TEACHER">老师</option>
        <option value="FINANCE">财务</option>
      </select>
    </label>
    <button type="submit" :disabled="isManagingMembers">分配角色</button>
  </form>
</template>
