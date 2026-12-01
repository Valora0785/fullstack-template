import { inject } from 'vue'
import { createWorkspaceState } from './createWorkspaceState.js'
import { useSession } from '../pages/login/useSession.js'
import { useDashboard } from '../pages/dashboard/useDashboard.js'
import { useProjects } from '../pages/projects/useProjects.js'
import { useProjectMembers } from '../pages/project-members/useProjectMembers.js'
import { useMyApplications } from '../pages/my-applications/useMyApplications.js'
import { useApprovals } from '../pages/approvals/useApprovals.js'
import { useSettlements } from '../pages/settlements/useSettlements.js'
import { useDemoApplications } from '../pages/demo-applications/useDemoApplications.js'
import { formatBudget } from '../features/applications/formatBudget.js'

export const fundingWorkspaceKey = Symbol('funding workspace')

export function createFundingWorkspace() {
  const state = createWorkspaceState()
  const actions = { formatBudget }
  Object.assign(actions, useSession(state, actions))
  Object.assign(actions, useDashboard(state, actions))
  Object.assign(actions, useProjects(state))
  Object.assign(actions, useProjectMembers(state, actions))
  Object.assign(actions, useMyApplications(state))
  Object.assign(actions, useApprovals(state))
  Object.assign(actions, useSettlements(state, actions))
  Object.assign(actions, useDemoApplications(state))
  return { ...state, ...actions }
}

export function useFundingWorkspace() {
  return inject(fundingWorkspaceKey)
}
