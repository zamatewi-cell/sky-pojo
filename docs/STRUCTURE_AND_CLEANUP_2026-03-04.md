# 鑻嶇┕澶栧崠 ProMax 缁撴瀯娓呯悊涓庣画寮€鍙戣褰曪紙2026-03-04锛?
## 1. 鐩爣涓庝緷鎹?- 渚濇嵁鏂囨。锛?  - `docs/IMPLEMENTATION_BLUEPRINT_2026-03-04.md`
  - `docs/TEST_ACCOUNTS.md`
- 鏈宸ヤ綔鐩爣锛?  - 瀵圭幇鏈変唬鐮佽繘琛屼竴鑷存€у鏌ュ苟琛ラ綈鍏抽敭涓氬姟閾捐矾銆?  - 娓呯悊鍐椾綑鏂囦欢涓庨噸澶嶅疄鐜帮紝淇濇寔浠撳簱缁撴瀯鍙淮鎶ゃ€?  - 鍦ㄦ竻鐞嗗悗瀹屾垚鏋勫缓/娴嬭瘯鍥炲綊锛岀‘淇濆姛鑳戒笉鍥為€€銆?
## 2. 鏈鍏抽敭瀹℃煡鍙戠幇
### 2.1 浼樻儬鍒搁摼璺瓨鍦ㄥ悗绔ā鍨嬩笌SQL涓嶄竴鑷?- `user_coupon` 鐩稿叧 Mapper 浣跨敤浜嗘棫瀛楁锛堝 `is_used` / `order_id` / `discount_amount`锛夛紝涓庡綋鍓?`init.sql` 涓嶄竴鑷达紙褰撳墠琛ㄧ粨鏋勪负 `status` / `order_no` / `amount`锛夈€?- 椋庨櫓锛氫紭鎯犲埜鏌ヨ銆佷娇鐢ㄣ€佹牳閿€鍦ㄨ繍琛屾椂鍙兘SQL鎶ラ敊鎴栭€昏緫鍋忓樊銆?
### 2.2 涓嬪崟鎶樻墸杩囧害淇′换鍓嶇
- 涓嬪崟浣跨敤 `discountAmount` 鏃讹紝鏈嶅姟绔湭鍋氬畬鏁存牳绠椾笌鍒告湁鏁堟€ч棴鐜牎楠屻€?- 椋庨櫓锛氬鎴风鍙瀯閫犳姌鎵ｉ噾棰濓紝瀵艰嚧璁㈠崟閲戦寮傚父銆?
### 2.3 鐢ㄦ埛澶村儚涓婁紶鏈湡姝ｈ惤鐩?- `updateAvatar` 浠呰繑鍥炴嫾鎺RL锛屾湭灏哹ase64鍐呭鍐欏叆纾佺洏銆?- 杩斿洖璺緞涓庨潤鎬佽祫婧愭槧灏勪笉涓€鑷达紙`/uploads` vs `/upload`锛夈€?- 椋庨櫓锛氬ご鍍忔洿鏂板悗鏃犳硶璁块棶瀹為檯鍥剧墖璧勬簮銆?
### 2.4 鍐椾綑鏂囦欢涓庢瀯寤轰骇鐗╂贩鏉?- 鍙戠幇鍘嗗彶娓呯悊澶囦唤鐩綍銆佹瀯寤轰骇鐗╃洰褰曘€佹棤瀹為檯浣跨敤鐨勮浆鍙戞枃浠躲€?- 椋庨櫓锛氫粨搴撳櫔闊冲ぇ锛屽鏌ヤ笌缁存姢鎴愭湰鍗囬珮銆?
## 3. 宸插畬鎴愪慨澶嶄笌缁撴瀯璋冩暣
### 3.1 浼樻儬鍒镐笌涓嬪崟闂幆
- 鏂板涓嬪崟鍙傛暟锛?  - `backend/sky-pojo/src/main/java/com/sky/dto/OrderSubmitDTO.java`
  - 澧炲姞 `couponId`锛屽苟琛ュ厖闈炶礋鏍￠獙绾︽潫銆?- 淇浼樻儬鍒竀O瀛楁涓庢煡璇㈡槧灏勪竴鑷存€э細
  - `backend/sky-pojo/src/main/java/com/sky/vo/UserCouponVO.java`
- 閲嶅啓浼樻儬鍒窶apper锛岀粺涓€涓哄綋鍓嶅簱琛ㄧ粨鏋勶細
  - `backend/sky-server/src/main/java/com/sky/mapper/UserCouponMapper.java`
  - `backend/sky-server/src/main/java/com/sky/mapper/CouponMapper.java`
- 閲嶅啓浼樻儬鍒告湇鍔￠€昏緫锛?  - `backend/sky-server/src/main/java/com/sky/service/impl/CouponServiceImpl.java`
  - 鍖呭惈棰嗗彇鏃堕棿绐椼€佸簱瀛樸€佺敤鎴烽鍙栦笂闄愭牎楠屻€?- 閲嶅啓璁㈠崟鏈嶅姟鏍稿績閫昏緫锛?  - `backend/sky-server/src/main/java/com/sky/service/impl/OrderServiceImpl.java`
  - 鏈嶅姟绔噸鏂拌绠楀埜鎶樻墸銆?  - 鏍￠獙鍟嗗涓€鑷存€с€佷紭鎯犲埜鍙敤鎬с€侀棬妲涗笌鎶樻墸绫诲瀷銆?  - 鎴愬姛涓嬪崟鍚庢牳閿€鐢ㄦ埛鍒革紙鍐欏叆 `status/use_time/order_no`锛夈€?
