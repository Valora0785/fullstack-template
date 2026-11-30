<script setup>
import { computed, onMounted, ref, watch } from 'vue'

const loginMessage = ref('')
const isLoggedIn = ref(false)
const currentUser = ref(null)
const currentUserLabel = computed(() =>
    currentUser.value?.displayName?.trim() ||
    currentUser.value?.username ||
    '用户信息暂不可用',
)
const isLoggingIn = ref(false)
const isCheckingSession = ref(true)
const statusFilter = ref('all')
const activePage = ref('dashboard')
const showApplicationForm = ref(false)
const draftDialog = ref(null)
const draftMessage = ref('')
const isCreatingDraft = ref(false)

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
    const response = await fetch(`/api/projects/${projectId}/drafts`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ purpose, requestedFen }),
    })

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
const demoApplications = ref([
  { id: 1, purpose: '购买传感器实验耗材', project: '传感器研究项目', amount: '¥600.00', status: 'pending', date: '2026-11-28' },
  { id: 2, purpose: '租用实验设备', project: '传感器研究项目', amount: '¥320.00', status: 'approved', date: '2026-11-27' },
  { id: 3, purpose: '购买数据采集配件', project: '传感器研究项目', amount: '¥180.00', status: 'rejected', date: '2026-11-26' },
])

const statusLabels = {
  pending: '待审批',
  approved: '已通过',
  rejected: '已驳回',
}

const visibleApplications = computed(() => {
  if (statusFilter.value === 'all') {
    return demoApplications.value
  }

  const applicationMessage = ref('')

  function addDemoApplication(event) {
    const form = event.currentTarget
    const fields = new FormData(form)
    const purpose = fields.get('purpose').trim()

    if (!purpose) {
      applicationMessage.value = '请输入申请事项。'
      return
    }

    demoApplications.value.unshift({
      id: crypto.randomUUID(),
      purpose,
      project: fields.get('project'),
      amount: `¥${Number(fields.get('amount')).toFixed(2)}`,
      status: 'pending',
      date: new Date().toLocaleDateString('zh-CN'),
    })

    statusFilter.value = 'all'
    form.reset()
    showApplicationForm.value = false
    applicationMessage.value = '演示申请已添加。'
  }

  return demoApplications.value.filter(application => application.status === statusFilter.value)
})

const applicationMessage = ref('')

function addDemoApplication(event) {
  const form = event.currentTarget
  const fields = new FormData(form)
  const purpose = fields.get('purpose').trim()

  if (!purpose) {
    applicationMessage.value = '请输入申请事项。'
    return
  }

  demoApplications.value.unshift({
    id: crypto.randomUUID(),
    purpose,
    project: fields.get('project'),
    amount: `¥${Number(fields.get('amount')).toFixed(2)}`,
    status: 'pending',
    date: new Date().toLocaleDateString('zh-CN'),
  })

  statusFilter.value = 'all'
  form.reset()
  showApplicationForm.value = false
  applicationMessage.value = '演示申请已添加。'
}

const projects = ref(null)
const myProjectSearch = ref('')

const matchingMyProjects = computed(() => {
  const keyword = myProjectSearch.value.trim().toLowerCase()
  return (projects.value ?? []).filter(project =>
      project.name.toLowerCase().includes(keyword),
  )
})

const isGlobalAdmin = computed(() => currentUser.value?.globalAdmin === true)
const canUseApplicationPages = computed(() => !isGlobalAdmin.value && !isFinanceOnly.value)

const approvalProject = computed(() =>
    projects.value?.find(project => project.roles?.includes('TEACHER')) ?? null,
)

const settlementProject = computed(() =>
    projects.value?.find(project => project.roles?.includes('FINANCE')) ?? null,
)

const isFinanceOnly = computed(() => {
  const memberProjects = projects.value ?? []
  return memberProjects.length > 0 && memberProjects.every(
      project => project.roles?.length === 1 && project.roles.includes('FINANCE'),
  )
})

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
      formatBudget(settledFen) + '？'
  if (!window.confirm(confirmation)) return

  isSettling.value = true
  settlementActionMessage.value = ''
  try {
    const response = await fetch(
        '/api/projects/' + project.projectId + '/applications/' + application.applicationId + '/settle',
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ settledFen }),
        },
    )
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
function openDashboardApprovals() {
  approvalProjectSearch.value = ''
  approvalStatusFilter.value = 'PENDING_L1'
  openPendingApprovals()
}

function openDashboardSettlements() {
  settlementProjectSearch.value = ''
  settlementStatusFilter.value = 'pending'
  openPendingSettlements()
}
const recentOwnApplications = ref([])
const recentApplicationsMessage = ref('')
const recentApplicationsVersion = ref(0)

