/**
 * 教务系统 — 全局 Axios 请求工具
 *
 * 功能：
 * - 统一 baseURL 配置
 * - 请求拦截：自动注入 token
 * - 响应拦截：统一错误处理、toast 提示
 * - 支持泛型返回
 */

import axios, { type AxiosInstance, type AxiosResponse } from 'axios'

// ── 响应格式（与后端约定） ──────────────────────────────────────
export interface ApiResponse<T = any> {
  code: number
  data?: T
  message?: string
}

// ── 创建实例 ────────────────────────────────────────────────────
const api: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// ── 请求拦截器 — token 注入 ────────────────────────────────────
api.interceptors.request.use(
  (config) => {
    // 从 localStorage 读取 token（预留鉴权扩展）
    const token = localStorage.getItem('auth_token')
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

// ── 响应拦截器 — 统一解包 & 错误处理 ──────────────────────────
api.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const { data } = response
    // 后端返回非 200 的业务码
    if (data.code && data.code !== 200) {
      const msg = data.message || '请求失败'
      // 静默错误，由调用方自行 toast
      return Promise.reject(new Error(msg))
    }
    return response
  },
  (error) => {
    // HTTP 错误（4xx / 5xx / 网络异常）
    let message = '网络异常，请稍后重试'
    if (error.response) {
      const { status, data } = error.response
      if (data?.message) {
        message = data.message
      } else if (status === 401) {
        message = '未授权，请重新登录'
      } else if (status === 403) {
        message = '无权限访问'
      } else if (status === 404) {
        message = '请求的资源不存在'
      } else if (status >= 500) {
        message = '服务器内部错误'
      }
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时'
    }
    return Promise.reject(new Error(message))
  },
)

export default api
