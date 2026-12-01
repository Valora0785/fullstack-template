import { findMembers, saveMember } from './projectMembersApi.js'

export function useProjectMembers(state, actions) {
  const {
    activePage,
    currentUser,
    isGlobalAdmin,
    isManagingMembers,
    managedMembers,
    managedProject,
    managedProjectId,
    memberActionMessage,
    memberListMessage,
    projectMemberRoleLabels,
  } = state

  async function loadManagedMembers(projectId, requestUser) {
    managedMembers.value = []
    memberListMessage.value = '正在加载成员…'

    try {
      const response = await findMembers(projectId)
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
      const response = await saveMember(path, body)
      if (currentUser.value !== requestUser) return

      if (response.status === 201) {
        form.reset()
        memberActionMessage.value = action + '成功。'
        await loadManagedMembers(project.projectId, requestUser)
        if (assigningRole && currentUser.value === requestUser && memberId === requestUser.userId) {
          await actions.loadProjects()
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

  return {
    loadManagedMembers,
    openProjectMembers,
    formatProjectMemberRoles,
    saveProjectMember,
  }
}
