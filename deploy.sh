#!/bin/bash

# 苍穹外卖 ProMax 部署脚本

set -e

echo "=========================================="
echo "苍穹外卖 ProMax 部署脚本"
echo "=========================================="

# 检查Docker和Docker Compose
if ! command -v docker &> /dev/null; then
    echo "错误：Docker未安装"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "错误：Docker Compose未安装"
    exit 1
fi

# 显示菜单
echo ""
echo "请选择部署环境："
echo "1) 开发环境 (docker-compose.yml)"
echo "2) 生产环境 (docker-compose.prod.yml)"
echo "3) 停止服务"
echo "4) 查看日志"
echo "5) 重启服务"
echo "q) 退出"
echo ""

read -p "请输入选项 [1-5/q]: " choice

case $choice in
    1)
        echo "正在部署开发环境..."
        
        # 构建并启动
        docker-compose up -d --build
        
        echo ""
        echo "=========================================="
        echo "开发环境部署完成！"
        echo "=========================================="
        echo "用户端H5: http://localhost"
        echo "商家端: http://localhost:8081"
        echo "管理后台: http://localhost:8082"
        echo "后端API: http://localhost:8080"
        echo "=========================================="
        ;;
        
    2)
        echo "正在部署生产环境..."
        
        # 检查.env文件
        if [ ! -f .env ]; then
            echo "错误：生产环境需要.env配置文件"
            echo "请复制.env.example为.env并修改配置"
            exit 1
        fi
        
        # 构建并启动
        docker-compose -f docker-compose.prod.yml up -d --build
        
        echo ""
        echo "=========================================="
        echo "生产环境部署完成！"
        echo "=========================================="
        ;;
        
    3)
        echo "正在停止服务..."
        docker-compose down
        docker-compose -f docker-compose.prod.yml down
        echo "服务已停止"
        ;;
        
    4)
        echo "查看日志..."
        docker-compose logs -f
        ;;
        
    5)
        echo "正在重启服务..."
        docker-compose restart
        echo "服务已重启"
        ;;
        
    q|Q)
        echo "退出"
        exit 0
        ;;
        
    *)
        echo "无效选项"
        exit 1
        ;;
esac
