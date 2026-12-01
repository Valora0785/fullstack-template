import { findPendingApprovals, approve, reject } from './approvalsApi.js'
import { findApplicationHistory } from '../../features/applications/applicationHistoryApi.js'

export function useApprovals(state) {
  const {
    activePage,
    approvalProject,
    approvalStatusFilter,
    currentUser,
    isApproving,
    isLoadingApprovals,
    pendingApplications,
    pendingApplicationsMessage,
    pendingProjectId,
  } = state

  async function openPendingApprovals(project = approvalProject.value) {
    if (!project?.roles?.includes('TEACHER') || isApproving.value || isLoadingApprovals.value) return

    activePage.value = 'approvals'
    isLoadingApprovals.value = true
    try {
      await loadPendingApplications(project.projectId)
    } finally {
      isLoadingApprovals.value = false
    }
  }

  async function loadPendingApplications(projectId) {
    const requestUser = currentUser.value
    const status = approvalStatusFilter.value
    const isPending = status === 'PENDING_L1'

    pendingProjectId.value = projectId
    pendingApplications.value = []
    pendingApplicationsMessage.value = '正在加载申请…'

    try {
      const response = await (isPending ? findPendingApprovals(projectId) : findApplicationHistory(projectId))
      if (currentUser.value !== requestUser) return

      if (!response.ok) {
        pendingApplicationsMessage.value = `审批列表加载失败（HTTP ${response.status}）`
        return
      }

      const applications = await response.json()
      if (currentUser.value !== requestUser) return

      pendingApplications.value = isPending
          ? applications
          : applications.filter(application => application.status === status)

      pendingApplicationsMessage.value = pendingApplications.value.length
          ? ''
          : isPending
              ? '这个项目暂无分配给你的待审批申请。'
              : '这个项目暂无符合该状态的申请。'
    } catch {
      if (currentUser.value === requestUser) {
        pendingApplicationsMessage.value = '无法加载审批列表，请重试。'
      }
    }
  }

  async function approveApplication(event, applicationId) {
    const projectId = pendingProjectId.value
    if (projectId === null || isApproving.value) return

    const fields = new FormData(event.currentTarget)
    const approvedFen = Math.round(Number(fields.get('approvedAmount')) * 100)
    isApproving.value = true
    pendingApplicationsMessage.value = ''

    try {
      const response = await approve(projectId, applicationId, approvedFen)

      if (response.status !== 204) {
        pendingApplicationsMessage.value = `批准失败（HTTP ${response.status}）`
        return
      }

      await loadPendingApplications(projectId)
    } catch {
      pendingApplicationsMessage.value = '无法连接审批服务，请重试。'
    } finally {
      isApproving.value = false
    }
  }

  async function rejectApplication(event, applicationId) {
    const projectId = pendingProjectId.value
    if (projectId === null || isApproving.value) return

    const fields = new FormData(event.currentTarget)
    const reason = String(fields.get('rejectionReason') ?? '').trim()

    if (!reason) {
      pendingApplicationsMessage.value = '请输入驳回原因。'
      return
    }

    isApproving.value = true
    pendingApplicationsMessage.value = ''

    try {
      const response = await reject(projectId, applicationId, reason)

      if (response.status !== 204) {
        pendingApplicationsMessage.value = `驳回失败（HTTP ${response.status}）`
        return
      }

      await loadPendingApplications(projectId)
    } catch {
      pendingApplicationsMessage.value = '无法连接审批服务，请重试。'
    } finally {
      isApproving.value = false
    }
  }

  return {
    openPendingApprovals,
    loadPendingApplications,
    approveApplication,
    rejectApplication,
  }
}
