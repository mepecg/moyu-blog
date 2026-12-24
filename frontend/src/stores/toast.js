import { ref } from 'vue'

export const toasts = ref([])
let nextId = 1

export function notify(message, type = 'success', duration = 3200) {
  const id = nextId++
  toasts.value.push({ id, message, type })
  window.setTimeout(() => dismissToast(id), duration)
  return id
}

export function dismissToast(id) {
  toasts.value = toasts.value.filter((toast) => toast.id !== id)
}
