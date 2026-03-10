import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const res = response.data

    // 如果响应直接是数组（没有 code 字段），直接返回
    if (Array.isArray(res)) {
      return { code: 200, data: res, message: 'Success' }
    }

    // 如果响应有 code 字段，按标准格式处理
    if (res.code !== undefined) {
      if (res.code !== 200) {
        ElMessage.error(res.message || 'Error')
        if (res.code === 401) {
          localStorage.removeItem('token')
          router.push('/login')
        }
        return Promise.reject(new Error(res.message || 'Error'))
      }
      return res
    }

    // 其他情况，包装为标准格式
    return { code: 200, data: res, message: 'Success' }
  },
  (error) => {
    console.error('API Error:', error)
    const message = error.response?.data?.message || error.message || 'Network error'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