### 3.2 澶村儚涓婁紶钀界洏淇
- 閲嶅啓鐢ㄦ埛鏈嶅姟瀹炵幇锛?  - `backend/sky-server/src/main/java/com/sky/service/impl/UserServiceImpl.java`
- 澶村儚涓婁紶鏀寔锛?  - `data:image/...;base64,...` 涓庣函base64杈撳叆銆?  - JPG/PNG/WEBP/GIF 鏍煎紡鏍￠獙銆?  - 2MB 澶у皬闄愬埗銆?  - 鍐欏叆 `sky.upload.path`锛岃繑鍥?`sky.upload.url-prefix + filename` 鐨勫彲璁块棶URL銆?
### 3.3 DTO杈撳叆绾︽潫澧炲己
- `backend/sky-pojo/src/main/java/com/sky/dto/UserUpdateDTO.java`
  - 澧炲姞鏄电О闀垮害銆佹墜鏈哄彿鏍煎紡銆佹€у埆鑼冨洿绾︽潫銆?
### 3.4 鍓嶇鑱斿姩璋冩暣
- `frontend/user-h5/src/api/order.ts`
  - 涓嬪崟鎺ュ彛澧炲姞 `couponId` 瀛楁銆?- `frontend/user-h5/src/views/checkout/index.vue`
  - 涓嬪崟鏃朵紶閫掑綋鍓嶉€夋嫨鍒哥殑ID銆?
### 3.5 鏂囦欢娓呯悊涓庡悎骞?- 鍒犻櫎鍐椾綑杞彂鏂囦欢锛?  - `frontend/user-h5/src/utils/request.ts`
- 娓呯悊鍘嗗彶澶囦唤鐩綍锛?  - `.cleanup_backup/`锛堟暣鐩綍绉婚櫎锛?- 娓呯悊鏋勫缓浜х墿鐩綍锛堝潎鍙寜闇€閲嶆柊鐢熸垚锛夛細
  - `backend/**/target/`
  - `frontend/**/dist/`
- 娓呯悊绌虹洰褰曪細
  - `frontend/user-h5/src/utils/`

## 4. 鐩綍缁撴瀯涓庡懡鍚嶆爣鍑嗭紙钀藉湴鐗堬級
### 4.1 鐩綍鏍囧噯
- 鍚庣锛?  - `backend/sky-pojo` 浠呮斁瀹炰綋/DTO/VO锛屼笉鎵胯浇涓氬姟閫昏緫銆?  - `backend/sky-server` 鎵胯浇 Controller/Service/Mapper锛屼笟鍔￠€昏緫缁熶竴鍦?Service銆?- 鍓嶇锛?  - `frontend/*/src/api` 浠呮斁鎺ュ彛瀹氫箟銆?  - `frontend/*/src/views` 鎸変笟鍔￠〉闈㈠垝鍒嗭紙`address`/`coupon`/`settings` 绛夛級銆?  - `frontend/*/src/store` 鍙繚鐣欑姸鎬佺鐞嗛€昏緫锛屼笉娣峰叆璇锋眰缁嗚妭銆?- 鏂囨。锛?  - `docs/` 涓嬫柊澧炴枃妗ｇ粺涓€鎸?`涓婚_YYYY-MM-DD.md` 鍛藉悕銆?
### 4.2 鍛藉悕鏍囧噯
- 鍚庣绫诲悕锛?  - `*Controller`銆乣*Service`銆乣*ServiceImpl`銆乣*Mapper`銆?- DTO/VO鍛藉悕锛?  - 杈撳叆瀵硅薄浣跨敤 `*DTO`锛岃緭鍑哄璞′娇鐢?`*VO`銆?- 鍓嶇鏂囦欢锛?  - 鍗曢〉鍏ュ彛缁熶竴涓?`index.vue`锛屽瓙鍔熻兘鍙敤 `edit.vue` 绛夎涔夊懡鍚嶃€?
### 4.3 鐗堟湰鍖栨竻鐞嗚鍒?- 涓嶆彁浜ゆ瀯寤轰骇鐗╋細
  - `**/target/`銆乣**/dist/`銆乣**/.vite/`銆乣**/node_modules/`
- 涓嶄繚鐣欎复鏃跺浠界洰褰曞埌浠撳簱鏍圭洰褰曪細
  - `.cleanup_backup/`

