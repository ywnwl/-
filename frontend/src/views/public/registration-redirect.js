import { onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'

export const HOME_REDIRECT_DELAY_MS = 3000

export function useRegistrationRedirect() {
  const router = useRouter()
  const redirecting = ref(false)
  let redirectTimer = null

  function scheduleHomeRedirect() {
    redirecting.value = true
    window.clearTimeout(redirectTimer)
    redirectTimer = window.setTimeout(() => {
      router.push('/')
    }, HOME_REDIRECT_DELAY_MS)
  }

  onBeforeUnmount(() => {
    window.clearTimeout(redirectTimer)
  })

  return {
    redirecting,
    scheduleHomeRedirect
  }
}
