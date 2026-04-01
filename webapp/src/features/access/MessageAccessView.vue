<template>
  <div class="app-container immersive-page">
<!--     <div class="hero-panel access-hero">
      <p class="eyebrow">Acceso de un solo uso</p>
      <h1>Revisa la advertencia antes de abrir el mensaje</h1>
      <p class="lead-copy">
        El enlace puede abrirse sin consumirlo. Si decides continuar, el contenido se descifra en tu navegador y se destruye tras confirmar la recepción.
      </p>
    </div> -->

    <div class="card story-card">
      <div v-if="loading && !warning" class="status-block">Cargando advertencia…</div>

      <div v-else-if="error" class="error-msg" role="alert">
        {{ error }}
      </div>

      <template v-else>
        <div class="warning-box">
          <div class="status-pill">{{ warning?.status ?? 'PENDING' }}</div>
          <p>{{ warning?.warning }}</p>
        </div>

        <div class="action-row">
          <button class="btn-secondary" type="button" @click="cancel" :disabled="loading || accepted">
            Cancelar
          </button>
          <button class="btn-primary" type="button" @click="acceptAndReveal" :disabled="!canAccept">
            {{ loading ? 'Abriendo…' : 'Aceptar y descifrar' }}
          </button>
        </div>

        <p class="helper-text">
          {{ cancelled ? 'Has cancelado sin consumir el mensaje. Puedes volver a abrir el enlace cuando quieras.' : 'No se envía nada al servidor hasta que aceptes.' }}
        </p>

        <div v-if="decryptedMessage" class="message-reveal">
          <p class="eyebrow">Contenido descifrado</p>
          <pre>{{ decryptedMessage }}</pre>
        </div>

        <div v-if="accepted" class="status-block success-block">
          Confirmación enviada y mensaje consumido.
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { useMessageAccess } from '@/features/access/useMessageAccess'

const route = useRoute()
const locator = String(route.params.locator ?? '')

const {
  warning,
  decryptedMessage,
  loading,
  error,
  cancelled,
  accepted,
  canAccept,
  acceptAndReveal,
  cancel,
} = useMessageAccess(locator)
</script>