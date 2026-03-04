import { defineStore } from 'pinia'
import { ref } from 'vue'
import { projectApi, type Project, type Script } from '../api/project'
import { useAuthStore } from './auth'
import { getUserIdFromToken } from '../utils/jwt'

export const useProjectStore = defineStore('project', () => {
  const projects = ref<Project[]>([])
  const currentProject = ref<Project | null>(null)
  const scripts = ref<Script[]>([])
  const loading = ref(false)
  
  // 获取用户项目列表
  async function fetchProjects() {
    const authStore = useAuthStore()
    const userId = getUserIdFromToken(authStore.getToken())
    if (!userId) {
      throw new Error('用户未登录')
    }
    
    loading.value = true
    try {
      projects.value = await projectApi.getUserProjects(userId)
    } finally {
      loading.value = false
    }
  }
  
  // 获取项目详情
  async function fetchProject(projectId: number) {
    loading.value = true
    try {
      currentProject.value = await projectApi.getProject(projectId)
    } finally {
      loading.value = false
    }
  }
  
  // 获取项目剧本
  async function fetchScripts(projectId: number) {
    loading.value = true
    try {
      scripts.value = await projectApi.getProjectScripts(projectId)
    } finally {
      loading.value = false
    }
  }
  
  // 创建项目
  async function createProject(title: string, description?: string) {
    loading.value = true
    try {
      const project = await projectApi.createProject({ title, description })
      projects.value.unshift(project)
      return project
    } finally {
      loading.value = false
    }
  }
  
  // 添加剧本
  async function addScript(projectId: number, sceneNumber: number, 
                         textContent: string, characterName?: string, emotion?: string) {
    loading.value = true
    try {
      const script = await projectApi.addScript(projectId, {
        sceneNumber,
        textContent,
        characterName,
        emotion
      })
      scripts.value.push(script)
      return script
    } finally {
      loading.value = false
    }
  }
  
  // AI生成剧本
  async function generateScripts(projectId: number, userInput: string, sceneCount?: number) {
    loading.value = true
    try {
      const generatedScripts = await projectApi.generateScripts(projectId, {
        userInput,
        sceneCount
      })
      // 刷新剧本列表
      await fetchScripts(projectId)
      return generatedScripts
    } finally {
      loading.value = false
    }
  }
  
  // 开始生成视频
  async function startVideoGeneration(projectId: number) {
    loading.value = true
    try {
      await projectApi.startVideoGeneration(projectId)
      await fetchProject(projectId)
    } finally {
      loading.value = false
    }
  }
  
  return {
    projects,
    currentProject,
    scripts,
    loading,
    fetchProjects,
    fetchProject,
    fetchScripts,
    createProject,
    addScript,
    generateScripts,
    startVideoGeneration
  }
})
