export function findPendingApprovals(projectId) {
  return fetch(`/api/projects/${projectId}/applications/pending`)
}

export function approve(projectId, applicationId, approvedFen) {
  return fetch(
    `/api/projects/${projectId}/applications/${applicationId}/approve`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ approvedFen }),
    },
)
}

export function reject(projectId, applicationId, reason) {
  return fetch(
    `/api/projects/${projectId}/applications/${applicationId}/reject`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ reason }),
    },
)
}
