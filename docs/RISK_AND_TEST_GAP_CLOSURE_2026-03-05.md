# 鑻嶇┕澶栧崠 ProMax 鍓╀綑椋庨櫓涓庢祴璇曠己鍙ｉ棴鐜褰曪紙2026-03-05锛?
## 1. 闂幆鑼冨洿
- 淇閬楃暀娴嬭瘯闂锛岀‘淇濆悗绔牳蹇冩祴璇曠ǔ瀹氶€氳繃銆?- 琛ラ綈 User H5 鏋勫缓閾捐矾锛堝惈 `vue-tsc`锛変笌 E2E 鎵ц楠岃瘉銆?- 瀹屾垚涓夌鍓嶇鏋勫缓鍥炲綊楠岃瘉锛坅dmin / merchant / user-h5锛夈€?- 娓呯悊鏈疆浜х敓鐨勪复鏃朵骇鐗╋紝淇濇寔浠撳簱鏁存磥鍙淮鎶ゃ€?
## 2. 鏈宸插畬鎴愬彉鏇?
### 2.1 鍚庣娴嬭瘯淇
- 淇 `OrderServiceImplCouponTest` 鐨?Mockito matcher 娣风敤闂锛?  - `useCoupon(userCouponId, anyString())` -> `useCoupon(eq(userCouponId), anyString())`
  - 澧炲姞 `eq` 闈欐€佸鍏?- 鏂囦欢锛?  - `backend/sky-server/src/test/java/com/sky/service/impl/OrderServiceImplCouponTest.java`

### 2.2 User H5 鏋勫缓閾捐矾琛ラ綈
- 鍗囩骇 `vue-tsc` 鐗堟湰锛屾秷闄?Node 24 鐜涓嬫棫鐗?`vue-tsc` 鐨勬瀯寤轰腑鏂€?- 淇鏋勫缓鏆撮湶鐨勭被鍨嬮棶棰橈細
  - 澧炲姞 `vite/client` 绫诲瀷澹版槑鏂囦欢
  - 璋冩暣 Axios 鍝嶅簲鎷︽埅鍣ㄨ繑鍥炵被鍨嬪０鏄庯紝鍏煎褰撳墠椤圭洰灏佽鏂瑰紡
- 鏂囦欢锛?  - `frontend/user-h5/package.json`
  - `frontend/user-h5/src/api/request.ts`
  - `frontend/user-h5/src/vite-env.d.ts`

### 2.3 鏂囨。鏇存柊
- 鏂板鏈棴鐜枃妗ｏ紙鏈枃浠讹級銆?- 鍦ㄧ粨鏋勬竻鐞嗘枃妗ｄ腑杩藉姞 2026-03-05 璺熻繘鏉＄洰銆?- 鏂囦欢锛?  - `docs/RISK_AND_TEST_GAP_CLOSURE_2026-03-05.md`
  - `docs/STRUCTURE_AND_CLEANUP_2026-03-04.md`

## 3. 楠岃瘉缁撴灉

