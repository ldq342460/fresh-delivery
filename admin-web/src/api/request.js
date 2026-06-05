import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('adminToken')
  if (token) config.headers.Authorization = 'Bearer ' + token
  return config
})

request.interceptors.response.use(
  res => {
    const body = res.data
    // 业务层非200，显示错误但不弹页面级报错（由调用方决定是否提示）
    if (body && body.code !== undefined && body.code !== 200) {
      const msg = body.message || '操作失败'
      ElMessage.error(msg)
      return Promise.reject(new Error(msg))
    }
    return body
  },
  err => {
    const status = err.response?.status
    const body = err.response?.data
    const msg = body?.message || body?.error || err.message || '网络请求失败'
    if (status === 401) {
      localStorage.removeItem('adminToken')
      router.push('/login')
      ElMessage.warning('登录已过期，请重新登录')
    } else if (status === 403) {
      ElMessage.error('无权限访问')
    } else if (status === 404) {
      // 404 静默处理，不弹全局错误，由调用方处理
    } else {
      ElMessage.error(msg)
    }
    return Promise.reject(err)
  }
)

export default request
