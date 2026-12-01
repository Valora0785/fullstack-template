export function findProjectBudget(projectId, options) {
  return fetch(`/api/projects/${projectId}/budget`, options)
}

export function createProjectRequest(name, totalBudgetFen) {
  return fetch('/api/projects', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ name, totalBudgetFen }),
})
}

export function findProjects() {
  return fetch('/api/projects/me')
}
