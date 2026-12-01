import { watch } from 'vue'
import { createDraft, findOwnApplications } from '../my-applications/myApplicationsApi.js'

export function useDashboard(state, actions) {
  const {
    activePage,
    approvalProjectSearch,
    approvalStatusFilter,
    budgetProject,
    draftDialog,
    draftMessage,
    isCreatingDraft,
    isGlobalAdmin,
    recentApplicationsMessage,
    recentApplicationsVersion,
    recentOwnApplications,
    settlementProjectSearch,
    settlementStatusFilter,
  } = state

  function openDraftDialog() {
    draftMessage.value = ''
    draftDialog.value?.showModal()
  }

  async function createDashboardDraft(event) {
    if (isCreatingDraft.value) return

    const form = event.currentTarget
    const fields = new FormData(form)
    const projectId = Number(fields.get('projectId'))
    const purpose = String(fields.get('purpose') ?? '').trim()
    const requestedFen = Math.round(Number(fields.get('amount')) * 100)

    if (!purpose || !Number.isSafeInteger(requestedFen) || requestedFen <= 0) {
      draftMessage.value = '请填写申请事项和有效金额。'
      return
    }

    isCreatingDraft.value = true
    draftMessage.value = ''

    try {
      const response = await createDraft(projectId, purpose, requestedFen)

      if (response.status === 201) {
        form.reset()
        draftDialog.value?.close()
        draftMessage.value = '草稿已保存，可在「我的申请」中查看。'
        if (budgetProject.value?.projectId === projectId) {
          recentApplicationsVersion.value += 1
        }
      } else {
        draftMessage.value = `保存失败（HTTP ${response.status}）。`
      }
    } catch {
      draftMessage.value = '无法连接申请服务，请稍后重试。'
    } finally {
      isCreatingDraft.value = false
    }
  }

  function openDashboardApprovals() {
    approvalProjectSearch.value = ''
    approvalStatusFilter.value = 'PENDING_L1'
    actions.openPendingApprovals()
  }

  function openDashboardSettlements() {
    settlementProjectSearch.value = ''
    settlementStatusFilter.value = 'pending'
    actions.openPendingSettlements()
  }

  watch(
      [activePage, budgetProject, recentApplicationsVersion],
      async ([page, project], previous, onCleanup) => {
        recentOwnApplications.value = []
        recentApplicationsMessage.value = ''
        if (page !== 'dashboard' || !project || isGlobalAdmin.value) return

        const controller = new AbortController()
        onCleanup(() => controller.abort())
        recentApplicationsMessage.value = '正在加载最近申请…'

        try {
          const response = await findOwnApplications(project.projectId, { signal: controller.signal })
          if (!response.ok) {
            recentApplicationsMessage.value = `申请加载失败（HTTP ${response.status}）。`
            return
          }

          const applications = await response.json()
          if (controller.signal.aborted) return

          recentOwnApplications.value = applications.slice(0, 3)
          recentApplicationsMessage.value = applications.length ? '' : '这个项目暂无我的申请。'
        } catch {
          if (!controller.signal.aborted) {
            recentApplicationsMessage.value = '无法加载最近申请，请稍后重试。'
          }
        }
      },
  )

  return {
    openDraftDialog,
    createDashboardDraft,
    openDashboardApprovals,
    openDashboardSettlements,
  }
}
