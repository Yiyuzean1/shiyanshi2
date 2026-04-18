export function formatDateTimeDisplay(value?: string | null) {
  if (!value) return '-'
  const normalized = value.replace('T', ' ').replace('Z', '')
  const dotIndex = normalized.indexOf('.')
  return dotIndex >= 0 ? normalized.slice(0, dotIndex) : normalized
}
