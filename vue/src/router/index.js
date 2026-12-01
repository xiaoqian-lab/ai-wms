import { createRouter, createWebHistory } from 'vue-router'
import IndexView from '@/views/IndexView.vue'
export default createRouter({ history: createWebHistory(), routes: [
 { path: '/login', component: () => import('@/views/LoginView.vue') },
 { path: '/register', redirect: '/login' },
 { path: '/customers', component: () => import('@/views/wms/customer/index.vue') },
 { path: '/warehouses', component: () => import('@/views/wms/warehouse/index.vue') },
 { path: '/goods', component: () => import('@/views/wms/goods/index.vue') },
 { path: '/goods-categories', component: () => import('@/views/wms/goodsCategory/index.vue') },
 { path: '/suppliers', component: () => import('@/views/wms/supplier/index.vue') },
 { path: '/inbound', redirect: '/stock-in' },
 { path: '/stock-in', component: () => import('@/views/wms/stockIn/index.vue') },
 { path: '/outbound', redirect: '/stock-out' },
 { path: '/stock-out', component: () => import('@/views/wms/stockOut/index.vue') },
 { path: '/base-data', redirect: '/suppliers' },
 { path: '/index', component: () => import('@/views/system/index.vue') },
 { path: '/users', component: () => import('@/views/system/user/index.vue') },
 { path: '/roles', component: () => import('@/views/system/role/index.vue') },
 { path: '/menus', component: () => import('@/views/system/menu/index.vue') },
 { path: '/', redirect: '/index' },
 { path: '/:pathMatch(.*)*', component: IndexView },
] })
