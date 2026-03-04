#!/bin/bash

# Docker 快速启动脚本

echo "=========================================="
echo "AI 漫剧平台 - Docker 部署脚本"
echo "=========================================="

# 检查 Docker 是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ 错误: 未安装 Docker，请先安装 Docker"
    exit 1
fi

# 检查 Docker Compose 是否安装
if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "❌ 错误: 未安装 Docker Compose，请先安装 Docker Compose"
    exit 1
fi

# 检查 .env 文件
if [ ! -f .env ]; then
    echo "⚠️  警告: 未找到 .env 文件"
    echo "正在创建 .env 文件模板..."
    cat > .env << EOF
# OpenAI API 配置
OPENAI_API_KEY=your-openai-api-key-here

# Leonardo AI API 配置（可选）
LEONARDO_API_KEY=your-leonardo-api-key-here
EOF
    echo "✅ 已创建 .env 文件，请编辑 .env 文件设置您的 API 密钥"
    echo ""
    read -p "是否已设置 API 密钥？(y/n) " -n 1 -r
    echo ""
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "请先编辑 .env 文件设置 API 密钥，然后重新运行此脚本"
        exit 1
    fi
fi

# 启动服务
echo ""
echo "🚀 正在启动服务..."
echo ""

if command -v docker-compose &> /dev/null; then
    docker-compose up -d
else
    docker compose up -d
fi

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ 服务启动成功！"
    echo ""
    echo "访问地址："
    echo "  - 前端应用: http://localhost"
    echo "  - 后端 API: http://localhost:8080/api"
    echo "  - API 文档: http://localhost:8080/api/swagger-ui.html"
    echo ""
    echo "查看日志: docker-compose logs -f"
    echo "停止服务: docker-compose down"
else
    echo ""
    echo "❌ 服务启动失败，请查看错误信息"
    exit 1
fi
