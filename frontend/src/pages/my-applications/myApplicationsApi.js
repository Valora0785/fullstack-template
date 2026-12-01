export function createDraft(projectId, purpose, requestedFen) {
  return fetch(`/api/projects/${projectId}/drafts`, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ purpose, requestedFen }),
})
}

export function findOwnApplications(projectId, options) {
  return fetch(`/api/projects/${projectId}/applications/me`, options)
}

export function updateDraft(projectId, applicationId, purpose, requestedFen) {
  return fetch(`/api/projects/${projectId}/drafts/${applicationId}`, {
  method: 'PUT',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ purpose, requestedFen }),
})
}

export function submitDraft(projectId, applicationId) {
  return fetch(
    `/api/projects/${projectId}/drafts/${applicationId}/submit`,
    { method: 'POST' },
)
}

export function cancelApplication(projectId, applicationId, reason) {
  return fetch(
    `/api/projects/${projectId}/applications/${applicationId}/cancel`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ reason }),
    },
)
}
