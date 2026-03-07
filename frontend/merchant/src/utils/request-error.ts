import { ElMessage } from 'element-plus'

const ERROR_DEDUPE_WINDOW_MS = 1500
let lastErrorMessage = ''
let lastErrorAt = 0

export const showErrorMessage = (message: string, silentError = false) => {
  if (silentError || !message) return

  const now = Date.now()
  if (message === lastErrorMessage && now - lastErrorAt < ERROR_DEDUPE_WINDOW_MS) {
    return
  }

  lastErrorMessage = message
  lastErrorAt = now
  ElMessage.error(message)
}

export const showRequestError = (error: unknown, fallback = '请求失败', silentError = false) => {
  const message =
    error instanceof Error
      ? error.message || fallback
      : typeof error === 'object' && error !== null && 'message' in error
        ? String((error as { message?: string }).message || fallback)
        : fallback

  showErrorMessage(message, silentError)
}
