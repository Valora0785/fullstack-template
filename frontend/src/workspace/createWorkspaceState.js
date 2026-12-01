import { createSessionState } from '../pages/login/createSessionState.js'
import { createProjectState } from '../pages/projects/createProjectState.js'
import { createNavigationState } from './createNavigationState.js'
import { createDashboardState } from '../pages/dashboard/createDashboardState.js'
import { createDemoState } from '../pages/demo-applications/createDemoState.js'
import { createApplicationState } from '../pages/my-applications/createApplicationState.js'
import { createMemberState } from '../pages/project-members/createMemberState.js'
import { createApprovalState } from '../pages/approvals/createApprovalState.js'
import { createSettlementState } from '../pages/settlements/createSettlementState.js'

export function createWorkspaceState() {
  const state = {}
  Object.assign(state, createSessionState())
  Object.assign(state, createProjectState())
  Object.assign(state, createNavigationState(state))
  Object.assign(state, createDashboardState())
  Object.assign(state, createDemoState())
  Object.assign(state, createApplicationState())
  Object.assign(state, createMemberState(state))
  Object.assign(state, createApprovalState(state))
  Object.assign(state, createSettlementState(state))
  return state
}
