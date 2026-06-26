import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type InternalAxiosRequestConfig,
  type AxiosResponse,
  type AxiosError,
} from 'axios'
import { showFailToast, showToast } from 'vant'

/**
 * 后端统一响应格式（对应后端 R.java）。
 *
 * 修仙社团 · 道韵回响 —— 所有接口均以此结构包裹。
 */
export interface R<T = unknown> {
  /** 状态码：200 成功 / 401 未登录 / 403 未实名 / 500 系统异常 */
  code: number
  /** 提示消息 */
  message: string
  /** 响应数据 */
  data: T
}

/**
 * 请求配置中可额外传入的“静默”选项。
 */
export interface RequestExtendConfig {
  /** 是否跳过错误提示（静默处理） */
  silent?: boolean
  /** 是否跳过 401 自动跳转 */
  skipAuthRedirect?: boolean
}

// ==================== Axios 实例创建 ====================

/**
 * 修仙社团 · 飞剑传书（HTTP 客户端）。
 *
 * 基于 Axios 封装，统一处理：
 * - Token 自动携带（仙门令牌）
 * - 响应统一解包（道韵回响 → 直接拿 data）
 * - 401/403 自动跳转（护山大阵拦截）
 * - 异常友好提示（心魔劫预警）
 */
const request: AxiosInstance = axios.create({
  // 后端地址（开发环境通过 Vite proxy 转发 /api → localhost:8080）
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',

  // 超时 15 秒（修仙之人，须有耐心）
  timeout: 15_000,

  // 跨域请求携带 cookie
  withCredentials: true,

  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
  },
})

// ==================== 请求拦截器：灵脉注入 ====================

request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // ---- 从 localStorage 读取 token（也可从 Pinia store 读取） ----
    const token = localStorage.getItem('token') ?? ''

    if (token) {
      // 仙门令牌：Header 中携带 Authorization
      config.headers.Authorization = `Bearer ${token}`
    }

    return config
  },

  (error: AxiosError) => {
    // 请求构造失败（如 URL 格式错误），直接抛出
    showFailToast('飞剑失联：请求构造失败')
    return Promise.reject(error)
  },
)

// ==================== 响应拦截器：道韵解封 ====================

request.interceptors.response.use(
  (response: AxiosResponse<R>) => {
    // 从 AxiosResponse 中取出我们关心的数据
    const { data: res, config } = response

    // 获取请求时传入的扩展配置
    const extConfig = (config as InternalAxiosRequestConfig & RequestExtendConfig)
    const silent = extConfig?.silent ?? false

    // ==========================================
    //  情形一：code 为 200 → 仙途坦荡
    // ==========================================
    if (res.code === 200 || res.code === undefined) {
      // 直接返回 data 层 —— 调用方无需 .data.data
      return res.data ?? res
    }

    // ==========================================
    //  情形二：code 为 401 → 未入仙门（未登录）
    // ==========================================
    if (res.code === 401) {
      // 清除本地令牌（两个 key 都要清理，保持一致）
      localStorage.removeItem('token')
      localStorage.removeItem('xian_token')

      if (!silent) {
        showFailToast(res.message || '令牌已碎，请重新入仙门')
      }

      // 跳转登录页（避免在登录页重复跳转）
      if (!extConfig?.skipAuthRedirect && !window.location.pathname.includes('/login')) {
        // 使用 replace 避免回退到当前页
        window.location.replace('/login')
      }

      return Promise.reject(new Error(res.message || '未登录'))
    }

    // ==========================================
    //  情形三：code 为 403 → 未结道缘（未实名）
    // ==========================================
    if (res.code === 403) {
      if (!silent) {
        showFailToast(res.message || '未结道缘，请先绑定学号')
      }

      // 跳转实名绑定页（避免重复跳转）
      if (!window.location.pathname.includes('/bind')) {
        window.location.replace('/bind')
      }

      return Promise.reject(new Error(res.message || '未实名绑定'))
    }

    // ==========================================
    //  情形四：其他业务错误码
    // ==========================================
    showFailToast(res.message || `道法波动：未知错误 [${res.code}]`)

    return Promise.reject(new Error(res.message || `请求失败，状态码 ${res.code}`))
  },

  // ==================== 网络层错误（HTTP 状态码异常 / 超时） ====================
  (error: AxiosError) => {
    let message = '天道反噬：网络异常，请稍后再试'

    if (error.code === 'ECONNABORTED') {
      message = '灵气运转超时，请重试'
    } else if (error.response) {
      const status = error.response.status
      switch (status) {
        case 400:
          message = '灵根残缺：请求参数有误'
          break
        case 404:
          message = '此处无道韵：接口不存在'
          break
        case 500:
          message = '天道反噬：服务器内部异常'
          break
        case 502:
          message = '灵气紊乱：网关错误'
          break
        case 503:
          message = '山门关闭：服务不可用'
          break
        default:
          message = `天道异常 [${status}]，请稍后再试`
      }
    } else if (error.message?.includes('Network Error')) {
      message = '灵气断绝：网络不可达'
    }

    showFailToast(message)
    return Promise.reject(error)
  },
)

export default request
