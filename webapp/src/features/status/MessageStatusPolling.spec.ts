import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { defineComponent, h, nextTick } from 'vue'
import { mount, flushPromises } from '@vue/test-utils'
import { useMessageStatus } from './useMessageStatus'
import * as messageApi from '@/services/messageApi'

vi.mock('@/services/messageApi')

describe('useMessageStatus polling', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    vi.setSystemTime(new Date('2026-04-01T00:00:00Z'))
    vi.clearAllMocks()
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('auto refreshes after 30 seconds', async () => {
    vi.mocked(messageApi.getMessageStatus)
      .mockResolvedValueOnce({ status: 'PENDING', createdAt: '2026-03-31T10:00:00Z', consumedAt: null, errorCode: null })
      .mockResolvedValueOnce({ status: 'CONSUMED', createdAt: '2026-03-31T10:00:00Z', consumedAt: '2026-04-01T00:00:30Z', errorCode: null })

    const Harness = defineComponent({
      setup() {
        const state = useMessageStatus('TOKEN123')
        return () => h('div', state.status.value?.status ?? '')
      },
    })

    mount(Harness)
    await flushPromises()
    expect(messageApi.getMessageStatus).toHaveBeenCalledTimes(1)

    vi.advanceTimersByTime(30_000)
    await flushPromises()
    expect(messageApi.getMessageStatus).toHaveBeenCalledTimes(2)
  })

  it('marks data stale after the freshness window', async () => {
    vi.mocked(messageApi.getMessageStatus).mockResolvedValue({
      status: 'PENDING',
      createdAt: '2026-03-31T10:00:00Z',
      consumedAt: null,
      errorCode: null,
    })

    const Harness = defineComponent({
      setup() {
        const state = useMessageStatus('TOKEN123', 0)
        return () => h('div', state.isFresh.value ? 'fresh' : 'stale')
      },
    })

    const wrapper = mount(Harness)
    await flushPromises()
    expect(wrapper.text()).toContain('fresh')

    vi.advanceTimersByTime(31_000)
    await nextTick()
    expect(wrapper.text()).toContain('stale')
  })
})