### 3.1 鍚庣
- `.\maven\bin\mvn.cmd -f backend/pom.xml -DskipTests compile`锛氶€氳繃
- `.\maven\bin\mvn.cmd -f backend/pom.xml test`锛氶€氳繃锛?8/78锛?
### 3.2 鍓嶇鏋勫缓
- `frontend/user-h5`锛?  - `npm run build`锛氶€氳繃锛坄vue-tsc + vite build` 鍏ㄩ摼璺€氳繃锛?- `frontend/admin`锛?  - `npx vite build`锛氶€氳繃
- `frontend/merchant`锛?  - `npx vite build`锛氶€氳繃

### 3.3 E2E锛圲ser H5锛?- `npx playwright test --reporter=line`锛氭墽琛屼袱娆★紝缁撴灉涓€鑷?- 缁撴灉锛歚4 passed / 5 skipped`
- 璇存槑锛歚skipped` 鐢ㄤ緥涓轰緷璧栨湰鍦板悗绔笌娴嬭瘯鏁版嵁鐨勯泦鎴愰摼璺紝鏈嚭鐜?`failed`銆?
## 4. 鍓╀綑椋庨櫓锛堝凡鏀舵暃锛?
### 4.1 鍓嶇鍖呬綋绉憡璀?- 涓夌鏋勫缓浠嶆湁 >500KB chunk 鍛婅锛堜富瑕?`element-plus` / `vendor`锛夈€?- 椋庨櫓绛夌骇锛氫腑锛堟€ц兘椋庨櫓锛屼笉褰卞搷鍔熻兘姝ｇ‘鎬э級銆?- 鍚庣画寤鸿锛?  - 娣卞寲鎸夐渶寮曞叆涓庡姩鎬佹媶鍖呯瓥鐣ワ紱
  - 缁撳悎椤甸潰璁块棶棰戞鍋氫簩娆″垎鍖呫€?
### 4.2 E2E 鐜渚濊禆
- 闆嗘垚 E2E 瀵规湰鍦?backend + DB/Redis + seed 鏁版嵁瀛樺湪渚濊禆銆?- 褰撳墠琛ㄧ幇涓?`skip` 鑰岄潪 `fail`锛屼笉褰卞搷浠ｇ爜姝ｇ‘鎬у垽鏂紝浣嗗奖鍝嶁€滃叏閾捐矾瑕嗙洊鐜団€濄€?- 鍚庣画寤鸿锛?  - 鍦?CI 鍥哄寲鍙惎鍔ㄧ殑娴嬭瘯鐜锛?  - 灏?mock 濂椾欢涓庣湡瀹炲悗绔泦鎴愬浠跺垎灞傛墽琛屽苟鍒嗗埆缁熻瑕嗙洊鐜囥€?
### 4.3 渚濊禆瀹夊叏鍛婅
- `npm install` 浠嶆姤鍛婇珮鍗辨紡娲烇紙admin/merchant/user-h5 鍧囨湁锛夈€?- 鍚庣画寤鸿锛氬湪鐙珛鍒嗘敮鎵ц `npm audit fix` 骞跺畬鏁村洖褰掋€?
## 5. 浜х墿娓呯悊缁撴灉
- 宸叉竻鐞嗙洰褰曪細
  - `backend/**/target`
  - `frontend/**/dist`
  - `frontend/**/node_modules`
  - `frontend/**/.npm-cache`
  - `frontend/user-h5/playwright-report`
  - `frontend/user-h5/test-results`

## 6. 缁撹
- 鏈疆鈥滃墿浣欓闄╀笌娴嬭瘯缂哄彛鈥濆凡瀹屾垚闂幆锛?  - 鍚庣鏍稿績娴嬭瘯閫氳繃锛?  - User H5 鏋勫缓鍏ㄩ摼璺€氳繃锛堝惈绫诲瀷妫€鏌ワ級锛?  - 涓夌鍓嶇鏋勫缓楠岃瘉閫氳繃锛?  - E2E 鏃犲け璐ワ紝鐜渚濊禆椤瑰凡鏄庣‘鏍囨敞锛?  - 浠撳簱宸插洖鍒板彲缁存姢鐨勫共鍑€婧愮爜鎬併€?
## 7. 2026-03-05 Incremental Follow-up
- Element Plus incremental loading landed for all three frontend apps:
  - `frontend/user-h5/src/main.ts`
  - `frontend/admin/src/main.ts`
  - `frontend/merchant/src/main.ts`
- Removed `app.use(ElementPlus)` full registration path and replaced with explicit component registration.
- Added extra Vite split rule for icon package:
  - `frontend/user-h5/vite.config.ts`
  - `frontend/admin/vite.config.ts`
  - `frontend/merchant/vite.config.ts`
- Objective: reduce `element-plus/vendor` large chunk pressure while keeping existing UI behavior unchanged.
- Incremental update (phase 2): migrated icon registration from global wildcard to app-level whitelists in:
  - `frontend/user-h5/src/main.ts`
  - `frontend/admin/src/main.ts`
  - `frontend/merchant/src/main.ts`
- Incremental update (phase 3): hardened E2E layering
  - Added `skipOrFail` runtime mode helper (`frontend/user-h5/e2e/utils/runtime-mode.ts`)
  - Tagged backend-dependent suites with `@integration`
  - CI integration job switched to `--grep "@integration"` with `PW_REQUIRE_BACKEND=true`
- Incremental update (phase 4): consolidated E2E scripts
  - Added `e2e:mock`, `e2e:integration`, `e2e:integration:strict` in `frontend/user-h5/package.json`
  - Added cross-platform strict runner: `frontend/user-h5/scripts/run-e2e-integration-strict.mjs`
  - CI switched to npm script invocations for mock/integration jobs
- Build guide updated with layered E2E commands (`e2e:mock`, `e2e:integration`, `e2e:integration:strict`).
- Incremental update (phase 5): dashboard `echarts` switched to async import in admin/merchant, with resize listener cleanup fixed via stable handlers.
- Incremental update (phase 5.1): added explicit `echarts` manual chunk split in admin/merchant Vite config.

## 8. 2026-03-05 Final verification snapshot (this round)
- Frontend build checks:
  - `frontend/admin`: `npm run type-check` pass, `npx vite build` pass
  - `frontend/merchant`: `npm run type-check` pass, `npx vite build` pass
  - `frontend/user-h5`: `npm run build` pass
- E2E layered checks:
  - `npm run e2e:mock`: `2 passed / 0 skipped / 0 failed`
  - `npm run e2e:integration`: `4 passed / 5 skipped / 0 failed`
  - `npm run e2e:integration:strict`: expected fail-fast without backend (`5 failed / 4 passed`)
- E2E strict runner hardening:
  - Updated `frontend/user-h5/scripts/run-e2e-integration-strict.mjs`
  - Windows path uses `cmd.exe /c` for stable child process startup
  - Added explicit startup error output when process launch fails
- Chunk optimization progress:
  - `admin`: `echarts` chunk reduced from `908.70 kB` to `372.17 kB`
  - `merchant`: `echarts` chunk reduced from `908.70 kB` to `316.09 kB`
  - No `>500 kB` chunk warning remained in latest admin/merchant builds
- Remaining risks:
  - `npm audit` high-severity vulnerabilities are still pending dedicated dependency upgrade and regression
  - Integration E2E still depends on backend + DB + Redis runtime and seed consistency
  - Sass legacy JS API deprecation warnings remain and should be handled in a separate styling-toolchain upgrade task

## 9. 2026-03-06 Element Plus CSS on-demand follow-up
- Replaced full `element-plus/dist/index.css` with per-app side-effect style entry files:
  - `frontend/admin/src/element-plus-styles.ts`
  - `frontend/merchant/src/element-plus-styles.ts`
  - `frontend/user-h5/src/element-plus-styles.ts`
- Updated app entry points:
  - `frontend/admin/src/main.ts`
  - `frontend/merchant/src/main.ts`
  - `frontend/user-h5/src/main.ts`
- Verification:
  - `frontend/admin`: `npm run type-check` pass, `npx vite build` pass
  - `frontend/merchant`: `npm run type-check` pass, `npx vite build` pass
  - `frontend/user-h5`: `npm run build` pass, `npm run e2e:mock` pass (`2 passed`)
- CSS chunk reduction:
  - `user-h5`: `element-plus` CSS `349.80 kB -> 140.55 kB`
  - `admin`: `element-plus` CSS `349.58 kB -> 209.53 kB`
  - `merchant`: `element-plus` CSS `349.58 kB -> 205.18 kB`
- Remaining follow-up:
  - Sass legacy JS API warnings still appear during `user-h5` build/E2E web server startup
  - Dependency vulnerability cleanup is still a separate task from bundle optimization

## 10. 2026-03-06 Sass warning + npm audit closure
- `user-h5` Sass legacy warning closed:
  - Updated `frontend/user-h5/vite.config.ts`
  - Switched SCSS compiler API to `modern`
  - Added `silenceDeprecations: ['legacy-js-api']` as defensive fallback
- `user-h5` dependency baseline upgraded:
  - `vite`: `^5.0.0 -> ^7.3.1`
  - `@vitejs/plugin-vue`: `^5.0.0 -> ^6.0.4`
  - `@types/node`: `^20.0.0 -> ^24.10.13`
- `admin/merchant` audit surface reduced:
  - Removed `vite-plugin-vue-devtools` from both Vite configs and dependency trees
- Final audit status:
  - `frontend/admin`: `0 vulnerabilities`
  - `frontend/merchant`: `0 vulnerabilities`
  - `frontend/user-h5`: `0 vulnerabilities`
- Final verification:
  - `frontend/admin`: `npm run type-check`, `npx vite build`
  - `frontend/merchant`: `npm run type-check`, `npx vite build`
  - `frontend/user-h5`: `npm run build`, `npm run e2e:mock`
- Residual note:
  - No unresolved frontend `npm audit` vulnerability remained after this round

## 11. 2026-03-06 Backend build warning closure
- MySQL driver relocation warning closed:
  - `backend/sky-server/pom.xml`
  - migrated dependency coordinates from `mysql:mysql-connector-java` to `com.mysql:mysql-connector-j`
- Lombok annotation processor warning closed:
  - `backend/pom.xml`
  - explicit `annotationProcessorPaths` added to `maven-compiler-plugin`
- Mockito / ByteBuddy test JVM warning closed:
  - `backend/pom.xml`
  - added Surefire `argLine` with `-XX:+EnableDynamicAgentLoading -Xshare:off`
- Test unchecked warning closed:
  - `backend/sky-server/src/test/java/com/sky/service/impl/BackofficeOrderServiceImplTest.java`
  - replaced raw `Page.class` matcher with typed matcher
- Final verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml -DskipTests compile`: pass
  - `.\maven\bin\mvn.cmd -f backend/pom.xml test`: pass (`155/155`)

