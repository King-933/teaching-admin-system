/**
 * 教务系统 — 全局 Toast 通知 composable
 *
 * 用法：
 *   const toast = useToast()
 *   toast.success('操作成功')
 *   toast.error('操作失败')
 */

interface ToastItem {
  id: number
  type: 'success' | 'error'
  message: string
}

let _id = 0
const toasts = ref<ToastItem[]>([])

export function useToast() {
  const show = (type: 'success' | 'error', message: string) => {
    const id = ++_id
    toasts.value.push({ id, type, message })
    setTimeout(() => {
      toasts.value = toasts.value.filter((t) => t.id !== id)
    }, 3000)
  }

  const success = (message: string) => show('success', message)
  const error = (message: string) => show('error', message)

  return {
    toasts: readonly(toasts),
    success,
    error,
  }
}
