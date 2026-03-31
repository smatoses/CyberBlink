export interface CreateMessageResponse {
  accessUrl: string
  statusUrl: string
}

export interface AccessWarningResponse {
  status: 'PENDING' | 'DELIVERY_PREPARED' | 'CONSUMED' | 'ERROR'
  warning: string
  canCancel: boolean
  canAccept: boolean
}

export interface CipherEnvelopeResponse {
  formatVersion: string
  algorithm: string
  ciphertextBase64: string
  ivBase64: string
  aadBase64?: string | null
}

export interface PrepareDeliveryResponse {
  deliveryId: string
  ackToken: string
  envelope: CipherEnvelopeResponse
}

export interface MessageStatusResponse {
  status: 'PENDING' | 'DELIVERY_PREPARED' | 'CONSUMED' | 'ERROR'
  createdAt: string
  consumedAt?: string | null
  errorCode?: string | null
}

export async function createMessage(text: string): Promise<CreateMessageResponse> {
  const response = await fetch('/api/messages', {
    method: 'POST',
    headers: { 'Content-Type': 'text/plain; charset=utf-8' },
    body: text,
  })
  if (!response.ok) {
    throw new Error(`Unexpected response: ${response.status}`)
  }
  return response.json() as Promise<CreateMessageResponse>
}

export async function getAccessWarning(locator: string): Promise<AccessWarningResponse> {
  const response = await fetch(`/api/access/${locator}`)
  if (!response.ok) {
    throw new Error(`Unexpected response: ${response.status}`)
  }
  return response.json() as Promise<AccessWarningResponse>
}

export async function prepareMessageDelivery(locator: string, accessKey: string): Promise<PrepareDeliveryResponse> {
  const response = await fetch(`/api/access/${locator}/prepare`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ accessKey }),
  })
  if (!response.ok) {
    throw new Error(`Unexpected response: ${response.status}`)
  }
  return response.json() as Promise<PrepareDeliveryResponse>
}

export async function acknowledgeMessageDelivery(locator: string, deliveryId: string, ackToken: string): Promise<void> {
  const response = await fetch(`/api/access/${locator}/ack`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ deliveryId, ackToken }),
  })
  if (!response.ok) {
    throw new Error(`Unexpected response: ${response.status}`)
  }
}

export async function getMessageStatus(statusToken: string): Promise<MessageStatusResponse> {
  const response = await fetch(`/api/messages/status/${statusToken}`)
  if (!response.ok) {
    throw new Error(`Unexpected response: ${response.status}`)
  }
  return response.json() as Promise<MessageStatusResponse>
}
