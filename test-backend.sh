#!/bin/bash

# 快速测试后端启动脚本
# 这个脚本会启动后端服务并检查是否成功启动

set -e

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
BACKEND_DIR="$SCRIPT_DIR/backend"

cd "$BACKEND_DIR"

echo "=========================================="
echo "测试后端服务启动..."
echo "=========================================="
echo ""

# 先编译
echo "1. 编译项目..."
mvn clean compile -DskipTests -q
echo "✓ 编译成功"
echo ""

# 启动服务（后台运行）
echo "2. 启动Spring Boot服务..."
mvn spring-boot:run > /tmp/pm-backend.log 2>&1 &
APP_PID=$!

echo "服务启动中，PID: $APP_PID"
echo ""

# 等待服务启动
echo "3. 等待服务启动（最多30秒）..."
for i in {1..30}; do
    sleep 1
    if curl -s http://localhost:8080/api/system/health > /dev/null 2>&1; then
        echo ""
        echo "=========================================="
        echo "✓ 后端服务启动成功！"
        echo "=========================================="
        echo ""
        echo "服务信息:"
        echo "  - PID: $APP_PID"
        echo "  - 访问地址: http://localhost:8080/api"
        echo "  - API文档: http://localhost:8080/api/doc.html"
        echo "  - 健康检查: http://localhost:8080/api/system/health"
        echo ""
        echo "测试健康检查接口:"
        curl -s http://localhost:8080/api/system/health | python3 -m json.tool 2>/dev/null || curl -s http://localhost:8080/api/system/health
        echo ""
        echo ""
        echo "按 Ctrl+C 停止服务，或运行: kill $APP_PID"
        echo ""
        
        # 等待用户中断
        trap "echo ''; echo '正在停止服务...'; kill $APP_PID 2>/dev/null || true; echo '服务已停止'; exit 0" SIGINT SIGTERM
        wait $APP_PID
        exit 0
    fi
    echo -n "."
done

echo ""
echo "=========================================="
echo "✗ 服务启动超时或失败"
echo "=========================================="
echo ""
echo "查看日志:"
tail -50 /tmp/pm-backend.log
echo ""
echo "停止服务..."
kill $APP_PID 2>/dev/null || true
exit 1

