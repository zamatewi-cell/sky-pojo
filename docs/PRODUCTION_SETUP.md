# 生产环境配置说明

## 1. 复制环境变量模板

在项目根目录执行：

```bash
cp .env.example .env
```

Windows PowerShell：

```powershell
Copy-Item .env.example .env
```

## 2. 必填项（上线前必须修改）

- `DB_PASSWORD`
- `MYSQL_ROOT_PASSWORD`
- `JWT_SECRET`（建议 32+ 位随机字符串）
- `ADMIN_PASSWORD`
- `MERCHANT_PASSWORD`
- `CORS_ALLOWED_ORIGINS`（仅允许正式域名）
- `UPLOAD_URL_PREFIX`（正式域名）

如果开启 HTTPS，还需设置：

- `SERVER_SSL_ENABLED=true`
- `SERVER_SSL_KEY_STORE`
- `SERVER_SSL_KEY_STORE_PASSWORD`
- `SERVER_SSL_KEY_STORE_TYPE`

## 3. 启动生产编排

```bash
docker-compose -f docker-compose.prod.yml up -d --build
```

## 4. 关键安全基线

- 禁止提交 `.env` 到版本库。
- `JWT_SECRET` 和数据库密码必须由环境变量注入，不允许写入代码。
- `CORS_ALLOWED_ORIGINS` 不允许使用 `*`。
- 建议在网关/Nginx 侧启用 TLS 终止与访问日志审计。

## 5. 演示数据导入

数据库初始化时，`docker-compose` 会自动执行：

- `backend/sql/init.sql`
- `backend/sql/demo_data.sql`

手动导入（本地开发）：

```powershell
.\scripts\import-demo-data.ps1
```
