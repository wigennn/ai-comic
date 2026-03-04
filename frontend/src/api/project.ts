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

export interface Project {
  id: number
  userId: number
  title: string
  description: string
  coverImageUrl?: string
  status: string
  videoUrl?: string
  createdAt: string
  updatedAt: string
}

export interface Script {
  id: number
  projectId: number
  sceneNumber: number
  textContent: string
  characterName?: string
  emotion?: string
  createdAt: string
  updatedAt: string
}

export interface CreateProjectRequest {
  title: string
  description?: string
}

export interface AddScriptRequest {
  sceneNumber: number
  textContent: string
  characterName?: string
  emotion?: string
}

export interface GenerateScriptRequest {
  userInput: string
  sceneCount?: number
}

export const projectApi = {
  // 创建项目
  createProject(data: CreateProjectRequest): Promise<Project> {
    return api.post('/projects', data).then(res => res.data)
  },
  
  // 获取用户项目列表
  getUserProjects(userId: number): Promise<Project[]> {
    return api.get(`/projects/user/${userId}`).then(res => res.data)
  },
  
  // 获取项目详情
  getProject(projectId: number): Promise<Project> {
    return api.get(`/projects/${projectId}`).then(res => res.data)
  },
  
  // 添加剧本
  addScript(projectId: number, data: AddScriptRequest): Promise<Script> {
    return api.post(`/projects/${projectId}/scripts`, data).then(res => res.data)
  },
  
  // 获取项目剧本列表
  getProjectScripts(projectId: number): Promise<Script[]> {
    return api.get(`/projects/${projectId}/scripts`).then(res => res.data)
  },
  
  // AI生成剧本
  generateScripts(projectId: number, data: GenerateScriptRequest): Promise<Script[]> {
    return api.post(`/projects/${projectId}/generate-scripts`, data).then(res => res.data)
  },
  
  // 开始生成视频
  startVideoGeneration(projectId: number): Promise<string> {
    return api.post(`/projects/${projectId}/generate`).then(res => res.data)
  },
  
  // 删除项目
  deleteProject(projectId: number): Promise<void> {
    return api.delete(`/projects/${projectId}`)
  }
}