## 5. 鍥炲綊楠岃瘉缁撴灉
- 鍚庣娴嬭瘯锛?  - 鍛戒护锛歚.\maven\bin\mvn.cmd -f backend/pom.xml test`
  - 缁撴灉锛氶€氳繃锛?/8锛?- 鐢ㄦ埛绔瀯寤猴細
  - 鍛戒护锛歚npx vite build`锛坄frontend/user-h5`锛?  - 缁撴灉锛氶€氳繃

## 6. 鍚庣画寤鸿
- 澧炲姞閽堝浼樻儬鍒镐笅鍗曟牎楠岀殑鍗曞厓娴嬭瘯锛堣鐩栨弧鍑忋€佹姌鎵ｃ€佽繃鏈熷埜銆侀棬妲涗笉瓒冲満鏅級銆?- 涓?`user_coupon` 鏂板鏁版嵁搴撶害鏉熶笌绱㈠紩瀹¤锛堥珮骞跺彂棰嗗埜鍦烘櫙锛夈€?- 琛ュ厖 E2E 鐢ㄤ緥锛氬湴鍧€鏂板銆侀鍒搞€佷笅鍗曞甫鍒搞€佽缃〉鏀瑰瘑/澶村儚涓婁紶鍏ㄩ摼璺€?
## 7. 2026-03-04 澧為噺鏇存柊锛堝綋鏃ヨˉ鍏咃級
### 7.1 鏂板涓€鑷存€т慨澶?- 鏀粯琛ㄥ瓧娈垫槧灏勪慨澶嶏細
  - 鏂囦欢锛歚backend/sky-server/src/main/java/com/sky/mapper/PaymentMapper.java`
  - 鍙樻洿锛歚order_id -> order_no`锛宍payment_no -> transaction_id`锛岄伩鍏嶈繍琛屾湡 SQL 瀛楁涓嶅瓨鍦ㄩ棶棰樸€?- 鏀粯 DTO 鏍￠獙澧炲己锛?  - 鏂囦欢锛歚backend/sky-pojo/src/main/java/com/sky/dto/PaymentDTO.java`
  - 鍙樻洿锛氭柊澧?`payType` 鑼冨洿鏍￠獙锛?~3锛夈€?- 浼樻儬鍒稿彲棰嗗彇鍒楄〃杩囨护澧炲己锛?  - 鏂囦欢锛歚backend/sky-server/src/main/java/com/sky/mapper/CouponMapper.java`
  - 鍙樻洿锛歚selectActiveCoupons` 澧炲姞 `remain_count > 0` 鏉′欢銆?
### 7.2 缁撴瀯娓呯悊琛ュ厖
- 鍒犻櫎 admin/merchant 鏈娇鐢ㄧ殑 Vue 鑴氭墜鏋舵畫鐣欐枃浠讹細
  - admin锛歚src/views/HomeView.vue`銆乣src/views/AboutView.vue`銆乣src/components/HelloWorld.vue`銆乣src/components/TheWelcome.vue`銆乣src/components/WelcomeItem.vue`銆乣src/components/icons/*`銆乣src/stores/counter.ts`
  - merchant锛歚src/views/HomeView.vue`銆乣src/views/AboutView.vue`銆乣src/components/HelloWorld.vue`銆乣src/components/TheWelcome.vue`銆乣src/components/WelcomeItem.vue`銆乣src/components/icons/*`銆乣src/stores/counter.ts`
- 鍒犻櫎娴嬭瘯鐢熸垚鐩綍锛歚frontend/user-h5/playwright-report/`銆?- 娓呯悊鏋勫缓鍜屼緷璧栦骇鐗╋細`backend/**/target`銆乣frontend/**/dist`銆乣frontend/**/node_modules`銆乣frontend/**/.npm-cache`銆?- `.gitignore` 澧炶ˉ锛?  - `**/.npm-cache/`
  - `**/playwright-report/`
  - `**/test-results/`

### 7.3 鍥炲綊楠岃瘉锛堣ˉ鍏咃級
- 楠岃瘉绛栫暐锛氬湪鈥滃垹闄よ剼鎵嬫灦鏂囦欢骞跺畬鎴愮洰褰曟竻鐞嗏€濆悗锛岄噸鏂板畨瑁呬緷璧栧苟鎵ц涓夌鏋勫缓鍥炲綊銆?- 鍚庣娴嬭瘯锛?  - 鍛戒护锛歚.\maven\bin\mvn.cmd -f backend/pom.xml test`
  - 缁撴灉锛氶€氳繃锛?/8锛夈€?- 鍓嶇鏋勫缓锛?  - `frontend/user-h5`锛歚npx vite build` 閫氳繃
  - `frontend/admin`锛歚npx vite build` 閫氳繃
  - `frontend/merchant`锛歚npx vite build` 閫氳繃
- 鏋勫缓澶囨敞锛?  - 浠呭瓨鍦?Vite 澶у寘浣撶Н鍛婅涓?Sass legacy API deprecation 鍛婅锛屼笉褰卞搷鏋勫缓鎴愬姛銆?
## 8. 2026-03-05 Follow-up Closure
- Additional closure report: `docs/RISK_AND_TEST_GAP_CLOSURE_2026-03-05.md`
- This follow-up includes:
  - backend test repair and full pass
  - frontend three-app build verification
  - Playwright full-suite run summary and skip reason tracking
  - temporary artifact cleanup (`target/dist/node_modules/.npm-cache/test-results`)

## 9. 2026-03-05 CI Layering Update
- Added CI workflow: `.github/workflows/ci.yml`
- Added mandatory mock E2E suite: `frontend/user-h5/e2e/mock/basic-flow.spec.ts`
- Added CI notes: `docs/CI_PIPELINE_2026-03-05.md`
- Layered execution strategy:
  - required: backend compile/test + frontend builds + mock E2E
  - optional/manual: integration E2E with backend + MySQL + Redis

