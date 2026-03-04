#!/bin/bash

# AI漫剧平台 - 服务状态检查脚本

echo "=========================================="
echo "AI漫剧平台 - 服务状态检查"
echo "=========================================="
echo ""

# 检查后端服务
echo "检查后端服务 (http://localhost:8080)..."
if curl -s http://localhost:8080/api/actuator/health > /dev/null 2>&1; then
    echo "✅ 后端服务运行正常"
    HEALTH=$(curl -s http://localhost:8080/api/actuator/health)
    echo "   健康状态: $HEALTH"
else
    echo "❌ 后端服务未运行或未就绪"
    echo "   提示: Spring Boot启动需要一些时间，请稍候..."
fi

echo ""

# 检查前端服务
echo "检查前端服务 (http://localhost:5173)..."
if curl -s http://localhost:5173 > /dev/null 2>&1; then
    echo "✅ 前端服务运行正常"
    echo "   访问地址: http://localhost:5173"
else
    echo "❌ 前端服务未运行"
fi

echo ""

# 检查数据库连接（如果MySQL可用）
if command -v mysql &> /dev/null; then
    echo "检查MySQL连接..."
    if mysql -u root -proot -e "USE ai_comic;" 2>/dev/null; then
        echo "✅ 数据库连接正常"
        TABLE_COUNT=$(mysql -u root -proot -e "USE ai_comic; SHOW TABLES;" 2>/dev/null | wc -l)
        echo "   表数量: $((TABLE_COUNT - 1))"
    else
        echo "⚠️  数据库连接失败或数据库不存在"
        echo "   提示: 请确保MySQL运行并已创建数据库"
    fi
else
    echo "⚠️  MySQL客户端不可用，跳过数据库检查"
fi

echo ""

# 检查Redis连接（如果Redis可用）
if command -v redis-cli &> /dev/null; then
    echo "检查Redis连接..."
    if redis-cli ping > /dev/null 2>&1; then
        echo "✅ Redis连接正常"
    else
        echo "⚠️  Redis未运行或无法连接"
    fi
else
    echo "⚠️  Redis客户端不可用，跳过Redis检查"
fi

echo ""
echo "=========================================="
echo "访问地址:"
echo "  前端: http://localhost:5173"
echo "  后端API: http://localhost:8080/api"
echo "  API文档: http://localhost:8080/swagger-ui.html"
echo "  健康检查: http://localhost:8080/api/actuator/health"
echo "=========================================="
