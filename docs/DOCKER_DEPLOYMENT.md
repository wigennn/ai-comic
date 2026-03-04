# Docker 容器部署指南

本文档介绍如何使用 Docker 和 Docker Compose 部署 AI 漫剧平台。

## 前置要求

- Docker 20.10+
- Docker Compose 2.0+
- 至少 4GB 可用内存
- 至少 10GB 可用磁盘空间

## 快速开始

### 1. 配置环境变量

复制环境变量示例文件并编辑：

```bash
cp .env.example .env
```

编辑 `.env` 文件，设置必要的 API 密钥：

```bash
OPENAI_API_KEY=your-openai-api-key-here
LEONARDO_API_KEY=your-leonardo-api-key-here
```

### 2. 启动所有服务

使用 Docker Compose 一键启动所有服务：

```bash
docker-compose up -d
```

这将启动以下服务：
- MySQL 8.0（端口 3306）
- Redis 7（端口 6379）
- 后端服务（端口 8080）
- 前端服务（端口 80）

### 3. 查看服务状态

```bash
docker-compose ps
```

### 4. 查看日志

查看所有服务日志：
```bash
docker-compose logs -f
```

查看特定服务日志：
```bash
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f mysql
docker-compose logs -f redis
```

### 5. 访问应用

- 前端应用：http://localhost
- 后端 API：http://localhost:8080/api
- API 文档：http://localhost:8080/api/swagger-ui.html
- 健康检查：http://localhost:8080/api/actuator/health

## 服务说明

### MySQL 数据库

- **容器名**: ai-comic-mysql
- **端口**: 3306
- **数据库名**: ai_comic
- **默认用户**: root / root
- **数据持久化**: `mysql_data` volume

数据库初始化脚本会自动执行：
- `docs/create_table.sql`
- `docs/add_ai_config_table.sql`

### Redis 缓存

- **容器名**: ai-comic-redis
- **端口**: 6379
- **数据持久化**: `redis_data` volume

### 后端服务

- **容器名**: ai-comic-backend
- **端口**: 8080
- **构建**: 使用 `Dockerfile.backend`
- **上传文件目录**: `backend_uploads` volume
- **日志目录**: `/app/logs`

### 前端服务

- **容器名**: ai-comic-frontend
- **端口**: 80
- **构建**: 使用 `Dockerfile.frontend`
- **代理**: API 请求自动代理到后端

## 常用命令

### 停止服务

```bash
docker-compose stop
```

### 停止并删除容器

```bash
docker-compose down
```

### 停止并删除容器和数据卷（⚠️ 警告：会删除所有数据）

```bash
docker-compose down -v
```

### 重新构建并启动

```bash
docker-compose up -d --build
```

### 仅重新构建特定服务

```bash
docker-compose build backend
docker-compose up -d backend
```

### 进入容器

```bash
# 进入后端容器
docker-compose exec backend bash

# 进入 MySQL 容器
docker-compose exec mysql bash

# 进入 Redis 容器
docker-compose exec redis sh
```

### 查看资源使用情况

```bash
docker stats
```

## 数据备份与恢复

### 备份 MySQL 数据

```bash
docker-compose exec mysql mysqldump -u root -proot ai_comic > backup.sql
```

### 恢复 MySQL 数据

```bash
docker-compose exec -T mysql mysql -u root -proot ai_comic < backup.sql
```

### 备份上传文件

```bash
docker run --rm -v ai-comic_backend_uploads:/data -v $(pwd):/backup alpine tar czf /backup/uploads-backup.tar.gz -C /data .
```

### 恢复上传文件

```bash
docker run --rm -v ai-comic_backend_uploads:/data -v $(pwd):/backup alpine tar xzf /backup/uploads-backup.tar.gz -C /data
```

## 环境变量配置

### 必需的环境变量

- `OPENAI_API_KEY`: OpenAI API 密钥（必需）

### 可选的环境变量

- `LEONARDO_API_KEY`: Leonardo AI API 密钥（如果使用图变动画功能）
- `SPRING_DATASOURCE_USERNAME`: 数据库用户名（默认：root）
- `SPRING_DATASOURCE_PASSWORD`: 数据库密码（默认：root）
- `SPRING_DATA_REDIS_PASSWORD`: Redis 密码（默认：空）

## 生产环境建议

### 1. 安全配置

- 修改默认的数据库密码
- 设置 Redis 密码
- 使用环境变量文件管理敏感信息
- 配置 HTTPS（使用 Nginx 反向代理）

### 2. 资源限制

在 `docker-compose.yml` 中添加资源限制：

```yaml
services:
  backend:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G
```

### 3. 使用对象存储

修改 `application-docker.yml` 中的文件存储配置，使用 OSS/S3 等对象存储服务。

### 4. 日志管理

配置日志轮转和集中日志管理（如 ELK、Loki）。

### 5. 监控

集成 Prometheus 和 Grafana 进行监控。

### 6. 高可用部署

- 使用 Docker Swarm 或 Kubernetes
- 配置数据库主从复制
- 使用 Redis 集群
- 配置负载均衡

## 故障排查

### 后端服务无法启动

1. 检查日志：`docker-compose logs backend`
2. 确认数据库和 Redis 已启动：`docker-compose ps`
3. 检查环境变量是否正确设置
4. 确认端口 8080 未被占用

### 前端无法访问后端 API

1. 检查 nginx 配置：`docker-compose exec frontend cat /etc/nginx/conf.d/default.conf`
2. 检查后端服务是否正常运行
3. 查看前端日志：`docker-compose logs frontend`

### 数据库连接失败

1. 检查 MySQL 容器是否运行：`docker-compose ps mysql`
2. 检查数据库健康状态：`docker-compose exec mysql mysqladmin ping -h localhost -u root -proot`
3. 检查连接字符串配置

### FFmpeg 相关问题

1. 确认 FFmpeg 已安装：`docker-compose exec backend ffmpeg -version`
2. 检查视频处理路径配置

## 更新应用

### 更新代码后重新部署

```bash
# 拉取最新代码
git pull

# 重新构建并启动
docker-compose up -d --build

# 查看日志确认启动成功
docker-compose logs -f
```

### 仅更新后端

```bash
docker-compose build backend
docker-compose up -d backend
```

### 仅更新前端

```bash
docker-compose build frontend
docker-compose up -d frontend
```

## 网络配置

所有服务都在 `ai-comic-network` 网络中，可以通过服务名互相访问：
- 后端访问 MySQL：`mysql:3306`
- 后端访问 Redis：`redis:6379`
- 前端访问后端：`backend:8080`

## 端口映射

如果需要修改端口映射，编辑 `docker-compose.yml` 中的 `ports` 配置：

```yaml
services:
  backend:
    ports:
      - "8080:8080"  # 修改为 "新端口:8080"
  frontend:
    ports:
      - "80:80"      # 修改为 "新端口:80"
```

## 支持

如有问题，请查看：
- 项目 README.md
- 架构文档：docs/ARCHITECTURE.md
- 项目结构：docs/PROJECT_STRUCTURE.md
