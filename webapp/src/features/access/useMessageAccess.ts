import { computed, onMounted, ref } from 'vue'
import {
  acknowledgeMessageDelivery,
  getAccessWarning,
  prepareMessageDelivery,
  type PrepareDeliveryResponse,
  type AccessWarningResponse,
} from '@/services/messageApi'
import { decryptEnvelope } from '@/features/access/cipher'

export function readAccessKeyFromHash(hash = window.location.hash): string | null {
  const value = new URLSearchParams(hash.replace(/^#/, '')).get('k')
  return value && value.length > 0 ? value : null
}

export function useMessageAccess(locator: string) {
  const warning = ref<AccessWarningResponse | null>(null)
  const decryptedMessage = ref('')
  const loading = ref(false)
  const error = ref<string | null>(null)
  const cancelled = ref(false)
  const accepted = ref(false)
  const accessKey = readAccessKeyFromHash()

  const canAccept = computed(() => Boolean(warning.value?.canAccept) && !loading.value && !accepted.value)

  async function loadWarning() {
    loading.value = true
    error.value = null
    try {
      warning.value = await getAccessWarning(locator)
    } catch (caughtError) {
      error.value = caughtError instanceof Error ? caughtError.message : 'No se pudo cargar la advertencia'
    } finally {
      loading.value = false
    }
  }

  async function acceptAndReveal() {
    if (!accessKey) {
      error.value = 'Falta el material de descifrado en el enlace'
      return
    }

    loading.value = true
    error.value = null
    try {
      const prepared = await prepareMessageDelivery(locator, accessKey)
      decryptedMessage.value = await decryptEnvelope(prepared.envelope, accessKey)
      await acknowledgeMessageDelivery(locator, prepared.deliveryId, prepared.ackToken)
      accepted.value = true
    } catch (caughtError) {
      error.value = caughtError instanceof Error ? caughtError.message : 'No se pudo completar la entrega'
    } finally {
      loading.value = false
    }
  }

  function cancel() {
    cancelled.value = true
  }

  onMounted(() => {
    void loadWarning()
  })

  return {
    warning,
    decryptedMessage,
    loading,
    error,
    cancelled,
    accepted,
    canAccept,
    acceptAndReveal,
    cancel,
  }
}
