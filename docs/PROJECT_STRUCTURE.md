# 项目结构说明

## 整体架构

项目采用前后端分离架构，后端使用DDD（领域驱动设计）模式。

```
ai-comic/
├── backend/          # Spring Boot后端服务
├── frontend/         # Vue 3前端应用
└── docs/             # 项目文档
```

## 后端结构 (DDD架构)

### 1. 领域层 (Domain Layer)
**路径**: `backend/src/main/java/com/ai/comic/domain/`

包含核心业务实体和领域模型：

- `model/Project.java` - 项目实体
- `model/Script.java` - 剧本实体
- `model/Image.java` - 图片实体
- `model/Animation.java` - 动画实体
- `model/VoiceOver.java` - 配音实体
- `model/Video.java` - 视频实体
- `model/Task.java` - 任务实体

### 2. 应用层 (Application Layer)
**路径**: `backend/src/main/java/com/ai/comic/application/`

包含应用服务，协调领域对象完成业务用例：

- `service/ProjectApplicationService.java` - 项目管理服务
- `service/VideoGenerationService.java` - 视频生成服务

### 3. 基础设施层 (Infrastructure Layer)
**路径**: `backend/src/main/java/com/ai/comic/infrastructure/`

包含技术实现细节：

#### 数据访问
- `repository/ProjectRepository.java`
- `repository/ScriptRepository.java`
- `repository/ImageRepository.java`
- `repository/AnimationRepository.java`
- `repository/VoiceOverRepository.java`
- `repository/VideoRepository.java`
- `repository/TaskRepository.java`

#### AI服务集成
- `ai/service/TextToImageService.java` - 文生图服务（OpenAI DALL-E）
- `ai/service/ImageToAnimationService.java` - 图变动画服务（Leonardo AI）
- `ai/service/TextToSpeechService.java` - 文本转语音服务（OpenAI TTS）
- `ai/service/VideoCompositionService.java` - 视频合成服务（FFmpeg）

#### 配置
- `config/AsyncConfig.java` - 异步任务配置
- `config/WebConfig.java` - Web配置（CORS等）

### 4. 接口层 (Interface Layer)
**路径**: `backend/src/main/java/com/ai/comic/interfaces/`

包含对外接口：

#### REST API
- `controller/ProjectController.java` - 项目相关API

#### 数据传输对象
- `dto/ProjectDTO.java`
- `dto/ScriptDTO.java`
- `dto/CreateProjectRequest.java`
- `dto/AddScriptRequest.java`

## 前端结构

### 核心文件
- `src/main.ts` - 应用入口
- `src/App.vue` - 根组件
- `src/router/index.ts` - 路由配置

### 页面 (Views)
- `src/views/Home.vue` - 首页
- `src/views/ProjectList.vue` - 项目列表页
- `src/views/ProjectDetail.vue` - 项目详情页
- `src/views/CreateProject.vue` - 创建项目页

### API调用
- `src/api/project.ts` - 项目相关API调用

### 状态管理
- `src/store/project.ts` - 项目状态管理（Pinia）

## 数据流

### 视频生成流程

```
用户请求生成视频
    ↓
ProjectController.startVideoGeneration()
    ↓
ProjectApplicationService.startVideoGeneration()
    ↓
VideoGenerationService.generateVideoAsync() [异步]
    ↓
1. generateImages() → TextToImageService
    ↓
2. generateAnimations() → ImageToAnimationService
    ↓
3. generateVoiceOvers() → TextToSpeechService
    ↓
4. composeVideo() → VideoCompositionService
    ↓
更新项目状态为COMPLETED
```

### 数据访问流程

```
Controller
    ↓
Application Service
    ↓
Repository (JPA)
    ↓
Database (MySQL)
```

## 技术栈映射

| 功能 | 技术实现 |
|------|---------|
| Web框架 | Spring Boot 3.x |
| ORM | JPA/Hibernate |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis |
| AI集成 | LangChain4j |
| 视频处理 | FFmpeg |
| HTTP客户端 | OkHttp |
| 前端框架 | Vue 3 |
| 构建工具 | Vite |
| UI组件 | Element Plus |
| 状态管理 | Pinia |
| HTTP客户端 | Axios |

## 扩展点

### 1. 添加新的AI服务
在 `infrastructure/ai/service/` 下创建新的服务类，实现相应的接口。

### 2. 添加新的领域模型
1. 在 `domain/model/` 下创建实体类
2. 在 `infrastructure/repository/` 下创建Repository接口
3. 在 `application/service/` 下添加业务逻辑
4. 在 `interfaces/` 下添加DTO和Controller

### 3. 添加新的前端页面
1. 在 `src/views/` 下创建Vue组件
2. 在 `src/router/index.ts` 中添加路由
3. 在 `src/api/` 下添加API调用（如需要）
4. 在 `src/store/` 下添加状态管理（如需要）

## 配置文件

### 后端配置
- `backend/src/main/resources/application.yml` - 主配置文件
- `backend/src/main/resources/application-dev.yml` - 开发环境配置

### 前端配置
- `frontend/vite.config.ts` - Vite配置
- `frontend/tsconfig.json` - TypeScript配置
- `frontend/package.json` - 依赖配置

## 数据库设计

参考 `docs/create_table.sql` 了解数据库表结构。

主要表：
- `users` - 用户表
- `projects` - 项目表
- `scripts` - 剧本表
- `images` - 图片表
- `animations` - 动画表
- `voice_overs` - 配音表
- `videos` - 视频表
- `tasks` - 任务表
