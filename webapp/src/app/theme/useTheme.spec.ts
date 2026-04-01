import { describe, it, expect, beforeEach, afterEach } from 'vitest'
import { __resetThemeForTests, useTheme } from '@/app/theme/useTheme'

/**
 * T010 – Failing tests for theme persistence (FR-015, FR-016, SC-006).
 */
describe('useTheme', () => {
  beforeEach(() => {
    localStorage.clear()
    document.documentElement.removeAttribute('data-theme')
    __resetThemeForTests()
  })

  afterEach(() => {
    localStorage.clear()
    document.documentElement.removeAttribute('data-theme')
    __resetThemeForTests()
  })

  it('defaults to light theme when no preference is stored', () => {
    const { theme } = useTheme()
    expect(theme.value).toBe('light')
    expect(document.documentElement.getAttribute('data-theme')).toBe('light')
  })

  it('restores dark theme from localStorage on init', () => {
    localStorage.setItem('cyberblink-theme', 'dark')
    const { theme } = useTheme()
    expect(theme.value).toBe('dark')
    expect(document.documentElement.getAttribute('data-theme')).toBe('dark')
  })

  it('toggleTheme switches light → dark and persists', () => {
    const { theme, toggleTheme } = useTheme()
    expect(theme.value).toBe('light')
    toggleTheme()
    expect(theme.value).toBe('dark')
    expect(localStorage.getItem('cyberblink-theme')).toBe('dark')
    expect(document.documentElement.getAttribute('data-theme')).toBe('dark')
  })

  it('toggleTheme switches dark → light and persists', () => {
    localStorage.setItem('cyberblink-theme', 'dark')
    const { theme, toggleTheme } = useTheme()
    toggleTheme()
    expect(theme.value).toBe('light')
    expect(localStorage.getItem('cyberblink-theme')).toBe('light')
    expect(document.documentElement.getAttribute('data-theme')).toBe('light')
  })

  it('setTheme sets the theme and persists', () => {
    const { theme, setTheme } = useTheme()
    setTheme('dark')
    expect(theme.value).toBe('dark')
    expect(localStorage.getItem('cyberblink-theme')).toBe('dark')
    expect(document.documentElement.getAttribute('data-theme')).toBe('dark')
  })
})
