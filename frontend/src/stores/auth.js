import { computed, ref } from 'vue'
import { api } from '../api'

const TOKEN_KEY = 'moyu_token'
const USER_KEY = 'moyu_user'

export const token = ref(localStorage.getItem(TOKEN_KEY) || '')
export const user = ref(loadUser())
export const isLoggedIn = computed(() => Boolean(token.value && user.value))
export const isAdmin = computed(() => user.value?.role === 'ADMIN')

function loadUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

export function setSession(payload) {
  token.value = payload.token
  user.value = payload.user
  localStorage.setItem(TOKEN_KEY, payload.token)
  localStorage.setItem(USER_KEY, JSON.stringify(payload.user))
}

export function setUser(nextUser) {
  user.value = nextUser
  localStorage.setItem(USER_KEY, JSON.stringify(nextUser))
}

export function clearSession() {
  token.value = ''
  user.value = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export async function restoreSession() {
  if (!token.value) return
  try {
    setUser(await api('/auth/me'))
  } catch (error) {
    if (error.status === 401 || error.status === 403) clearSession()
  }
}

export async function signIn(payload) {
  setSession(await api('/auth/login', { method: 'POST', auth: false, body: payload }))
}

export async function signUp(payload) {
  setSession(await api('/auth/register', { method: 'POST', auth: false, body: payload }))
}

export function signOut() {
  clearSession()
}
