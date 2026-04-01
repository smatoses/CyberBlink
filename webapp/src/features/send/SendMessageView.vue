<template>
  <div class="app-container">
    <div class="app-logo">
      <img
        :src="logoSrc"
        alt="CyberBlink"
      />
    </div>

    <div class="card">
      <form @submit.prevent="handleSubmit">
        <textarea
          v-model="text"
          class="message-textarea"
          placeholder="Escribe tu mensaje secreto aquí…"
          maxlength="64000"
          :disabled="loading"
        />
        <div class="char-counter">{{ text.length }} / 64000</div>
        <button
          type="submit"
          class="btn-primary"
          :disabled="!text.length || loading"
        >
          {{ loading ? 'Enviando…' : 'Enviar mensaje' }}
        </button>
      </form>

      <div v-if="errorMsg" class="error-msg" role="alert">
        Ha ocurrido un error: {{ errorMsg }}
      </div>

      <div v-if="result" class="result-links">
        <p>
          <strong>Enlace para el destinatario:</strong><br />
          <a :href="result.accessUrl">{{ result.accessUrl }}</a>
        </p>
        <p>
          <strong>Enlace de estado:</strong><br />
          <a :href="result.statusUrl">{{ result.statusUrl }}</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useTheme } from '@/app/theme/useTheme'
import { createMessage, type CreateMessageResponse } from '@/services/messageApi'

const { theme } = useTheme()
const logoSrc = computed(() =>
  theme.value === 'light' ? '/resources/img/logo_clear.png' : '/resources/img/logo_dark.png'
)

const text = ref('')
const loading = ref(false)
const errorMsg = ref<string | null>(null)
const result = ref<CreateMessageResponse | null>(null)

async function handleSubmit() {
  if (!text.value.length) return
  loading.value = true
  errorMsg.value = null
  result.value = null
  try {
    result.value = await createMessage(text.value)
    text.value = ''
  } catch (err) {
    errorMsg.value = err instanceof Error ? err.message : 'Error desconocido'
  } finally {
    loading.value = false
  }
}
</script>
