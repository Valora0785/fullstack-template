import { onMounted } from 'vue'
import { loginRequest, findCurrentUser, logoutRequest } from './authApi.js'

export function useSession(state, actions) {
  const {
    activePage,
    approvalProjectSearch,
    approvalStatusFilter,
    budgetProjectId,
    createProjectMessage,
    currentUser,
    isCheckingSession,
    isCreatingProject,
    isLoggedIn,
    isLoggingIn,
    isManagingMembers,
    loginMessage,
    logoutMessage,
    managedMembers,
    managedProjectId,
    memberActionMessage,
    memberListMessage,
    myProjectSearch,
    ownApplications,
    ownApplicationsMessage,
    ownApplicationsProjectId,
    pendingApplications,
    pendingApplicationsMessage,
    pendingProjectId,
    pendingSettlements,
    pendingSettlementsMessage,
    projects,
    projectsMessage,
    selectedSettlementProject,
    settlementActionMessage,
    settlementProjectSearch,
    settlementStatusFilter,
  } = state

  async function login(event) {
    if (isLoggingIn.value) return
    isLoggingIn.value = true
    const form = event.currentTarget
    const fields = new FormData(form)
    loginMessage.value = ''
    projects.value = null
    projectsMessage.value = ''

    try {
      const response = await loginRequest(fields.get('username'), fields.get('password'))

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
      const response = await findCurrentUser()

      if (response.ok) {
        const user = await response.json()
        logoutMessage.value = ''
        currentUser.value = user
        isLoggedIn.value = true
        await actions.loadProjects()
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

  async function logout() {
    logoutMessage.value = ''

    try {
      const response = await logoutRequest()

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

  return {
    login,
    loadSession,
    logout,
  }
}
