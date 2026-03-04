<template>
  <div class="project-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的项目</span>
          <el-button type="primary" @click="$router.push('/create')">
            创建新项目
          </el-button>
        </div>
      </template>
      
      <el-loading v-if="store.loading" />
      
      <el-empty v-else-if="store.projects.length === 0" description="暂无项目">
        <el-button type="primary" @click="$router.push('/create')">
          创建第一个项目
        </el-button>
      </el-empty>
      
      <el-row v-else :gutter="20">
        <el-col
          v-for="project in store.projects"
          :key="project.id"
          :span="6"
          style="margin-bottom: 20px"
        >
          <el-card
            shadow="hover"
            @click="$router.push(`/projects/${project.id}`)"
            style="cursor: pointer"
          >
            <div class="project-card">
              <div class="project-cover">
                <img
                  v-if="project.coverImageUrl"
                  :src="project.coverImageUrl"
                  alt="封面"
                />
                <el-icon v-else size="60"><Picture /></el-icon>
              </div>
              <h3>{{ project.title }}</h3>
              <p class="description">{{ project.description || '暂无描述' }}</p>
              <el-tag :type="getStatusType(project.status)">
                {{ getStatusText(project.status) }}
              </el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useProjectStore } from '../store/project'
import { Picture } from '@element-plus/icons-vue'

const store = useProjectStore()

onMounted(() => {
  store.fetchProjects()
})

function getStatusType(status: string) {
  const map: Record<string, string> = {
    DRAFT: 'info',
    PROCESSING: 'warning',
    COMPLETED: 'success',
    FAILED: 'danger'
  }
  return map[status] || 'info'
}

function getStatusText(status: string) {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    PROCESSING: '处理中',
    COMPLETED: '已完成',
    FAILED: '失败'
  }
  return map[status] || status
}
</script>

<style scoped>
.project-list {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.project-card {
  text-align: center;
}

.project-cover {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  margin-bottom: 10px;
  border-radius: 4px;
}

.project-cover img {
  max-width: 100%;
  max-height: 100%;
  object-fit: cover;
}

.project-card h3 {
  margin: 10px 0;
  font-size: 16px;
}

.description {
  color: #909399;
  font-size: 12px;
  margin: 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