## 12. 2026-03-06 Backend payment test coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/PaymentServiceImplTest.java`
- Covered behaviors:
  - successful mock payment writes payment record and advances order status
  - cross-user / missing-order payment requests are rejected
  - non-pending orders cannot be paid again
  - payment status query returns current order payment snapshot
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml test`: pass (`155/155`)

## 13. 2026-03-06 Backend user-service test coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/UserServiceImplTest.java`
- Covered behaviors:
  - register hashes password and returns login token payload
  - duplicate username registration is rejected
  - password change success updates stored hash
  - password confirmation mismatch is rejected
  - avatar upload persists decoded image and returns accessible URL
  - oversized avatar payload is rejected before persistence
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean test`: pass (`155/155`)

## 14. 2026-03-06 Backend cart-service test coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/CartServiceImplTest.java`
- Covered behaviors:
  - adding a valid new cart item inserts normalized cart data
  - adding an existing item merges quantity through mapper increment path
  - insufficient stock is rejected before cart mutation
  - updating quantity to zero deletes the cart item
  - updating quantity to positive value persists the new quantity
  - cart count query falls back to `0` when mapper returns `null`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml test`: pass (`155/155`)

## 15. 2026-03-06 Backend product-service test coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/ProductServiceImplTest.java`
- Covered behaviors:
  - add-product default flag initialization
  - cached product detail hit without DB fallback
  - cache-miss product detail load and Redis write-back
  - recommend-list fallback to latest products when primary query fails
  - update-product invalidates detail and list caches
  - delete-product marks logical delete and invalidates caches
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean test`: pass (`155/155`)

## 16. 2026-03-06 Backend JaCoCo coverage gate
- Added JaCoCo report generation and package-level coverage check:
  - `backend/pom.xml`
  - `backend/sky-server/pom.xml`
- Added CI artifact upload and switched backend validation step from `test` to `verify`:
  - `.github/workflows/ci.yml`
- Gate scope:
  - package: `com.sky.service.impl`
  - line coverage minimum: `64%`
  - branch coverage minimum: `49%`
- Current local baseline:
  - `LINE`: `64.97%`
  - `BRANCH`: `49.16%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass
  - JaCoCo `check`: `All coverage checks have been met.`

