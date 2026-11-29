import { createRouter, createWebHistory } from 'vue-router'
import IndexView from '@/views/IndexView.vue'
export default createRouter({ history: createWebHistory(), routes: [
 { path: '/login', component: () => import('@/views/LoginView.vue') },
 { path: '/register', redirect: '/login' },
 { path: '/', redirect: '/index' },
 { path: '/:pathMatch(.*)*', component: IndexView },
] })
