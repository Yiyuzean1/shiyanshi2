const apiBase = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/+$/, '')

export function resolveFileUrl(url?: string) {
  if (!url) return ''
  if (/^https?:\/\//i.test(url) || url.startsWith('data:')) {
    return url
  }
  const path = url.startsWith('/') ? url : `/${url}`
  return `${apiBase}${path}`
}