## 17. 2026-03-06 Backend category-service test coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/CategoryServiceImplTest.java`
- Covered behaviors:
  - add-category default field initialization
  - delete-category guard when products still exist
  - detail cache hit / cache miss write-back
  - merchant list fallback when sort-based query fails
  - status update invalidates detail/list caches
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage impact on `com.sky.service.impl`:
  - `LINE`: `41.43% -> 47.08%`
  - `BRANCH`: `31.01% -> 32.91%`

## 18. 2026-03-06 Backend user-address-service test coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/UserAddressServiceImplTest.java`
- Covered behaviors:
  - first address auto-promotes to default
  - update-address backfills default address when none remains
  - deleting default address promotes next available address
  - set-default clears previous default and persists new flag
  - missing address detail throws
  - address list query returns mapper data
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage impact on `com.sky.service.impl`:
  - `LINE`: `47.08% -> 53.01%`
  - `BRANCH`: `32.91% -> 36.29%`

## 19. 2026-03-06 Backend review-service test coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/ReviewServiceImplTest.java`
- Covered behaviors:
  - completed-order review submission success
  - non-completed order rejection
  - duplicate review rejection
  - review detail image split
  - product review list image split
  - user review list image split
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage impact on `com.sky.service.impl`:
  - `LINE`: `53.01% -> 56.26%`
  - `BRANCH`: `36.29% -> 39.45%`

## 20. 2026-03-06 Backend order-service lifecycle coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/OrderServiceImplLifecycleTest.java`
- Covered behaviors:
  - pending-payment cancel restores stock and persists cancel reason
  - delivering order completion success
  - delete rejection for non-terminal status and delete success for completed order
  - reorder replays each order detail into cart service
  - order detail view maps merchant and item list
  - order status list trims details to first two items and maps status text
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage impact on `com.sky.service.impl`:
  - `LINE`: `56.26% -> 63.11%`
  - `BRANCH`: `39.45% -> 44.51%`

## 21. 2026-03-06 Backend order-service submit guard coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/OrderServiceImplSubmitGuardTest.java`
- Covered behaviors:
  - empty selected-cart rejection
  - merchant mismatch rejection
  - missing address rejection
  - deleted / disabled / insufficient-stock product rejection
  - no-coupon success path with default zero delivery fee
  - coupon state-change rejection after order save
  - stock decrease failure rejection after detail insert
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage impact on `com.sky.service.impl`:
  - `LINE`: `63.11% -> 63.95%`
  - `BRANCH`: `44.51% -> 46.84%`

## 22. 2026-03-06 Backend order-service coupon edge coverage follow-up
- Added new unit test file:
  - `backend/sky-server/src/test/java/com/sky/service/impl/OrderServiceImplCouponEdgeTest.java`
- Covered behaviors:
  - unusable coupon rejection
  - disabled / not-started / expired coupon rejection
  - invalid discount-rate config rejection
  - unsupported coupon type rejection
  - discount coupon rate success path
  - full-reduction discount cap at cart total
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage impact on `com.sky.service.impl`:
  - `LINE`: `63.95% -> 64.97%`
  - `BRANCH`: `46.84% -> 49.16%`

