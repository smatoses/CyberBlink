<template>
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
import { useTheme } from '@/app/theme/useTheme'

const { theme, toggleTheme } = useTheme()
</script>
