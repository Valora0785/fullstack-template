export function loginRequest(username, password) {
  return fetch('/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    username: username,
    password: password,
  }),
})
}

export function findCurrentUser() {
  return fetch('/api/auth/me')
}

export function logoutRequest() {
  return fetch('/api/auth/logout', { method: 'POST' })
}
