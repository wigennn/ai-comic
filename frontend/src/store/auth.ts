import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, LoginResponse } from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const email = ref<string | null>(localStorage.getItem('email'))
  
  const isAuthenticated = computed(() => !!token.value)
  
  function setAuth(loginResponse: LoginResponse) {
    token.value = loginResponse.token
    email.value = loginResponse.email
    localStorage.setItem('token', loginResponse.token)
    localStorage.setItem('email', loginResponse.email)
  }
  
  function clearAuth() {
    token.value = null
    email.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('email')
  }
  
  function getToken(): string | null {
    return token.value
  }
  
  return {
    token,
    email,
    isAuthenticated,
    setAuth,
    clearAuth,
    getToken
  }
})
