import { ref, computed } from 'vue'

export function createNavigationState({ currentUser, projects }) {
  const activePage = ref('dashboard')

  const isGlobalAdmin = computed(() => currentUser.value?.globalAdmin === true)

  const canUseApplicationPages = computed(() => !isGlobalAdmin.value && !isFinanceOnly.value)

  const approvalProject = computed(() =>
      projects.value?.find(project => project.roles?.includes('TEACHER')) ?? null,
  )

  const settlementProject = computed(() =>
      projects.value?.find(project => project.roles?.includes('FINANCE')) ?? null,
  )

  const isFinanceOnly = computed(() => {
    const memberProjects = projects.value ?? []
    return memberProjects.length > 0 && memberProjects.every(
        project => project.roles?.length === 1 && project.roles.includes('FINANCE'),
    )
  })

  return {
    activePage,
    isGlobalAdmin,
    canUseApplicationPages,
    approvalProject,
    settlementProject,
    isFinanceOnly,
  }
}
