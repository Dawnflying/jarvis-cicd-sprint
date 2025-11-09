#!/bin/bash

# 研发项目管理工具 - 前端启动脚本
# 使用方法: ./start-frontend.sh [dev|prod]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
FRONTEND_DIR="$SCRIPT_DIR/frontend"

# 检查Node.js环境
check_node() {
    if ! command -v node &> /dev/null; then
        echo -e "${RED}错误: 未找到Node.js，请先安装Node.js 18+${NC}"
        exit 1
    fi
    
    NODE_VERSION=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)
    if [ "$NODE_VERSION" -lt 18 ]; then
        echo -e "${RED}错误: Node.js版本过低，需要18+，当前版本: $NODE_VERSION${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✓ Node.js环境检查通过: $(node -v)${NC}"
}

# 检查npm环境
check_npm() {
    if ! command -v npm &> /dev/null; then
        echo -e "${RED}错误: 未找到npm，请先安装npm${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✓ npm环境检查通过: $(npm -v)${NC}"
}

# 检查项目是否存在
check_project() {
    if [ ! -d "$FRONTEND_DIR" ]; then
        echo -e "${YELLOW}⚠ 前端项目目录不存在，正在创建...${NC}"
        create_frontend_project
    fi
    
    if [ ! -f "$FRONTEND_DIR/package.json" ]; then
        echo -e "${RED}错误: 前端项目未初始化，请先运行项目初始化${NC}"
        exit 1
    fi
}

# 创建前端项目（如果不存在）
create_frontend_project() {
    echo -e "${YELLOW}前端项目未初始化${NC}"
    echo -e "${YELLOW}请先运行初始化脚本: ./init-frontend.sh${NC}"
    echo ""
    echo -e "${BLUE}或者手动创建项目:${NC}"
    echo "  cd frontend"
    echo "  npm create vite@latest . -- --template react-ts"
    echo "  npm install"
    echo "  npm install antd @ant-design/icons zustand @tanstack/react-query axios react-router-dom"
    exit 1
}

# 安装依赖
install_dependencies() {
    echo -e "${YELLOW}检查依赖...${NC}"
    cd "$FRONTEND_DIR"
    
    if [ ! -d "node_modules" ]; then
        echo -e "${YELLOW}安装依赖包...${NC}"
        npm install
        echo -e "${GREEN}✓ 依赖安装完成${NC}"
    else
        echo -e "${GREEN}✓ 依赖已存在${NC}"
    fi
}

# 启动项目
start_project() {
    local env=${1:-dev}
    
    echo -e "${YELLOW}启动前端服务 (环境: $env)...${NC}"
    cd "$FRONTEND_DIR"
    
    if [ "$env" == "prod" ]; then
        npm run build
        npm run preview
    else
        npm run dev
    fi
}

# 主函数
main() {
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  研发项目管理工具 - 前端启动脚本${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    
    # 检查环境
    check_node
    check_npm
    check_project
    
    # 获取启动环境参数
    ENV=${1:-dev}
    
    if [ "$ENV" != "dev" ] && [ "$ENV" != "prod" ]; then
        echo -e "${RED}错误: 无效的环境参数，请使用 dev 或 prod${NC}"
        exit 1
    fi
    
    # 安装依赖
    install_dependencies
    
    # 启动项目
    echo ""
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  启动前端服务...${NC}"
    echo -e "${GREEN}  访问地址: http://localhost:3000${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    
    start_project "$ENV"
}

# 执行主函数
main "$@"

