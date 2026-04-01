import type { PrepareDeliveryResponse } from '@/services/messageApi'

export async function decryptEnvelope(
  envelope: PrepareDeliveryResponse['envelope'],
  accessKey: string,
): Promise<string> {
  const keyBytes = decodeBase64Url(accessKey)
  const iv = decodeBase64(envelope.ivBase64)
  const ciphertext = decodeBase64(envelope.ciphertextBase64)

  const cryptoKey = await window.crypto.subtle.importKey(
    'raw',
    keyBytes,
    { name: 'AES-GCM' },
    false,
    ['decrypt'],
  )

  const plaintextBuffer = await window.crypto.subtle.decrypt({ name: 'AES-GCM', iv }, cryptoKey, ciphertext)
  return new TextDecoder().decode(plaintextBuffer)
}

function decodeBase64Url(value: string): ArrayBuffer {
  const padded = value.replace(/-/g, '+').replace(/_/g, '/') + '='.repeat((4 - (value.length % 4)) % 4)
  return decodeBase64(padded)
}

function decodeBase64(value: string): ArrayBuffer {
  const binary = window.atob(value)
  const buffer = new ArrayBuffer(binary.length)
  const bytes = new Uint8Array(buffer)
  for (let index = 0; index < binary.length; index += 1) {
    bytes[index] = binary.charCodeAt(index)
  }
  return buffer
}