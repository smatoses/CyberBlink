import { beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import { createRouter, createMemoryHistory } from 'vue-router'
import MessageStatusView from './MessageStatusView.vue'
import * as messageApi from '@/services/messageApi'

vi.mock('@/services/messageApi')

describe('MessageStatusView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('renders the current status and refresh action', async () => {
    vi.mocked(messageApi.getMessageStatus).mockResolvedValue({
      status: 'PENDING',
      createdAt: '2026-03-31T10:00:00Z',
      consumedAt: null,
      errorCode: null,
    })

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/status/:statusToken', component: MessageStatusView }],
    })
    await router.push('/status/TOKEN123')
    await router.isReady()

    const wrapper = mount(MessageStatusView, { global: { plugins: [router] } })
    await flushPromises()

    expect(wrapper.text()).toContain('PENDING')
    expect(wrapper.text()).toContain('Refrescar')
  })
})