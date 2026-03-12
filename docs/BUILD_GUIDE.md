# 苍穹外卖 ProMax 构建指南

最后更新：2026-03-01（第二次修订）

## 1. 环境要求
- JDK 17+
- Maven 3.9+
- Node.js 20+
- MySQL 8.0（本项目默认库：`sky_delivery_pm`）
- Redis 7（默认 `localhost:6379`）

## 2. 后端启动
在项目根目录执行：

```powershell
cd backend
..\maven\bin\mvn.cmd -pl sky-server -am -DskipTests package
java -jar sky-server\target\sky-server-1.0.0.jar
```

默认端口：`8080`

检查接口：

```powershell
Invoke-RestMethod 'http://127.0.0.1:8080/user/category/list?merchantId=1'
```

## 3. 前端启动
### user-h5

```powershell
cd frontend\user-h5
npm install
npm run dev
```

默认端口：`3000`

### merchant

```powershell
cd frontend\merchant
npm install
npm i -D sass-embedded
npm run dev
```

默认端口：`5174`

### admin

```powershell
cd frontend\admin
npm install
npm i -D sass-embedded
npm run dev
```

默认端口：`5175`

## 4. 构建命令
### user-h5

```powershell
cd frontend\user-h5
npx vite build --mode development
```

### merchant

```powershell
cd frontend\merchant
npm run type-check
npm run build-only
```

### admin

```powershell
cd frontend\admin
npm run type-check
npm run build-only
```

## 5. 快速排障
### 菜单为空
1. 先确认后端接口是否返回空数组：

```powershell
Invoke-RestMethod 'http://127.0.0.1:8080/user/category/list?merchantId=1'
Invoke-RestMethod 'http://127.0.0.1:8080/user/product/recommend?limit=6'
```

2. 如果接口为空：
- 当前 `user-h5` 已内置演示兜底数据，不会空白。
- 若要真实下单，请导入商品与分类数据到 MySQL。

### 文案乱码
- 已将核心用户端页面改为 UTF-8 中文文案（首页、菜单、订单、购物车、我的、登录、注册、搜索）。
- 如果你看到旧乱码，请清理浏览器缓存并重启 `npm run dev`。

### 点击搜索空白
- 已新增 `/search` 路由和页面。
- 若仍空白，检查控制台是否有路由报错或 dev server 断开。

### 登录后黑屏/页面空白
- 已重写 `cart` 与 `user` 页面，移除乱码和异常跳转逻辑。
- 若仍异常，先执行：
```powershell
cd frontend\user-h5
npx vite build --mode development
```

## 6. 验证清单（建议每次提测前执行）
```powershell
# user-h5
cd frontend\user-h5
npx vite build --mode development
npm run e2e -- e2e/smoke.spec.ts

# merchant
cd ..\merchant
npm run type-check
npm run build-only

# admin
cd ..\admin
npm run type-check
npm run build-only
```

## 7. E2E 分层执行（2026-03-05）
`frontend\user-h5` 新增了分层脚本：

```powershell
cd frontend\user-h5

# 1) Mock 必跑层（无后端依赖）
npm run e2e:mock

# 2) 集成层（依赖后端+数据，允许环境缺失时跳过）
npm run e2e:integration

# 3) 集成层严格模式（依赖缺失直接失败，适合 CI）
npm run e2e:integration:strict
```

## 8. 最近一次执行结果（2026-03-01）
- `frontend\merchant`：已执行 `npm i -D sass-embedded`，`npm run build-only` 通过。
- `frontend\admin`：已执行 `npm i -D sass-embedded`，`npm run build-only` 通过。
- `frontend\user-h5`：`npx vite build --mode development` 通过。
- 当前告警：`user-h5` 仍有 Sass `@import` 弃用告警，功能不受影响，建议后续迁移到 `@use`。

## 9. 2026-03-05 Latest Verification Snapshot
- frontend/admin
  - npm run type-check: pass
  - npx vite build: pass
- frontend/merchant
  - npm run type-check: pass
  - npx vite build: pass
