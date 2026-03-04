# AI漫剧平台

一个基于AI技术的漫剧创作平台，支持从文本生成图片、图片转动画、视频拼接和配音等功能。

## 技术栈

### 后端
- Java 17+
- Spring Boot 3.x
- LangChain4j (AI集成)
- MySQL 8.0+
- Redis (缓存和任务队列)
- JPA (数据访问)
- FFmpeg (视频处理)

### 前端
- Vue 3
- TypeScript
- Vite
- Element Plus
- Pinia (状态管理)
- Axios

## 项目结构

```
ai-comic/
├── backend/                    # 后端服务 (DDD架构)
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/ai/comic/
│   │       │       ├── AiComicApplication.java
│   │       │       ├── domain/              # 领域层
│   │       │       │   └── model/           # 领域模型
│   │       │       ├── application/         # 应用层
│   │       │       │   └── service/         # 应用服务
│   │       │       ├── infrastructure/      # 基础设施层
│   │       │       │   ├── repository/      # 数据访问
│   │       │       │   ├── ai/             # AI服务集成
│   │       │       │   └── config/         # 配置
│   │       │       └── interfaces/         # 接口层
│   │       │           ├── controller/      # REST API
│   │       │           └── dto/            # 数据传输对象
│   │       └── resources/
│   │           └── application.yml
│   └── pom.xml
├── frontend/                   # 前端应用
│   ├── src/
│   │   ├── views/             # 页面
│   │   ├── components/        # 组件
│   │   ├── api/               # API调用
│   │   ├── store/             # 状态管理
│   │   └── router/            # 路由
│   └── package.json
├── docs/                       # 文档
│   ├── create_table.sql       # 数据库表结构
│   ├── ARCHITECTURE.md        # 架构设计
│   └── QUICKSTART.md          # 快速开始
└── README.md
```

## DDD架构说明

项目采用领域驱动设计(DDD)架构，分为以下层次：

1. **领域层 (Domain)**: 包含核心业务实体和领域模型
   - `model/`: 实体类 (Project, Script, Image, Animation, VoiceOver, Video, Task)

2. **应用层 (Application)**: 应用服务，协调领域对象完成业务用例
   - `service/`: 应用服务 (ProjectApplicationService, VideoGenerationService)

3. **基础设施层 (Infrastructure)**: 技术实现细节
   - `repository/`: 数据访问接口
   - `ai/`: AI服务集成 (TextToImageService, ImageToAnimationService, TextToSpeechService, VideoCompositionService)
   - `config/`: 配置类

4. **接口层 (Interfaces)**: 对外接口
   - `controller/`: REST API控制器
   - `dto/`: 数据传输对象

## 功能特性

1. **文生图 (Text-to-Image)**
   - 基于剧本内容生成漫画风格图片
   - 使用OpenAI DALL-E 3
   - 支持自定义风格和提示词增强

2. **图变动画 (Image-to-Animation)**
   - 将静态图片转换为动画
   - 使用Leonardo AI
   - 支持多种动画效果

3. **视频拼接 (Video Composition)**
   - 将多个动画片段拼接成完整视频
   - 使用FFmpeg进行视频处理
   - 支持视频和音频同步

4. **配音 (Text-to-Speech)**
   - 为剧本生成语音
   - 使用OpenAI TTS
   - 支持多种音色和语言

## 快速开始

### 方式一：Docker 部署（推荐）

使用 Docker Compose 一键部署所有服务，最简单快捷：

1. **配置环境变量**
   ```bash
   # 创建 .env 文件（如果不存在）
   echo "OPENAI_API_KEY=your-api-key-here" > .env
   echo "LEONARDO_API_KEY=your-api-key-here" >> .env
   ```

2. **启动所有服务**
   ```bash
   docker-compose up -d
   ```

3. **访问应用**
   - 前端：http://localhost
   - 后端 API：http://localhost:8080/api
   - API 文档：http://localhost:8080/api/swagger-ui.html

详细部署说明请参考：[Docker 部署文档](docs/DOCKER_DEPLOYMENT.md)

### 方式二：本地开发部署

#### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis 6.0+
- FFmpeg (用于视频处理)

### 数据库设置

1. 创建数据库：
```sql
CREATE DATABASE ai_comic CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行SQL脚本：
```bash
mysql -u root -p ai_comic < docs/create_table.sql
```

### 后端启动

1. 配置 `backend/src/main/resources/application.yml`:
   - 设置数据库连接信息
   - 配置OpenAI API密钥
   - 配置Leonardo AI API密钥（如使用）
   - 配置FFmpeg路径

2. 启动服务：
```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 前端启动

1. 安装依赖：
```bash
cd frontend
npm install
```

2. 启动开发服务器：
```bash
npm run dev
```

前端应用将在 `http://localhost:5173` 启动

## API文档

启动后端服务后，访问 `http://localhost:8080/swagger-ui.html` 查看API文档。

### 主要API端点

- `POST /api/projects` - 创建项目
- `GET /api/projects/user/{userId}` - 获取用户项目列表
- `GET /api/projects/{projectId}` - 获取项目详情
- `POST /api/projects/{projectId}/scripts` - 添加剧本
- `GET /api/projects/{projectId}/scripts` - 获取剧本列表
- `POST /api/projects/{projectId}/generate` - 开始生成视频

## 使用流程

1. **创建项目**: 在平台上创建新的漫剧项目
2. **添加剧本**: 为项目添加多个场景的剧本内容
3. **生成视频**: 点击"开始生成视频"按钮，系统将自动：
   - 为每个场景生成图片
   - 将图片转换为动画
   - 为剧本生成配音
   - 合成最终视频
4. **查看结果**: 在项目详情页查看生成的视频

## 配置说明

### OpenAI配置
在 `application.yml` 中配置：
```yaml
langchain4j:
  open-ai:
    chat-model:
      api-key: ${OPENAI_API_KEY}
    image-model:
      api-key: ${OPENAI_API_KEY}
    speech-model:
      api-key: ${OPENAI_API_KEY}
```

### Leonardo AI配置
```yaml
ai:
  services:
    image-to-animation:
      api-key: ${LEONARDO_API_KEY}
```

### FFmpeg配置
确保系统已安装FFmpeg，并在配置中指定路径：
```yaml
ai:
  services:
    video-composition:
      ffmpeg-path: /usr/local/bin/ffmpeg
```

## 部署方式

### Docker 部署（推荐）

使用 Docker Compose 可以快速部署整个系统，包括 MySQL、Redis、后端和前端服务。详细说明请参考 [Docker 部署文档](docs/DOCKER_DEPLOYMENT.md)。

### 本地开发部署

参考上述"快速开始"部分的"方式二：本地开发部署"。

## 开发建议

1. **容器化部署**: 使用 Docker 进行部署，便于环境一致性和扩展
2. **文件存储**: 生产环境建议使用对象存储服务（OSS/S3）
3. **任务队列**: 对于大量任务，建议使用RabbitMQ或Kafka
4. **缓存**: 使用Redis缓存热点数据
5. **监控**: 集成Prometheus和Grafana进行监控
6. **日志**: 使用ELK或Loki进行日志聚合

## 许可证

MIT License
