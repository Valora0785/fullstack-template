import { ref } from 'vue'

export function createApplicationState() {
  const ownApplicationStatusLabels = {
    DRAFT: '草稿',
    PENDING_L1: '待审批',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    SETTLED: '已结算',
    CANCELED: '已取消',
    CANCELLED: '已取消',
  }

  const ownApplications = ref([])

  const ownApplicationsMessage = ref('')

  const ownApplicationsProjectId = ref(null)

  const isSubmittingDraft = ref(false)

  const isLoadingOwnApplications = ref(false)

  return {
    ownApplicationStatusLabels,
    ownApplications,
    ownApplicationsMessage,
    ownApplicationsProjectId,
    isSubmittingDraft,
    isLoadingOwnApplications,
  }
}