## 10. 2026-03-05 Element Plus Incremental Loading
- Replaced `app.use(ElementPlus)` full registration with explicit per-app component registration:
  - `frontend/user-h5/src/main.ts`
  - `frontend/admin/src/main.ts`
  - `frontend/merchant/src/main.ts`
- Added icon package split rule in Vite build:
  - `frontend/user-h5/vite.config.ts`
  - `frontend/admin/vite.config.ts`
  - `frontend/merchant/vite.config.ts`

## 11. 2026-03-05 Element Plus Icon On-demand (Phase 2)
- Replaced global icon registration (`Object.entries(...)`) with per-app icon whitelists:
  - `frontend/user-h5/src/main.ts`
  - `frontend/admin/src/main.ts`
  - `frontend/merchant/src/main.ts`
- Covered icon usage from:
  - explicit `<el-icon><... /></el-icon>` template usage
  - route/menu dynamic icon keys (`DataLine`, `FolderOpened`, etc.)
- Goal: further reduce `element-plus-icons` payload and avoid shipping unused icon components.

## 12. 2026-03-05 E2E Layering Hardening
- Added runtime mode helper:
  - `frontend/user-h5/e2e/utils/runtime-mode.ts`
- Updated integration specs to use `skipOrFail(...)` and `@integration` tags:
  - `frontend/user-h5/e2e/smoke.spec.ts`
  - `frontend/user-h5/e2e/cart-flow.spec.ts`
  - `frontend/user-h5/e2e/menu-search.spec.ts`
  - `frontend/user-h5/e2e/user-center-flow.spec.ts`
- CI integration job now runs only `@integration` tests with `PW_REQUIRE_BACKEND=true`:
  - `.github/workflows/ci.yml`

## 13. 2026-03-05 E2E Script Consolidation
- Added explicit E2E layered scripts in `frontend/user-h5/package.json`:
  - `e2e:mock`
  - `e2e:integration`
  - `e2e:integration:strict`
- Added cross-platform strict integration runner:
  - `frontend/user-h5/scripts/run-e2e-integration-strict.mjs`
- CI workflow switched to npm scripts instead of inline Playwright commands.
- Build guide synced with layered E2E command section:
  - `BUILD_GUIDE.md`

## 14. 2026-03-05 ECharts Async Loading
- Switched `echarts` from static import to async import in dashboard pages:
  - `frontend/admin/src/views/dashboard/index.vue`
  - `frontend/merchant/src/views/dashboard/index.vue`
- Kept chart rendering logic unchanged, but deferred library loading until page mount.
- Fixed resize listener cleanup by using stable handler references (`handleResize`) for add/remove.
- Added explicit `echarts` split chunk rule:
  - `frontend/admin/vite.config.ts`
  - `frontend/merchant/vite.config.ts`

## 15. 2026-03-05 ECharts Core On-demand + E2E Windows hardening
- Replaced full `echarts` import with module-based `echarts/core` usage in dashboard pages:
  - `frontend/admin/src/views/dashboard/index.vue`
  - `frontend/merchant/src/views/dashboard/index.vue`
- Registered only required chart/component/render modules:
  - admin: `BarChart`, `LineChart`, `PieChart`, `GridComponent`, `LegendComponent`, `TooltipComponent`, `CanvasRenderer`
  - merchant: `LineChart`, `GridComponent`, `TooltipComponent`, `CanvasRenderer`
- Result: admin/merchant `echarts` chunk dropped below 500 kB warning threshold.
- Updated user-h5 E2E script commands to `npx playwright ...` in:
  - `frontend/user-h5/package.json`
- Hardened strict integration runner startup path for Windows in:
  - `frontend/user-h5/scripts/run-e2e-integration-strict.mjs`

## 16. 2026-03-06 Element Plus CSS On-demand
- Added per-app Element Plus style entry files:
  - `frontend/admin/src/element-plus-styles.ts`
  - `frontend/merchant/src/element-plus-styles.ts`
  - `frontend/user-h5/src/element-plus-styles.ts`
- Replaced full stylesheet import in app entry points:
  - `frontend/admin/src/main.ts`
  - `frontend/merchant/src/main.ts`
  - `frontend/user-h5/src/main.ts`
- Effect:
  - keeps component registration strategy unchanged
  - materially reduces shipped Element Plus CSS payload for all three apps

## 17. 2026-03-06 Frontend dependency hardening
- Updated `frontend/user-h5` toolchain versions:
  - `vite`
  - `@vitejs/plugin-vue`
  - `@types/node`
- Updated `frontend/user-h5/vite.config.ts` SCSS API mode to modern compiler usage path.
- Removed `vite-plugin-vue-devtools` from:
  - `frontend/admin/package.json`
  - `frontend/merchant/package.json`
  - `frontend/admin/vite.config.ts`
  - `frontend/merchant/vite.config.ts`
- Added local temporary audit cache ignore rule:
  - `.gitignore` -> `**/.npm-cache-audit/`

## 18. 2026-03-06 Backend Maven warning cleanup
- Updated backend root Maven configuration:
  - `backend/pom.xml`
