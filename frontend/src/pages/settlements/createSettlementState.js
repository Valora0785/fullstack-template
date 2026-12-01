import { ref, computed } from 'vue'

export function createSettlementState({ projects }) {
  const settlementProjectSearch = ref('')

  const settlementStatusFilter = ref('pending')

  const selectedSettlementProject = ref(null)

  const isLoadingSettlements = ref(false)

  const matchingSettlementProjects = computed(() => {
    const keyword = settlementProjectSearch.value.trim().toLowerCase()

    return (projects.value ?? []).filter(project =>
        project.roles?.includes('FINANCE') &&
        project.name.toLowerCase().includes(keyword),
    )
  })

  const showSettlementResults = computed(() =>
      matchingSettlementProjects.value.some(
          project => project.projectId === selectedSettlementProject.value?.projectId,
      ),
  )

  const isSettling = ref(false)

  const settlementActionMessage = ref('')

  const pendingSettlements = ref([])

  const pendingSettlementsMessage = ref('')

  return {
    settlementProjectSearch,
    settlementStatusFilter,
    selectedSettlementProject,
    isLoadingSettlements,
    matchingSettlementProjects,
    showSettlementResults,
    isSettling,
    settlementActionMessage,
    pendingSettlements,
    pendingSettlementsMessage,
  }
}
