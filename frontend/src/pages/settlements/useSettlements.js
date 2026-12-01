import { settle, findPendingSettlements } from './settlementsApi.js'
import { findApplicationHistory } from '../../features/applications/applicationHistoryApi.js'

export function useSettlements(state, actions) {
  const {
    activePage,
    currentUser,
    isLoadingSettlements,
    isSettling,
    pendingSettlements,
    pendingSettlementsMessage,
    selectedSettlementProject,
    settlementActionMessage,
    settlementProject,
    settlementStatusFilter,
  } = state

  async function settleApplication(event, application) {
    const project = selectedSettlementProject.value
    const requestUser = currentUser.value
    if (!requestUser || !project?.roles?.includes('FINANCE') ||
        isLoadingSettlements.value || isSettling.value ||
        settlementStatusFilter.value !== 'pending') return

    const fields = new FormData(event.currentTarget)
    const amount = String(fields.get('settledAmount') ?? '').trim()
    const settledFen = Math.round(Number(amount) * 100)

    if (!amount || !Number.isSafeInteger(settledFen) || settledFen < 0 ||
        settledFen > application.approvedFen) {
      settlementActionMessage.value = '请输入有效的结算金额，且金额不能超过批准金额。'
      return
    }

    const confirmation = '确认结算「' + application.purpose + '」，实际金额 ' +
        actions.formatBudget(settledFen) + '？'
    if (!window.confirm(confirmation)) return

    isSettling.value = true
    settlementActionMessage.value = ''
    try {
      const response = await settle(project.projectId, application.applicationId, settledFen)
      if (currentUser.value !== requestUser) return

      if (response.status === 204) {
        await loadPendingSettlements(project.projectId)
        if (currentUser.value === requestUser) {
          settlementActionMessage.value = '结算成功。'
        }
      } else {
        settlementActionMessage.value = '结算失败（HTTP ' + response.status + '）。'
      }
    } catch {
      if (currentUser.value === requestUser) {
        settlementActionMessage.value = '无法连接结算服务，请先刷新列表确认结果。'
      }
    } finally {
      isSettling.value = false
    }
  }

  async function openPendingSettlements(project = settlementProject.value) {
    if (!project?.roles?.includes('FINANCE') || isLoadingSettlements.value || isSettling.value) return

    settlementActionMessage.value = ''

    activePage.value = 'settlements'
    selectedSettlementProject.value = project
    isLoadingSettlements.value = true
    try {
      await loadPendingSettlements(project.projectId)
    } finally {
      isLoadingSettlements.value = false
    }
  }

  async function loadPendingSettlements(projectId) {
    const requestUser = currentUser.value
    const showSettled = settlementStatusFilter.value === 'settled'

    pendingSettlements.value = []
    pendingSettlementsMessage.value = '正在加载申请…'

    try {
      const response = await (showSettled ? findApplicationHistory(projectId) : findPendingSettlements(projectId))
      if (currentUser.value !== requestUser) return

      if (!response.ok) {
        pendingSettlementsMessage.value = `列表加载失败（HTTP ${response.status}）`
        return
      }

      const applications = await response.json()
      if (currentUser.value !== requestUser) return

      pendingSettlements.value = showSettled
          ? applications.filter(application => application.status === 'SETTLED')
          : applications

      pendingSettlementsMessage.value = pendingSettlements.value.length
          ? ''
          : showSettled ? '这个项目暂无已结算申请。' : '这个项目暂无待结算申请。'
    } catch {
      if (currentUser.value === requestUser) {
        pendingSettlementsMessage.value = '无法加载申请列表，请稍后重试。'
      }
    }
  }

  return {
    settleApplication,
    openPendingSettlements,
    loadPendingSettlements,
  }
}
