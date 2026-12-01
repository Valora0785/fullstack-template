export function findMembers(projectId) {
  return fetch('/api/projects/' + projectId + '/members')
}

export function saveMember(path, body) {
  return fetch(path, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(body),
})
}
