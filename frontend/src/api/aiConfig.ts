import axios from 'axios'
import { useAuthStore } from '../store/auth'

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器：添加 token
api.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    const token = authStore.getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器：处理 401 未授权
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const authStore = useAuthStore()
      authStore.clearAuth()
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export interface AiModelConfig {
  id: number
  userId: number
  configType: string
  provider: string
  apiKey?: string
  baseUrl?: string
  modelName?: string
  configParams?: Record<string, any>
  enabled: boolean
  isDefault: boolean
  createdAt: string
  updatedAt: string
}

export interface CreateAiModelConfigRequest {
  configType: string
  provider: string
  apiKey?: string
  baseUrl?: string
  modelName?: string
  configParams?: Record<string, any>
  enabled?: boolean
  isDefault?: boolean
}

export interface UpdateAiModelConfigRequest {
  provider?: string
  apiKey?: string
  baseUrl?: string
  modelName?: string
  configParams?: Record<string, any>
  enabled?: boolean
  isDefault?: boolean
}

export const aiConfigApi = {
  // 获取用户的所有配置
  getUserConfigs(userId: number): Promise<AiModelConfig[]> {
    return api.get(`/ai-configs/user/${userId}`).then(res => res.data)
  },
  
  // 获取用户指定类型的配置
  getConfigsByType(userId: number, configType: string): Promise<AiModelConfig[]> {
    return api.get(`/ai-configs/user/${userId}/type/${configType}`).then(res => res.data)
  },
  
  // 获取用户指定类型的默认配置
  getDefaultConfig(userId: number, configType: string): Promise<AiModelConfig> {
    return api.get(`/ai-configs/user/${userId}/type/${configType}/default`).then(res => res.data)
  },
  
  // 创建配置
  createConfig(userId: number, data: CreateAiModelConfigRequest): Promise<AiModelConfig> {
    return api.post(`/ai-configs/user/${userId}`, data).then(res => res.data)
  },
  
  // 更新配置
  updateConfig(configId: number, data: UpdateAiModelConfigRequest): Promise<AiModelConfig> {
    return api.put(`/ai-configs/${configId}`, data).then(res => res.data)
  },
  
  // 删除配置
  deleteConfig(configId: number): Promise<void> {
    return api.delete(`/ai-configs/${configId}`)
  },
  
  // 设置为默认配置
  setAsDefault(configId: number): Promise<AiModelConfig> {
    return api.put(`/ai-configs/${configId}/set-default`).then(res => res.data)
  }
}
