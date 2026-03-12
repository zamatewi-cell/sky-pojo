# CI Pipeline (2026-03-05)

## 1. Added workflow

- File: `.github/workflows/ci.yml`
- Trigger:
  - `push`
  - `pull_request`
  - `workflow_dispatch`

## 2. Pipeline layers

1. `backend-tests`
- Run `mvn -f backend/pom.xml -DskipTests compile`
- Run `mvn -f backend/pom.xml verify`
- Upload `backend/sky-server/target/site/jacoco` as workflow artifact `backend-jacoco-report`

2. `frontend-builds` (matrix)
- `frontend/user-h5`: `npm ci && npm audit --audit-level=high && npm run build`
- `frontend/admin`: `npm ci && npm audit --audit-level=high && npm run build`
- `frontend/merchant`: `npm ci && npm audit --audit-level=high && npm run build`

3. `e2e-mock` (required)
- Install `chromium` via Playwright
- Run `npm run e2e:mock`
- Purpose: always-run deterministic checks without backend dependency

4. `e2e-integration` (optional/manual)
- Only runs when workflow is manually triggered with `run_e2e_integration=true`
- Brings up MySQL + Redis service containers
- Imports `backend/sql/init.sql` and `backend/sql/demo_data.sql`
- Starts backend via `spring-boot:run`
- Runs `npm run e2e:integration:strict`
- The strict script injects `PW_REQUIRE_BACKEND=true`, so environment/data issues fail fast instead of being skipped

## 3. E2E mock suite

- File: `frontend/user-h5/e2e/mock/basic-flow.spec.ts`
- Strategy:
  - Use `page.route` to mock category/product APIs
  - Validate menu render, search result, and navigation path
  - Tag test titles with `@mock` for CI split execution

## 4. How to run integration E2E in CI

1. Open Actions -> `CI` workflow
2. Click `Run workflow`
3. Set `run_e2e_integration` to `true`
4. Execute and review `e2e-integration-artifacts` when needed

## 5. Local PowerShell compatibility note

- `frontend/user-h5/package.json` now uses `npx playwright ...` for all E2E scripts.
- This avoids command resolution issues that can happen with direct `playwright` invocation in some Windows PowerShell environments.
- Recommended local commands:
  - `npm run e2e:mock`
  - `npm run e2e:integration`
  - `npm run e2e:integration:strict`

## 6. Frontend audit gate

- The `frontend-builds` matrix now enforces `npm audit --audit-level=high` before build.
- Purpose: keep high-severity dependency regressions from re-entering the frontend toolchain.

## 7. Backend coverage gate

- `backend/sky-server` now generates JaCoCo report during `verify`.
- CI backend job now uploads the report artifact as `backend-jacoco-report`.
- Current gate scope:
  - package: `com.sky.service.impl`
  - line coverage: `>= 85%`
  - branch coverage: `>= 66%`
- Current local baseline after latest service uplift:
  - `LINE`: `89.90%`
  - `BRANCH`: `73.63%`
  - targeted controller classes with per-class `LINE = 100%`, `BRANCH = 100%`:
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
    - current line floor: targeted controller set is at `100.00%`
    - targeted controller `BRANCH = 100%` rule remains enabled and the latest `verify` still passes under it
    - targeted controller scope now covers all current backend controller classes
  - dedicated controller gate:
    - `CommonController`: `LINE = 100.00%`, `BRANCH = 100.00%`
  - targeted runtime-boundary classes with per-class `LINE = 100%`, `BRANCH = 100%`:
    - `JwtConfiguration`: `100.00%`
    - `MyBatisPlusConfig`: `100.00%`
    - `RedisConfiguration`: `100.00%`
    - `SecurityHeadersFilter`: `100.00%`
    - `TaskConfiguration`: `100.00%`
    - `WebMvcConfiguration`: `100.00%`
    - `GlobalExceptionHandler`: `100.00%`
    - `JwtTokenInterceptor`: `100.00%`
  - current branch baselines:
    - `GlobalExceptionHandler`: `100.00%`
    - `WebMvcConfiguration`: `100.00%`
    - `JwtTokenInterceptor`: `100.00%`
- Current request/validation contract:
  - request-body and parameter validation failures return `HTTP 400 + Result.error(400, ...)`
  - business exceptions still return `HTTP 200 + Result.error(...)`
  - frontend `request.ts` interceptors normalize `4xx/5xx` payload messages into rejected `Error(message)`
  - frontend page-level request catches use shared `showRequestError` helpers, so duplicate toasts are deduped across interceptor and view layers
  - `MockMvc` coverage now also locks merchant/user missing-parameter and type-mismatch cases for `page`, `merchantId`, `categoryId`, `selected`, `addressId`, and `orderId`
- Latest local backend verify after the full controller-scope closure: `341/341`
- Latest browser-level endpoint verification:
  - merchant dashboard: `GET /merchant/order/stats` -> `200`
  - merchant products: `GET /merchant/product/list?page=1&pageSize=5` -> `200`
  - admin dashboard: `GET /admin/order/stats` -> `200`
  - admin merchants: `GET /admin/merchant/list?page=1&pageSize=5` -> `200`
