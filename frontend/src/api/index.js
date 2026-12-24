const BASE = (import.meta.env.VITE_API_BASE || '/api').replace(/\/$/, '')

export class ApiError extends Error {
  constructor(status, message, payload = null) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.payload = payload
  }
}

export async function api(path, options = {}) {
  const { method = 'GET', body, auth = true, headers = {}, signal } = options
  const finalHeaders = { Accept: 'application/json', ...headers }
  let payload
  if (body !== undefined) {
    if (body instanceof FormData) {
      payload = body
    } else {
      payload = JSON.stringify(body)
      finalHeaders['Content-Type'] = 'application/json'
    }
  }
  if (auth) {
    const token = localStorage.getItem('moyu_token')
    if (token) finalHeaders.Authorization = `Bearer ${token}`
  }
  let response
  try {
    response = await fetch(`${BASE}${path}`, { method, headers: finalHeaders, body: payload, signal })
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw new ApiError(0, '无法连接到博客服务，请确认后端已启动。')
  }
  let data = null
  if (response.status !== 204) {
    const text = await response.text()
    if (text) {
      try {
        data = JSON.parse(text)
      } catch {
        data = text
      }
    }
  }
  if (!response.ok) {
    let message =
      (data && typeof data === 'object' && (data.message || data.error || data.title)) ||
      (typeof data === 'string' && data) ||
      `请求失败（${response.status}）`
    if (response.status === 401 && !path.startsWith('/auth/')) message = '登录状态已失效，请重新登录。'
    if (response.status === 403 && !message) message = '你没有执行此操作的权限。'
    throw new ApiError(response.status, message, data)
  }
  return data
}

export function queryString(params) {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') query.set(key, value)
  })
  const text = query.toString()
  return text ? `?${text}` : ''
}
