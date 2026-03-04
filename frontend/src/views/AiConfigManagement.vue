<template>
  <div class="ai-config-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>AI模型配置管理</span>
          <el-button type="primary" @click="showCreateDialog = true">
            <el-icon><Plus /></el-icon>
            新增配置
          </el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="文生图" name="text_to_image">
          <ConfigList 
            :configs="configsByType.text_to_image || []"
            :config-type="'text_to_image'"
            @refresh="loadConfigs"
            @edit="handleEdit"
            @delete="handleDelete"
            @set-default="handleSetDefault"
          />
        </el-tab-pane>
        <el-tab-pane label="图变动画" name="image_to_animation">
          <ConfigList 
            :configs="configsByType.image_to_animation || []"
            :config-type="'image_to_animation'"
            @refresh="loadConfigs"
            @edit="handleEdit"
            @delete="handleDelete"
            @set-default="handleSetDefault"
          />
        </el-tab-pane>
        <el-tab-pane label="文本转语音" name="text_to_speech">
          <ConfigList 
            :configs="configsByType.text_to_speech || []"
            :config-type="'text_to_speech'"
            @refresh="loadConfigs"
            @edit="handleEdit"
            @delete="handleDelete"
            @set-default="handleSetDefault"
          />
        </el-tab-pane>
        <el-tab-pane label="剧本生成" name="script_generation">
          <ConfigList 
            :configs="configsByType.script_generation || []"
            :config-type="'script_generation'"
            @refresh="loadConfigs"
            @edit="handleEdit"
            @delete="handleDelete"
            @set-default="handleSetDefault"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 创建/编辑配置对话框 -->
    <el-dialog 
      v-model="showCreateDialog" 
      :title="editingConfig ? '编辑配置' : '新增配置'"
      width="700px"
    >
      <ConfigForm
        v-if="showCreateDialog"
        :config="editingConfig"
        :config-type="activeTab"
        @submit="handleSubmit"
        @cancel="showCreateDialog = false"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { aiConfigApi, type AiModelConfig } from '../api/aiConfig'
import ConfigList from '../components/AiConfigList.vue'
import ConfigForm from '../components/AiConfigForm.vue'
import { useAuthStore } from '../store/auth'
import { getUserIdFromToken } from '../utils/jwt'

const route = useRoute()
const authStore = useAuthStore()

const activeTab = ref('text_to_image')
const showCreateDialog = ref(false)
const editingConfig = ref<AiModelConfig | null>(null)
const configsByType = reactive<Record<string, AiModelConfig[]>>({})

onMounted(() => {
  loadConfigs()
})

async function loadConfigs() {
  const userId = getUserIdFromToken(authStore.getToken())
  if (!userId) {
    ElMessage.error('用户未登录')
    return
  }
  
  try {
    const configs = await aiConfigApi.getUserConfigs(userId)
    // 按类型分组
    configsByType.text_to_image = configs.filter(c => c.configType === 'text_to_image')
    configsByType.image_to_animation = configs.filter(c => c.configType === 'image_to_animation')
    configsByType.text_to_speech = configs.filter(c => c.configType === 'text_to_speech')
    configsByType.script_generation = configs.filter(c => c.configType === 'script_generation')
  } catch (error) {
    ElMessage.error('加载配置失败')
  }
}

function handleTabChange() {
  // 切换标签时不需要额外操作
}

function handleEdit(config: AiModelConfig) {
  editingConfig.value = config
  showCreateDialog.value = true
}

async function handleDelete(config: AiModelConfig) {
  try {
    await aiConfigApi.deleteConfig(config.id)
    ElMessage.success('删除成功')
    loadConfigs()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

async function handleSetDefault(config: AiModelConfig) {
  try {
    await aiConfigApi.setAsDefault(config.id)
    ElMessage.success('设置默认配置成功')
    loadConfigs()
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

async function handleSubmit(data: any) {
  try {
    if (editingConfig.value) {
      await aiConfigApi.updateConfig(editingConfig.value.id, data)
      ElMessage.success('更新成功')
    } else {
      const userId = getUserIdFromToken(authStore.getToken())
      if (!userId) {
        ElMessage.error('用户未登录')
        return
      }
      await aiConfigApi.createConfig(userId, {
        ...data,
        configType: activeTab.value
      })
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    editingConfig.value = null
    loadConfigs()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}
</script>

<style scoped>
.ai-config-management {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
