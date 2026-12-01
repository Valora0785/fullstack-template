import { ref, computed } from 'vue'

export function createApprovalState({ projects }) {
  const approvalProjectSearch = ref('')

  const approvalStatusFilter = ref('PENDING_L1')

  const isLoadingApprovals = ref(false)

  const matchingApprovalProjects = computed(() => {
    const keyword = approvalProjectSearch.value.trim().toLowerCase()

    return (projects.value ?? []).filter(project =>
        project.roles?.includes('TEACHER') &&
        project.name.toLowerCase().includes(keyword),
    )
  })

  const selectedApprovalProject = computed(() =>
      matchingApprovalProjects.value.find(project => project.projectId === pendingProjectId.value) ?? null,
  )

  const pendingApplications = ref([])

  const pendingApplicationsMessage = ref('')

  const pendingProjectId = ref(null)

  const isApproving = ref(false)

  return {
    approvalProjectSearch,
    approvalStatusFilter,
    isLoadingApprovals,
    matchingApprovalProjects,
    selectedApprovalProject,
    pendingApplications,
    pendingApplicationsMessage,
    pendingProjectId,
    isApproving,
  }
}