## 23. 2026-03-06 Backend controller-layer MockMvc follow-up
- Added new controller test files:
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminAuthControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/PaymentControllerTest.java`
- Covered behaviors:
  - admin login success / business exception / current validation contract
  - admin info response mapping
  - payment mock success with `BaseContext` user binding
  - payment status query delegation
  - payment business exception / current validation contract
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Contract note:
  - request-body validation exceptions are currently wrapped by `GlobalExceptionHandler` into `Result.error(...)` and still return HTTP `200`

## 24. 2026-03-06 Backend user controller MockMvc expansion
- Added new controller test files:
  - `backend/sky-server/src/test/java/com/sky/controller/user/AddressControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/OrderControllerTest.java`
- Covered behaviors:
  - address add/update/delete/list/default/set-default/detail delegation
  - address business-exception mapping
  - order submit/detail/list/list-by-status/cancel/complete/delete/reorder delegation
  - current order-submit validation contract through `GlobalExceptionHandler`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Contract note:
  - request-body validation exceptions still return wrapped `Result.error(...)` with HTTP `200`

## 25. 2026-03-06 Backend shopping and profile controller MockMvc hardening
- Added new controller test files:
  - `backend/sky-server/src/test/java/com/sky/controller/user/CartControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/CouponControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserCenterControllerTest.java`
- Covered behaviors:
  - cart add/list/update/delete/clear/select/count/list-selected delegation
  - cart request-body validation contract and business-exception mapping
  - coupon active-list/receive/my/used delegation and exception mapping
  - user-center info/update/password/avatar delegation
  - user-center update/password validation contract and avatar exception mapping
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage gate follow-up:
  - kept `com.sky.service.impl` gate at `LINE >= 64%`, `BRANCH >= 49%`
  - added targeted controller class gate: targeted controller per-class `LINE >= 83%`
  - current targeted controller baseline:
    - `AdminAuthController`: `100.00%`
    - `AddressController`: `93.33%`
    - `CartController`: `94.74%`
    - `CouponController`: `87.50%`
    - `OrderController`: `94.12%`
    - `PaymentController`: `100.00%`
    - `UserCenterController`: `100.00%`
- Contract note:
  - request-body validation exceptions still return wrapped `Result.error(...)` with HTTP `200`

## 26. 2026-03-06 Backend review and catalog controller MockMvc completion
- Added new controller test files:
  - `backend/sky-server/src/test/java/com/sky/controller/user/ReviewControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserCategoryControllerTest.java`
- Covered behaviors:
  - review submit/order/product/my delegation
  - review submit validation contract and my-review exception mapping
  - product detail/category-list/recommend/new/hot response contract
  - product default-limit delegation and hot-list exception mapping
  - category list response contract and exception mapping
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage gate follow-up:
  - kept `com.sky.service.impl` gate at `LINE >= 64%`, `BRANCH >= 49%`
  - expanded targeted controller class gate to include review/product/category controllers
  - targeted controller per-class gate aligned to real floor: `LINE >= 83%`
  - current targeted controller baseline:
    - `AdminAuthController`: `100.00%`
    - `AddressController`: `93.33%`
    - `CartController`: `94.74%`
    - `CouponController`: `87.50%`
    - `OrderController`: `94.12%`
    - `PaymentController`: `100.00%`
    - `ReviewController`: `85.71%`
    - `UserCategoryController`: `100.00%`
    - `UserCenterController`: `100.00%`
    - `UserProductController`: `83.33%`
- Contract note:
  - request-body validation exceptions still return wrapped `Result.error(...)` with HTTP `200`

## 27. 2026-03-06 Backend merchant and common controller MockMvc completion
- Added new controller test files:
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantAuthControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantOrderControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/common/CommonControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/UserControllerTest.java`
- Covered behaviors:
  - merchant login/info/update response contract and exception mapping
  - merchant order list/detail/delivery/complete/reject response contract
  - common upload/upload-image/download response contract
  - legacy user register/login/info/update response contract
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`155/155`)
- Coverage gate follow-up:
  - kept `com.sky.service.impl` gate at `LINE >= 64%`, `BRANCH >= 49%`
  - expanded targeted controller class gate to include legacy user/common/merchant controllers
  - targeted controller per-class gate remains `LINE >= 83%`
  - current targeted controller baseline:
    - `UserController`: `100.00%`
    - `AdminAuthController`: `100.00%`
    - `AddressController`: `93.33%`
    - `CartController`: `94.74%`
    - `CouponController`: `87.50%`
    - `CommonController`: `84.62%`
    - `MerchantAuthController`: `100.00%`
    - `MerchantOrderController`: `85.71%`
    - `OrderController`: `94.12%`
    - `PaymentController`: `100.00%`
    - `ReviewController`: `85.71%`
    - `UserCategoryController`: `100.00%`
    - `UserCenterController`: `100.00%`
    - `UserProductController`: `83.33%`
- Contract note:
  - validation failures still return wrapped `Result.error(...)` with HTTP `200`

