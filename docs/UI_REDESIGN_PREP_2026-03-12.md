# UI 重塑准备清单（2026-03-12）

## 1. 当前判断

### 1.1 本轮改造主战场
- 先聚焦 `frontend/user-h5`。
- 路由面已经覆盖完整用户链路：首页、菜单、搜索、购物车、结算、订单、地址、优惠券、登录、注册、我的。
- `App.vue` 目前只是 `router-view + keep-alive`，还没有统一的移动端布局壳。

### 1.2 已确认的 PRD 信号
- 设计方向优先采纳：
  - `Hero-Centric + Conversion`
  - `Vibrant & Block-based + Motion-Driven`
- PRD 中可直接落地的显式 token：
  - 主色：`#DC2626`
  - 辅助红：`#F87171`
  - 点缀金：`#CA8A04`
  - 浅底：`#FEF2F2`
  - 深色：`#450A0A`
  - 字体：`Noto Serif SC + Noto Sans SC`
  - 动效节奏：`80ms / 160ms / 240ms`
- PRD 正文存在中文编码污染，现阶段以其中可辨识的英文方向词、颜色值、时间计划和 token 片段为准。

### 1.3 现有前端约束
- 技术栈：`Vue 3 + Vite + Pinia + Element Plus + SCSS`
- 现有样式 token 仍是偏橙色系，和 PRD 新方向不一致。
- 当前大量页面仍是“页面内写结构 + 页面内写样式”，复用层很薄。

## 2. 本地代码现状

### 2.1 先动的页面
- 首页：`frontend/user-h5/src/views/home/index.vue`
- 菜单页：`frontend/user-h5/src/views/menu/index.vue`
- 结算页：`frontend/user-h5/src/views/checkout/index.vue`
- 优惠券页：`frontend/user-h5/src/views/coupon/index.vue`
- 登录页：`frontend/user-h5/src/views/login/index.vue`

### 2.2 已经暴露出来的重复结构
- 底部导航重复出现在：
  - `frontend/user-h5/src/views/home/index.vue`
  - `frontend/user-h5/src/views/menu/index.vue`
  - `frontend/user-h5/src/views/cart/index.vue`
  - `frontend/user-h5/src/views/order/index.vue`
  - `frontend/user-h5/src/views/user/index.vue`
- 商品卡重复出现在：
  - `frontend/user-h5/src/views/home/index.vue`
  - `frontend/user-h5/src/views/menu/index.vue`
- 顶部返回头部重复出现在：
  - `frontend/user-h5/src/views/checkout/index.vue`
  - `frontend/user-h5/src/views/coupon/index.vue`
  - 其他二级页也会继续扩散

### 2.3 这轮最值得先抽的基础组件
- `MobilePageShell`
- `MobileTopBar`
- `BottomTabBar`
- `HeroBanner`
- `CommerceSection`
- `ProductCard`
- `CouponCard`
- `CheckoutSummary`
- `ActionBar`
- `EmptyState`
- `SkeletonBlock`

## 3. 推荐的改造顺序

### Phase 0：先补基础层
- 把 `variables.scss` 升级成“设计 token + 语义 token”双层结构。
- 先把颜色、字号、圆角、阴影、动效时长改成 CSS 变量，再由 SCSS 消费。
- 新建 `src/components/redesign/`，承接本轮通用组件。
- 统一页面留白、卡片边距、固定底栏高度和安全区规则。

### Phase 1：先做最能出效果的 4 页
1. 登录 / 注册
2. 首页
3. 菜单页
4. 优惠券页

原因：
- 这四页最能体现新品牌气质。
- 这四页最适合引入 Hero、Tabs、Drawer、Carousel、Card 这类模式。
- 改完之后，结算页和订单页可以复用大部分外壳。

### Phase 2：交易闭环页
1. 购物车
2. 结算页
3. 订单页 / 配送跟踪
4. 地址管理

### Phase 3：账户与后台延展
- 用户中心
- 商家端
- 管理端

## 4. 我建议你优先下载的 shadcn 组件 / blocks

## 4.1 适合直接借结构的 blocks

### A. 登录页
- 候选：`login-01`
- 候选：`login-03`
- 用途：
  - 改造当前 `frontend/user-h5/src/views/login/index.vue`
  - 适合作为“品牌 Hero + 中央表单”的骨架
- 取法：
  - `https://ui.shadcn.com/blocks/login`

### B. 注册页
- 候选：`signup-01`
- 用途：
  - 改造 `frontend/user-h5/src/views/register/index.vue`
  - 可以和登录页共用同一套品牌头图、表单容器和辅助文案区
- 取法：
  - `https://ui.shadcn.com/blocks/signup`

### C. 短信验证码 / 二次验证预留
- 候选：`otp-01`
- 候选：`otp-03`
- 用途：
  - 未来如果登录从密码扩展到短信验证码，这组 block 很省时间
  - 也可以借它的“单列居中 + 高聚焦输入”结构做优惠券兑换码输入
- 取法：
  - `https://ui.shadcn.com/blocks/otp`

### D. 后台后续可用
- 候选：`dashboard-01`
- 用途：
  - 不建议先用于 `user-h5`
  - 很适合后面商家端 / 管理端升级仪表盘
- 取法：
  - `https://ui.shadcn.com/blocks`

## 4.2 适合抽成 Vue 基础件的 components

### 1. `drawer`
- 用途：
  - 菜单页筛选面板
  - 结算页地址切换
  - 优惠券选择器
  - 支付方式底部弹层
- 取法：
  - `https://ui.shadcn.com/docs/components/drawer`

