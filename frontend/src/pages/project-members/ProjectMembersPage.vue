<script setup>
import TableRegion from '../../components/shared/TableRegion.vue'
import AddMemberForm from './AddMemberForm.vue'
import MemberRoleForm from './MemberRoleForm.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  activePage,
  managedProject,
  memberActionMessage,
  managedMembers,
  formatProjectMemberRoles,
  memberListMessage,
} = useFundingWorkspace()
</script>

<template>
  <section>
    <div class="applications-header">
      <h2>成员管理</h2>
      <button type="button" @click="activePage = 'projects'">返回我的项目</button>
    </div>
    <p class="member-project-name">所属项目：{{ managedProject.name }}</p>

    <AddMemberForm />

    <p v-if="memberActionMessage" role="status">{{ memberActionMessage }}</p>

    <TableRegion label="项目成员表格">
      <table class="application-table">
        <thead>
        <tr>
          <th scope="col">用户编号</th>
          <th scope="col">登录账号</th>
          <th scope="col">当前角色</th>
          <th scope="col">分配角色</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="member in managedMembers" :key="member.userId" class="application-row">
          <td>{{ member.userId }}</td>
          <td>{{ member.username }}</td>
          <td>{{ formatProjectMemberRoles(member.roles) }}</td>
          <td>
            <MemberRoleForm :member="member" />
          </td>
        </tr>
        <tr v-if="memberListMessage">
          <td colspan="4" role="status">{{ memberListMessage }}</td>
        </tr>
        </tbody>
      </table>
    </TableRegion>
  </section>
</template>
