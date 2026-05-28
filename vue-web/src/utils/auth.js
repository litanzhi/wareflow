import request from '@/utils/request'
import userApi from '@/api/user'

const USER_KEY = 'wms_user'
const TOKEN_KEY = 'wms_token'
const LOGIN_EXPIRE_HOURS = 24

const ROLE_PERMISSIONS = {
  admin: {
    dashboard: 'read',
    userManagement: 'write',
    userWarehouse: 'write',
    warehouse: 'write',
    storageLocation: 'write',
    shipper: 'write',
    productCategory: 'write',
    product: 'write',
    inbound: 'write',
    outbound: 'write',
    inventory: 'write'
  },
  manager: {
    dashboard: 'read',
    userManagement: 'none',
    userWarehouse: 'none',
    warehouse: 'write',
    storageLocation: 'write',
    shipper: 'write',
    productCategory: 'write',
    product: 'write',
    inbound: 'write',
    outbound: 'write',
    inventory: 'write'
  },
  user: {
    dashboard: 'read',
    userManagement: 'none',
    userWarehouse: 'none',
    warehouse: 'read',
    storageLocation: 'read',
    shipper: 'read',
    productCategory: 'read',
    product: 'read',
    inbound: 'read',
    outbound: 'read',
    inventory: 'read'
  }
}

export async function login(username, password) {
  try {
    const response = await userApi.login({ username, password })
    if (!response.success) {
      return {
        success: false,
        message: response.message || '登录失败'
      }
    }

    const user = response.data
    const token = response.token || generateToken(user)
    setCurrentUser(user)
    setToken(token)

    return {
      success: true,
      message: response.message || '登录成功',
      data: user
    }
  } catch (error) {
    return {
      success: false,
      message: error.message || '网络错误，请稍后重试'
    }
  }
}

export async function register(userData) {
  try {
    const response = await userApi.register(userData)
    return {
      success: !!response.success,
      message: response.message || (response.success ? '注册成功' : '注册失败')
    }
  } catch (error) {
    return {
      success: false,
      message: error.message || '网络错误，请稍后重试'
    }
  }
}

export async function logout() {
  try {
    await request.post('/api/user/logout', {})
  } catch (error) {
    console.error('logout failed', error)
  } finally {
    clearCurrentUser()
    clearToken()
    window.location.href = '/login'
  }
}

export function getCurrentUser() {
  try {
    const userStr = localStorage.getItem(USER_KEY) || sessionStorage.getItem(USER_KEY)
    if (!userStr) {
      return null
    }

    const user = JSON.parse(userStr)
    if (!user?.loginTime) {
      return user
    }

    const loginTime = new Date(user.loginTime)
    const now = new Date()
    const diffHours = (now - loginTime) / (1000 * 60 * 60)
    if (diffHours > LOGIN_EXPIRE_HOURS) {
      clearCurrentUser()
      clearToken()
      return null
    }

    return user
  } catch (error) {
    clearCurrentUser()
    clearToken()
    return null
  }
}

export function setCurrentUser(user) {
  const payload = {
    ...user,
    loginTime: new Date().toISOString()
  }
  localStorage.setItem(USER_KEY, JSON.stringify(payload))
  sessionStorage.setItem(USER_KEY, JSON.stringify(payload))
}

export function clearCurrentUser() {
  localStorage.removeItem(USER_KEY)
  sessionStorage.removeItem(USER_KEY)
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || sessionStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
  sessionStorage.setItem(TOKEN_KEY, token)
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
  sessionStorage.removeItem(TOKEN_KEY)
}

export function isLoggedIn() {
  return !!(getCurrentUser() && getToken())
}

export function getCurrentRole() {
  return getCurrentUser()?.role || 'user'
}

export function isAdmin() {
  return getCurrentRole() === 'admin'
}

export function isManager() {
  return getCurrentRole() === 'manager'
}

export function isUser() {
  return getCurrentRole() === 'user'
}

export function getModuleAccess(module) {
  const role = getCurrentRole()
  return ROLE_PERMISSIONS[role]?.[module] || 'none'
}

export function canViewModule(module) {
  return getModuleAccess(module) !== 'none'
}

export function canEditModule(module) {
  return getModuleAccess(module) === 'write'
}

export function hasPermission(permission) {
  const [module, action] = permission.split(':')
  if (!module || !action) {
    return false
  }
  if (action === 'view') {
    return canViewModule(module)
  }
  return canEditModule(module)
}

export function canAccessPath(path) {
  if (!path || path === '/login') {
    return true
  }

  const module = resolveModuleByPath(path)
  if (!module) {
    return true
  }
  return canViewModule(module)
}

function resolveModuleByPath(path) {
  if (path.startsWith('/dashboard')) return 'dashboard'
  if (path.startsWith('/user/list')) return 'userManagement'
  if (path.startsWith('/user/role')) return 'userWarehouse'
  if (path.startsWith('/user')) return 'userManagement'
  if (path.startsWith('/base/warehouse')) return 'warehouse'
  if (path.startsWith('/base/location')) return 'storageLocation'
  if (path.startsWith('/base/shipper')) return 'shipper'
  if (path.startsWith('/goods/category')) return 'productCategory'
  if (path.startsWith('/goods/list')) return 'product'
  if (path.startsWith('/inbound')) return 'inbound'
  if (path.startsWith('/outbound')) return 'outbound'
  if (path.startsWith('/inventory')) return 'inventory'
  return null
}

function generateToken(user) {
  return `wms_token_${user.id}_${Date.now()}`
}

export const mockLogin = login