- frontend/user-h5
  - npm run build: pass
  - npm run e2e:mock: 2 passed / 0 skipped / 0 failed
  - npm run e2e:integration: 4 passed / 5 skipped / 0 failed
  - npm run e2e:integration:strict: expected fail-fast without backend (5 failed / 4 passed)
- user-h5 E2E scripts are unified to `npx playwright ...` for better Windows PowerShell compatibility.

## 10. 2026-03-06 Element Plus CSS Snapshot
- Element Plus styles are now loaded per component instead of `element-plus/dist/index.css`.
- Latest bundle CSS sizes:
  - user-h5: `140.55 kB`
  - admin: `209.53 kB`
  - merchant: `205.18 kB`
- Regression checks:
  - `frontend/admin`: `npm run type-check`, `npx vite build`
  - `frontend/merchant`: `npm run type-check`, `npx vite build`
  - `frontend/user-h5`: `npm run build`, `npm run e2e:mock`

## 11. 2026-03-06 Frontend Toolchain Snapshot
- `frontend/admin`: `npm audit` clean
- `frontend/merchant`: `npm audit` clean
- `frontend/user-h5`: upgraded to `vite 7.3.1` / `@vitejs/plugin-vue 6.0.4`, `npm audit` clean
- `user-h5` build and mock E2E no longer print the Sass legacy JS API warning.

