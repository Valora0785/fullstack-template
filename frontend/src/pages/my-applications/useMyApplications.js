import { findOwnApplications, updateDraft, submitDraft, cancelApplication } from './myApplicationsApi.js'

export function useMyApplications(state) {
  const {
    activePage,
    currentUser,
    isLoadingOwnApplications,
    isSubmittingDraft,
    ownApplications,
    ownApplicationsMessage,
    ownApplicationsProjectId,
    projects,
  } = state

  async function openOwnApplications(projectId = projects.value?.[0]?.projectId) {
    if (isLoadingOwnApplications.value || isSubmittingDraft.value) return

    activePage.value = 'own-applications'
    if (projectId == null) return

    isLoadingOwnApplications.value = true
    try {
      await loadOwnApplications(projectId)
    } finally {
      isLoadingOwnApplications.value = false
    }
  }

  async function loadOwnApplications(projectId) {
    const requestUser = currentUser.value
    ownApplicationsProjectId.value = projectId
    ownApplications.value = []
    ownApplicationsMessage.value = '正在加载申请…'

    try {
      const response = await findOwnApplications(projectId)
      if (currentUser.value !== requestUser) return

      if (!response.ok) {
        ownApplicationsMessage.value = `申请加载失败（HTTP ${response.status}）`
        return
      }

      const applications = await response.json()
      if (currentUser.value !== requestUser) return

      ownApplications.value = applications
      ownApplicationsMessage.value = applications.length ? '' : '这个项目暂无我的申请。'
    } catch {
      if (currentUser.value === requestUser) {
        ownApplicationsMessage.value = '无法连接申请服务，请重试。'
      }
    }
  }

  async function updateOwnDraft(event, applicationId) {
    const projectId = ownApplicationsProjectId.value
    if (projectId === null || isSubmittingDraft.value) return

    const fields = new FormData(event.currentTarget)
    const purpose = String(fields.get('purpose') ?? '').trim()
    const amount = String(fields.get('amount') ?? '').trim()
    const requestedFen = Math.round(Number(amount) * 100)

    if (!purpose || !/^\d+(\.\d{1,2})?$/.test(amount)
        || !Number.isSafeInteger(requestedFen) || requestedFen <= 0) {
      ownApplicationsMessage.value = '请填写用途和大于零的金额，金额最多两位小数。'
      return
    }

    isSubmittingDraft.value = true
    ownApplicationsMessage.value = ''

    try {
      const response = await updateDraft(projectId, applicationId, purpose, requestedFen)

      if (response.status !== 204) {
        ownApplicationsMessage.value = `保存修改失败（HTTP ${response.status}）。`
        return
      }

      await loadOwnApplications(projectId)
    } catch {
      ownApplicationsMessage.value = '无法确认保存结果，请重新打开我的申请查看。'
    } finally {
      isSubmittingDraft.value = false
    }
  }

  async function submitOwnDraft(applicationId) {
    const projectId = ownApplicationsProjectId.value
    if (projectId === null || isSubmittingDraft.value) return

    isSubmittingDraft.value = true
    ownApplicationsMessage.value = ''

    try {
      const response = await submitDraft(projectId, applicationId)

      if (response.status !== 204) {
        let message = `提交失败（HTTP ${response.status}）`

        if (response.status === 409) {
          const error = await response.json().catch(() => null)

          if (error?.code === 'INSUFFICIENT_BUDGET') {
            message = '可用预算不足，草稿已保留。'
          } else if (error?.code === 'NO_ELIGIBLE_APPROVER') {
            message = '当前项目没有合格的审批人，请联系项目管理员。草稿已保留。'
          }
        }

        ownApplicationsMessage.value = message
        return
      }

      await loadOwnApplications(projectId)
    } catch {
      ownApplicationsMessage.value = '无法连接申请服务，请重试。'
    } finally {
      isSubmittingDraft.value = false
    }
  }

  async function cancelOwnApplication(event, applicationId) {
    const projectId = ownApplicationsProjectId.value
    if (projectId === null || isSubmittingDraft.value) return

    const fields = new FormData(event.currentTarget)
    const reason = String(fields.get('cancellationReason') ?? '').trim()

    if (!reason) {
      ownApplicationsMessage.value = '请输入取消原因。'
      return
    }

    if (!window.confirm('确认取消这笔申请？取消后无法继续办理。')) return

    isSubmittingDraft.value = true
    ownApplicationsMessage.value = ''

    try {
      const response = await cancelApplication(projectId, applicationId, reason)

      if (response.status !== 204) {
        ownApplicationsMessage.value = `取消失败（HTTP ${response.status}），请核对申请状态。`
        return
      }

      await loadOwnApplications(projectId)
    } catch {
      ownApplicationsMessage.value = '无法确认取消结果，请重新打开我的申请查看状态。'
    } finally {
      isSubmittingDraft.value = false
    }
  }

  return {
    openOwnApplications,
    loadOwnApplications,
    updateOwnDraft,
    submitOwnDraft,
    cancelOwnApplication,
  }
}
