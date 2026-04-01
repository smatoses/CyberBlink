import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createRouter, createMemoryHistory } from 'vue-router'
import MessageAccessView from './MessageAccessView.vue'
import * as messageApi from '@/services/messageApi'
import * as cipherModule from './cipher'

vi.mock('@/services/messageApi')
vi.mock('./cipher')

describe('MessageAccessView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    window.location.hash = ''
  })

  it('renders warning without a cancel button', async () => {
    vi.mocked(messageApi.getAccessWarning).mockResolvedValue({
      status: 'PENDING',
      warning: 'Advertencia de prueba',
      canCancel: true,
      canAccept: true,
    })

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/access/:locator', component: MessageAccessView }],
    })
    await router.push('/access/locator123')
    await router.isReady()

    const wrapper = mount(MessageAccessView, { global: { plugins: [router] } })
    await flushPromises()

    expect(wrapper.text()).toContain('Advertencia de prueba')
    expect(wrapper.find('button.btn-secondary').exists()).toBe(false)
  })

  it('shows a friendly message when the shared link is no longer available', async () => {
    vi.mocked(messageApi.getAccessWarning).mockRejectedValue(Object.assign(new Error('Unexpected response: 404'), { status: 404 }))

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/access/:locator', component: MessageAccessView }],
    })
    await router.push('/access/locator123')
    await router.isReady()

    const wrapper = mount(MessageAccessView, { global: { plugins: [router] } })
    await flushPromises()

    expect(wrapper.text()).toContain('Este enlace ya ha sido accedido o es incorrecto.')
    expect(wrapper.text()).not.toContain('Unexpected response: 404')
  })

  it('accepts, decrypts, and ACKs the message', async () => {
    vi.mocked(messageApi.getAccessWarning).mockResolvedValue({
      status: 'PENDING',
      warning: 'Advertencia de prueba',
      canCancel: true,
      canAccept: true,
    })
    vi.mocked(messageApi.prepareMessageDelivery).mockResolvedValue({
      deliveryId: 'delivery-1',
      ackToken: 'ack-1',
      envelope: {
        formatVersion: '1',
        algorithm: 'AES/GCM/NoPadding',
        ciphertextBase64: 'AQID',
        ivBase64: 'AQID',
        aadBase64: null,
      },
    })
    vi.mocked(messageApi.acknowledgeMessageDelivery).mockResolvedValue(undefined)
    vi.mocked(cipherModule.decryptEnvelope).mockResolvedValue('Hola mundo')

    window.location.hash = '#k=' + btoa('01234567890123456789012345678901').replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '')

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/access/:locator', component: MessageAccessView }],
    })
    await router.push('/access/locator123')
    await router.isReady()

    const wrapper = mount(MessageAccessView, { global: { plugins: [router] } })
    await flushPromises()
    await wrapper.find('button.btn-primary').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('Hola mundo')
    expect(messageApi.acknowledgeMessageDelivery).toHaveBeenCalledWith('locator123', 'delivery-1', 'ack-1')
  })

  it('hides the warning and action controls after acceptance', async () => {
    vi.mocked(messageApi.getAccessWarning).mockResolvedValue({
      status: 'PENDING',
      warning: 'Advertencia de prueba',
      canCancel: true,
      canAccept: true,
    })
    vi.mocked(messageApi.prepareMessageDelivery).mockResolvedValue({
      deliveryId: 'delivery-1',
      ackToken: 'ack-1',
      envelope: {
        formatVersion: '1',
        algorithm: 'AES/GCM/NoPadding',
        ciphertextBase64: 'AQID',
        ivBase64: 'AQID',
        aadBase64: null,
      },
    })
    vi.mocked(messageApi.acknowledgeMessageDelivery).mockResolvedValue(undefined)
    vi.mocked(cipherModule.decryptEnvelope).mockResolvedValue('Hola mundo')

    window.location.hash = '#k=' + btoa('01234567890123456789012345678901').replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '')

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/access/:locator', component: MessageAccessView }],
    })
    await router.push('/access/locator123')
    await router.isReady()

    const wrapper = mount(MessageAccessView, { global: { plugins: [router] } })
    await flushPromises()
    await wrapper.find('button.btn-primary').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('Hola mundo')
    expect(wrapper.text()).toContain('Confirmación enviada y mensaje consumido.')
    expect(wrapper.text()).not.toContain('PENDING')
    expect(wrapper.text()).not.toContain('Este mensaje se destruirá')
    expect(wrapper.find('button.btn-primary').exists()).toBe(false)
    expect(wrapper.find('button.btn-secondary').exists()).toBe(false)
  })
})