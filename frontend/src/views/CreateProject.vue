<template>
  <div class="create-project">
    <el-card>
      <template #header>
        <span>创建新项目</span>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px"
      >
        <el-form-item label="项目标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入项目标题" />
        </el-form-item>
        
        <el-form-item label="项目描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入项目描述（可选）"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="store.loading">
            创建项目
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useProjectStore } from '../store/project'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

const router = useRouter()
const store = useProjectStore()
const formRef = ref<FormInstance>()

const form = reactive({
  title: '',
  description: ''
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入项目标题', trigger: 'blur' }
  ]
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const project = await store.createProject(form.title, form.description)
        ElMessage.success('项目创建成功')
        router.push(`/projects/${project.id}`)
      } catch (error) {
        ElMessage.error('项目创建失败')
      }
    }
  })
}
</script>

<style scoped>
.create-project {
  max-width: 800px;
  margin: 0 auto;
}
</style>