- Updated backend server dependency coordinates:
  - `backend/sky-server/pom.xml`
- Updated test matcher typing:
  - `backend/sky-server/src/test/java/com/sky/service/impl/BackofficeOrderServiceImplTest.java`
- Effect:
  - backend compile/test logs are now free of the previously observed driver relocation, annotation-processing, unchecked matcher, and ByteBuddy dynamic agent warnings

## 19. 2026-03-06 Backend payment unit-test expansion
- Added `PaymentServiceImpl` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/PaymentServiceImplTest.java`
- Covered:
  - mock payment happy path
  - invalid owner / missing order rejection
  - invalid order-status rejection
  - payment status query snapshot
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml test` -> `155/155`

## 20. 2026-03-06 Backend user-service unit-test expansion
- Added `UserServiceImpl` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/UserServiceImplTest.java`
- Covered:
  - register success + password hashing
  - duplicate username rejection
  - password change success / confirmation mismatch
  - avatar upload persistence / oversize rejection
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean test` -> `155/155`

## 21. 2026-03-06 Backend cart-service unit-test expansion
- Added `CartServiceImpl` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/CartServiceImplTest.java`
- Covered:
  - add-to-cart insert path
  - add-to-cart quantity merge path
  - insufficient-stock rejection
  - quantity-to-zero delete path
  - quantity update persistence
  - cart-count null fallback
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml test` -> `155/155`

## 22. 2026-03-06 Backend product-service unit-test expansion
- Added `ProductServiceImpl` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/ProductServiceImplTest.java`
- Covered:
  - add-product default flag initialization
  - detail cache hit / cache miss write-back
  - recommend query fallback to latest-list path
  - update/delete cache invalidation
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean test` -> `155/155`

## 23. 2026-03-06 Backend JaCoCo gate + CI artifact
- Updated backend parent Maven Surefire argLine wiring:
  - `backend/pom.xml`
- Added JaCoCo plugin to `sky-server`:
  - `backend/sky-server/pom.xml`
- Updated CI backend job:
  - `.github/workflows/ci.yml`
- Effect:
  - backend `verify` now generates JaCoCo HTML/XML/CSV report
  - CI uploads `backend-jacoco-report`
  - `com.sky.service.impl` coverage now has an enforced minimum gate (`LINE >= 64%`, `BRANCH >= 49%`)

## 24. 2026-03-06 Backend category-service unit-test expansion
- Added `CategoryServiceImpl` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/CategoryServiceImplTest.java`
- Covered:
  - add-category default initialization
  - delete-category product-exists guard
  - detail cache hit / cache miss write-back
  - merchant-list fallback query path
  - status update cache invalidation
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` `LINE 47.08%`
  - `com.sky.service.impl` `BRANCH 32.91%`

## 25. 2026-03-06 Backend user-address-service unit-test expansion
- Added `UserAddressServiceImpl` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/UserAddressServiceImplTest.java`
- Covered:
  - first-address default promotion
  - update/delete default-address rebalance
  - explicit set-default path
  - missing-detail exception path
  - address-list pass-through path
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` `LINE 53.01%`
  - `com.sky.service.impl` `BRANCH 36.29%`

## 26. 2026-03-06 Backend review-service unit-test expansion
- Added `ReviewServiceImpl` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/ReviewServiceImplTest.java`
- Covered:
  - submit-review success / non-completed rejection / duplicate rejection
  - detail/list image split normalization
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` `LINE 56.26%`
  - `com.sky.service.impl` `BRANCH 39.45%`

## 27. 2026-03-06 Backend order-service lifecycle unit-test expansion
- Added `OrderServiceImplLifecycleTest` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/OrderServiceImplLifecycleTest.java`
- Covered:
  - cancel stock-restore path
  - delivering-order complete path
  - delete reject/success branches
  - reorder cart replay
  - order detail merchant/detail mapping
  - order list detail trimming + status text mapping
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` `LINE 63.11%`
  - `com.sky.service.impl` `BRANCH 44.51%`

## 28. 2026-03-06 Backend order-service submit guard unit-test expansion
- Added `OrderServiceImplSubmitGuardTest` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/OrderServiceImplSubmitGuardTest.java`
- Covered:
  - empty-cart / merchant-mismatch / missing-address rejection
  - deleted / disabled / insufficient-stock product rejection
  - no-coupon submit success with zero delivery default
  - coupon-use race rejection
  - post-detail stock decrease failure rejection
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` `LINE 63.95%`
  - `com.sky.service.impl` `BRANCH 46.84%`

## 29. 2026-03-06 Backend order-service coupon edge unit-test expansion
- Added `OrderServiceImplCouponEdgeTest` unit tests:
  - `backend/sky-server/src/test/java/com/sky/service/impl/OrderServiceImplCouponEdgeTest.java`
- Covered:
  - unusable / disabled / not-started / expired coupon rejection
  - invalid discount-rate and unsupported-type rejection
  - discount coupon success path
  - full-reduction cap-at-total path
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` `LINE 64.97%`
  - `com.sky.service.impl` `BRANCH 49.16%`

## 30. 2026-03-06 Backend controller MockMvc expansion
- Added controller tests:
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminAuthControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/PaymentControllerTest.java`
- Covered:
  - admin login/info response contract
  - payment mock/status response contract
  - `BaseContext` user binding in user payment endpoints
  - current validation-exception wrapping behavior through `GlobalExceptionHandler`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Note:
  - validation failures currently return wrapped `Result.error(...)` with HTTP `200`, and tests lock that contract in place

