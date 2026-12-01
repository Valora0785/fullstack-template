import { ref, computed } from 'vue'

export function createMemberState({ projects, isGlobalAdmin }) {
  const managedProjectId = ref(null)

  const managedMembers = ref([])

  const memberListMessage = ref('')

  const memberActionMessage = ref('')

  const isManagingMembers = ref(false)

  const managedProject = computed(() =>
      projects.value?.find(project =>
          project.projectId === managedProjectId.value && isGlobalAdmin.value,
      ) ?? null,
  )

  const projectMemberRoleLabels = {
    ADMIN: '项目管理员',
    TEACHER: '老师',
    FINANCE: '财务',
  }

  return {
    managedProjectId,
    managedMembers,
    memberListMessage,
    memberActionMessage,
    isManagingMembers,
    managedProject,
    projectMemberRoleLabels,
  }
}
