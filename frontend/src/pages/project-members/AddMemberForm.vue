<script setup>
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  saveProjectMember,
  isManagingMembers,
} = useFundingWorkspace()
</script>

<template>
  <form class="action-form member-add-form" @submit.prevent="saveProjectMember($event)">
    <label>
      要添加的用户编号
      <input name="userId" type="number" min="1" step="1" required
             :disabled="isManagingMembers" />
    </label>
    <button type="submit" :disabled="isManagingMembers">添加成员</button>
  </form>
</template>
