<template>
  <el-form
    ref="formRef"
    :model="form"
    :rules="rules"
    label-width="120px"
  >
    <el-form-item label="提供商" prop="provider">
      <el-select v-model="form.provider" placeholder="选择提供商" style="width: 100%">
        <el-option label="OpenAI" value="openai" />
        <el-option label="Leonardo AI" value="leonardo" />
        <el-option label="自定义" value="custom" />
      </el-select>
    </el-form-item>
    
    <el-form-item label="API密钥" prop="apiKey">
      <el-input
        v-model="form.apiKey"
        type="password"
        placeholder="请输入API密钥"
        show-password
      />
    </el-form-item>
    
    <el-form-item label="API地址" prop="baseUrl">
      <el-input
        v-model="form.baseUrl"
        placeholder="请输入API基础URL，如：https://api.openai.com/v1"
      />
    </el-form-item>
    
    <el-form-item label="模型名称" prop="modelName">
      <el-input
        v-model="form.modelName"
        :placeholder="getModelPlaceholder()"
      />
    </el-form-item>
    
    <!-- 根据配置类型显示不同的参数 -->
    <template v-if="configType === 'text_to_image'">
      <el-form-item label="图片尺寸">
        <el-select v-model="form.configParams.size" placeholder="选择尺寸" style="width: 100%">
          <el-option label="1024x1024" value="1024x1024" />
          <el-option label="1024x1792" value="1024x1792" />
          <el-option label="1792x1024" value="1792x1024" />
        </el-select>
      </el-form-item>
      <el-form-item label="图片质量">
        <el-select v-model="form.configParams.quality" placeholder="选择质量" style="width: 100%">
          <el-option label="standard" value="standard" />
          <el-option label="hd" value="hd" />
        </el-select>
      </el-form-item>
    </template>
    
    <template v-if="configType === 'script_generation'">
      <el-form-item label="Temperature">
        <el-slider
          v-model="form.configParams.temperature"
          :min="0"
          :max="2"
          :step="0.1"
          show-input
        />
      </el-form-item>
      <el-form-item label="Max Tokens">
        <el-input-number
          v-model="form.configParams.maxTokens"
          :min="100"
          :max="4000"
          style="width: 100%"
        />
      </el-form-item>
    </template>
    
    <template v-if="configType === 'text_to_speech'">
      <el-form-item label="音色">
        <el-select v-model="form.configParams.voice" placeholder="选择音色" style="width: 100%">
          <el-option label="alloy" value="alloy" />
          <el-option label="echo" value="echo" />
          <el-option label="fable" value="fable" />
          <el-option label="onyx" value="onyx" />
          <el-option label="nova" value="nova" />
          <el-option label="shimmer" value="shimmer" />
        </el-select>
      </el-form-item>
      <el-form-item label="语言">
        <el-select v-model="form.configParams.language" placeholder="选择语言" style="width: 100%">
          <el-option label="中文 (zh-CN)" value="zh-CN" />
          <el-option label="英文 (en-US)" value="en-US" />
        </el-select>
      </el-form-item>
    </template>
    
    <el-form-item label="启用状态">
      <el-switch v-model="form.enabled" />
    </el-form-item>
    
    <el-form-item label="设为默认">
      <el-switch v-model="form.isDefault" />
    </el-form-item>
    
    <el-form-item>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
      <el-button @click="$emit('cancel')">取消</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import type { AiModelConfig } from '../api/aiConfig'

const props = defineProps<{
  config?: AiModelConfig | null
  configType: string
}>()

const emit = defineEmits<{
  submit: [data: any]
  cancel: []
}>()

const formRef = ref<FormInstance>()

const form = reactive({
  provider: 'openai',
  apiKey: '',
  baseUrl: '',
  modelName: '',
  configParams: {} as Record<string, any>,
  enabled: true,
  isDefault: false
})

const rules: FormRules = {
  provider: [
    { required: true, message: '请选择提供商', trigger: 'change' }
  ],
  apiKey: [
    { required: true, message: '请输入API密钥', trigger: 'blur' }
  ],
  baseUrl: [
    { required: true, message: '请输入API地址', trigger: 'blur' }
  ],
  modelName: [
    { required: true, message: '请输入模型名称', trigger: 'blur' }
  ]
}

// 监听props变化，填充表单
watch(() => props.config, (config) => {
  if (config) {
    form.provider = config.provider
    form.apiKey = config.apiKey || ''
    form.baseUrl = config.baseUrl || ''
    form.modelName = config.modelName || ''
    form.configParams = config.configParams || {}
    form.enabled = config.enabled
    form.isDefault = config.isDefault
  } else {
    // 重置表单
    form.provider = 'openai'
    form.apiKey = ''
    form.baseUrl = ''
    form.modelName = ''
    form.configParams = {}
    form.enabled = true
    form.isDefault = false
  }
}, { immediate: true })

function getModelPlaceholder() {
  const placeholders: Record<string, string> = {
    text_to_image: '如：dall-e-3',
    image_to_animation: '如：leonardo',
    text_to_speech: '如：tts-1',
    script_generation: '如：gpt-4'
  }
  return placeholders[props.configType] || '请输入模型名称'
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate((valid) => {
    if (valid) {
      emit('submit', { ...form })
    }
  })
}
</script>

<style scoped>
</style>
