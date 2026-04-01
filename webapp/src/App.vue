<template>
  <div class="app-logo">
    <img :src="logoSrc" alt="CyberBlink" />
  </div>
  <button
    class="theme-switch"
    :aria-label="theme === 'light' ? 'Cambiar a tema oscuro' : 'Cambiar a tema claro'"
    @click="toggleTheme"
  >
    <span v-if="theme === 'light'" aria-hidden="true">🌙</span>
    <span v-else aria-hidden="true">☀️</span>
  </button>
  <router-view />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useTheme } from '@/app/theme/useTheme'

const { theme, toggleTheme } = useTheme()
const logoSrc = computed(() =>
  theme.value === 'light' ? '/resources/img/logo_clear.png' : '/resources/img/logo_dark.png',
)
</script>
