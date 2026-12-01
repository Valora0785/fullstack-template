export function findApplicationHistory(projectId) {
  return fetch(`/api/projects/${projectId}/applications`)
}
