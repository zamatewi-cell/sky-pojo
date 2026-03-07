# 苍穹外卖 ProMax 版

一个基于Spring Boot + Vue 3的全栈外卖平台系统。

## 项目架构

```
苍穹外卖promax/
├── backend/                 # 后端服务（Spring Boot）
│   ├── sky-common/         # 公共模块
│   ├── sky-pojo/           # 实体类模块
│   └── sky-server/         # 业务服务模块
├── frontend/               # 前端项目
│   ├── user-h5/           # 用户端H5
│   ├── merchant/          # 商家管理后台
│   └── admin/             # 系统管理后台
├── backend/sql/           # 数据库脚本（含 demo_data.sql）
├── docker-compose.yml     # Docker开发环境配置
├── docker-compose.prod.yml # Docker生产环境配置
└── deploy.sh              # 部署脚本
```

## 技术栈

### 后端
- **框架**: Spring Boot 3.2 + Java 17
- **数据库**: MySQL 8.0 + MyBatis-Plus
- **缓存**: Redis 7.0
- **安全**: JWT Token认证
- **文档**: Swagger + Knife4j

### 前端
- **框架**: Vue 3 + TypeScript
- **构建**: Vite
- **UI库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router

## 快速开始

### 环境要求
- Docker 20.10+
- Docker Compose 2.0+
- JDK 17（本地开发）
- Node.js 18+（本地开发）

### Docker一键部署

```bash
# 克隆项目
git clone <repository-url>
cd 苍穹外卖promax

# 运行部署脚本
chmod +x deploy.sh
./deploy.sh
```

### 演示数据

默认 Docker 初始化会执行 `backend/sql/init.sql` 与 `backend/sql/demo_data.sql`。

如需手动导入：

```powershell
.\scripts\import-demo-data.ps1
```

### 手动部署

#### 1. 启动基础设施
```bash
docker-compose up -d mysql redis
```

#### 2. 启动后端服务
```bash
cd backend
mvn clean package -DskipTests
cd sky-server
docker build -t sky-backend .
docker run -d -p 8080:8080 --name sky-backend sky-backend
```

#### 3. 启动前端服务
```bash
# 用户端H5
cd frontend/user-h5
npm install
npm run build
docker build -t sky-user-h5 .
docker run -d -p 80:80 --name sky-user-h5 sky-user-h5

# 商家端
cd frontend/merchant
npm install
npm run build
docker build -t sky-merchant .
docker run -d -p 8081:80 --name sky-merchant sky-merchant

# 管理后台
cd frontend/admin
npm install
npm run build
docker build -t sky-admin .
docker run -d -p 8082:80 --name sky-admin sky-admin
```

## 访问地址

| 服务 | 地址 | 说明 |
|-----|------|------|
| 用户端H5 | http://localhost | 用户下单、浏览商品 |
| 商家端 | http://localhost:8081 | 商家管理订单、商品 |
| 管理后台 | http://localhost:8082 | 系统管理员使用 |
| 后端API | http://localhost:8080 | RESTful API |
| API文档 | http://localhost:8080/doc.html | Swagger文档 |

## 生产部署前

请先完成：

1. 复制并填写 `.env`（参考 `.env.example`）
2. 按 [docs/PRODUCTION_SETUP.md](docs/PRODUCTION_SETUP.md) 校验安全配置
3. 执行 E2E 回归测试

## 功能模块

### 用户端
- [x] 用户注册/登录
- [x] 商品浏览
- [x] 购物车管理
- [x] 订单管理
- [x] 地址管理
- [x] 支付功能
- [x] 优惠券
- [x] 评价功能

### 商家端
- [x] 商家登录
- [x] 订单管理
- [x] 商品管理
- [x] 分类管理
- [x] 店铺设置
- [x] 数据统计

### 管理后台
- [x] 用户管理
- [x] 商家管理
- [x] 订单管理
- [x] 商品管理
- [x] 系统设置

## 项目特色

1. **前后端分离** - 采用RESTful API设计，前后端独立开发和部署
2. **响应式设计** - 用户端适配移动端，商家端和管理后台适配PC端
3. **高性能** - 使用Redis缓存、数据库索引优化、连接池
4. **安全性** - JWT认证、密码加密、SQL注入防护
5. **容器化** - Docker容器化部署，支持一键启动
6. **定时任务** - 订单超时自动取消、自动确认收货

## 开发计划

- [x] 基础架构搭建
- [x] 用户认证模块
- [x] 商品管理模块
- [x] 购物车模块
- [x] 订单管理模块
- [x] 支付模块
- [x] 地址管理模块
- [x] 优惠券模块
- [x] 评价模块
- [x] 商家管理后台
- [x] 系统管理后台
- [x] 文件上传功能
- [x] 定时任务
- [x] Redis缓存优化
- [x] Docker部署配置
- [ ] 系统测试
- [ ] 性能优化
- [ ] 生产环境部署

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

MIT License