## 31. 2026-03-06 Backend user controller MockMvc expansion
- Added controller tests:
  - `backend/sky-server/src/test/java/com/sky/controller/user/AddressControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/OrderControllerTest.java`
- Covered:
  - address CRUD/default/detail response contract
  - order submit/detail/list/cancel/complete/delete/reorder response contract
  - current validation-exception wrapping behavior for order submit
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Note:
  - validation failures still return wrapped `Result.error(...)` with HTTP `200`, and tests lock that contract in place

## 32. 2026-03-06 Backend shopping and profile controller MockMvc hardening
- Added controller tests:
  - `backend/sky-server/src/test/java/com/sky/controller/user/CartControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/CouponControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserCenterControllerTest.java`
- Covered:
  - cart add/list/update/delete/clear/select/count/list-selected response contract
  - coupon list/receive/my/used response contract
  - user-center info/update/password/avatar response contract
  - current validation-exception wrapping behavior for cart add and user-center update/password
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` gate unchanged at `LINE >= 64%`, `BRANCH >= 49%`
  - targeted controller classes now have a per-class `LINE >= 83%` gate
  - `AdminAuthController` `100.00%`
  - `AddressController` `93.33%`
  - `CartController` `94.74%`
  - `CouponController` `87.50%`
  - `OrderController` `94.12%`
  - `PaymentController` `100.00%`
  - `UserCenterController` `100.00%`
- Note:
  - validation failures still return wrapped `Result.error(...)` with HTTP `200`, and tests lock that contract in place

## 33. 2026-03-06 Backend review and catalog controller MockMvc completion
- Added controller tests:
  - `backend/sky-server/src/test/java/com/sky/controller/user/ReviewControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserCategoryControllerTest.java`
- Covered:
  - review submit/order/product/my response contract
  - review submit validation-exception wrapping and my-review exception mapping
  - product detail/category/recommend/new/hot response contract
  - product default-limit delegation and hot-list exception mapping
  - category list response contract and exception mapping
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` gate unchanged at `LINE >= 64%`, `BRANCH >= 49%`
  - targeted controller gate now includes review/product/category controllers with `LINE >= 83%`
  - `AdminAuthController` `100.00%`
  - `AddressController` `93.33%`
  - `CartController` `94.74%`
  - `CouponController` `87.50%`
  - `OrderController` `94.12%`
  - `PaymentController` `100.00%`
  - `ReviewController` `85.71%`
  - `UserCategoryController` `100.00%`
  - `UserCenterController` `100.00%`
  - `UserProductController` `83.33%`
- Note:
  - validation failures still return wrapped `Result.error(...)` with HTTP `200`, and tests lock that contract in place

## 34. 2026-03-06 Backend merchant and common controller MockMvc completion
- Added controller tests:
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantAuthControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantOrderControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/common/CommonControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/UserControllerTest.java`
- Covered:
  - merchant login/info/update response contract
  - merchant order list/detail/delivery/complete/reject response contract
  - common upload/upload-image/download response contract
  - legacy user register/login/info/update response contract
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `155/155`
- Coverage impact:
  - `com.sky.service.impl` gate unchanged at `LINE >= 64%`, `BRANCH >= 49%`
  - targeted controller gate now includes legacy user/common/merchant controllers with `LINE >= 83%`
  - `UserController` `100.00%`
  - `AdminAuthController` `100.00%`
  - `AddressController` `93.33%`
  - `CartController` `94.74%`
  - `CouponController` `87.50%`
  - `CommonController` `84.62%`
  - `MerchantAuthController` `100.00%`
  - `MerchantOrderController` `85.71%`
  - `OrderController` `94.12%`
  - `PaymentController` `100.00%`
  - `ReviewController` `85.71%`
  - `UserCategoryController` `100.00%`
  - `UserCenterController` `100.00%`
  - `UserProductController` `83.33%`
- Note:
  - validation failures still return wrapped `Result.error(...)` with HTTP `200`, and tests lock that contract in place

## 35. 2026-03-06 Backend admin controller MockMvc completion
- Added controller tests:
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminCategoryControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/admin/AdminOrderControllerTest.java`
- Covered:
  - admin category CRUD/list/status controller delegation and validation contract
  - admin product CRUD/list/status/recommend/new/hot controller delegation and validation contract
  - admin order list/detail controller delegation, default paging, and exception mapping
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `176/176`
- Coverage impact:
  - targeted controller gate now includes all remaining admin controllers with `LINE >= 83%`
  - `UserController` `100.00%`
  - `AdminAuthController` `100.00%`
  - `AdminCategoryController` `85.71%`
  - `AdminOrderController` `100.00%`
  - `AdminProductController` `90.00%`
  - `AddressController` `93.33%`
  - `CartController` `94.74%`
  - `CouponController` `87.50%`
  - `CommonController` `84.62%`
  - `MerchantAuthController` `100.00%`
  - `MerchantOrderController` `85.71%`
  - `OrderController` `94.12%`
  - `PaymentController` `100.00%`
  - `ReviewController` `85.71%`
  - `UserCategoryController` `100.00%`
  - `UserCenterController` `100.00%`
  - `UserProductController` `83.33%`
