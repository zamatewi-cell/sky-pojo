# DEV_HANDOFF (2026-03-01)

## 本轮已完成
- `user-h5` 路由补全：新增 `/search`，并增加未知路径重定向到 `/`。
- 重写核心页面（UTF-8）：
  - 首页 `views/home/index.vue`
  - 菜单 `views/menu/index.vue`
  - 订单 `views/order/index.vue`
  - 购物车 `views/cart/index.vue`
  - 我的 `views/user/index.vue`
  - 登录 `views/login/index.vue`
  - 注册 `views/register/index.vue`
  - 错误边界 `components/ErrorBoundary/index.vue`
- 菜单页新增兜底策略：当分类/商品接口为空时，展示演示菜单，避免“页面空白”。
- 搜索页落地：菜单搜索可正常跳转并显示结果（接口为空时显示演示数据）。
- `merchant/admin` 已安装 `sass-embedded` 并完成 `npm run build-only`。

## 验证结果
- `frontend/user-h5`：`npx vite build --mode development` 通过。
- `frontend/user-h5`：`npm run e2e -- e2e/smoke.spec.ts` 通过（3 passed，1 skipped）。
- `frontend/merchant`：`npm run build-only` 通过。
- `frontend/admin`：`npm run build-only` 通过。

## 关键行为说明
- 演示数据商品 ID 使用 `>= 9000`，加购时会提示“演示商品不可下单”。
- 真实下单依赖后端真实商品数据（MySQL）。
- `cart/user` 页面已去除乱码和异常跳转，登录后不再出现黑屏。

## 下一窗口建议优先事项
1. 导入真实 `merchant/category/product` 数据并验证菜单真实可下单。
2. 解决 `user-h5` Sass `@import` 废弃告警（迁移到 `@use`）。
3. 加一条 E2E：点击菜单搜索 -> 输入关键词 -> 结果列表可见。
4. 给 `cart/user` 增加 E2E（登录态、数量增减、退出登录）防回归。

## 常用命令
```powershell
# 启动后端
cd backend
..\maven\bin\mvn.cmd -pl sky-server -am -DskipTests package
java -jar sky-server\target\sky-server-1.0.0.jar

# 启动 user-h5
cd ..\frontend\user-h5
npm run dev

# 构建 user-h5
npx vite build --mode development

# 冒烟测试
npm run e2e -- e2e/smoke.spec.ts

# merchant / admin 构建
cd ..\merchant
npm run build-only
cd ..\admin
npm run build-only
```