### 2. `sheet`
- 用途：
  - 搜索页侧滑历史记录
  - 个人页设置抽屉
- 备注：
  - 移动端我更偏向先用 `drawer`
  - `sheet` 适合侧边补充信息，不是主交易动作
- 取法：
  - `https://ui.shadcn.com/docs/components/sheet`

### 3. `carousel`
- 用途：
  - 首页 Hero 轮播
  - 活动横滑 Banner
  - 券包横滑推荐
- 取法：
  - `https://ui.shadcn.com/docs/components/carousel`

### 4. `tabs`
- 用途：
  - 优惠券中心三态切换
  - 订单页状态切换
  - 我的页面内容分组
- 取法：
  - `https://ui.shadcn.com/docs/components/tabs`

### 5. `command`
- 用途：
  - 把当前菜单页“点一下跳搜索页”的交互升级成真正的命令式搜索面板
  - 也适合做“搜索商品 / 分类 / 快捷操作”
- 取法：
  - `https://ui.shadcn.com/docs/components/command`

### 6. `card`
- 用途：
  - 商品卡
  - 优惠券卡
  - 订单摘要卡
  - 地址卡
- 取法：
  - `https://ui.shadcn.com/docs/components/card`

### 7. `badge`
- 用途：
  - 券标签
  - 活动标签
  - 推荐 / 新品 / 限时 / 默认地址等状态
- 取法：
  - `https://ui.shadcn.com/docs/components/badge`

### 8. `skeleton`
- 用途：
  - 替换现在偏通用的 Element Plus 骨架
  - 首页商品、菜单列表、券中心都更适合做更贴版式的 skeleton
- 取法：
  - `https://ui.shadcn.com/docs/components/skeleton`

### 9. `scroll-area`
- 用途：
  - 菜单分类区
  - 优惠券横向列表
  - 二级信息滚动容器
- 取法：
  - `https://ui.shadcn.com/docs/components/scroll-area`

### 10. `input-otp`
- 用途：
  - 短信验证码
  - 兑换码 / 提货码 / 取餐码
- 取法：
  - `https://ui.shadcn.com/docs/components/input-otp`

### 11. `chart`
- 用途：
  - `user-h5` 不是首批必需
  - 商家端 / 管理端后续做经营分析很值
- 取法：
  - `https://ui.shadcn.com/docs/components/chart`

### 12. `sidebar`
- 用途：
  - 主要留给商家端 / 管理端
  - 不建议先搬到 H5 用户端
- 取法：
  - `https://ui.shadcn.com/docs/components/sidebar`

## 5. 下载和移植策略

### 5.1 不建议直接照搬
- `shadcn-ui/ui` 的 blocks 和 components 本质上是 React + Tailwind + Radix/Base UI 代码。
- 当前项目是 Vue + SCSS + Element Plus。
- 所以更合理的方式是：
  - 先下载 block / component 源码作为结构和交互参考
  - 再重写为 Vue SFC
  - 只借布局、层级、动效、间距和状态设计

### 5.2 建议保留的东西
- 现有接口层、Pinia、路由不动。
- Element Plus 的表单基础能力先保留，尤其是：
  - `Form`
  - `Input`
  - `Select`
  - `Tabs`
  - `Tag`
- 先替换页面壳和视觉结构，不要一开始就把所有 UI 库一起换掉。

### 5.3 建议新建的目录
- `frontend/user-h5/src/components/redesign/layout`
- `frontend/user-h5/src/components/redesign/navigation`
- `frontend/user-h5/src/components/redesign/commerce`
- `frontend/user-h5/src/components/redesign/feedback`
- `frontend/user-h5/src/styles/tokens`

## 6. 我建议的第一批落地任务

### 任务 1：先换 token
- 把 `frontend/user-h5/src/styles/variables.scss` 从旧橙色系切到 PRD 新红金体系。
- 新增：
  - `--color-brand`
  - `--color-brand-soft`
  - `--color-accent`
  - `--color-surface`
  - `--radius-card`
  - `--duration-fast`
  - `--duration-base`
  - `--duration-slow`

### 任务 2：抽底部导航
- 先把 5 个页面重复的 `bottom-nav` 抽成 `BottomTabBar.vue`。
- 这是最小改动、最高复用收益的动作。

### 任务 3：抽商品卡
- 统一首页和菜单页的商品卡视觉规则。
- 首页卡片和菜单列表可以做两个变体：
  - `ProductCardGrid`
  - `ProductCardList`

### 任务 4：改登录页
- 以 `login-01` 或 `login-03` 为蓝本重做。
- 这是最快能看到“风格切换”的页面。

### 任务 5：改首页 Hero + 券入口
- 首页现在已经有 `hero + coupon hero` 的雏形，适合继续拉开层次。
- 可以直接上：
  - Hero 主视觉
  - Carousel 活动位
  - Badge 活动标签
  - CommerceSection 统一分区头

## 7. 我当前的偏好结论

如果你只想先下载一小批，我建议优先拿这 6 个：

1. `login-03`
2. `signup-01`
3. `drawer`
4. `carousel`
5. `command`
6. `card`

如果你愿意多拿一组，为后续交易流准备，再加：

1. `tabs`
2. `badge`
3. `skeleton`
4. `input-otp`

## 8. 下一步

如果继续推进，我建议直接按下面顺序做：

1. 我先改 `variables.scss` 和公共底部导航
2. 然后重做登录页
3. 再重做首页 Hero / 商品区块 / 券入口
4. 最后接菜单页的搜索、分类和购物车浮条
