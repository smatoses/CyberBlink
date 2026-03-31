import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/features/send/SendMessageView.vue'),
    },
    {
      path: '/access/:locator',
      component: () => import('@/features/access/MessageAccessView.vue'),
    },
    {
      path: '/status/:statusToken',
      component: () => import('@/features/status/MessageStatusView.vue'),
    },
  ],
})

export default router