const ownApplicationStatusLabels = {
  DRAFT: '草稿',
  PENDING_L1: '待审批',
  APPROVED: '已通过',
  REJECTED: '已驳回',
  SETTLED: '已结算',
  CANCELED: '已取消',
  CANCELLED: '已取消',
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
        const response = await fetch(`/api/projects/${project.projectId}/applications/me`, {
          signal: controller.signal,
        })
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

watch([activePage, budgetProject], async ([page, project], _previous, onCleanup) => {
  budget.value = null
  budgetMessage.value = ''
  if (!project) return
  if (page !== 'dashboard' || !project) return

  const controller = new AbortController()
  onCleanup(() => controller.abort())
  budgetMessage.value = '正在加载预算…'

  try {
    const response = await fetch(`/api/projects/${project.projectId}/budget`, {
      signal: controller.signal,
    })
    if (!response.ok) {
      if (controller.signal.aborted || budgetProject.value !== project) return
      budgetMessage.value = `预算加载失败（HTTP ${response.status}）`
      return
    }

    const projectBudget = await response.json()
    if (controller.signal.aborted || budgetProject.value !== project) return
    budget.value = projectBudget
    budgetMessage.value = ''
  } catch {
    if (!controller.signal.aborted) {
      budgetMessage.value = '无法读取项目预算，请稍后重试。'
    }
  }
})

function formatBudget(fen) {
  return fen == null ? '—' : `¥${(fen / 100).toFixed(2)}`
}

const ownApplications = ref([])
const ownApplicationsMessage = ref('')
const ownApplicationsProjectId = ref(null)
const isSubmittingDraft = ref(false)

const isLoadingOwnApplications = ref(false)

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
    const response = await fetch(`/api/projects/${projectId}/applications/me`)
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
    const response = await fetch(`/api/projects/${projectId}/drafts/${applicationId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ purpose, requestedFen }),
    })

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
    const response = await fetch(
        `/api/projects/${projectId}/drafts/${applicationId}/submit`,
        { method: 'POST' },
    )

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
    const response = await fetch(
        `/api/projects/${projectId}/applications/${applicationId}/cancel`,
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ reason }),
        },
    )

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

const pendingApplications = ref([])
const pendingApplicationsMessage = ref('')
const pendingProjectId = ref(null)
const isApproving = ref(false)

async function loadPendingApplications(projectId) {
  const requestUser = currentUser.value
  const status = approvalStatusFilter.value
  const isPending = status === 'PENDING_L1'
  const path = isPending ? 'applications/pending' : 'applications'

  pendingProjectId.value = projectId
  pendingApplications.value = []
  pendingApplicationsMessage.value = '正在加载申请…'

  try {
    const response = await fetch(`/api/projects/${projectId}/${path}`)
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
    const response = await fetch(
        `/api/projects/${projectId}/applications/${applicationId}/approve`,
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ approvedFen }),
        },
    )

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
    const response = await fetch(
        `/api/projects/${projectId}/applications/${applicationId}/reject`,
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ reason }),
        },
    )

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

const pendingSettlements = ref([])
const pendingSettlementsMessage = ref('')

async function loadPendingSettlements(projectId) {
  const requestUser = currentUser.value
  const showSettled = settlementStatusFilter.value === 'settled'
  const path = showSettled ? 'applications' : 'applications/pending-settlement'

  pendingSettlements.value = []
  pendingSettlementsMessage.value = '正在加载申请…'

  try {
    const response = await fetch(`/api/projects/${projectId}/${path}`)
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

async function loadManagedMembers(projectId, requestUser) {
  managedMembers.value = []
  memberListMessage.value = '正在加载成员…'

  try {
    const response = await fetch('/api/projects/' + projectId + '/members')
    if (currentUser.value !== requestUser) return

    if (!response.ok) {
      memberListMessage.value = '成员加载失败（HTTP ' + response.status + '）。'
      return
    }

    const members = await response.json()
    if (currentUser.value !== requestUser) return

    managedMembers.value = members
    memberListMessage.value = members.length ? '' : '这个项目暂无成员。'
  } catch {
    if (currentUser.value === requestUser) {
      memberListMessage.value = '无法加载成员，请稍后重试。'
    }
  }
}

async function openProjectMembers(project) {
  const requestUser = currentUser.value
  if (!requestUser || !isGlobalAdmin.value || isManagingMembers.value) return

  managedProjectId.value = project.projectId
  activePage.value = 'project-members'
  memberActionMessage.value = ''
  isManagingMembers.value = true
  try {
    await loadManagedMembers(project.projectId, requestUser)
  } finally {
    if (currentUser.value === requestUser) isManagingMembers.value = false
  }
}

const projectMemberRoleLabels = {
  ADMIN: '项目管理员',
  TEACHER: '老师',
  FINANCE: '财务',
}

function formatProjectMemberRoles(roles) {
  return roles?.length
      ? roles.map(role => projectMemberRoleLabels[role] ?? role).join('、')
      : '普通成员'
}

async function saveProjectMember(event, userId = null) {
  const project = managedProject.value
  const requestUser = currentUser.value
  if (!project || !requestUser || isManagingMembers.value) return

  const form = event.currentTarget
  const fields = new FormData(form)
  const assigningRole = userId !== null
  const memberId = assigningRole ? userId : Number(fields.get('userId'))
  const roleCode = fields.get('roleCode')

  if (!Number.isSafeInteger(memberId) || memberId < 1) {
    memberActionMessage.value = '请输入有效的用户编号。'
    return
  }
  if (assigningRole && !['TEACHER', 'FINANCE'].includes(roleCode)) {
    memberActionMessage.value = '请选择要分配的角色。'
    return
  }

  const membersPath = '/api/projects/' + project.projectId + '/members'
  const path = assigningRole ? membersPath + '/' + memberId + '/roles' : membersPath
  const body = assigningRole ? { roleCode } : { userId: memberId }
  const action = assigningRole ? '分配角色' : '添加成员'

  isManagingMembers.value = true
  memberActionMessage.value = ''
  try {
    const response = await fetch(path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
    if (currentUser.value !== requestUser) return

    if (response.status === 201) {
      form.reset()
      memberActionMessage.value = action + '成功。'
      await loadManagedMembers(project.projectId, requestUser)
      if (assigningRole && currentUser.value === requestUser && memberId === requestUser.userId) {
        await loadProjects()
      }
    } else if (response.status === 409) {
      memberActionMessage.value = assigningRole ? '该成员已经有这个角色。' : '该用户已是项目成员。'
    } else if (response.status === 404) {
      memberActionMessage.value = assigningRole ? '找不到该项目成员。' : '找不到这个用户编号。'
    } else {
      memberActionMessage.value = action + '失败（HTTP ' + response.status + '）。'
    }
  } catch {
    if (currentUser.value === requestUser) {
      memberActionMessage.value = '请求未能确认，请重新查看后再试。'
    }
  } finally {
    if (currentUser.value === requestUser) isManagingMembers.value = false
  }
}

const createProjectDialog = ref(null)
const createProjectMessage = ref('')
const isCreatingProject = ref(false)

function openCreateProjectDialog() {
  createProjectMessage.value = ''
  createProjectDialog.value?.showModal()
}

function guardProjectDialog(event) {
  if (isCreatingProject.value) event.preventDefault()
}

async function createProject(event) {
  const requestUser = currentUser.value
  if (!isGlobalAdmin.value || isCreatingProject.value) return

  const form = event.currentTarget
  const fields = new FormData(form)
  const name = String(fields.get('name') ?? '').trim()
  const budget = String(fields.get('budget') ?? '').trim()
  const totalBudgetFen = Math.round(Number(budget) * 100)
  if (!name || !/^\d+(\.\d{1,2})?$/.test(budget) || !Number.isSafeInteger(totalBudgetFen)) {
    createProjectMessage.value = '请填写项目名称和有效的预算，金额最多两位小数。'
    return
  }

  isCreatingProject.value = true
  createProjectMessage.value = ''
  try {
    const response = await fetch('/api/projects', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, totalBudgetFen }),
    })
    if (currentUser.value !== requestUser) return
    if (response.status !== 201) {
      createProjectMessage.value = '创建失败（HTTP ' + response.status + '）。'
      return
    }

    form.reset()
    createProjectDialog.value?.close()
    myProjectSearch.value = ''
    await loadProjects()
  } catch {
    if (currentUser.value === requestUser) {
      createProjectMessage.value = '未能确认创建结果，请刷新项目列表查看。'
    }
  } finally {
    if (currentUser.value === requestUser) isCreatingProject.value = false
  }
}

async function loadProjects() {
  const requestUser = currentUser.value
  projectsMessage.value = '正在加载项目…'

  try {
    const response = await fetch('/api/projects/me')
    if (currentUser.value !== requestUser) return
    if (!response.ok) {
      projectsMessage.value = response.status === 401
          ? '请重新登录后查看项目。'
          : `项目加载失败（HTTP ${response.status}）`
      return
    }

    const loadedProjects = await response.json()
    if (currentUser.value !== requestUser) return
    projects.value = loadedProjects
    projectsMessage.value = ''
  } catch {
    if (currentUser.value === requestUser) {
      projectsMessage.value = '无法读取项目列表，请稍后重试。'
    }
  }
}

async function login(event) {
  if (isLoggingIn.value) return
  isLoggingIn.value = true
  const form = event.currentTarget
  const fields = new FormData(form)
  loginMessage.value = ''
  projects.value = null
  projectsMessage.value = ''

  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        username: fields.get('username'),
        password: fields.get('password'),
      }),
    })

    if (response.status === 204) {
      form.reset()
      loginMessage.value = '登录成功'
      activePage.value = 'dashboard'
      await loadSession()
      return
    }

    if (response.status === 401) {
      loginMessage.value = '用户名或密码不正确，请重试。'
    } else {
      loginMessage.value = `登录失败（HTTP ${response.status}），请稍后重试。`
    }
  } catch {
    loginMessage.value = '无法连接登录服务，请稍后重试。'
  } finally {
    isLoggingIn.value = false
  }
}

async function loadSession() {
  try {
    const response = await fetch('/api/auth/me')

    if (response.ok) {
      const user = await response.json()
      logoutMessage.value = ''
      currentUser.value = user
      isLoggedIn.value = true
      await loadProjects()
    } else if (response.status === 401) {
      window.history.replaceState(null, '', '/')
    } else {
      loginMessage.value = '暂时无法确认登录状态，请重试。'
    }
  } catch {
    loginMessage.value = '无法连接登录服务，请稍后重试。'
  } finally {
    isCheckingSession.value = false
  }
}

onMounted(loadSession)

const logoutMessage = ref('')

async function logout() {
  logoutMessage.value = ''

  try {
    const response = await fetch('/api/auth/logout', { method: 'POST' })

    if (response.status === 204) {
      isLoggedIn.value = false
      currentUser.value = null
      isCreatingProject.value = false
      createProjectMessage.value = ''
      managedProjectId.value = null
      managedMembers.value = []
      memberListMessage.value = ''
      memberActionMessage.value = ''
      isManagingMembers.value = false
      budgetProjectId.value = null
      myProjectSearch.value = ''
      approvalProjectSearch.value = ''
      approvalStatusFilter.value = 'PENDING_L1'
      settlementProjectSearch.value = ''
      settlementStatusFilter.value = 'pending'
      pendingProjectId.value = null
      selectedSettlementProject.value = null
      ownApplications.value = []
      ownApplicationsMessage.value = ''
      ownApplicationsProjectId.value = null
      projects.value = null
      projectsMessage.value = ''
      pendingApplications.value = []
      pendingApplicationsMessage.value = ''
      pendingSettlements.value = []
      pendingSettlementsMessage.value = ''
      settlementActionMessage.value = ''
      loginMessage.value = ''
      window.history.replaceState(null, '', '/')
      return
    }

    logoutMessage.value = `退出失败（HTTP ${response.status}），请重试。`
  } catch {
    logoutMessage.value = '无法连接登录服务，请稍后重试。'
  }
}
</script>

<template>
  <main :class="{ 'login-page': !isCheckingSession && !isLoggedIn }">
    <p v-if="isCheckingSession" role="status">正在检查登录状态…</p>
    <form v-else-if="!isLoggedIn" @submit.prevent="login" class="login-card">
      <h1 class="login-title">科研经费管理系统</h1>
      <p role="status">{{ loginMessage }}</p>
      <label>
        用户名
        <input name="username" autocomplete="username" required />
      </label>

      <label>
        密码
        <input name="password" type="password" autocomplete="current-password" required />
      </label>

      <button type="submit" :disabled="isLoggingIn">
        {{ isLoggingIn ? '登录中…' : '登录' }}
      </button>
    </form>
    <template v-else>

      <header class="system-header">
        <strong>科研项目经费管理</strong>

        <div class="system-header-user">
          <span>{{ currentUserLabel }}</span>
          <button type="button" @click="logout">退出登录</button>
        </div>
      </header>

      <div class="system-layout">
        <nav class="main-nav" aria-label="主导航">
          <small>首页</small>
          <button
              type="button"
              :aria-current="activePage === 'dashboard' ? 'page' : null"
              @click="activePage = 'dashboard'"
          >
            工作台
          </button>

          <template v-if="!isFinanceOnly">
            <small>项目管理</small>
            <button
                type="button"
                :aria-current="['projects', 'project-members'].includes(activePage) ? 'page' : null"
                @click="activePage = 'projects'"
            >
              {{ isGlobalAdmin ? '全部项目' : '我的项目' }}
            </button>
          </template>

          <small v-if="!isGlobalAdmin">经费业务</small>
          <button
              v-if="canUseApplicationPages"
              type="button"
              :aria-current="activePage === 'own-applications' ? 'page' : null"
              @click="openOwnApplications()"
          >
            我的申请
          </button>

          <button
              v-if="approvalProject"
              type="button"
              :disabled="isApproving"
              :aria-current="activePage === 'approvals' ? 'page' : null"
              @click="openPendingApprovals()"
          >
            待我审批
          </button>

          <button
              v-if="settlementProject"
              type="button"
              :aria-current="activePage === 'settlements' ? 'page' : null"
              @click="openPendingSettlements()"
          >
            待结算
          </button>
        </nav>

        <div class="system-content">
          <p v-if="logoutMessage" role="status">{{ logoutMessage }}</p>

          <section v-show="activePage === 'dashboard'">

            <div class="applications-header">
              <h2>工作台</h2>
              <button
                  type="button"
                  class="new-application-button"
                  v-if="canUseApplicationPages"
                  :disabled="!projects?.length"
                  @click="openDraftDialog"
              >
                新建申请
              </button>
            </div>

            <dialog ref="draftDialog" class="draft-dialog" aria-labelledby="draft-dialog-title">
              <h3 id="draft-dialog-title">新建申请</h3>

              <form @submit.prevent="createDashboardDraft">
                <label>
                  所属项目
                  <select name="projectId" required>
                    <option v-for="project in projects" :key="project.projectId" :value="project.projectId">
                      {{ project.name }}
                    </option>
                  </select>
                </label>

                <label>
                  申请事项
                  <input name="purpose" required />
                </label>

                <label>
                  申请金额（元）
                  <input name="amount" type="number" min="0.01" step="0.01" required />
                </label>

                <p v-if="draftMessage" role="status">{{ draftMessage }}</p>

                <div class="button-group dialog-actions">
                  <button type="button" @click="draftDialog.close()">关闭</button>
                  <button type="submit" class="new-application-button" :disabled="isCreatingDraft">
                    {{ isCreatingDraft ? '保存中…' : '保存草稿' }}
                  </button>
                </div>
              </form>
            </dialog>
            <label v-if="(projects?.length ?? 0) > 1" class="budget-project-picker">
              统计范围
              <select :value="budgetProject?.projectId"
                      @change="budgetProjectId = Number($event.target.value)">
                <option v-for="project in projects" :key="project.projectId" :value="project.projectId">
                  {{ project.name }}
                </option>
              </select>
            </label>
            <p v-else-if="budgetProject">统计范围：{{ budgetProject.name }}</p>
            <p v-if="budgetMessage || !budgetProject" role="status">
              {{ budgetMessage || projectsMessage || '暂无所属项目，无法展示预算。' }}
            </p>
            <div class="budget-grid">
              <div class="budget-card">
                <p>总预算</p>
                <strong class="budget-amount">{{ formatBudget(budget?.totalBudgetFen) }}</strong>
              </div>

              <div class="budget-card budget-card--available">
                <p>可用预算</p>
                <strong class="budget-amount">{{ formatBudget(budget?.availableFen) }}</strong>
              </div>

              <div class="budget-card">
                <p>冻结金额</p>
                <strong class="budget-amount">{{ formatBudget(budget?.frozenFen) }}</strong>
              </div>

              <div class="budget-card">
                <p>已使用金额</p>
                <strong class="budget-amount">{{ formatBudget(budget?.usedFen) }}</strong>
              </div>
            </div>

            <section v-if="approvalProject || settlementProject" class="budget-breakdown">
              <div class="applications-header">
                <h3>待办</h3>

                <div class="button-group">
                  <button
                      v-if="approvalProject"
                      type="button"
                      class="new-application-button"
                      :disabled="isLoadingApprovals || isApproving"
                      @click="openDashboardApprovals"
                  >
                    待我审批
                  </button>

                  <button
                      v-if="settlementProject"
                      type="button"
                      class="new-application-button"
                      :disabled="isLoadingSettlements || isSettling"
                      @click="openDashboardSettlements"
                  >
                    待结算
                  </button>
                </div>
              </div>
            </section>

            <section v-if="canUseApplicationPages" class="budget-breakdown">
              <div class="applications-header">
                <h3>最近经费申请</h3>
                <button
                    type="button"
                    class="new-application-button"
                    :disabled="!budgetProject"
                    @click="openOwnApplications(budgetProject.projectId)"
                >
                  查看我的申请
                </button>
              </div>

              <p v-if="budgetProject">所属项目：{{ budgetProject.name }}</p>

              <p v-if="recentApplicationsMessage || !budgetProject" role="status">
                {{ recentApplicationsMessage || projectsMessage || '暂无所属项目，无法展示申请。' }}
              </p>

              <ul v-if="recentOwnApplications.length">
                <li v-for="application in recentOwnApplications" :key="application.applicationId">
                  {{ application.purpose }} · {{ formatBudget(application.requestedFen) }}
                  · {{ ownApplicationStatusLabels[application.status] ?? application.status }}
                </li>
              </ul>
            </section>
          </section>

          <section id="applications" v-show="activePage === 'applications'" class="applications">
            <div class="applications-header">
              <h2>经费申请</h2>
              <button
                  type="button"
                  class="new-application-button"
                  :aria-expanded="showApplicationForm"
                  aria-controls="new-application-fields"
                  @click="showApplicationForm = !showApplicationForm"
              >
                {{ showApplicationForm ? '收起表单' : '新建申请' }}
              </button>
            </div>

            <form
                v-show="showApplicationForm"
                id="new-application-fields"
                class="action-form"
                @submit.prevent="addDemoApplication"
            >
              <label>
                申请事项
                <input name="purpose" required />
              </label>
              <label>
                所属项目
                <select name="project">
                  <option>传感器研究项目</option>
                </select>
              </label>
              <label>
                申请金额（元）
                <input name="amount" type="number" min="0.01" step="0.01" required />
              </label>
              <button type="submit">添加演示申请</button>
            </form>
            <p role="status">{{ applicationMessage }}</p>

            <div class="filter-bar">
              <label>
                审批状态
                <select v-model="statusFilter">
                  <option value="all">全部</option>
                  <option value="pending">待审批</option>
                  <option value="approved">已通过</option>
                  <option value="rejected">已驳回</option>
                </select>
              </label>
            </div>
            <div class="application-table-wrap" tabindex="0" role="region" aria-label="经费申请表格">
              <table class="application-table">
                <caption>演示记录</caption>
                <thead>
                <tr>
                  <th scope="col">申请事项</th>
                  <th scope="col">所属项目</th>
                  <th scope="col" class="amount-cell">申请金额</th>
                  <th scope="col">审批状态</th>
                  <th scope="col">提交时间</th>
                </tr>
                </thead>
                <tbody>
                <tr v-for="application in visibleApplications" :key="application.id" class="application-row">
                  <td>{{ application.purpose }}</td>
                  <td>{{ application.project }}</td>
                  <td class="amount-cell">{{ application.amount }}</td>
                  <td>
  <span class="status-badge" :class="`status-badge--${application.status}`">
    {{ statusLabels[application.status] }}
  </span>
                  </td>
                  <td>{{ application.date }}</td>
                </tr>
                <tr v-if="visibleApplications.length === 0">
                  <td colspan="5">暂无符合条件的申请</td>
                </tr>
                </tbody>
              </table>
            </div>
          </section>

          <section v-if="projects !== null || projectsMessage" v-show="activePage === 'projects'">
            <div class="applications-header">
              <h2>{{ isGlobalAdmin ? '全部项目' : '我的项目' }}</h2>
              <button v-if="isGlobalAdmin" type="button" class="new-application-button"
                      @click="openCreateProjectDialog">新建项目</button>
            </div>

            <dialog v-if="isGlobalAdmin" ref="createProjectDialog" class="draft-dialog"
                    aria-labelledby="create-project-title" @cancel="guardProjectDialog">
              <h3 id="create-project-title">新建项目</h3>
              <form @submit.prevent="createProject">
                <label>
                  项目名称
                  <input name="name" maxlength="200" required :disabled="isCreatingProject" />
                </label>
                <label>
                  初始预算（元）
                  <input name="budget" type="number" min="0" step="0.01" required
                         :disabled="isCreatingProject" />
                </label>
                <p v-if="createProjectMessage" role="status">{{ createProjectMessage }}</p>
                <div class="button-group dialog-actions">
                  <button type="button" :disabled="isCreatingProject"
                          @click="createProjectDialog.close()">关闭</button>
                  <button type="submit" :disabled="isCreatingProject">
                    {{ isCreatingProject ? '创建中…' : '创建项目' }}
                  </button>
                </div>
              </form>
            </dialog>

            <div class="filter-bar">
              <label>
                搜索项目
                <input v-model="myProjectSearch" type="search" placeholder="输入项目名称" />
              </label>
            </div>

            <p v-if="projectsMessage" role="status">{{ projectsMessage }}</p>
            <p v-else-if="!projects?.length">暂无所属项目</p>
            <p v-else-if="!matchingMyProjects.length">没有匹配的项目。</p>
            <div
                v-else
                class="application-table-wrap"
                tabindex="0"
                role="region"
                aria-label="我的项目表格"
            >
              <table class="application-table">
                <thead>
                <tr>
                  <th scope="col">项目编号</th>
                  <th scope="col">项目名称</th>
                  <th scope="col">操作</th>
                </tr>
                </thead>

                <tbody>
                <tr
                    v-for="project in matchingMyProjects"
                    :key="project.projectId"
                    class="application-row"
                >
                  <td>{{ project.projectId }}</td>
                  <td>{{ project.name }}</td>
                  <td>
                    <div class="button-group">
                      <button
                          v-if="canUseApplicationPages"
                          type="button"
                          :disabled="isSubmittingDraft"
                          @click="openOwnApplications(project.projectId)"
                      >
                        查看我的申请
                      </button>

                      <button
                          v-if="project.roles?.includes('TEACHER')"
                          type="button"
                          :disabled="isApproving"
                          @click="openPendingApprovals(project)"
                      >
                        查看待审批
                      </button>

                      <button
                          v-if="project.roles?.includes('FINANCE')"
                          type="button"
                          @click="openPendingSettlements(project)"
                      >
                        查看待结算
                      </button>

                      <button
                          v-if="isGlobalAdmin"
                          type="button"
                          :disabled="isManagingMembers"
                          @click="openProjectMembers(project)"
                      >
                        成员管理
                      </button>
                    </div>
                  </td>
                </tr>
                </tbody>
              </table>
            </div>
          </section>

          <section v-if="activePage === 'project-members' && managedProject">
            <div class="applications-header">
              <h2>成员管理</h2>
              <button type="button" @click="activePage = 'projects'">返回我的项目</button>
            </div>
            <p class="member-project-name">所属项目：{{ managedProject.name }}</p>

            <form class="action-form member-add-form" @submit.prevent="saveProjectMember($event)">
              <label>
                要添加的用户编号
                <input name="userId" type="number" min="1" step="1" required
                       :disabled="isManagingMembers" />
              </label>
              <button type="submit" :disabled="isManagingMembers">添加成员</button>
            </form>

            <p v-if="memberActionMessage" role="status">{{ memberActionMessage }}</p>

            <div class="application-table-wrap" tabindex="0"
                 role="region" aria-label="项目成员表格">
              <table class="application-table">
                <thead>
                <tr>
                  <th scope="col">用户编号</th>
                  <th scope="col">登录账号</th>
                  <th scope="col">当前角色</th>
                  <th scope="col">分配角色</th>
                </tr>
                </thead>
                <tbody>
                <tr v-for="member in managedMembers" :key="member.userId" class="application-row">
                  <td>{{ member.userId }}</td>
                  <td>{{ member.username }}</td>
                  <td>{{ formatProjectMemberRoles(member.roles) }}</td>
                  <td>
                    <form class="action-form" @submit.prevent="saveProjectMember($event, member.userId)">
                      <label>
                        角色
                        <select name="roleCode" required :disabled="isManagingMembers">
                          <option value="" selected disabled>请选择</option>
                          <option value="TEACHER">老师</option>
                          <option value="FINANCE">财务</option>
                        </select>
                      </label>
                      <button type="submit" :disabled="isManagingMembers">分配角色</button>
                    </form>
                  </td>
                </tr>
                <tr v-if="memberListMessage">
                  <td colspan="4" role="status">{{ memberListMessage }}</td>
                </tr>
                </tbody>
              </table>
            </div>
          </section>

          <section v-if="activePage === 'own-applications'">
            <h2>我的申请</h2>

            <p v-if="projectsMessage" role="status">{{ projectsMessage }}</p>
            <p v-else-if="!projects?.length">暂无所属项目，无法查看申请。</p>

            <div v-else class="filter-bar">
              <label>
                所属项目
                <select
                    :value="ownApplicationsProjectId"
                    :disabled="isLoadingOwnApplications || isSubmittingDraft"
                    @change="openOwnApplications(Number($event.target.value))"
                >
                  <option v-for="project in projects" :key="project.projectId" :value="project.projectId">
                    {{ project.name }}
                  </option>
                </select>
              </label>
            </div>

            <div v-if="projects?.length" class="application-table-wrap"
                 tabindex="0" role="region" aria-label="我的申请表格">
              <table class="application-table">
                <thead>
                <tr>
                  <th scope="col">申请事项</th>
                  <th scope="col" class="amount-cell">申请金额</th>
                  <th scope="col" class="amount-cell">批准金额</th>
                  <th scope="col" class="amount-cell">实际结算金额</th>
                  <th scope="col">申请状态</th>
                  <th scope="col">操作</th>
                </tr>
                </thead>
                <tbody>
                <tr v-for="application in ownApplications"
                    :key="application.applicationId" class="application-row">
                  <td>{{ application.purpose }}</td>
                  <td class="amount-cell">{{ formatBudget(application.requestedFen) }}</td>
                  <td class="amount-cell">
                    {{ application.approvedFen == null ? '—' : formatBudget(application.approvedFen) }}
                  </td>
                  <td class="amount-cell">
                    {{ application.settledFen == null ? '尚未结算' : formatBudget(application.settledFen) }}
                  </td>
                  <td>
                      <span v-if="application.status === 'PENDING_L1'"
                            class="status-badge status-badge--pending">待审批</span>
                    <span v-else-if="['APPROVED', 'SETTLED'].includes(application.status)"
                          class="status-badge status-badge--approved">
                        {{ ownApplicationStatusLabels[application.status] }}
                      </span>
                    <span v-else-if="application.status === 'REJECTED'"
                          class="status-badge status-badge--rejected">已驳回</span>
                    <span v-else-if="['CANCELED', 'CANCELLED'].includes(application.status)"
                          class="status-badge status-badge--canceled">已取消</span>
                    <span v-else>{{ ownApplicationStatusLabels[application.status] ?? application.status }}</span>
                  </td>
                  <td>
                    <template v-if="application.status === 'DRAFT'">
                      <details>
                        <summary>编辑草稿</summary>
                        <form class="action-form"
                              @submit.prevent="updateOwnDraft($event, application.applicationId)">
                          <label>
                            用途
                            <input name="purpose" type="text" :value="application.purpose"
                                   maxlength="200" required :disabled="isSubmittingDraft" />
                          </label>
                          <label>
                            申请金额（元）
                            <input name="amount" type="number" :value="(application.requestedFen / 100).toFixed(2)"
                                   min="0.01" step="0.01" required :disabled="isSubmittingDraft" />
                          </label>
                          <button type="submit" :disabled="isSubmittingDraft">保存修改</button>
                        </form>
                      </details>
                      <button type="button" :disabled="isSubmittingDraft"
                              @click="submitOwnDraft(application.applicationId)">
                        提交申请
                      </button>
                    </template>
                    <form
                        v-else-if="['PENDING_L1', 'APPROVED'].includes(application.status)"
                        class="action-form"
                        @submit.prevent="cancelOwnApplication($event, application.applicationId)"
                    >
                      <label>
                        取消原因
                        <input
                            name="cancellationReason"
                            type="text"
                            maxlength="200"
                            required
                            :disabled="isSubmittingDraft"
                        />
                      </label>
                      <button type="submit" :disabled="isSubmittingDraft">取消申请</button>
                    </form>
                    <span v-else>—</span>
                  </td>
                </tr>
                <tr v-if="ownApplicationsMessage">
                  <td colspan="6" role="status">{{ ownApplicationsMessage }}</td>
                </tr>
                </tbody>
              </table>
            </div>
          </section>

          <section v-if="approvalProject && activePage === 'approvals'">
            <h2>待我审批</h2>

            <div class="filter-bar">
              <label>
                搜索项目
                <input
                    v-model="approvalProjectSearch"
                    type="search"
                    placeholder="输入项目名称"
                />
              </label>

              <label>
                审批状态
                <select
                    v-model="approvalStatusFilter"
                    :disabled="!selectedApprovalProject || isLoadingApprovals || isApproving"
                    @change="openPendingApprovals(selectedApprovalProject)"
                >
                  <option value="PENDING_L1">待我审批</option>
                  <option value="APPROVED">项目内已通过（待结算）</option>
                  <option value="REJECTED">项目内已驳回</option>
                </select>
              </label>

              <label>
                所属项目
                <select
                    :value="selectedApprovalProject?.projectId ?? ''"
                    :disabled="!matchingApprovalProjects.length || isLoadingApprovals || isApproving"
                    @change="openPendingApprovals(
        matchingApprovalProjects.find(project => project.projectId === Number($event.target.value))
      )"
                >
                  <option value="" disabled>
                    {{ matchingApprovalProjects.length ? '请选择项目' : '没有匹配的审批项目' }}
                  </option>
                  <option
                      v-for="project in matchingApprovalProjects"
                      :key="project.projectId"
                      :value="project.projectId"
                  >
                    {{ project.name }}
                  </option>
                </select>
              </label>
            </div>

            <div
                v-if="selectedApprovalProject"
                class="application-table-wrap"
                tabindex="0"
                role="region"
                aria-label="审批申请表格"
            >
              <table class="application-table">
                <thead>
                <tr>
                  <th scope="col">申请事项</th>
                  <th scope="col">所属项目</th>
                  <th scope="col" class="amount-cell">申请金额</th>
                  <th scope="col">审批状态</th>
                  <th scope="col">操作</th>
                </tr>
                </thead>

                <tbody>
                <tr
                    v-for="application in pendingApplications"
                    :key="application.applicationId"
                    class="application-row"
                >
                  <td>{{ application.purpose }}</td>
                  <td>{{ selectedApprovalProject.name }}</td>
                  <td class="amount-cell">{{ formatBudget(application.requestedFen) }}</td>
                  <td>
          <span v-if="application.status === 'PENDING_L1'" class="status-badge status-badge--pending">
            待我审批
          </span>
                    <span v-else-if="application.status === 'APPROVED'" class="status-badge status-badge--approved">
            已通过
          </span>
                    <span v-else-if="application.status === 'REJECTED'" class="status-badge status-badge--rejected">
            已驳回
          </span>
                    <span v-else>{{ application.status }}</span>
                  </td>
                  <td>
                    <form
                        v-if="approvalStatusFilter === 'PENDING_L1' && application.status === 'PENDING_L1'"
                        class="action-form"
                        @submit.prevent="approveApplication($event, application.applicationId)"
                    >
                      <label>
                        批准金额（元）
                        <input
                            name="approvedAmount"
                            type="number"
                            min="0.01"
                            :max="application.requestedFen / 100"
                            step="0.01"
                            required
                        />
                      </label>
                      <button type="submit" :disabled="isApproving">批准</button>
                    </form>
                    <form
                        v-if="approvalStatusFilter === 'PENDING_L1' && application.status === 'PENDING_L1'"
                        class="action-form"
                        @submit.prevent="rejectApplication($event, application.applicationId)"
                    >
                      <label>
                        驳回原因
                        <input name="rejectionReason" type="text" required :disabled="isApproving" />
                      </label>
                      <button type="submit" :disabled="isApproving">驳回</button>
                    </form>
                    <span v-else>—</span>
                  </td>
                </tr>

                <tr v-if="pendingApplicationsMessage">
                  <td colspan="5" role="status">{{ pendingApplicationsMessage }}</td>
                </tr>
                </tbody>
              </table>
            </div>
          </section>

          <section v-if="settlementProject && activePage === 'settlements'">
            <h2>待结算</h2>

            <div class="filter-bar">
              <label>
                搜索项目
                <input
                    v-model="settlementProjectSearch"
                    type="search"
                    placeholder="输入项目名称"
                />
              </label>

              <label>
                结算状态
                <select
                    v-model="settlementStatusFilter"
                    :disabled="!showSettlementResults || isLoadingSettlements || isSettling"
                    @change="openPendingSettlements(selectedSettlementProject)"
                >
                  <option value="pending">待结算</option>
                  <option value="settled">已结算</option>
                </select>
              </label>

              <label>
                所属项目
                <select
                    :value="showSettlementResults ? selectedSettlementProject.projectId : ''"
                    :disabled="!matchingSettlementProjects.length || isLoadingSettlements || isSettling"
                    @change="openPendingSettlements(
        matchingSettlementProjects.find(project => project.projectId === Number($event.target.value))
      )"
                >
                  <option value="" disabled>
                    {{ matchingSettlementProjects.length ? '请选择项目' : '没有匹配的财务项目' }}
                  </option>
                  <option
                      v-for="project in matchingSettlementProjects"
                      :key="project.projectId"
                      :value="project.projectId"
                  >
                    {{ project.name }}
                  </option>
                </select>
              </label>
            </div>

            <div
                v-if="showSettlementResults"
                class="application-table-wrap"
                tabindex="0"
                role="region"
                aria-label="结算申请表格"
            >
              <table class="application-table">
                <thead>
                <tr>
                  <th scope="col">申请事项</th>
                  <th scope="col">所属项目</th>
                  <th scope="col" class="amount-cell">申请金额</th>
                  <th scope="col" class="amount-cell">批准金额</th>
                  <th scope="col">结算状态</th>
                  <th scope="col">操作</th>
                </tr>
                </thead>
                <tbody>
                <tr
                    v-for="application in pendingSettlements"
                    :key="application.applicationId"
                    class="application-row"
                >
                  <td>{{ application.purpose }}</td>
                  <td>{{ selectedSettlementProject.name }}</td>
                  <td class="amount-cell">{{ formatBudget(application.requestedFen) }}</td>
                  <td class="amount-cell">{{ formatBudget(application.approvedFen) }}</td>
                  <td>
                        <span
                            class="status-badge"
                            :class="settlementStatusFilter === 'settled'
                            ? 'status-badge--approved'
                            : 'status-badge--pending'"
                        >
                          {{ settlementStatusFilter === 'settled' ? '已结算' : '待结算' }}
                        </span>
                  </td>
                  <td>
                    <form
                        v-if="settlementStatusFilter === 'pending' && application.approvedFen != null"
                        class="action-form"
                        @submit.prevent="settleApplication($event, application)"
                    >
                      <label>
                        实际金额（元）
                        <input
                            name="settledAmount"
                            type="number"
                            min="0"
                            :max="application.approvedFen / 100"
                            step="0.01"
                            required
                            :disabled="isSettling"
                        />
                      </label>
                      <button type="submit" :disabled="isSettling">
                        {{ isSettling ? '结算中…' : '确认结算' }}
                      </button>
                    </form>
                    <span v-else>—</span>
                  </td>
                </tr>
                <tr v-if="settlementActionMessage">
                  <td colspan="6" role="status">{{ settlementActionMessage }}</td>
                </tr>
                <tr v-if="pendingSettlementsMessage">
                  <td colspan="6" role="status">{{ pendingSettlementsMessage }}</td>
                </tr>
                </tbody>
              </table>
            </div>
          </section>
        </div>
      </div>
    </template>
  </main>
</template>

<style scoped>
.filter-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px 16px;
  margin: 12px 0 16px;
}

.filter-bar label {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  max-width: 100%;
  gap: 8px;
}

.system-header-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.system-layout {
  display: grid;
  grid-template-columns: 160px minmax(0, 1fr);
  gap: 24px;
}

.system-layout .main-nav {
  display: grid;
  align-content: start;
  gap: 8px;
}

.system-layout .main-nav button {
  text-align: left;
}

@media (max-width: 600px) {
  .system-layout {
    grid-template-columns: minmax(0, 1fr);
  }
}

.budget-card {
  padding: 16px;
  border: 1px solid #e4e7e1;
  border-radius: 12px;
  background: #fff;
  color: #30362f;
  font-size: 14px;
}

.budget-amount {
  display: block;
  margin-top: 4px;
  font-size: 26px;
}

.budget-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.budget-card--available .budget-amount {
  color: #286044;
}

@media (max-width: 900px) {
  .budget-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 480px) {
  .budget-grid {
    grid-template-columns: 1fr;
  }
}

.budget-breakdown {
  margin-top: 16px;
  padding: 16px;
  border: 1px solid #e4e7e1;
  border-radius: 12px;
  background: #fff;
}

.budget-bar {
  display: grid;
  grid-template-columns: 70fr 15fr 15fr;
  height: 12px;
  margin: 12px 0 8px;
  overflow: hidden;
  border-radius: 999px;
}

.budget-bar span:nth-child(1) {
  background: #54836a;
}

.budget-bar span:nth-child(2) {
  background: #d2a364;
}

.budget-bar span:nth-child(3) {
  background: #84939f;
}

.budget-legend {
  font-size: 14px;
  color: #485248;
}

.applications {
  margin-top: 16px;
}

.application-table-wrap {
  overflow-x: auto;
  border: 1px solid #e4e7e1;
  border-radius: 12px;
  background: #fff;
  color: #30362f;
}

.application-table-wrap:focus-visible {
  outline: 2px solid #286044;
  outline-offset: 2px;
}

.application-table {
  width: 100%;
  min-width: 620px;
  border-collapse: collapse;
  font-size: 14px;
}

.application-table caption,
.application-table th,
.application-table td {
  padding: 12px;
  text-align: left;
}

.application-table th {
  border-bottom: 1px solid #e4e7e1;
}

.application-table .amount-cell {
  text-align: right;
  white-space: nowrap;
}

.status-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 13px;
  white-space: nowrap;
}

.status-badge--pending {
  background: #fff0d8;
  color: #75450e;
}

.status-badge--approved {
  background: #e4f2e8;
  color: #286044;
}

.status-badge--rejected {
  background: #fbe7e7;
  color: #8c3030;
}

.application-row > td {
  transition: background-color 150ms ease;
}

.application-row:hover > td {
  background-color: #f4f5f3;
}

.applications-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px 16px;
  margin-bottom: 12px;
}

.login-card {
  box-sizing: border-box;
  width: 100%;
  max-width: 400px;
  margin: 24px auto 0;
  padding: 24px;
  display: grid;
  gap: 16px;
  background: #fff;
  border: 1px solid #e4e7e1;
  border-radius: 16px;
}

.login-card label {
  display: grid;
  gap: 6px;
}

.login-card input {
  box-sizing: border-box;
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d7ded5;
  border-radius: 8px;
  font: inherit;
}

.login-title {
  text-align: center;
}

:global(body:has(.login-page)) {
  background-color: #f7f5ef;
}

.system-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding-block: 12px;
  position: sticky;
  top: 0;
  z-index: 10;
  background: var(--color-background);
}

.system-layout input,
.system-layout select {
  box-sizing: border-box;
  min-height: 36px;
  padding: 6px 10px;
  border: 1px solid #cdd7cf;
  border-radius: 8px;
  background: #fff;
  color: #30362f;
  font: inherit;
  font-size: 14px;
  line-height: 20px;
  max-width: 100%;
}

.filter-bar input[type='search'] {
  width: 12rem;
}

.system-layout select {
  max-width: min(100%, 17rem);
}

select:enabled {
  cursor: pointer;
}

select:enabled:hover {
  background: #f2f8f3;
  border-color: #91ad9a;
}

.system-layout input:focus-visible,
.system-layout select:focus-visible {
  outline: 2px solid #286044;
  outline-offset: 2px;
}

select:disabled {
  opacity: 0.6;
}

:global(body:has(.system-layout)) {
  display: block;
}

:global(#app:has(.system-layout)) {
  width: 100%;
  max-width: none;
  margin: 0;
  padding: 0;
}

.system-header {
  box-sizing: border-box;
  height: 64px;
  padding: 0 24px;
  border-bottom: 1px solid #e4e7e1;
}

.system-layout {
  grid-template-columns: 160px minmax(0, 1fr);
  gap: 0;
}

.system-layout .main-nav {
  position: sticky;
  top: 64px;
  align-self: start;
  box-sizing: border-box;
  height: calc(100dvh - 64px);
  overflow-y: auto;
  padding: 16px 12px;
  border-right: 1px solid #e4e7e1;
}

.system-content {
  min-width: 0;
  padding: 16px 24px 24px;
}

@media (max-width: 600px) {
  .system-header {
    padding-inline: 12px;
  }

  .system-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .system-layout .main-nav {
    position: static;
    height: auto;
    border-right: 0;
    border-bottom: 1px solid #e4e7e1;
  }

  .system-content {
    padding-inline: 12px;
  }
}

.draft-dialog {
  box-sizing: border-box;
  width: min(440px, calc(100% - 32px));
  margin: auto;
  padding: 24px;
  border: 1px solid #e4e7e1;
  border-radius: 12px;
  background: #fff;
  color: #30362f;
}

.draft-dialog::backdrop {
  background: rgb(0 0 0 / 28%);
}

.draft-dialog form,
.draft-dialog label {
  display: grid;
  gap: 8px;
}

.draft-dialog form {
  gap: 12px;
  margin-top: 12px;
}
button {
  box-sizing: border-box;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 36px;
  padding: 6px 12px;
  border: 1px solid #cdd7cf;
  border-radius: 8px;
  background: #fff;
  color: #286044;
  font: inherit;
  font-size: 14px;
  line-height: 20px;
  white-space: nowrap;
  cursor: pointer;
}

button:enabled:hover {
  border-color: #91ad9a;
  background: #f2f8f3;
}

button:focus-visible {
  outline: 2px solid #286044;
  outline-offset: 2px;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

button[type='submit'],
.new-application-button {
  border-color: #286044;
  background: #286044;
  color: #fff;
}

button[type='submit']:enabled:hover,
.new-application-button:enabled:hover {
  border-color: #204d37;
  background: #204d37;
}

.main-nav button {
  justify-content: flex-start;
  border-color: transparent;
  background: transparent;
  color: #30362f;
}

.main-nav button[aria-current='page'] {
  border-color: transparent;
  background: #e4f2e8;
  color: #286044;
  font-weight: 600;
}

.button-group,
.action-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.button-group {
  align-items: center;
}

.dialog-actions {
  justify-content: flex-end;
}

.action-form {
  align-items: end;
  gap: 12px;
}

.action-form label {
  display: grid;
  gap: 4px;
}

.action-form input[type='number'] {
  width: 112px;
}

.status-badge--canceled {
  background: #edf0ee;
  color: #46534b;
}

.budget-project-picker {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.member-project-name {
  margin-bottom: 12px;
}

.member-add-form {
  gap: 12px 16px;
  margin-bottom: 16px;
}

.member-add-form + [role='status'] {
  margin-bottom: 12px;
}
</style>