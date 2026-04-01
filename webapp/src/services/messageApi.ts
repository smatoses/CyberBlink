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

export class HttpError extends Error {
  readonly status: number

  constructor(status: number) {
    super(`Unexpected response: ${status}`)
    this.status = status
    this.name = 'HttpError'
  }
}

function assertOk(response: Response): void {
  if (!response.ok) {
    throw new HttpError(response.status)
  }
}

export async function createMessage(text: string): Promise<CreateMessageResponse> {
  const response = await fetch('/api/messages', {
    method: 'POST',
    headers: { 'Content-Type': 'text/plain; charset=utf-8' },
    body: text,
  })
  assertOk(response)
  return response.json() as Promise<CreateMessageResponse>
}

export async function getAccessWarning(locator: string): Promise<AccessWarningResponse> {
  const response = await fetch(`/api/access/${locator}`)
  assertOk(response)
  return response.json() as Promise<AccessWarningResponse>
}

export async function prepareMessageDelivery(locator: string, accessKey: string): Promise<PrepareDeliveryResponse> {
  const response = await fetch(`/api/access/${locator}/prepare`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ accessKey }),
  })
  assertOk(response)
  return response.json() as Promise<PrepareDeliveryResponse>
}

export async function acknowledgeMessageDelivery(locator: string, deliveryId: string, ackToken: string): Promise<void> {
  const response = await fetch(`/api/access/${locator}/ack`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ deliveryId, ackToken }),
  })
  assertOk(response)
}

export async function getMessageStatus(statusToken: string): Promise<MessageStatusResponse> {
  const response = await fetch(`/api/messages/status/${statusToken}`)
  assertOk(response)
  return response.json() as Promise<MessageStatusResponse>
}
