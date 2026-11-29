import { createRouter, createWebHistory } from 'vue-router'
import IndexView from '@/views/IndexView.vue'
export default createRouter({ history: createWebHistory(), routes: [
 { path: '/login', component: () => import('@/views/LoginView.vue') },
 { path: '/register', redirect: '/login' },
 { path: '/index', component: () => import('@/views/system/index.vue') },
 { path: '/users', component: () => import('@/views/system/user/index.vue') },
 { path: '/roles', component: () => import('@/views/system/role/index.vue') },
 { path: '/menus', component: () => import('@/views/system/menu/index.vue') },
 { path: '/', redirect: '/index' },
 { path: '/:pathMatch(.*)*', component: IndexView },
] })
