<template>
  <el-container>
    <el-header>
      <div class="header-content">
        <h1>AI漫剧平台</h1>
        <el-menu
          mode="horizontal"
          :default-active="activeIndex"
          router
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/projects">我的项目</el-menu-item>
          <el-menu-item index="/create">创建项目</el-menu-item>
          <el-menu-item index="/ai-configs">AI配置</el-menu-item>
          <el-menu-item v-if="authStore.isAuthenticated" @click="handleLogout">
            退出登录
          </el-menu-item>
          <el-menu-item v-else index="/login">登录</el-menu-item>
        </el-menu>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from './store/auth'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeIndex = computed(() => route.path)

function handleLogout() {
  authStore.clearAuth()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
}

.header-content h1 {
  margin: 0;
  font-size: 24px;
  color: #409eff;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
}

.el-main {
  padding: 20px;
  min-height: calc(100vh - 60px);
}
</style>
