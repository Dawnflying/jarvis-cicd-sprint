#!/bin/bash

# 研发项目管理工具 - 后端启动脚本
# 使用方法: ./start-backend.sh [dev|prod]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
BACKEND_DIR="$SCRIPT_DIR/backend"

# 检查Java环境
check_java() {
    if ! command -v java &> /dev/null; then
        echo -e "${RED}错误: 未找到Java环境，请先安装JDK 17+${NC}"
        exit 1
    fi
    
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -lt 17 ]; then
        echo -e "${RED}错误: Java版本过低，需要JDK 17+，当前版本: $JAVA_VERSION${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✓ Java环境检查通过${NC}"
}

# 检查Maven环境
check_maven() {
    if ! command -v mvn &> /dev/null; then
        echo -e "${RED}错误: 未找到Maven，请先安装Maven 3.6+${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✓ Maven环境检查通过${NC}"
}

# 检查数据库连接
check_database() {
    echo -e "${YELLOW}检查数据库连接...${NC}"
    
    # 从配置文件读取数据库信息
    DB_HOST=${DB_HOST:-"rm-bp1h4z52g7og7fu03io.mysql.rds.aliyuncs.com"}
    DB_PORT=${DB_PORT:-"3306"}
    DB_NAME=${DB_NAME:-"cicd_sprint"}
    DB_USER=${DB_USER:-"stock_worker"}
    DB_PASSWORD=${DB_PASSWORD:-"jarvis@888"}
    
    # 检查MySQL连接（如果mysql客户端可用）
    if command -v mysql &> /dev/null; then
        if mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASSWORD" -e "USE $DB_NAME;" 2>/dev/null; then
            echo -e "${GREEN}✓ 数据库连接成功${NC}"
        else
            echo -e "${YELLOW}⚠ 数据库连接测试失败，但将继续启动（可能是网络问题）${NC}"
        fi
    else
        echo -e "${YELLOW}⚠ 未安装mysql客户端，跳过数据库连接测试${NC}"
    fi
}

# 释放端口
free_port() {
    local port=${SERVER_PORT:-8080}
    echo -e "${YELLOW}检查端口占用 (端口: $port)...${NC}"

    if command -v lsof &> /dev/null; then
        local pids
        pids=$(lsof -ti tcp:"$port" 2>/dev/null || true)
        if [ -n "$pids" ]; then
            echo -e "${YELLOW}检测到端口 $port 被占用，尝试释放...${NC}"
            echo "$pids" | xargs -r kill -9
            sleep 1
            echo -e "${GREEN}✓ 已释放端口 $port${NC}"
        else
            echo -e "${GREEN}✓ 端口 $port 可用${NC}"
        fi
    else
        echo -e "${YELLOW}⚠ 未检测到 lsof，无法自动释放端口，请确保端口 $port 未被占用${NC}"
    fi
}

# 编译项目
build_project() {
    echo -e "${YELLOW}编译项目...${NC}"
    cd "$BACKEND_DIR"
    
    if mvn clean compile -DskipTests; then
        echo -e "${GREEN}✓ 项目编译成功${NC}"
    else
        echo -e "${RED}错误: 项目编译失败${NC}"
        exit 1
    fi
}

# 启动项目
start_project() {
    local profile=${1:-dev}
    
    echo -e "${YELLOW}启动后端服务 (profile: $profile)...${NC}"
    cd "$BACKEND_DIR"
    
    # 设置JVM参数
    export JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC"
    
    # 启动Spring Boot应用
    if [ "$profile" == "prod" ]; then
        mvn spring-boot:run -Dspring-boot.run.profiles=prod
    else
        mvn spring-boot:run
    fi
}

# 主函数
main() {
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  研发项目管理工具 - 后端启动脚本${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    
    # 检查环境
    check_java
    check_maven
    check_database
    
    # 获取启动环境参数
    PROFILE=${1:-dev}
    
    if [ "$PROFILE" != "dev" ] && [ "$PROFILE" != "prod" ]; then
        echo -e "${RED}错误: 无效的环境参数，请使用 dev 或 prod${NC}"
        exit 1
    fi

    # 释放端口
    free_port
    
    # 编译项目
    build_project
    
    # 启动项目
    echo ""
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  启动后端服务...${NC}"
    echo -e "${GREEN}  访问地址: http://localhost:8080/api${NC}"
    echo -e "${GREEN}  API文档: http://localhost:8080/api/doc.html${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    
    start_project "$PROFILE"
}

# 执行主函数
main "$@"