- Note:
  - this section completed controller coverage before the validation contract was later normalized

## 36. 2026-03-07 Validation contract normalization
- Updated:
  - `backend/sky-server/src/main/java/com/sky/handler/GlobalExceptionHandler.java`
  - `frontend/admin/src/api/request.ts`
  - `frontend/merchant/src/api/request.ts`
  - `frontend/user-h5/src/api/request.ts`
- Contract change:
  - validation failures now return `HTTP 400 + Result.error(400, ...)`
  - business exceptions remain `HTTP 200 + Result.error(...)`
- Synced:
  - controller validation tests in admin / merchant / user `MockMvc` suites
  - frontend request interceptors so `4xx/5xx` still reject with readable `Error(message)`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `176/176`
  - `frontend/admin cmd /c npx vite build` -> pass
  - `frontend/merchant cmd /c npx vite build` -> pass
  - `frontend/user-h5 cmd /c npm run build` -> pass

## 37. 2026-03-07 Frontend request-error dedupe and extra 400-path coverage
- Updated:
  - `frontend/admin/src/utils/request-error.ts`
  - `frontend/merchant/src/utils/request-error.ts`
  - `frontend/user-h5/src/utils/request-error.ts`
  - `frontend/admin/src/api/request.ts`
  - `frontend/merchant/src/api/request.ts`
  - `frontend/user-h5/src/api/request.ts`
- Covered:
  - interceptor-layer and page-layer request error toasts now share a dedupe window via `showRequestError`
  - admin controller tests now include missing-parameter and type-mismatch `400` paths
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `178/178`
  - `frontend/admin cmd /c npx vite build` -> pass
  - `frontend/merchant cmd /c npx vite build` -> pass
  - `frontend/user-h5 cmd /c npm run build` -> pass

## 38. 2026-03-07 Merchant/User query-path 400 coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantOrderControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserCategoryControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/AddressControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/PaymentControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/CartControllerTest.java`
- Covered:
  - merchant/user `MockMvc` suites now include missing-parameter and type-mismatch `400` paths for `page`, `merchantId`, `categoryId`, `selected`, `addressId`, and `orderId`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `184/184`

## 39. 2026-03-07 Web-boundary coverage expansion and gate
- Updated:
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/src/test/java/com/sky/interceptor/JwtTokenInterceptorTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/SecurityHeadersFilterTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/JwtConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/RedisConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/MyBatisPlusConfigTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - direct handler/interceptor/filter/config tests now lock authentication boundary and core runtime wiring
  - JaCoCo targeted runtime-boundary gate now requires `LINE = 100%` for `JwtConfiguration`, `MyBatisPlusConfig`, `RedisConfiguration`, `SecurityHeadersFilter`, and `JwtTokenInterceptor`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `200/200`

## 40. 2026-03-07 WebMvc/Task config coverage expansion
- Updated:
  - `backend/sky-server/src/test/java/com/sky/config/WebMvcConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/config/TaskConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - `WebMvcConfiguration` direct tests now lock interceptor paths, message converters, upload resource mapping, and both CORS branches
  - `TaskConfiguration` startup contract is now smoke-covered
  - `GlobalExceptionHandler` direct branch coverage now includes bind/constraint/type-mismatch/unreadable-body paths
  - JaCoCo targeted runtime-boundary gate now also includes `TaskConfiguration` and `WebMvcConfiguration` with `LINE = 100%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `211/211`

## 41. 2026-03-07 GlobalExceptionHandler full line coverage gate
- Updated:
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - `MethodArgumentNotValidException` direct path
  - blank field-error-message fallback path
  - `GlobalExceptionHandler` is now at `LINE = 100%`
  - JaCoCo targeted runtime-boundary gate now also includes `GlobalExceptionHandler`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `213/213`

## 42. 2026-03-07 Runtime-boundary branch gate hardening
- Updated:
  - `backend/sky-server/src/test/java/com/sky/config/WebMvcConfigurationTest.java`
  - `backend/sky-server/src/test/java/com/sky/handler/GlobalExceptionHandlerTest.java`
  - `backend/sky-server/src/test/java/com/sky/interceptor/JwtTokenInterceptorTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - `WebMvcConfiguration` blank-origin wildcard fallback and single explicit-origin CORS branches
  - `JwtTokenInterceptor` malformed bearer-header rejection branch
  - `GlobalExceptionHandler` short duplicate-SQL, null SQL message, bind-without-field-error, and validation-without-message fallback branches
  - targeted runtime-boundary JaCoCo gate now requires `LINE = 100%` and `BRANCH = 100%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `220/220`

## 43. 2026-03-07 CommonController gate hardening
- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/common/CommonControllerTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - upload now covers missing target-directory creation
  - upload now covers `IOException` fallback path
  - download now covers missing-file catch path
  - `CommonController` now has a dedicated JaCoCo gate with `LINE = 100%` and `BRANCH = 100%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `223/223`

## 44. 2026-03-07 BackofficeAuth service gate uplift
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/BackofficeAuthServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - admin info mapping
  - blank-account and password-error merchant login branches
  - merchant profile success/deleted branches
  - merchant profile update trim path and blank/null ignore path
  - `com.sky.service.impl` JaCoCo gate raised to `LINE >= 69%`, `BRANCH >= 55%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `230/230`

