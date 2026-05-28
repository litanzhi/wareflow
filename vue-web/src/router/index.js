import { createRouter, createWebHistory } from 'vue-router'
import BaseLayout from '@/layout/BaseLayout.vue'
import UserManagement from '@/views/user/UserManagement.vue'
import { canAccessPath, getCurrentUser, isLoggedIn } from '@/utils/auth'

const Dashboard = () => import('@/views/dashboard/Dashboard.vue')
const Login = () => import('@/views/Login.vue')

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: BaseLayout,
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: '控制台', requiresAuth: true }
      },
      {
        path: 'user/list',
        name: 'UserList',
        component: UserManagement,
        meta: { title: '用户信息', requiresAuth: true, allowedRoles: ['admin'] }
      },
      {
        path: 'user/role',
        name: 'UserRole',
        component: () => import('@/views/user/UserRole.vue'),
        meta: { title: '仓库用户', requiresAuth: true, allowedRoles: ['admin'] }
      },
      {
        path: 'base/warehouse',
        name: 'Warehouse',
        component: () => import('@/views/base/WarehouseManagement.vue'),
        meta: { title: '仓库', requiresAuth: true }
      },
      {
        path: 'base/location',
        name: 'Location',
        component: () => import('@/views/base/StorageLocationManagement.vue'),
        meta: { title: '库位', requiresAuth: true }
      },
      {
        path: 'base/shipper',
        name: 'Shipper',
        component: () => import('@/views/base/ShipperManagement.vue'),
        meta: { title: '货主', requiresAuth: true }
      },
      {
        path: 'goods/category',
        name: 'GoodsCategory',
        component: () => import('@/views/goods/CategoryManagement.vue'),
        meta: { title: '商品分类', requiresAuth: true }
      },
      {
        path: 'goods/list',
        name: 'GoodsList',
        component: () => import('@/views/goods/GoodsList.vue'),
        meta: { title: '商品', requiresAuth: true }
      },
      {
        path: 'inbound/order',
        name: 'InboundOrder',
        component: () => import('@/views/inbound/InboundManagement.vue'),
        meta: { title: '入库单', requiresAuth: true }
      },
      {
        path: 'inbound/statistics',
        name: 'InboundStatistics',
        component: () => import('@/views/inbound/InboundStatistics.vue'),
        meta: { title: '入库统计', requiresAuth: true }
      },
      {
        path: 'outbound/order',
        name: 'OutboundOrder',
        component: () => import('@/views/outbound/OutboundManagement.vue'),
        meta: { title: '出库单', requiresAuth: true }
      },
      {
        path: 'outbound/statistics',
        name: 'OutboundStatistics',
        component: () => import('@/views/outbound/OutboundStatistics.vue'),
        meta: { title: '出库统计', requiresAuth: true }
      },
      {
        path: 'inventory/check',
        name: 'InventoryCheck',
        component: () => import('@/views/inventory/InventoryCheck.vue'),
        meta: { title: '盘点单', requiresAuth: true }
      },
      {
        path: 'inventory/record',
        name: 'InventoryRecord',
        component: () => import('@/views/inventory/InventoryRecord.vue'),
        meta: { title: '库存记录', requiresAuth: true }
      },
      {
        path: 'inventory/flow',
        name: 'InventoryFlow',
        component: () => import('@/views/inventory/InventoryTransaction.vue'),
        meta: { title: '库存流水记录', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 仓库管理系统` : '仓库管理系统'

  if (to.meta.noAuth) {
    if (isLoggedIn() && to.path === '/login') {
      next('/dashboard')
      return
    }
    next()
    return
  }

  if (to.meta.requiresAuth && !isLoggedIn()) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }

  const user = getCurrentUser()
  const allowedRoles = to.meta.allowedRoles
  if (allowedRoles && user && !allowedRoles.includes(user.role)) {
    next('/dashboard')
    return
  }

  if (!canAccessPath(to.path)) {
    next('/dashboard')
    return
  }

  next()
})

export default router
