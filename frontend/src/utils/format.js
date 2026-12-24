export function formatDate(value, withTime = false) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    ...(withTime ? { hour: '2-digit', minute: '2-digit' } : {}),
  }).format(date)
}

export function initial(name) {
  return (name || '墨').trim().slice(0, 1).toUpperCase()
}

export function safeColor(color) {
  return /^#[0-9a-f]{3,8}$/i.test(color || '') ? color : '#237b73'
}

export function statusLabel(status) {
  return status === 'PUBLISHED' ? '已发布' : '草稿'
}

export function excerpt(text, max = 110) {
  const value = (text || '').replace(/[#>*_`~\-\[\]()!]/g, ' ').replace(/\s+/g, ' ').trim()
  return value.length > max ? `${value.slice(0, max)}…` : value
}

export function parseTags(value) {
  return [...new Set(
    String(value || '')
      .split(/[,，、\n]/)
      .map((tag) => tag.trim())
      .filter(Boolean),
  )]
}
