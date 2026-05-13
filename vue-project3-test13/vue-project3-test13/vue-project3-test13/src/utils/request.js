import axios from 'axios'
import { API_BASE_URL } from '@/config'

// 创建 axios 实例
const request = axios.create({
  baseURL: 'http://106.12.190.147:8021/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    console.log('请求地址:', config.baseURL + config.url)
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

export default request