# AI漫剧平台架构设计

## 系统架构

### 整体架构
```
前端 (Vue 3)
    ↓ HTTP/REST
后端 (Spring Boot)
    ↓
业务服务层
    ├── 项目管理服务
    ├── 文生图服务
    ├── 图变动画服务
    ├── 配音服务
    └── 视频合成服务
    ↓
数据访问层 (JPA)
    ↓
数据库 (MySQL)
```

## 核心流程

### 1. 项目创建流程
```
用户创建项目 → 添加剧本场景 → 保存到数据库
```

### 2. 视频生成流程
```
1. 文生图 (Text-to-Image)
   - 读取剧本内容
   - 构建图片生成提示词
   - 调用AI服务生成图片
   - 保存图片URL到数据库

2. 图变动画 (Image-to-Animation)
   - 读取生成的图片
   - 调用动画生成服务
   - 保存动画URL到数据库

3. 文本转语音 (Text-to-Speech)
   - 读取剧本文本
   - 调用TTS服务生成音频
   - 保存音频URL到数据库

4. 视频合成 (Video Composition)
   - 收集所有动画片段和音频
   - 使用FFmpeg合成视频
   - 保存最终视频URL
```

## 技术选型

### 后端
- **Spring Boot 3.x**: 主框架
- **LangChain4j**: AI服务集成框架
- **MySQL**: 数据存储
- **Redis**: 缓存和任务队列
- **FFmpeg**: 视频处理
- **OkHttp**: HTTP客户端

### 前端
- **Vue 3**: 前端框架
- **TypeScript**: 类型安全
- **Vite**: 构建工具
- **Element Plus**: UI组件库
- **Pinia**: 状态管理
- **Axios**: HTTP客户端

## AI服务集成

### 文生图服务
- **OpenAI DALL-E 3**: 主要服务
- 支持自定义风格和提示词增强
- 异步处理，支持并发

### 图变动画服务
- **Leonardo AI**: 主要服务
- 支持多种动画效果
- 轮询机制等待生成完成

### 文本转语音服务
- **OpenAI TTS**: 主要服务
- 支持多种音色和语言
- 生成MP3格式音频

### 视频合成服务
- **FFmpeg**: 本地处理
- 支持视频和音频同步
- 自动处理时长匹配

## 数据库设计

### 核心表
- `users`: 用户信息
- `projects`: 项目信息
- `scripts`: 剧本内容
- `images`: 生成的图片
- `animations`: 生成的动画
- `voice_overs`: 生成的配音
- `videos`: 最终视频
- `tasks`: 任务跟踪

## API设计

### RESTful API
- `POST /api/projects`: 创建项目
- `GET /api/projects/user/{userId}`: 获取用户项目列表
- `GET /api/projects/{projectId}`: 获取项目详情
- `POST /api/projects/{projectId}/scripts`: 添加剧本
- `GET /api/projects/{projectId}/scripts`: 获取剧本列表
- `POST /api/projects/{projectId}/generate`: 开始生成视频

## 部署建议

### 开发环境
- 本地MySQL和Redis
- 本地FFmpeg安装
- API密钥配置在application.yml

### 生产环境
- Docker容器化部署
- 使用对象存储（OSS/S3）存储文件
- 使用消息队列处理异步任务
- 配置CDN加速文件访问

## 扩展建议

1. **用户认证**: 集成JWT或OAuth2
2. **文件存储**: 集成云存储服务
3. **任务队列**: 使用RabbitMQ或Kafka
4. **监控**: 集成Prometheus和Grafana
5. **日志**: 集成ELK或Loki
6. **缓存**: 使用Redis缓存热点数据
