import { ref, computed } from 'vue'

export function createSessionState() {
  const loginMessage = ref('')

  const isLoggedIn = ref(false)

  const currentUser = ref(null)

  const currentUserLabel = computed(() =>
      currentUser.value?.displayName?.trim() ||
      currentUser.value?.username ||
      '用户信息暂不可用',
  )

  const isLoggingIn = ref(false)

  const isCheckingSession = ref(true)

  const logoutMessage = ref('')

  return {
    loginMessage,
    isLoggedIn,
    currentUser,
    currentUserLabel,
    isLoggingIn,
    isCheckingSession,
    logoutMessage,
  }
}