## 28. 2026-03-06 Backend admin controller MockMvc completion
- Added new controller test files:
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminCategoryControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminOrderControllerTest.java`
- Covered:
  - admin category add/update/delete/detail/list/status response contract
  - admin product add/update/delete/detail/list/status/recommend/new/hot response contract
  - admin order list/detail response contract, including default paging delegation
  - category/product validation failure contract and admin order business-exception mapping
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`176/176`)
- Coverage gate follow-up:
  - kept `com.sky.service.impl` gate at `LINE >= 64%`, `BRANCH >= 49%`
  - expanded targeted controller class gate to include all remaining admin controllers
  - targeted controller per-class gate remains `LINE >= 83%`
  - current targeted controller baseline:
    - `UserController`: `100.00%`
    - `AdminAuthController`: `100.00%`
    - `AdminCategoryController`: `85.71%`
    - `AdminOrderController`: `100.00%`
    - `AdminProductController`: `90.00%`
    - `AddressController`: `93.33%`
    - `CartController`: `94.74%`
    - `CouponController`: `87.50%`
    - `CommonController`: `84.62%`
    - `MerchantAuthController`: `100.00%`
    - `MerchantOrderController`: `85.71%`
    - `OrderController`: `94.12%`
    - `PaymentController`: `100.00%`
    - `ReviewController`: `85.71%`
    - `UserCategoryController`: `100.00%`
    - `UserCenterController`: `100.00%`
    - `UserProductController`: `83.33%`
- Contract note:
  - this section locked the then-current controller baseline before validation contract normalization

## 29. 2026-03-07 Validation contract normalization
- Updated:
  - `backend/sky-server/src/main/java/com/sky/handler/GlobalExceptionHandler.java`
  - `frontend/admin/src/api/request.ts`
  - `frontend/merchant/src/api/request.ts`
  - `frontend/user-h5/src/api/request.ts`
- Changed contract:
  - request-body validation failures now return `HTTP 400 + Result.error(400, ...)`
  - parameter binding/type/missing-parameter errors now also return `HTTP 400 + Result.error(400, ...)`
  - business exceptions remain `HTTP 200 + Result.error(...)`
- Synced tests:
  - updated controller validation assertions in admin / merchant / user controller `MockMvc` suites from `HTTP 200 + code 500` to `HTTP 400 + code 400`
- Frontend follow-up:
  - normalized `4xx/5xx` interceptor rejections to `Error(message)` in all three frontends so page-level `catch` logic continues to receive readable server messages
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`176/176`)
  - `frontend/admin cmd /c npx vite build`: pass
  - `frontend/merchant cmd /c npx vite build`: pass
  - `frontend/user-h5 cmd /c npm run build`: pass

## 30. 2026-03-07 Frontend request-error dedupe and extra 400-path coverage
- Updated:
  - `frontend/admin/src/utils/request-error.ts`
  - `frontend/merchant/src/utils/request-error.ts`
  - `frontend/user-h5/src/utils/request-error.ts`
  - `frontend/admin/src/api/request.ts`
  - `frontend/merchant/src/api/request.ts`
  - `frontend/user-h5/src/api/request.ts`
- Frontend change:
  - page-level request catches now use shared `showRequestError(...)`
  - interceptor and view-layer toasts now share one dedupe window, preventing duplicate error popups for the same request failure
- Backend test follow-up:
  - added missing-parameter `400` assertion in `AdminCategoryControllerTest`
  - added type-mismatch `400` assertion in `AdminOrderControllerTest`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`178/178`)
  - `frontend/admin cmd /c npx vite build`: pass
  - `frontend/merchant cmd /c npx vite build`: pass
  - `frontend/user-h5 cmd /c npm run build`: pass

## 31. 2026-03-07 Merchant/User query-path 400 coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantOrderControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserCategoryControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/AddressControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/PaymentControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/CartControllerTest.java`
- Added assertions:
  - invalid merchant order `page` type now returns `HTTP 400 + code 400`
  - missing `categoryId` and `merchantId` query parameters now return `HTTP 400 + code 400`
  - invalid `addressId` and `orderId` path/query parameter types now return `HTTP 400 + code 400`
  - missing `selected` request parameter now returns `HTTP 400 + code 400`
- Coverage effect:
  - validation contract coverage is no longer concentrated in admin-side tests; merchant/user query and path parameter error branches are now locked too
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`184/184`)

## 32. 2026-03-07 Web-boundary coverage expansion and gate
- Updated:
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/src/test/java/com/sky/interceptor/JwtTokenInterceptorTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/SecurityHeadersFilterTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/JwtConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/RedisConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/MyBatisPlusConfigTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - `GlobalExceptionHandler` direct business/SQL/unexpected/400 response assertions
  - `JwtTokenInterceptor` bearer-missing, token-invalid, token-valid, and context-clear lifecycle assertions
  - `SecurityHeadersFilter` standard header, HSTS, and disabled-mode assertions
  - `JwtConfiguration`, `RedisConfiguration`, and `MyBatisPlusConfig` bean/configuration smoke coverage
- Gate change:
  - JaCoCo now enforces targeted runtime-boundary classes with per-class `LINE = 100%`
  - scoped classes:
    - `JwtConfiguration`
    - `MyBatisPlusConfig`
    - `RedisConfiguration`
    - `SecurityHeadersFilter`
    - `JwtTokenInterceptor`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`200/200`)

## 33. 2026-03-07 WebMvc/Task config coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/config/WebMvcConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/TaskConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - `WebMvcConfiguration` now covers interceptor registration, message-converter insertion, upload resource mapping, wildcard CORS, and explicit-origin CORS
  - `TaskConfiguration` constructor and `@EnableScheduling` contract are now smoke-covered
  - `GlobalExceptionHandler` direct coverage now also includes bind/constraint/type-mismatch/unreadable-body branches
- Gate change:
  - runtime-boundary `LINE = 100%` gate now also includes:
    - `TaskConfiguration`
    - `WebMvcConfiguration`
- Current web-boundary baseline:
  - `GlobalExceptionHandler`: `97.22%` line / `64.29%` branch
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`211/211`)

