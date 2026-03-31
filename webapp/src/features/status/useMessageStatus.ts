import { computed, onMounted, onUnmounted, ref } from 'vue'
import { getMessageStatus, type MessageStatusResponse } from '@/services/messageApi'

const DEFAULT_POLL_INTERVAL_MS = 30_000
const FRESHNESS_WINDOW_MS = 30_000

export function useMessageStatus(statusToken: string, pollIntervalMs = DEFAULT_POLL_INTERVAL_MS) {
  const status = ref<MessageStatusResponse | null>(null)
  const loading = ref(false)
  const error = ref<string | null>(null)
  const lastUpdatedAt = ref<number | null>(null)
  const now = ref(Date.now())
  let timerId: number | null = null
  let freshnessTimerId: number | null = null

  const isFresh = computed(() => {
    if (lastUpdatedAt.value == null) return false
    return now.value - lastUpdatedAt.value <= FRESHNESS_WINDOW_MS
  })

  async function refresh() {
    loading.value = true
    error.value = null
    try {
      status.value = await getMessageStatus(statusToken)
      lastUpdatedAt.value = Date.now()
    } catch (caughtError) {
      error.value = caughtError instanceof Error ? caughtError.message : 'No se pudo consultar el estado'
    } finally {
      loading.value = false
    }
  }

  onMounted(() => {
    void refresh()
    freshnessTimerId = window.setInterval(() => {
      now.value = Date.now()
    }, 1000)
    if (pollIntervalMs > 0) {
      timerId = window.setInterval(() => {
        void refresh()
      }, pollIntervalMs)
    }
  })

  onUnmounted(() => {
    if (freshnessTimerId != null) {
      window.clearInterval(freshnessTimerId)
    }
    if (timerId != null) {
      window.clearInterval(timerId)
    }
  })

  return {
    status,
    loading,
    error,
    lastUpdatedAt,
    isFresh,
    refresh,
  }
}