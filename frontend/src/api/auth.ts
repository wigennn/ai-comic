import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

// 响应拦截器：处理错误
api.interceptors.response.use(
  (response) => response,
  (error) => {
    return Promise.reject(error)
  }
)

export interface SendCodeRequest {
  email: string
}

export interface LoginRequest {
  email: string
  code: string
}

export interface LoginResponse {
  token: string
  email: string
}

export const authApi = {
  // 发送验证码
  sendCode(email: string): Promise<string> {
    return api.post('/auth/send-code', { email }).then(res => res.data)
  },
  
  // 登录
  login(email: string, code: string): Promise<LoginResponse> {
    return api.post('/auth/login', { email, code }).then(res => res.data)
  }
}
