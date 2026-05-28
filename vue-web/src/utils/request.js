import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const API_BASE_URL = 'http://localhost:8090'

const service = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('wms_token') || sessionStorage.getItem('wms_token')
    const userStr = localStorage.getItem('wms_user') || sessionStorage.getItem('wms_user')

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        if (user?.id) config.headers['X-User-Id'] = String(user.id)
        if (user?.username) config.headers['X-Username'] = user.username
        if (user?.role) config.headers['X-User-Role'] = user.role
      } catch (error) {
        console.error('failed to parse current user', error)
      }
    }

    return config
  },
  error => Promise.reject(error)
)

service.interceptors.response.use(
  response => {
    const res = response.data
    if (response.status !== 200) {
      ElMessage.error('请求失败')
      return Promise.reject(new Error('请求失败'))
    }
    if (res?.success === false) {
      ElMessage.error(res.message || '操作失败')
      return Promise.reject(new Error(res.message || '操作失败'))
    }
    return res
  },
  error => {
    const status = error.response?.status
    const message = error.response?.data?.message

    if (status === 401) {
      ElMessage.error(message || '请先登录')
      localStorage.removeItem('wms_token')
      sessionStorage.removeItem('wms_token')
      localStorage.removeItem('wms_user')
      sessionStorage.removeItem('wms_user')
      router.push('/login')
    } else if (status === 403) {
      ElMessage.error(message || '无权限访问')
    } else if (status === 400) {
      ElMessage.error(message || '请求参数错误')
    } else if (status === 404) {
      ElMessage.error(message || '请求资源不存在')
    } else if (status === 405) {
      ElMessage.error(message || '请求方法不支持')
    } else if (status === 500) {
      ElMessage.error(message || '服务器内部错误')
    } else if (error.request) {
      ElMessage.error('网络连接失败，请检查后端服务')
    } else {
      ElMessage.error(error.message || '请求失败')
    }

    return Promise.reject(error)
  }
)

export default service