## 45. 2026-03-07 ProductService gate uplift
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/ProductServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - product detail miss path
  - category list cache-hit/null/fallback paths
  - merchant list mapping
  - `listNew` default-limit fallback and `listHot` cache-hit path
  - status/recommend/new/hot cache invalidation paths
  - delete-missing guard branch
  - `com.sky.service.impl` JaCoCo gate raised to `LINE >= 76%`, `BRANCH >= 57%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `242/242`

## 46. 2026-03-07 UserService gate uplift
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/UserServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - registration phone-duplicate branch
  - login success and account/password/status guard branches
  - current-user info/update success and missing-user branches
  - admin-side info/update success and missing-user branches
  - password-change missing-user and wrong-old-password branches
  - avatar validation, fallback prefix, and file-write failure branches
  - `com.sky.service.impl` JaCoCo gate raised to `LINE >= 83%`, `BRANCH >= 64%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `265/265`

## 47. 2026-03-07 CartService and BackofficeOrder gate uplift
- Updated:
  - `backend/sky-server/src/test/java/com/sky/service/impl/CartServiceImplTest.java`
  - `backend/sky-server/src/test/java/com/sky/service/impl/BackofficeOrderServiceImplTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - cart product guards, quantity guards, list/delete/clear/select helpers, and selected-cart branches
  - backoffice order detail guards, pagination defaults/clamps, merchant ownership checks, item truncation/empty paths, status transitions, reject-reason fallback, and status-text mapping
  - `com.sky.service.impl` JaCoCo gate raised to `LINE >= 85%`, `BRANCH >= 66%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml clean verify` -> `299/299`

## 48. 2026-03-07 Targeted controller branch gate
- Updated:
  - `backend/sky-server/pom.xml`
- Covered:
  - targeted controller JaCoCo rule now also enforces per-class `BRANCH = 100%` alongside the existing `LINE >= 83%`
  - no extra controller test edits were needed because the current targeted controller set already satisfies the branch requirement
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify` -> `299/299`

## 49. 2026-03-07 Targeted controller line uplift
- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/user/UserProductControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/user/ReviewControllerTest.java`
  - `backend/sky-server/src/test/java/com/sky/controller/merchant/MerchantOrderControllerTest.java`
  - `backend/sky-server/pom.xml`
- Covered:
  - user-product hot-list success/default-limit path
  - user-review my-list success path
  - merchant-order reject success path
  - targeted controller JaCoCo line gate raised to `LINE >= 85%` while keeping `BRANCH = 100%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify` -> `302/302`

## 2026-03-07 Follow-up

- Backend runtime/controller follow-up:
  - added `AdminMerchantController` plus standalone `MockMvc` coverage
  - added `AdminCategoryControllerTest` success path for `/admin/category/status/{id}`
- Runtime regressions closed:
  - merchant dashboard/product/category endpoints now answer `200`
  - admin dashboard merchant list endpoint now answers `200`
- Gate change:
  - targeted controller JaCoCo line gate raised to `LINE >= 87%` while keeping `BRANCH = 100%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify` -> `327/327`

## 2026-03-08 Coupon controller uplift

- Updated:
  - `backend/sky-server/src/test/java/com/sky/controller/user/CouponControllerTest.java`
  - `backend/sky-server/pom.xml`
  - `BUILD_GUIDE.md`
  - `docs/CI_PIPELINE_2026-03-05.md`
  - `docs/RISK_AND_TEST_GAP_CLOSURE_2026-03-05.md`
  - `docs/STRUCTURE_AND_CLEANUP_2026-03-04.md`
- Covered:
  - added `/user/coupon/my/used` success-path `MockMvc` coverage alongside the existing business-exception path
  - `CouponController` line coverage moved from `87.50%` to `100.00%`
  - targeted controller JaCoCo line gate raised to `LINE >= 89%` while keeping `BRANCH = 100%`
  - current targeted controller line floor is now `AdminProductController` at `90.00%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify` -> `328/328`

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
- Covered:
  - `AdminProductController`: added `/hot/{id}` success-path coverage
  - `AddressController`: added `/user/address/{id}` success-path coverage
  - `CartController`: added `/user/cart/clear` success-path coverage
  - `OrderController`: added `/user/order/complete/{id}` success-path coverage
  - targeted controller JaCoCo line gate raised to `LINE = 100%` while keeping `BRANCH = 100%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify` -> `332/332`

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
- Covered:
  - `AdminMerchantController`: added paging clamp, deleted-merchant guard, provided-logo update, and helper null-path coverage
  - `MerchantCategoryController`: added detail success-path coverage and ownership helper null-payload guard coverage
  - `MerchantProductController`: added list service-error path, owned-delete success path, and ownership helper null-payload guard coverage
  - targeted controller scope now covers all current backend controller classes while keeping the line gate at `100%`
- Verification:
  - `.\maven\bin\mvn.cmd -f backend/pom.xml verify` -> `341/341`
