<template>
  <div class="config-list">
    <el-empty v-if="configs.length === 0" description="暂无配置" />
    
    <el-table v-else :data="configs" style="width: 100%">
      <el-table-column prop="provider" label="提供商" width="120" />
      <el-table-column prop="modelName" label="模型名称" width="150" />
      <el-table-column prop="baseUrl" label="API地址" show-overflow-tooltip />
      <el-table-column prop="apiKey" label="API密钥" width="150">
        <template #default="{ row }">
          <span>{{ row.apiKey || '未设置' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="enabled" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">
            {{ row.enabled ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isDefault" label="默认" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.isDefault" type="warning">默认</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$emit('edit', row)">
            编辑
          </el-button>
          <el-button 
            v-if="!row.isDefault" 
            link 
            type="warning" 
            @click="$emit('set-default', row)"
          >
            设默认
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { ElMessageBox } from 'element-plus'
import type { AiModelConfig } from '../api/aiConfig'

defineProps<{
  configs: AiModelConfig[]
  configType: string
}>()

const emit = defineEmits<{
  refresh: []
  edit: [config: AiModelConfig]
  delete: [config: AiModelConfig]
  'set-default': [config: AiModelConfig]
}>()

async function handleDelete(config: AiModelConfig) {
  try {
    await ElMessageBox.confirm('确定要删除此配置吗？', '提示', {
      type: 'warning'
    })
    emit('delete', config)
  } catch {
    // 用户取消
  }
}
</script>

<style scoped>
.config-list {
  margin-top: 20px;
}
</style>
