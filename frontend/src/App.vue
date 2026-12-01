<script setup>
import { provide } from 'vue'
import { createFundingWorkspace, fundingWorkspaceKey } from './workspace/fundingWorkspace.js'
import AppLayout from './layout/AppLayout.vue'
import LoginPage from './pages/login/LoginPage.vue'
import DashboardPage from './pages/dashboard/DashboardPage.vue'
import DemoApplicationsPage from './pages/demo-applications/DemoApplicationsPage.vue'
import ProjectsPage from './pages/projects/ProjectsPage.vue'
import ProjectMembersPage from './pages/project-members/ProjectMembersPage.vue'
import MyApplicationsPage from './pages/my-applications/MyApplicationsPage.vue'
import ApprovalsPage from './pages/approvals/ApprovalsPage.vue'
import SettlementsPage from './pages/settlements/SettlementsPage.vue'

const workspace = createFundingWorkspace()
provide(fundingWorkspaceKey, workspace)

const {
  activePage, approvalProject, isCheckingSession, isLoggedIn, managedProject,
  projects, projectsMessage, settlementProject,
} = workspace
</script>

<template>
  <main class="funding-app" :class="{ 'login-page': !isCheckingSession && !isLoggedIn }">
    <p v-if="isCheckingSession" role="status">正在检查登录状态…</p>
    <LoginPage v-else-if="!isLoggedIn" />
    <AppLayout v-else>
      <DashboardPage v-show="activePage === 'dashboard'" />
      <DemoApplicationsPage v-show="activePage === 'applications'" />
      <ProjectsPage v-if="projects !== null || projectsMessage" v-show="activePage === 'projects'" />
      <ProjectMembersPage v-if="activePage === 'project-members' && managedProject" />
      <MyApplicationsPage v-if="activePage === 'own-applications'" />
      <ApprovalsPage v-if="approvalProject && activePage === 'approvals'" />
      <SettlementsPage v-if="settlementProject && activePage === 'settlements'" />
    </AppLayout>
  </main>
</template>

<style src="./assets/workspace.css"></style>