## 34. 2026-03-07 GlobalExceptionHandler full line coverage gate
- Updated:
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - direct `MethodArgumentNotValidException` assertion
  - bind fallback path when field-error message is blank
  - remaining helper fallback lines needed to push `GlobalExceptionHandler` to `LINE = 100%`
- Gate change:
  - targeted runtime-boundary `LINE = 100%` gate now also includes `GlobalExceptionHandler`
- Current branch baseline:
  - `GlobalExceptionHandler`: `71.43%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`213/213`)

## 35. 2026-03-07 Runtime-boundary full branch coverage gate
- Updated:
  - `backend/sky-server/src/test/java/com/sky/config/WebMvcConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/src/test/java/com/sky/interceptor/JwtTokenInterceptorTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - `WebMvcConfiguration` now also locks blank-origin fallback to wildcard and single explicit-origin CORS branches
  - `JwtTokenInterceptor` now also locks malformed `Authorization` header rejection before JWT verification
  - `GlobalExceptionHandler` now also locks short duplicate-SQL fallback, null SQL message fallback, bind-without-field-error fallback, and validation-without-message fallback
- Gate change:
  - targeted runtime-boundary classes now require per-class `LINE = 100%` and `BRANCH = 100%`
- Current branch baseline:
  - `GlobalExceptionHandler`: `100.00%`
  - `WebMvcConfiguration`: `100.00%`
  - `JwtTokenInterceptor`: `100.00%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`220/220`)

## 36. 2026-03-07 CommonController full coverage gate
- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/common/CommonControllerTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - upload path now locks missing-directory creation before file save
  - upload path now locks `IOException` fallback without going through `MockMvc`
  - download path now locks missing-file swallow/log branch
- Gate change:
  - `CommonController` now has a dedicated per-class gate: `LINE = 100%`, `BRANCH = 100%`
- Current baseline:
  - `CommonController`: `100.00%` line / `100.00%` branch
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`223/223`)

## 37. 2026-03-07 BackofficeAuth service coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/BackofficeAuthServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - admin info response mapping
  - blank merchant account rejection without mapper lookup
  - merchant password error branch
  - merchant profile query success and deleted-account rejection
  - merchant profile update trim/persist path and blank/null ignore path
- Coverage impact:
  - `BackofficeAuthServiceImpl`: `45.05% -> 98.90%` line
  - `BackofficeAuthServiceImpl`: `20.00% -> 80.00%` branch
  - `com.sky.service.impl`: `64.97% -> 69.51%` line
  - `com.sky.service.impl`: `49.16% -> 55.49%` branch
- Gate change:
  - `com.sky.service.impl` minimum raised from `64% / 49%` to `69% / 55%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`230/230`)

## 38. 2026-03-07 ProductService coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/ProductServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - product-detail miss path when mapper returns null
  - category-list cache hit, null-list cache write-back, and exception fallback
  - merchant-list VO mapping
  - `listNew` default-limit fallback and `listHot` cache-hit path
  - `updateStatus` / `updateRecommend` / `updateNew` / `updateHot` cache invalidation paths
  - delete-missing guard branch
- Coverage impact:
  - `ProductServiceImpl`: `36.72% -> 80.79%` line
  - `ProductServiceImpl`: `28.57% -> 54.76%` branch
  - `com.sky.service.impl`: `69.51% -> 76.74%` line
  - `com.sky.service.impl`: `55.49% -> 57.81%` branch
- Gate change:
  - `com.sky.service.impl` minimum raised from `69% / 55%` to `76% / 57%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`242/242`)

## 39. 2026-03-07 UserService coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/UserServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - phone-duplicate registration rejection
  - login success, account-missing, password-error, and disabled-account branches
  - current-user info query/update success and missing-user branches
  - admin-side user info query/update success and missing-user branches
  - password-change missing-user and wrong-old-password branches
  - avatar blank input, malformed data URI, non-base64 data URI, unsupported mime, empty decode, default-prefix fallback, and file-write failure branches
- Coverage impact:
  - `UserServiceImpl`: `46.84% -> 96.20%` line
  - `UserServiceImpl`: `33.87% -> 85.48%` branch
  - `com.sky.service.impl`: `76.74% -> 83.97%` line
  - `com.sky.service.impl`: `57.81% -> 64.56%` branch
- Gate change:
  - `com.sky.service.impl` minimum raised from `76% / 57%` to `83% / 64%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`265/265`)

