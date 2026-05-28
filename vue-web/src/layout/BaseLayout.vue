<template>
  <div class="app-container">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo">
        <div v-if="!isCollapse" class="logo-text">
          <el-icon><OfficeBuilding /></el-icon>
          <span>仓库管理系统</span>
        </div>
        <div v-else class="logo-icon">
          <el-icon><OfficeBuilding /></el-icon>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        :router="true"
        class="sidebar-menu"
        @select="handleMenuSelect"
      >
        <template v-for="menu in visibleMenuList" :key="menu.path">
          <el-sub-menu v-if="menu.children?.length" :index="menu.path">
            <template #title>
              <el-icon v-if="menu.icon">
                <component :is="menu.icon" />
              </el-icon>
              <span>{{ menu.title }}</span>
            </template>

            <el-menu-item
              v-for="subMenu in menu.children"
              :key="subMenu.path"
              :index="subMenu.path"
            >
              <el-icon v-if="subMenu.icon">
                <component :is="subMenu.icon" />
              </el-icon>
              <span>{{ subMenu.title }}</span>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item v-else :index="menu.path">
            <el-icon v-if="menu.icon">
              <component :is="menu.icon" />
            </el-icon>
            <span>{{ menu.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>

      <div class="collapse-button" @click="toggleCollapse">
        <el-icon>
          <Expand v-if="isCollapse" />
          <Fold v-else />
        </el-icon>
      </div>
    </el-aside>

    <div class="main-container">
      <div class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumb" :key="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <div class="user-info">
            <el-dropdown>
              <div class="user-dropdown">
                <el-avatar :size="32" :src="userAvatar">
                  {{ (userInfo?.realName || userInfo?.username || 'U').charAt(0) }}
                </el-avatar>
                <span class="user-name">
                  {{ userInfo?.realName || userInfo?.username || '未知用户' }}
                </span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleProfile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <div class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Expand,
  Fold,
  ArrowDown,
  User,
  SwitchButton,
  OfficeBuilding,
  DataBoard,
  User as UserIcon,
  Notebook,
  Goods,
  ShoppingCart,
  Box,
  Files
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { canAccessPath, getCurrentUser, isLoggedIn, logout } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const isCollapse = ref(false)
const userInfo = ref({})
const userAvatar = ref('')

const menuList = ref([
  {
    path: '/dashboard',
    title: '控制台',
    icon: DataBoard
  },
  {
    path: '/user',
    title: '用户管理',
    icon: UserIcon,
    children: [
      { path: '/user/list', title: '用户信息' },
      { path: '/user/role', title: '仓库用户' }
    ]
  },
  {
    path: '/base',
    title: '基础资料',
    icon: Notebook,
    children: [
      { path: '/base/warehouse', title: '仓库' },
      { path: '/base/location', title: '库位' },
      { path: '/base/shipper', title: '货主' }
    ]
  },
  {
    path: '/goods',
    title: '商品管理',
    icon: Goods,
    children: [
      { path: '/goods/category', title: '商品分类' },
      { path: '/goods/list', title: '商品' }
    ]
  },
  {
    path: '/inbound',
    title: '入库管理',
    icon: ShoppingCart,
    children: [
      { path: '/inbound/order', title: '入库单' },
      { path: '/inbound/statistics', title: '入库统计' }
    ]
  },
  {
    path: '/outbound',
    title: '出库管理',
    icon: Box,
    children: [
      { path: '/outbound/order', title: '出库单' },
      { path: '/outbound/statistics', title: '出库统计' }
    ]
  },
  {
    path: '/inventory',
    title: '库内管理',
    icon: Files,
    children: [
      { path: '/inventory/check', title: '盘点单' },
      { path: '/inventory/record', title: '库存记录' },
      { path: '/inventory/flow', title: '库存流水记录' }
    ]
  }
])

const activeMenu = computed(() => route.path)

const visibleMenuList = computed(() => {
  const filterMenus = (menus) => menus
    .map(menu => {
      if (menu.children?.length) {
        const children = filterMenus(menu.children)
        if (children.length > 0) {
          return { ...menu, children }
        }
        return null
      }

      if (menu.path && canAccessPath(menu.path)) {
        return { ...menu }
      }
      return null
    })
    .filter(Boolean)

  return filterMenus(menuList.value)
})

const breadcrumb = computed(() => {
  const crumbs = []

  const findMenu = (menus, currentPath) => {
    for (const menu of menus) {
      if (menu.path === currentPath) {
        crumbs.unshift({ title: menu.title, path: menu.path })
        return true
      }
      if (menu.children?.length) {
        const found = findMenu(menu.children, currentPath)
        if (found) {
          crumbs.unshift({ title: menu.title, path: menu.path })
          return true
        }
      }
    }
    return false
  }

  findMenu(visibleMenuList.value, route.path)

  if (crumbs.length === 0 && route.meta?.title) {
    crumbs.push({ title: route.meta.title, path: route.path })
  }

  if (crumbs.length === 0 || crumbs[0].path !== '/dashboard') {
    crumbs.unshift({ title: '控制台', path: '/dashboard' })
  }

  return crumbs
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleMenuSelect = () => {}

const handleProfile = () => {
  ElMessage.info('个人中心功能正在开发中')
}

const handleLogout = async () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await logout()
  }).catch(() => {
    ElMessage.info('已取消退出')
  })
}

onMounted(() => {
  const user = getCurrentUser()
  if (user) {
    userInfo.value = user
    userAvatar.value = user.avatar || ''
    return
  }

  if (route.path !== '/login') {
    ElMessage.warning('请先登录')
    router.push('/login')
  }
})

watch(() => route.path, (newPath) => {
  if (!isLoggedIn() && newPath !== '/login') {
    ElMessage.warning('请先登录')
    router.push('/login')
  }
})
</script>

<style scoped>
.app-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  background-color: var(--el-menu-bg-color);
  border-right: 1px solid var(--el-border-color);
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
  position: relative;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid var(--el-border-color);
}

.logo-text {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: var(--el-color-primary);
}

.logo-text .el-icon {
  margin-right: 8px;
  font-size: 24px;
}

.logo-icon {
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-icon .el-icon {
  font-size: 24px;
  color: var(--el-color-primary);
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  overflow-y: auto;
  overflow-x: hidden;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 240px;
}

.collapse-button {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-top: 1px solid var(--el-border-color);
  cursor: pointer;
  color: var(--el-text-color-regular);
  transition: background-color 0.3s;
}

.collapse-button:hover {
  background-color: var(--el-fill-color-light);
  color: var(--el-color-primary);
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid var(--el-border-color);
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 100;
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  margin-left: 20px;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-dropdown:hover {
  background-color: var(--el-fill-color-light);
}

.user-name {
  margin: 0 8px;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.content {
  flex: 1;
  padding: 20px;
  overflow: auto;
  background-color: var(--el-bg-color-page);
}

.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.5s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

.sidebar-menu::-webkit-scrollbar {
  width: 6px;
}

.sidebar-menu::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: var(--el-border-color);
  border-radius: 3px;
}

.sidebar-menu::-webkit-scrollbar-thumb:hover {
  background: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .sidebar:not(.el-menu--collapse) {
    width: 200px !important;
  }

  .user-name {
    display: none;
  }
}
</style>
