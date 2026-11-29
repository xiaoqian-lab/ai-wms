import { createRouter, createWebHistory } from 'vue-router'
import IndexView from '@/views/IndexView.vue'
export default createRouter({ history: createWebHistory(), routes: [
 { path: '/login', component: () => import('@/views/LoginView.vue') },
 { path: '/register', redirect: '/login' },
 { path: '/customers', component: () => import('@/views/wms/customer/index.vue') },
 { path: '/suppliers', component: () => import('@/views/wms/supplier/index.vue') },
 { path: '/base-data', redirect: '/suppliers' },
 { path: '/', redirect: '/index' },
 { path: '/:pathMatch(.*)*', component: IndexView },
] })
