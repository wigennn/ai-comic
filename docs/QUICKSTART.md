# 快速开始指南

## 前置准备

### 1. 安装必要软件

- **JDK 17+**: [下载地址](https://adoptium.net/)
- **Node.js 18+**: [下载地址](https://nodejs.org/)
- **MySQL 8.0+**: [下载地址](https://dev.mysql.com/downloads/mysql/)
- **Redis 6.0+**: [下载地址](https://redis.io/download)
- **FFmpeg**: [下载地址](https://ffmpeg.org/download.html)
- **Maven 3.6+**: [下载地址](https://maven.apache.org/download.cgi)

### 2. 获取API密钥

- **OpenAI API Key**: 访问 [OpenAI Platform](https://platform.openai.com/) 获取
- **Leonardo AI API Key** (可选): 访问 [Leonardo AI](https://leonardo.ai/) 获取

## 数据库设置

### 1. 创建数据库

```bash
mysql -u root -p
```

```sql
CREATE DATABASE ai_comic CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
exit;
```

### 2. 执行建表脚本

```bash
mysql -u root -p ai_comic < docs/create_table.sql
```

## 后端配置

### 1. 修改配置文件

编辑 `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_comic?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root  # 修改为你的MySQL用户名
    password: root  # 修改为你的MySQL密码

langchain4j:
  open-ai:
    chat-model:
      api-key: sk-your-openai-api-key-here  # 替换为你的OpenAI API密钥
    image-model:
      api-key: sk-your-openai-api-key-here
    speech-model:
      api-key: sk-your-openai-api-key-here

ai:
  services:
    image-to-animation:
      api-key: your-leonardo-api-key-here  # 替换为你的Leonardo API密钥（如使用）
    video-composition:
      ffmpeg-path: /usr/local/bin/ffmpeg  # 修改为你的FFmpeg路径
```

### 2. 创建上传目录

```bash
mkdir -p backend/uploads/{audio,videos,images}
```

### 3. 启动后端服务

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

验证：访问 `http://localhost:8080/api/actuator/health` 应该返回健康状态

## 前端配置

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

前端应用将在 `http://localhost:5173` 启动

## 使用流程

### 1. 创建项目

1. 访问 `http://localhost:5173`
2. 点击"创建新项目"
3. 填写项目标题和描述
4. 点击"创建项目"

### 2. 添加剧本

1. 在项目详情页点击"添加场景"
2. 填写场景信息：
   - 场景编号
   - 文本内容（必填）
   - 角色名称（可选）
   - 情绪（可选）
3. 可以添加多个场景

### 3. 生成视频

1. 在项目详情页点击"开始生成视频"
2. 系统将自动执行以下步骤：
   - 文生图：为每个场景生成图片
   - 图变动画：将图片转换为动画
   - 文本转语音：为剧本生成配音
   - 视频合成：将所有片段合成为最终视频
3. 等待处理完成（可能需要几分钟到几十分钟，取决于场景数量）
4. 在项目详情页查看生成的视频

## 常见问题

### 1. 后端启动失败

- 检查MySQL是否运行：`mysql -u root -p`
- 检查数据库是否创建：`SHOW DATABASES;`
- 检查配置文件中的数据库连接信息

### 2. 前端无法连接后端

- 检查后端是否正常运行
- 检查 `frontend/vite.config.ts` 中的代理配置
- 检查CORS配置

### 3. 图片生成失败

- 检查OpenAI API密钥是否正确
- 检查API配额是否充足
- 查看后端日志获取详细错误信息

### 4. 视频合成失败

- 检查FFmpeg是否安装：`ffmpeg -version`
- 检查FFmpeg路径配置是否正确
- 确保有足够的磁盘空间

### 5. 动画生成失败

- 检查Leonardo AI API密钥是否正确
- 如果使用其他服务，需要修改 `ImageToAnimationService`

## 开发模式

### 后端热重载

使用Spring Boot DevTools（已包含在依赖中），修改代码后会自动重启。

### 前端热重载

Vite默认支持热模块替换(HMR)，修改代码后会自动更新。

## 生产部署

### 后端部署

1. 打包应用：
```bash
cd backend
mvn clean package
```

2. 运行JAR文件：
```bash
java -jar target/ai-comic-backend-1.0.0.jar
```

### 前端部署

1. 构建生产版本：
```bash
cd frontend
npm run build
```

2. 部署 `dist` 目录到Web服务器（如Nginx）

### 环境变量

生产环境建议使用环境变量配置敏感信息：

```bash
export OPENAI_API_KEY=sk-your-key
export LEONARDO_API_KEY=your-key
export MYSQL_PASSWORD=your-password
```

## 下一步

- 阅读 [ARCHITECTURE.md](./ARCHITECTURE.md) 了解架构设计
- 查看API文档：`http://localhost:8080/swagger-ui.html`
- 根据需要自定义AI服务配置
