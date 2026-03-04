<template>
  <div class="home">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>欢迎使用AI漫剧平台</span>
        </div>
      </template>
      <div class="intro">
        <h2>功能特性</h2>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover">
              <h3>文生图</h3>
              <p>基于剧本内容生成漫画风格图片</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <h3>图变动画</h3>
              <p>将静态图片转换为动画</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <h3>视频拼接</h3>
              <p>将多个动画片段拼接成完整视频</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <h3>配音</h3>
              <p>为剧本生成语音</p>
            </el-card>
          </el-col>
        </el-row>
        <div class="actions">
          <el-button type="primary" size="large" @click="$router.push('/create')">
            创建新项目
          </el-button>
          <el-button size="large" @click="$router.push('/projects')">
            查看我的项目
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.intro {
  text-align: center;
}

.intro h2 {
  margin-bottom: 30px;
}

.actions {
  margin-top: 40px;
}

.actions .el-button {
  margin: 0 10px;
}
</style>
