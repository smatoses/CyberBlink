import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import SendMessageView from './SendMessageView.vue'
import * as messageApi from '@/services/messageApi'
import { __resetThemeForTests, useTheme } from '@/app/theme/useTheme'

vi.mock('@/services/messageApi')

describe('SendMessageView', () => {
  const mockedApi = vi.mocked(messageApi)

  beforeEach(() => {
    vi.clearAllMocks()
    localStorage.removeItem('cyberblink-theme')
    __resetThemeForTests()
  })

  it('renders a textarea and a send button', () => {
    const wrapper = mount(SendMessageView)
    expect(wrapper.find('textarea').exists()).toBe(true)
    expect(wrapper.find('button[type="submit"]').exists()).toBe(true)
  })

  it('uses the light and dark logo assets for the active theme', () => {
    const lightWrapper = mount(SendMessageView)
    expect(lightWrapper.find('img').attributes('src')).toContain('logo_clear.png')

    __resetThemeForTests()
    localStorage.setItem('cyberblink-theme', 'dark')
    const darkWrapper = mount(SendMessageView)
    expect(darkWrapper.find('img').attributes('src')).toContain('logo_dark.png')
  })

  it('updates the logo when the theme changes after mount', async () => {
    const wrapper = mount(SendMessageView)
    const { toggleTheme } = useTheme()

    expect(wrapper.find('img').attributes('src')).toContain('logo_clear.png')

    toggleTheme()
    await wrapper.vm.$nextTick()

    expect(wrapper.find('img').attributes('src')).toContain('logo_dark.png')
  })

  it('send button is disabled when textarea is empty', () => {
    const wrapper = mount(SendMessageView)
    const btn = wrapper.find('button[type="submit"]')
    expect((btn.element as HTMLButtonElement).disabled).toBe(true)
  })

  it('displays character count', async () => {
    const wrapper = mount(SendMessageView)
    await wrapper.find('textarea').setValue('hello')
    expect(wrapper.text()).toContain('5')
  })

  it('calls createMessage and shows accessUrl and statusUrl on success', async () => {
    mockedApi.createMessage = vi.fn().mockResolvedValue({
      accessUrl: '/access/LOC#k=abc',
      statusUrl: '/status/TOKEN',
    })

    const wrapper = mount(SendMessageView)
    await wrapper.find('textarea').setValue('hello world')
    await wrapper.find('form').trigger('submit')
    await flushPromises()

    expect(mockedApi.createMessage).toHaveBeenCalledWith('hello world')
    expect(wrapper.text()).toContain('/access/LOC#k=abc')
    expect(wrapper.text()).toContain('/status/TOKEN')
  })

  it('shows error message when API call fails', async () => {
    mockedApi.createMessage = vi.fn().mockRejectedValue(new Error('Network error'))

    const wrapper = mount(SendMessageView)
    await wrapper.find('textarea').setValue('test')
    await wrapper.find('form').trigger('submit')
    await flushPromises()

    expect(wrapper.text()).toContain('error')
  })
})
