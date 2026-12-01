import { ref, computed } from 'vue'

export function createProjectState() {
  const projects = ref(null)

  const myProjectSearch = ref('')

  const matchingMyProjects = computed(() => {
    const keyword = myProjectSearch.value.trim().toLowerCase()
    return (projects.value ?? []).filter(project =>
        project.name.toLowerCase().includes(keyword),
    )
  })

  const projectsMessage = ref('')

  const budget = ref(null)

  const budgetMessage = ref('')

  const budgetProjectId = ref(null)

  const budgetProject = computed(() => {
    const memberProjects = projects.value ?? []
    return memberProjects.find(project => project.projectId === budgetProjectId.value)
        ?? memberProjects[0]
        ?? null
  })

  const createProjectDialog = ref(null)

  const createProjectMessage = ref('')

  const isCreatingProject = ref(false)

  return {
    projects,
    myProjectSearch,
    matchingMyProjects,
    projectsMessage,
    budget,
    budgetMessage,
    budgetProjectId,
    budgetProject,
    createProjectDialog,
    createProjectMessage,
    isCreatingProject,
  }
}
