<template>
  <div class="project-detail">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ store.currentProject?.title || '项目详情' }}</span>
          <div>
            <el-button @click="$router.push('/projects')">返回列表</el-button>
            <el-button
              v-if="store.currentProject?.status === 'DRAFT'"
              type="primary"
              @click="handleGenerate"
              :loading="store.loading"
            >
              开始生成视频
            </el-button>
          </div>
        </div>
      </template>
      
      <el-loading v-if="store.loading && !store.currentProject" />
      
      <div v-else-if="store.currentProject">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目状态">
            <el-tag :type="getStatusType(store.currentProject.status)">
              {{ getStatusText(store.currentProject.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(store.currentProject.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ store.currentProject.description || '暂无描述' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider />
        
        <div class="section">
          <h3>剧本管理</h3>
          <div style="margin-bottom: 10px">
            <el-button type="primary" @click="showAddScriptDialog = true">
              添加场景
            </el-button>
            <el-button type="success" @click="showGenerateScriptDialog = true">
              <el-icon><MagicStick /></el-icon>
              AI生成剧本
            </el-button>
          </div>
          
          <el-table :data="store.scripts" style="margin-top: 20px">
            <el-table-column prop="sceneNumber" label="场景编号" width="100" />
            <el-table-column prop="textContent" label="文本内容" />
            <el-table-column prop="characterName" label="角色" width="120" />
            <el-table-column prop="emotion" label="情绪" width="100" />
          </el-table>
        </div>
        
        <el-divider />
        
        <div class="section" v-if="store.currentProject.videoUrl">
          <h3>生成的视频</h3>
          <video
            :src="store.currentProject.videoUrl"
            controls
            style="max-width: 100%"
          />
        </div>
      </div>
    </el-card>
    
    <!-- AI生成剧本对话框 -->
    <el-dialog v-model="showGenerateScriptDialog" title="AI生成剧本" width="700px">
      <el-form
        ref="generateScriptFormRef"
        :model="generateScriptForm"
        :rules="generateScriptRules"
        label-width="100px"
      >
        <el-form-item label="输入描述" prop="userInput">
          <el-input
            v-model="generateScriptForm.userInput"
            type="textarea"
            :rows="6"
            placeholder="请输入你想要的故事描述，例如：一个关于魔法学校的故事，主角是一个年轻的魔法师..."
          />
        </el-form-item>
        <el-form-item label="场景数量">
          <el-input-number
            v-model="generateScriptForm.sceneCount"
            :min="1"
            :max="20"
            style="width: 100%"
          />
          <div style="color: #909399; font-size: 12px; margin-top: 5px">
            建议3-10个场景，默认5个
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showGenerateScriptDialog = false">取消</el-button>
        <el-button type="primary" @click="handleGenerateScripts" :loading="store.loading">
          <el-icon><MagicStick /></el-icon>
          开始生成
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 添加剧本对话框 -->
    <el-dialog v-model="showAddScriptDialog" title="添加场景" width="600px">
      <el-form
        ref="scriptFormRef"
        :model="scriptForm"
        :rules="scriptRules"
        label-width="100px"
      >
        <el-form-item label="场景编号" prop="sceneNumber">
          <el-input-number
            v-model="scriptForm.sceneNumber"
            :min="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="文本内容" prop="textContent">
          <el-input
            v-model="scriptForm.textContent"
            type="textarea"
            :rows="4"
            placeholder="请输入场景文本内容"
          />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="scriptForm.characterName" placeholder="可选" />
        </el-form-item>
        <el-form-item label="情绪">
          <el-input v-model="scriptForm.emotion" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddScriptDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddScript" :loading="store.loading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useProjectStore } from '../store/project'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const store = useProjectStore()

const showAddScriptDialog = ref(false)
const showGenerateScriptDialog = ref(false)
const scriptFormRef = ref<FormInstance>()
const generateScriptFormRef = ref<FormInstance>()

const scriptForm = reactive({
  sceneNumber: 1,
  textContent: '',
  characterName: '',
  emotion: ''
})

const generateScriptForm = reactive({
  userInput: '',
  sceneCount: 5
})

const scriptRules: FormRules = {
  sceneNumber: [
    { required: true, message: '请输入场景编号', trigger: 'blur' }
  ],
  textContent: [
    { required: true, message: '请输入文本内容', trigger: 'blur' }
  ]
}

const generateScriptRules: FormRules = {
  userInput: [
    { required: true, message: '请输入故事描述', trigger: 'blur' },
    { min: 10, message: '描述至少需要10个字符', trigger: 'blur' }
  ]
}

onMounted(async () => {
  const projectId = Number(route.params.id)
  await store.fetchProject(projectId)
  await store.fetchScripts(projectId)
})

async function handleAddScript() {
  if (!scriptFormRef.value) return
  
  await scriptFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const projectId = Number(route.params.id)
        await store.addScript(
          projectId,
          scriptForm.sceneNumber,
          scriptForm.textContent,
          scriptForm.characterName,
          scriptForm.emotion
        )
        ElMessage.success('场景添加成功')
        showAddScriptDialog.value = false
        scriptForm.sceneNumber = 1
        scriptForm.textContent = ''
        scriptForm.characterName = ''
        scriptForm.emotion = ''
      } catch (error) {
        ElMessage.error('场景添加失败')
      }
    }
  })
}

async function handleGenerateScripts() {
  if (!generateScriptFormRef.value) return
  
  await generateScriptFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const projectId = Number(route.params.id)
        const scripts = await store.generateScripts(
          projectId,
          generateScriptForm.userInput,
          generateScriptForm.sceneCount
        )
        ElMessage.success(`成功生成${scripts.length}个场景`)
        showGenerateScriptDialog.value = false
        generateScriptForm.userInput = ''
        generateScriptForm.sceneCount = 5
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || '剧本生成失败，请稍后重试')
      }
    }
  })
}

async function handleGenerate() {
  try {
    const projectId = Number(route.params.id)
    await store.startVideoGeneration(projectId)
    ElMessage.success('视频生成任务已启动，请稍候')
  } catch (error) {
    ElMessage.error('启动视频生成失败')
  }
}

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

function formatDate(dateString: string) {
  return new Date(dateString).toLocaleString('zh-CN')
}
</script>

<style scoped>
.project-detail {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section {
  margin-top: 20px;
}

.section h3 {
  margin-bottom: 15px;
}
</style>
