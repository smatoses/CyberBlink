import { ref } from 'vue'

export type Theme = 'light' | 'dark'

const STORAGE_KEY = 'cyberblink-theme'
let sharedTheme: ReturnType<typeof ref<Theme>> | null = null

/**
 * T015/T016 – Theme management composable (FR-015, FR-016, SC-006).
 * Reads from localStorage on first call, applies `data-theme` to <html>,
 * and persists every change back to localStorage.
 */
export function useTheme() {
  if (!sharedTheme) {
    const stored = localStorage.getItem(STORAGE_KEY) as Theme | null
    const initial: Theme = stored === 'dark' ? 'dark' : 'light'

    sharedTheme = ref<Theme>(initial)
    applyTheme(initial)
  }

  const theme = sharedTheme

  function toggleTheme() {
    const next: Theme = theme.value === 'light' ? 'dark' : 'light'
    theme.value = next
    applyTheme(next)
    localStorage.setItem(STORAGE_KEY, next)
  }

  function setTheme(value: Theme) {
    theme.value = value
    applyTheme(value)
    localStorage.setItem(STORAGE_KEY, value)
  }

  return { theme, toggleTheme, setTheme }
}

export function __resetThemeForTests() {
  sharedTheme = null
}

function applyTheme(value: Theme) {
  document.documentElement.setAttribute('data-theme', value)
}
