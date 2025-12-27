import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { requiresGuest: true }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
      meta: { requiresGuest: true }
    },
    {
      path: '/main',
      name: 'MainLayout',
      component: () => import('@/views/MainLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '/dashboard',
          name: 'Dashboard',
          component: () => import('@/views/Dashboard.vue')
        },
        {
          path: '/flights',
          name: 'Flights',
          component: () => import('@/views/Flights.vue')
        },
        {
          path: '/orders',
          name: 'Orders',
          component: () => import('@/views/Orders.vue')
        },
        {
          path: '/profile',
          name: 'Profile',
          component: () => import('@/views/Profile.vue')
        },
        {
          path: '/admin/flights',
          name: 'AdminFlights',
          component: () => import('@/views/admin/AdminFlights.vue'),
          meta: { requiresAdmin: true }
        },
        {
          path: '/admin/orders',
          name: 'AdminOrders',
          component: () => import('@/views/admin/AdminOrders.vue'),
          meta: { requiresAdmin: true }
        },
        {
          path: '/admin/users',
          name: 'AdminUsers',
          component: () => import('@/views/admin/AdminUsers.vue'),
          meta: { requiresAdmin: true }
        }
      ]
    }
  ]
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    if (!authStore.isAuthenticated) {
      next({ name: 'Login' })
      return
    }
    
    // 检查是否需要管理员权限
    if (to.meta.requiresAdmin && authStore.userRole !== 'ADMIN') {
      next({ name: 'Dashboard' }) // 重定向到普通用户页面
      return
    }
  }
  
  // 检查是否需要游客状态（如登录页面）
  if (to.meta.requiresGuest && authStore.isAuthenticated) {
    next({ name: 'Dashboard' })
    return
  }
  
  // 如果访问根路径且已登录，根据角色重定向
  if (to.path === '/' && authStore.isAuthenticated) {
    if (authStore.userRole === 'ADMIN') {
      next('/admin/flights')
    } else {
      next('/dashboard')
    }
    return
  }
  
  // 如果访问主布局，重定向到仪表盘
  if (to.name === 'MainLayout') {
    if (authStore.userRole === 'ADMIN') {
      next('/admin/flights')
    } else {
      next('/dashboard')
    }
    return
  }
  
  next()
})

export default router