## 12. 2026-03-06 Backend Verification Snapshot
- `.\maven\bin\mvn.cmd -f backend/pom.xml -DskipTests compile`: pass
- `.\maven\bin\mvn.cmd -f backend/pom.xml test`: covered by latest `clean verify` pass (`265/265`)
- `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`265/265`)
- Backend compile/test logs no longer show:
  - MySQL Connector/J relocation warning
  - javac annotation processing future warning
  - Mockito / ByteBuddy dynamic agent warning
- Backend service test coverage was extended with `PaymentServiceImplTest` for payment success/rejection/status-query paths.
- Backend service test coverage was further extended with `UserServiceImplTest` for register/login/profile/password/avatar parse, and avatar IO fallback paths.
- Backend service test coverage was further extended with `CartServiceImplTest` for stock/quantity/count paths.
- Backend service test coverage was further extended with `ProductServiceImplTest` for cache-hit/cache-miss/fallback/invalidation paths.
- Backend service test coverage was further extended with `OrderServiceImplLifecycleTest` for cancel/complete/delete/reorder/detail/list paths.
- Backend service test coverage was further extended with `OrderServiceImplSubmitGuardTest` for empty-cart/address/product/coupon/stock guard paths.
- Backend service test coverage was further extended with `OrderServiceImplCouponEdgeTest` for coupon availability/time-window/type/rate/cap paths.
- Backend service test coverage was further extended with `BackofficeAuthServiceImplTest` for admin info, merchant account guards, merchant profile mapping, and merchant profile update trim/ignore paths.
- Backend service test coverage was further extended with `ProductServiceImplTest` for category-list cache hit/miss/fallback, merchant-list mapping, new/hot list paths, state toggles, and missing-product delete guard paths.
- Backend service test coverage was further extended again with `UserServiceImplTest` for current-user profile flows, admin-side info/update paths, and avatar validation/IO error branches.
- Backend controller test coverage was extended with `AdminAuthControllerTest` and `PaymentControllerTest` using standalone `MockMvc`.
- Backend controller test coverage was further extended with `AddressControllerTest` and `OrderControllerTest` using standalone `MockMvc`.
- Backend controller test coverage was further extended with `CartControllerTest`, `CouponControllerTest`, and `UserCenterControllerTest` using standalone `MockMvc`.
- Backend controller test coverage was further extended with `ReviewControllerTest`, `UserProductControllerTest`, and `UserCategoryControllerTest` using standalone `MockMvc`.
- Backend controller test coverage was further extended with `MerchantAuthControllerTest`, `MerchantOrderControllerTest`, `CommonControllerTest`, and `UserControllerTest` using standalone `MockMvc`.
- Backend controller test coverage was further extended with `AdminCategoryControllerTest`, `AdminProductControllerTest`, and `AdminOrderControllerTest` using standalone `MockMvc`.
- Validation failures are now normalized by `GlobalExceptionHandler` as `HTTP 400 + Result.error(400, ...)`, while business exceptions remain `HTTP 200 + Result.error(...)`.
- Backend controller validation coverage now also includes merchant/user query and path parameter `400` paths in `MerchantOrderControllerTest`, `UserProductControllerTest`, `UserCategoryControllerTest`, `AddressControllerTest`, `PaymentControllerTest`, and `CartControllerTest`.
- Backend web-boundary coverage now also includes `GlobalExceptionHandlerTest`, `JwtTokenInterceptorTest`, `SecurityHeadersFilterTest`, `JwtConfigurationTest`, `RedisConfigurationTest`, `MyBatisPlusConfigTest`, `TaskConfigurationTest`, and `WebMvcConfigurationTest`.
- Frontend `request.ts` interceptors in `admin` / `merchant` / `user-h5` now normalize `4xx/5xx` responses to `Error(message)`, so page-level catch branches keep receiving business-readable messages.
- Frontend views now route request failures through shared `showRequestError` helpers, so interceptor-level and page-level error toasts share one dedupe window instead of double popping.
- JaCoCo report is now generated at `backend/sky-server/target/site/jacoco/index.html`.
- Current `com.sky.service.impl` coverage gate baseline:
  - `LINE`: `89.90%`
  - `BRANCH`: `73.63%`
  - enforced minimum: `85% / 66%`
- Current targeted controller gate baseline:
  - `UserController`: `100.00%`
  - `AdminAuthController`: `100.00%`
  - `AdminCategoryController`: `100.00%`
  - `AdminMerchantController`: `100.00%`
  - `AdminOrderController`: `100.00%`
  - `AdminProductController`: `100.00%`
  - `AddressController`: `100.00%`
  - `CartController`: `100.00%`
  - `CouponController`: `100.00%`
  - `CommonController`: `100.00%`
  - `MerchantAuthController`: `100.00%`
  - `MerchantCategoryController`: `100.00%`
  - `MerchantOrderController`: `100.00%`
  - `MerchantProductController`: `100.00%`
  - `OrderController`: `100.00%`
  - `PaymentController`: `100.00%`
  - `ReviewController`: `100.00%`
  - `UserCategoryController`: `100.00%`
  - `UserCenterController`: `100.00%`
  - `UserProductController`: `100.00%`
  - targeted controller `BRANCH = 100%` rule remains enabled and the latest `verify` still passes under it
  - targeted controller scope now covers all current backend controller classes
  - current line floor: targeted controller set is at `100.00%`
  - enforced minimum: targeted controller per-class `LINE = 100%`, `BRANCH = 100%`
  - dedicated `CommonController` gate: per-class `LINE = 100%`, `BRANCH = 100%`
- Current targeted runtime-boundary gate baseline:
  - `JwtConfiguration`: `100.00%`
  - `MyBatisPlusConfig`: `100.00%`
  - `RedisConfiguration`: `100.00%`
  - `SecurityHeadersFilter`: `100.00%`
  - `TaskConfiguration`: `100.00%`
  - `WebMvcConfiguration`: `100.00%`
  - `GlobalExceptionHandler`: `100.00%`
  - `JwtTokenInterceptor`: `100.00%`
- Latest backend verify snapshot after full controller-scope closure:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify`: pass (`341/341`)
  - merchant runtime endpoints validated:
    - `GET /merchant/order/stats`: `200`
    - `GET /merchant/product/list?page=1&pageSize=5`: `200`
    - `GET /merchant/category/list`: `200`
  - admin runtime endpoints validated:
    - `GET /admin/order/stats`: `200`
    - `GET /admin/merchant/list?page=1&pageSize=5`: `200`
  - enforced minimum: targeted runtime-boundary per-class `LINE = 100%`, `BRANCH = 100%`
- Current handler/interceptor branch baseline:
  - `GlobalExceptionHandler`: `100.00%`
  - `WebMvcConfiguration`: `100.00%`
  - `JwtTokenInterceptor`: `100.00%`



