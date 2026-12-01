import { ref } from 'vue'

export function createDashboardState() {
  const draftDialog = ref(null)

  const draftMessage = ref('')

  const isCreatingDraft = ref(false)

  const recentOwnApplications = ref([])

  const recentApplicationsMessage = ref('')

  const recentApplicationsVersion = ref(0)

  return {
    draftDialog,
    draftMessage,
    isCreatingDraft,
    recentOwnApplications,
    recentApplicationsMessage,
    recentApplicationsVersion,
  }
}