## 40. 2026-03-07 CartService and BackofficeOrder coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/CartServiceImplTest.java`
  - `backend/sky-server/src/test/java/com/sky/service/impl/BackofficeOrderServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - `CartServiceImpl`: product-missing, deleted, disabled, existing-quantity-overflow, explicit-selected insert, cart list, update guard branches, delete/clear/select helpers, selected-cart listing
  - `BackofficeOrderServiceImpl`: admin/merchant detail miss and success paths, merchant-ownership guards, pagination clamp/default paths, item truncation and empty-item paths, delivery/complete/reject status guards, default reject reason, status-text mapping, and private list-conversion branches
- Coverage impact:
  - `CartServiceImpl`: now `100.00%` line, `94.12%` branch
  - `BackofficeOrderServiceImpl`: now `100.00%` line, `94.64%` branch
  - `com.sky.service.impl`: `83.97% -> 89.90%` line
  - `com.sky.service.impl`: `64.56% -> 73.63%` branch
- Gate change:
  - `com.sky.service.impl` minimum raised from `83% / 64%` to `85% / 66%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify`: pass (`299/299`)

## 41. 2026-03-07 Targeted controller branch gate
- Updated:
  - `backend/sky-server/pom.xml`
- Gate change:
  - targeted controller class rule now enforces per-class `LINE >= 83%` and `BRANCH = 100%`
  - no controller test changes were required because the current targeted controller set already verifies at `100.00%` branch wherever JaCoCo reports branch counters
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify`: pass (`299/299`)

## 42. 2026-03-07 Targeted controller line uplift
- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/ReviewControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantOrderControllerTest.java`
  - `backend/sky-server/pom.xml`
- Added coverage:
  - `UserProductController`: `/hot` success path with default limit
  - `ReviewController`: `/my` success path with current user context
  - `MerchantOrderController`: `/reject/{orderId}` success path
- Coverage impact:
  - `UserProductController`: `83.33% -> 100.00%` line
  - `ReviewController`: `85.71% -> 100.00%` line
  - `MerchantOrderController`: `85.71% -> 100.00%` line
- Gate change:
  - targeted controller class minimum raised from `LINE >= 83%` to `LINE >= 85%`
  - targeted controller class `BRANCH = 100%` gate remains in place
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify`: pass (`302/302`)

## 2026-03-07 Follow-up

- Added backend runtime/admin coverage follow-up:
  - `AdminMerchantController`
  - `AdminMerchantControllerTest`
  - `AdminCategoryControllerTest` success-path coverage for `/status/{id}`
- Runtime gaps closed:
  - `GET /merchant/order/stats` -> `200`
  - `GET /merchant/product/list?page=1&pageSize=5` -> `200`
  - `GET /merchant/category/list` -> `200`
  - `GET /admin/order/stats` -> `200`
  - `GET /admin/merchant/list?page=1&pageSize=5` -> `200`
- Coverage/gate follow-up:
  - `AdminCategoryController`: `85.71% -> 100.00%` line
  - targeted controller class minimum raised from `LINE >= 85%` to `LINE >= 87%`
  - targeted controller class `BRANCH = 100%` gate remains in place
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify`: pass (`327/327`)

## 2026-03-08 Coupon controller uplift

- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/user/CouponControllerTest.java`
  - `backend/sky-server/pom.xml`
  - `BUILD_GUIDE.md`
  - `docs/CI_PIPELINE_2026-03-05.md`
  - `docs/RISK_AND_TEST_GAP_CLOSURE_2026-03-05.md`
  - `docs/STRUCTURE_AND_CLEANUP_2026-03-04.md`
- Coverage/gate follow-up:
  - added `/user/coupon/my/used` success-path coverage on top of the existing exception-path assertion
  - `CouponController`: `87.50% -> 100.00%` line
  - targeted controller class minimum raised from `LINE >= 87%` to `LINE >= 89%`
  - targeted controller class `BRANCH = 100%` gate remains in place
  - current targeted controller floor: `AdminProductController` at `90.00%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify`: pass (`328/328`)

## 2026-03-08 Targeted controller full-line closure

- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/AddressControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/CartControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/OrderControllerTest.java`
  - `backend/sky-server/pom.xml`
  - `BUILD_GUIDE.md`
  - `docs/CI_PIPELINE_2026-03-05.md`
  - `docs/RISK_AND_TEST_GAP_CLOSURE_2026-03-05.md`
  - `docs/STRUCTURE_AND_CLEANUP_2026-03-04.md`
- Coverage/gate follow-up:
  - `AdminProductController`: `90.00% -> 100.00%` line
  - `AddressController`: `93.33% -> 100.00%` line
  - `CartController`: `94.74% -> 100.00%` line
  - `OrderController`: `94.12% -> 100.00%` line
  - targeted controller class minimum raised from `LINE >= 89%` to `LINE = 100%`
  - targeted controller class `BRANCH = 100%` gate remains in place
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify`: pass (`332/332`)

## 2026-03-08 Full controller-scope closure

- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminMerchantControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantCategoryControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantProductControllerTest.java`
  - `backend/sky-server/pom.xml`
  - `BUILD_GUIDE.md`
  - `docs/CI_PIPELINE_2026-03-05.md`
  - `docs/RISK_AND_TEST_GAP_CLOSURE_2026-03-05.md`
  - `docs/STRUCTURE_AND_CLEANUP_2026-03-04.md`
- Coverage/gate follow-up:
  - `AdminMerchantController`: `98.31% -> 100.00%` line
  - `MerchantCategoryController`: `96.88% -> 100.00%` line
  - `MerchantProductController`: `92.86% -> 100.00%` line
  - targeted controller scope expanded to include all remaining backend controller classes
  - targeted controller per-class `LINE = 100%` gate still passes after the scope expansion
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify`: pass (`341/341`)
