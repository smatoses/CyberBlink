<template>
  <div class="app-container immersive-page">
<!--     <div class="hero-panel status-hero">
      <p class="eyebrow">Estado del remitente</p>
      <h1>Comprueba si el mensaje sigue pendiente o ya fue consumido</h1>
      <p class="lead-copy">
        Este enlace no permite abrir el contenido. Solo muestra el estado de vida del mensaje y se actualiza automáticamente.
      </p>
    </div> -->

    <div class="card story-card">
      <div v-if="loading && !status" class="status-block">Consultando estado…</div>
      <div v-else-if="error" class="error-msg" role="alert">{{ error }}</div>
      <template v-else>
        <div class="status-row">
          <span class="status-pill">{{ status?.status ?? 'UNKNOWN' }}</span>
          <span :class="['freshness-pill', isFresh ? 'fresh' : 'stale']">
            {{ isFresh ? 'Actualizado hace menos de 30 s' : 'Pendiente de refresco' }}
          </span>
        </div>

        <dl class="status-grid">
          <div>
            <dt>Creado</dt>
            <dd>{{ formatTimestamp(status?.createdAt) }}</dd>
          </div>
          <div>
            <dt>Consumido</dt>
            <dd>{{ formatTimestamp(status?.consumedAt) }}</dd>
          </div>
          <div>
            <dt>Error</dt>
            <dd>{{ status?.errorCode ?? 'Sin incidencias' }}</dd>
          </div>
        </dl>

        <div class="action-row">
          <button class="btn-secondary" type="button" @click="refresh" :disabled="loading">Refrescar</button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { useMessageStatus } from '@/features/status/useMessageStatus'

const route = useRoute()
const statusToken = String(route.params.statusToken ?? '')
const { status, loading, error, isFresh, refresh } = useMessageStatus(statusToken)

const formatTimestamp = (value?: string | null) => {
  if (!value) return 'N/D'
  return new Intl.DateTimeFormat('es', {
    dateStyle: 'medium',
    timeStyle: 'medium',
  }).format(new Date(value))
}
</script>