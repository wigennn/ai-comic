# 项目启动指南

## 快速启动

### 方式一：使用启动脚本（推荐）

```bash
# 一键启动（交互式选择）
./start.sh

# 或分别启动
./start-backend.sh    # 启动后端
./start-frontend.sh   # 启动前端
```

### 方式二：手动启动

#### 1. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

#### 2. 启动前端

```bash
cd frontend
npm install    # 首次运行需要安装依赖
npm run dev
```

前端应用将在 `http://localhost:5173` 启动

## 启动前检查清单

### 必需环境

- [ ] **Java 17+** 
  ```bash
  java -version
  ```

- [ ] **Maven 3.6+**
  ```bash
  mvn -version
  ```

- [ ] **Node.js 18+**
  ```bash
  node -v
  ```

- [ ] **MySQL 8.0+**
  ```bash
  mysql --version
  ```

### 数据库准备

1. **创建数据库**
   ```bash
   mysql -u root -p
   ```
   ```sql
   CREATE DATABASE ai_comic CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   exit;
   ```

2. **执行建表脚本**
   ```bash
   mysql -u root -p ai_comic < docs/create_table.sql
   ```

3. **检查数据库配置**
   
   编辑 `backend/src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/ai_comic?...
       username: root      # 修改为你的MySQL用户名
       password: root      # 修改为你的MySQL密码
   ```

### Redis（可选但推荐）

```bash
# 检查Redis是否运行
redis-cli ping

# 如果未运行，启动Redis
redis-server
```

### API密钥配置

编辑 `backend/src/main/resources/application.yml`:

```yaml
langchain4j:
  open-ai:
    chat-model:
      api-key: sk-your-openai-api-key-here
    image-model:
      api-key: sk-your-openai-api-key-here
    speech-model:
      api-key: sk-your-openai-api-key-here
```

或使用环境变量：

```bash
export OPENAI_API_KEY=sk-your-api-key-here
```

## 启动后验证

### 后端健康检查

```bash
curl http://localhost:8080/api/actuator/health
```

### 查看API文档

访问: http://localhost:8080/swagger-ui.html

### 前端访问

访问: http://localhost:5173

## 常见问题

### 1. 后端启动失败

**问题**: 数据库连接失败
```bash
# 检查MySQL是否运行
mysql -u root -p

# 检查数据库是否存在
SHOW DATABASES;
```

**问题**: 端口被占用
```bash
# 检查8080端口
lsof -i :8080

# 修改端口（编辑application.yml）
server:
  port: 8081
```

### 2. 前端启动失败

**问题**: 依赖安装失败
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

**问题**: 端口被占用
```bash
# 检查5173端口
lsof -i :5173

# 修改端口（编辑vite.config.ts）
server:
  port: 5174
```

### 3. 前后端无法通信

- 检查后端是否正常运行
- 检查前端代理配置（`frontend/vite.config.ts`）
- 检查CORS配置（后端已配置允许localhost:5173）

## 开发模式

### 后端热重载

Spring Boot DevTools已配置，修改代码后会自动重启。

### 前端热重载

Vite默认支持HMR，修改代码后会自动更新。

## 生产部署

### 后端打包

```bash
cd backend
mvn clean package
java -jar target/ai-comic-backend-1.0.0.jar
```

### 前端打包

```bash
cd frontend
npm run build
# 部署 dist 目录到Web服务器
```

## 停止服务

- **后端**: 在运行终端按 `Ctrl+C`
- **前端**: 在运行终端按 `Ctrl+C`

## 日志查看

### 后端日志

日志输出在控制台，也可以配置日志文件：

```yaml
logging:
  file:
    name: logs/ai-comic.log
```

### 前端日志

Vite开发服务器日志在控制台输出。
