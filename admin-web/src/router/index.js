import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard',  name: 'Dashboard',  component: () => import('@/views/dashboard/Index.vue'),   meta: { title: '仪表盘',     icon: 'Odometer' } },
      { path: 'users',      name: 'Users',      component: () => import('@/views/users/Index.vue'),        meta: { title: '用户管理',   icon: 'User' } },
      { path: 'merchants',  name: 'Merchants',  component: () => import('@/views/merchants/Index.vue'),    meta: { title: '商户管理',   icon: 'Shop' } },
      { path: 'riders',     name: 'Riders',     component: () => import('@/views/riders/Index.vue'),       meta: { title: '骑手管理',   icon: 'Bicycle' } },
      { path: 'orders',     name: 'Orders',     component: () => import('@/views/orders/Index.vue'),       meta: { title: '订单管理',   icon: 'List' } },
      { path: 'products',    name: 'Products',    component: () => import('@/views/products/Index.vue'),      meta: { title: '商品管理',     icon: 'Goods' } },
      { path: 'categories',  name: 'Categories',  component: () => import('@/views/categories/Index.vue'),    meta: { title: '分类/轮播图',  icon: 'Grid' } },
      { path: 'system',      name: 'System',      component: () => import('@/views/system/Index.vue'),        meta: { title: '系统设置',     icon: 'Setting' } },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('adminToken')
  if (!to.meta.public && !token) return '/login'
})

export default router
