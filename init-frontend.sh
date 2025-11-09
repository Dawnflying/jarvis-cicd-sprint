#!/bin/bash

# 研发项目管理工具 - 前端项目初始化脚本
# 使用方法: ./init-frontend.sh

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
FRONTEND_DIR="$SCRIPT_DIR/frontend"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  研发项目管理工具 - 前端项目初始化${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# 检查Node.js环境
check_node() {
    if ! command -v node &> /dev/null; then
        echo -e "${RED}错误: 未找到Node.js，请先安装Node.js 18+${NC}"
        echo -e "${YELLOW}安装方法: https://nodejs.org/${NC}"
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

# 检查目录是否存在
check_directory() {
    if [ -d "$FRONTEND_DIR" ] && [ "$(ls -A $FRONTEND_DIR)" ]; then
        echo -e "${YELLOW}⚠ 前端目录已存在且不为空${NC}"
        read -p "是否继续初始化？这将覆盖现有文件 (y/N): " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            echo -e "${YELLOW}已取消初始化${NC}"
            exit 0
        fi
    fi
}

# 创建前端项目
create_project() {
    echo -e "${YELLOW}正在创建React + TypeScript项目...${NC}"
    
    # 如果目录不存在，创建目录
    mkdir -p "$FRONTEND_DIR"
    cd "$FRONTEND_DIR"
    
    # 使用Vite创建React + TypeScript项目
    echo -e "${YELLOW}使用Vite创建项目...${NC}"
    npm create vite@latest . -- --template react-ts
    
    echo -e "${GREEN}✓ 项目创建成功${NC}"
}

# 安装基础依赖
install_dependencies() {
    echo -e "${YELLOW}安装项目依赖...${NC}"
    cd "$FRONTEND_DIR"
    
    # 安装基础依赖
    npm install
    
    echo -e "${YELLOW}安装业务依赖...${NC}"
    # 安装UI组件库和业务依赖
    npm install antd @ant-design/icons \
        zustand @tanstack/react-query axios \
        react-router-dom dayjs \
        echarts echarts-for-react
    
    echo -e "${GREEN}✓ 依赖安装完成${NC}"
}

# 创建项目结构
create_structure() {
    echo -e "${YELLOW}创建项目目录结构...${NC}"
    cd "$FRONTEND_DIR"
    
    mkdir -p src/{api,assets/{images,icons,styles},components/{Layout,Common,Business},pages/{Dashboard,Iterations,Requirements,Reviews,Release,Statistics},hooks,store,types,utils,router}
    
    echo -e "${GREEN}✓ 目录结构创建完成${NC}"
}

# 创建基础配置文件
create_config_files() {
    echo -e "${YELLOW}创建配置文件...${NC}"
    cd "$FRONTEND_DIR"
    
    # 创建环境变量文件
    cat > .env.development << 'EOF'
# 开发环境配置
VITE_API_BASE_URL=/api
VITE_WS_URL=/api/ws
VITE_BACKEND_ORIGIN=http://localhost:8080
EOF

    cat > .env.production << 'EOF'
# 生产环境配置
VITE_API_BASE_URL=/api
VITE_WS_URL=/api/ws
VITE_BACKEND_ORIGIN=https://api.pm.company.com
EOF

    echo -e "${GREEN}✓ 配置文件创建完成${NC}"
}

# 主函数
main() {
    # 检查环境
    check_node
    check_npm
    check_directory
    
    # 创建项目
    create_project
    
    # 安装依赖
    install_dependencies
    
    # 创建目录结构
    create_structure
    
    # 创建配置文件
    create_config_files
    
    echo ""
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  前端项目初始化完成！${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    echo -e "${BLUE}下一步操作:${NC}"
    echo "  1. 进入前端目录: cd frontend"
    echo "  2. 启动开发服务器: npm run dev"
    echo "  或使用启动脚本: ./start-frontend.sh"
    echo ""
}

# 执行主函数
main "$@"

