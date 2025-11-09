#!/bin/bash

# 研发项目管理工具 - 一键启动脚本（前后端）
# 使用方法: ./start.sh [backend|frontend|all]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# 显示帮助信息
show_help() {
    echo -e "${BLUE}使用方法:${NC}"
    echo "  ./start.sh [选项]"
    echo ""
    echo -e "${BLUE}选项:${NC}"
    echo "  backend     - 仅启动后端服务"
    echo "  frontend    - 仅启动前端服务"
    echo "  all         - 同时启动前后端服务（默认）"
    echo "  help        - 显示帮助信息"
    echo ""
    echo -e "${BLUE}示例:${NC}"
    echo "  ./start.sh              # 启动前后端"
    echo "  ./start.sh backend      # 仅启动后端"
    echo "  ./start.sh frontend     # 仅启动前端"
}

# 启动后端
start_backend() {
    echo -e "${GREEN}启动后端服务...${NC}"
    if [ -f "$SCRIPT_DIR/start-backend.sh" ]; then
        chmod +x "$SCRIPT_DIR/start-backend.sh"
        "$SCRIPT_DIR/start-backend.sh" dev &
        BACKEND_PID=$!
        echo -e "${GREEN}后端服务已启动，PID: $BACKEND_PID${NC}"
        return 0
    else
        echo -e "${RED}错误: 未找到 start-backend.sh 脚本${NC}"
        return 1
    fi
}

# 启动前端
start_frontend() {
    echo -e "${GREEN}启动前端服务...${NC}"
    if [ -f "$SCRIPT_DIR/start-frontend.sh" ]; then
        chmod +x "$SCRIPT_DIR/start-frontend.sh"
        "$SCRIPT_DIR/start-frontend.sh" dev &
        FRONTEND_PID=$!
        echo -e "${GREEN}前端服务已启动，PID: $FRONTEND_PID${NC}"
        return 0
    else
        echo -e "${RED}错误: 未找到 start-frontend.sh 脚本${NC}"
        return 1
    fi
}

# 等待服务启动
wait_for_services() {
    echo -e "${YELLOW}等待服务启动...${NC}"
    sleep 5
    
    # 检查后端服务
    if [ ! -z "$BACKEND_PID" ]; then
        if ps -p $BACKEND_PID > /dev/null; then
            echo -e "${GREEN}✓ 后端服务运行中${NC}"
        else
            echo -e "${RED}✗ 后端服务启动失败${NC}"
        fi
    fi
    
    # 检查前端服务
    if [ ! -z "$FRONTEND_PID" ]; then
        if ps -p $FRONTEND_PID > /dev/null; then
            echo -e "${GREEN}✓ 前端服务运行中${NC}"
        else
            echo -e "${RED}✗ 前端服务启动失败${NC}"
        fi
    fi
}

# 清理函数
cleanup() {
    echo ""
    echo -e "${YELLOW}正在停止服务...${NC}"
    
    if [ ! -z "$BACKEND_PID" ]; then
        kill $BACKEND_PID 2>/dev/null || true
        echo -e "${GREEN}后端服务已停止${NC}"
    fi
    
    if [ ! -z "$FRONTEND_PID" ]; then
        kill $FRONTEND_PID 2>/dev/null || true
        echo -e "${GREEN}前端服务已停止${NC}"
    fi
    
    exit 0
}

# 注册清理函数
trap cleanup SIGINT SIGTERM

# 主函数
main() {
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  研发项目管理工具 - 一键启动脚本${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo ""
    
    ACTION=${1:-all}
    
    case "$ACTION" in
        backend)
            start_backend
            wait_for_services
            echo -e "${GREEN}后端服务已启动，按 Ctrl+C 停止${NC}"
            wait
            ;;
        frontend)
            start_frontend
            wait_for_services
            echo -e "${GREEN}前端服务已启动，按 Ctrl+C 停止${NC}"
            wait
            ;;
        all)
            start_backend
            sleep 2
            start_frontend
            wait_for_services
            echo ""
            echo -e "${GREEN}========================================${NC}"
            echo -e "${GREEN}  服务启动完成！${NC}"
            echo -e "${GREEN}  后端地址: http://localhost:8080/api${NC}"
            echo -e "${GREEN}  前端地址: http://localhost:3000${NC}"
            echo -e "${GREEN}  按 Ctrl+C 停止所有服务${NC}"
            echo -e "${GREEN}========================================${NC}"
            wait
            ;;
        help|--help|-h)
            show_help
            ;;
        *)
            echo -e "${RED}错误: 未知选项 '$ACTION'${NC}"
            show_help
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"

