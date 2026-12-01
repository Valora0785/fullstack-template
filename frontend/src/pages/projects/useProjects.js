import { watch } from 'vue'
import { findProjectBudget, createProjectRequest, findProjects } from './projectsApi.js'

export function useProjects(state) {
  const {
    activePage,
    budget,
    budgetMessage,
    budgetProject,
    createProjectDialog,
    createProjectMessage,
    currentUser,
    isCreatingProject,
    isGlobalAdmin,
    myProjectSearch,
    projects,
    projectsMessage,
  } = state

  watch([activePage, budgetProject], async ([page, project], _previous, onCleanup) => {
    budget.value = null
    budgetMessage.value = ''
    if (!project) return
    if (page !== 'dashboard' || !project) return

    const controller = new AbortController()
    onCleanup(() => controller.abort())
    budgetMessage.value = '正在加载预算…'

    try {
      const response = await findProjectBudget(project.projectId, { signal: controller.signal })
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
      const response = await createProjectRequest(name, totalBudgetFen)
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
      const response = await findProjects()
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

  return {
    openCreateProjectDialog,
    guardProjectDialog,
    createProject,
    loadProjects,
  }
}
