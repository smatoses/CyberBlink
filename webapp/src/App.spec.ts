import { beforeEach, describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import App from './App.vue'
import { __resetThemeForTests } from '@/app/theme/useTheme'

describe('App', () => {
  beforeEach(() => {
    localStorage.clear()
    document.documentElement.removeAttribute('data-theme')
    __resetThemeForTests()
  })

  it('renders the logo in the shell for the active theme', async () => {
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/', component: { template: '<div>View</div>' } }],
    })

    await router.push('/')
    await router.isReady()

    const wrapper = mount(App, { global: { plugins: [router] } })

    expect(wrapper.find('.app-logo img').attributes('src')).toContain('logo_clear.png')
  })

  it('renders the dark logo when the stored theme is dark', async () => {
    localStorage.setItem('cyberblink-theme', 'dark')

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/', component: { template: '<div>View</div>' } }],
    })

    await router.push('/')
    await router.isReady()

    const wrapper = mount(App, { global: { plugins: [router] } })

    expect(wrapper.find('.app-logo img').attributes('src')).toContain('logo_dark.png')
  })
})