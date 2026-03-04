<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>AI漫剧平台</h2>
          <p>邮箱验证码登录</p>
        </div>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @submit.prevent="handleLogin"
      >
        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="form.email"
            placeholder="请输入邮箱地址"
            :disabled="step === 2"
          />
        </el-form-item>
        
        <el-form-item v-if="step === 1" label="验证码">
          <div class="code-input-group">
            <el-button
              type="primary"
              :loading="sending"
              :disabled="countdown > 0"
              @click="sendCode"
            >
              {{ countdown > 0 ? `${countdown}秒后重试` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item v-if="step === 2" label="验证码" prop="code">
          <el-input
            v-model="form.code"
            placeholder="请输入6位验证码"
            maxlength="6"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            v-if="step === 1"
            type="primary"
            :loading="sending"
            @click="sendCode"
            style="width: 100%"
          >
            发送验证码
          </el-button>
          <el-button
            v-else
            type="primary"
            :loading="logging"
            @click="handleLogin"
            style="width: 100%"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import { useAuthStore } from '../store/auth'
import { authApi } from '../api/auth'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref<FormInstance>()
const step = ref(1) // 1: 输入邮箱, 2: 输入验证码
const sending = ref(false)
const logging = ref(false)
const countdown = ref(0)

const form = reactive({
  email: '',
  code: ''
})

const rules: FormRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码必须是6位数字', trigger: 'blur' }
  ]
}

const sendCode = async () => {
  if (!formRef.value) return
  
  await formRef.value.validateField('email', async (valid) => {
    if (!valid) return
    
    sending.value = true
    try {
      await authApi.sendCode(form.email)
      ElMessage.success('验证码已发送，请查收邮件')
      step.value = 2
      startCountdown()
    } catch (error: any) {
      ElMessage.error(error.response?.data || '发送验证码失败，请稍后重试')
    } finally {
      sending.value = false
    }
  })
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    logging.value = true
    try {
      const response = await authApi.login(form.email, form.code)
      authStore.setAuth(response)
      ElMessage.success('登录成功')
      router.push('/projects')
    } catch (error: any) {
      ElMessage.error(error.response?.data || '登录失败，请检查验证码')
    } finally {
      logging.value = false
    }
  })
}

const startCountdown = () => {
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0 0 10px 0;
  color: #333;
}

.card-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.code-input-group {
  width: 100%;
}
</style>
