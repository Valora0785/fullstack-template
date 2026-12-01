export function settle(projectId, applicationId, settledFen) {
  return fetch(
    '/api/projects/' + projectId + '/applications/' + applicationId + '/settle',
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ settledFen }),
    },
)
}

export function findPendingSettlements(projectId) {
  return fetch(`/api/projects/${projectId}/applications/pending-settlement`)
}
