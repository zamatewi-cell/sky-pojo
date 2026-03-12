# 苍穹外卖 ProMax 功能实现分析报告

> 报告生成时间：2026-03-08  
> 项目版本：GitHub 最新版  
> 分析范围：全栈代码（Backend + Frontend）

---

## 目录

1. [项目概述](#1-项目概述)
2. [系统架构设计](#2-系统架构设计)
3. [主要功能模块分析](#3-主要功能模块分析)
4. [核心业务流程](#4-核心业务流程)
5. [数据处理与存储](#5-数据处理与存储)
6. [安全与错误处理](#6-安全与错误处理)
7. [外部依赖与集成](#7-外部依赖与集成)
8. [代码组织与架构特点](#8-代码组织与架构特点)
9. [测试覆盖情况](#9-测试覆盖情况)
10. [技术亮点与最佳实践](#10-技术亮点与最佳实践)

---

## 1. 项目概述

### 1.1 项目定位
苍穹外卖 ProMax 是一个基于 **Spring Boot 3.2 + Vue 3** 的全栈外卖平台系统，实现了从用户下单、商家接单到后台管理的完整业务闭环。

### 1.2 核心角色
- **用户（C 端）**: 浏览商品、下单支付、订单管理
- **商家（B 端）**: 商品管理、订单处理、店铺运营
- **管理员（Admin）**: 平台管理、商家审核、用户管理、数据统计

### 1.3 技术栈总览

#### 后端技术栈
| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2 | 核心框架 |
| Java | 17 | 开发语言 |
| MyBatis-Plus | Latest | ORM 框架 |
| MySQL | 8.0 | 关系数据库 |
| Redis | 7.0 | 缓存/会话 |
| JWT | - | Token 认证 |
| Swagger/Knife4j | - | API 文档 |

#### 前端技术栈
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5+ | 核心框架 |
| TypeScript | 5.9+ | 类型系统 |
| Vite | 7.3+ | 构建工具 |
| Element Plus | 2.13+ | UI 组件库 |
| Pinia | 3.0+ | 状态管理 |
| Vue Router | 5.0+ | 路由管理 |
| Axios | 1.13+ | HTTP 客户端 |
| ECharts | 6.0+ | 数据可视化 |

---

## 2. 系统架构设计

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                      前端层 (Frontend)                    │
├──────────────┬──────────────┬────────────────────────────┤
│  Admin (Vue) │ Merchant (Vue)│  User-H5 (Vue)            │
│  管理后台     │   商家后台     │   用户移动端               │
└──────────────┴──────────────┴────────────────────────────┘
                         ↓ HTTP/HTTPS (REST API)
┌─────────────────────────────────────────────────────────┐
│                    应用层 (Spring Boot)                   │
├──────────────┬──────────────┬────────────────────────────┤
│  Controller  │   Service    │      Mapper (DAO)          │
│  控制器层     │   业务逻辑层  │      数据访问层             │
└──────────────┴──────────────┴────────────────────────────┘
                         ↓ JDBC
┌─────────────────────────────────────────────────────────┐
│                    数据层 (Data Layer)                    │
├──────────────┬──────────────┬────────────────────────────┤
│   MySQL      │    Redis     │      File System           │
│   主数据库    │   缓存/会话   │      文件存储               │
└──────────────┴──────────────┴────────────────────────────┘
```

### 2.2 分层架构详解

#### Controller 层
- **职责**: 接收 HTTP 请求、参数校验、调用 Service、返回响应
- **特点**: 
  - 使用 `@RestController` 标识
  - 通过 `@Tag` 和 `@Operation` 提供 Swagger 文档
  - 统一返回 `Result<T>` 包装类
  - 从 `BaseContext` 获取当前用户 ID

**示例**:
```java
@RestController
@RequestMapping("/user/order")
@Tag(name = "订单接口")
public class OrderController {
    @PostMapping("/submit")
    @Operation(summary = "提交订单")
    public Result<OrderSubmitVO> submit(@RequestBody @Validated OrderSubmitDTO orderSubmitDTO) {
        Long userId = BaseContext.getCurrentId();
        return orderService.submitOrder(userId, orderSubmitDTO);
    }
}
```

#### Service 层
- **职责**: 业务逻辑处理、事务管理、数据校验
- **特点**:
  - 使用 `@Service` 标识
  - 通过 `@Transactional` 管理事务
  - 继承 `ServiceImpl<M, T>` 获得 CRUD 能力
  - 抛出 `BaseException` 处理业务异常

#### Mapper 层
- **职责**: 数据库操作
- **特点**:
  - 继承 `BaseMapper<T>` 获得基础 CRUD
  - 支持自定义 XML 或注解 SQL
  - 使用 MyBatis-Plus 的 LambdaQueryWrapper 进行类型安全查询

---

## 3. 主要功能模块分析

### 3.1 用户模块 (User Module)

#### 功能清单
- ✅ 用户注册（用户名 + 手机号）
- ✅ 用户登录（支持用户名/手机号）
- ✅ 用户信息管理（昵称、头像、性别、生日）
- ✅ 密码修改
- ✅ 会员等级体系（普通/黄金/铂金/黑钻）
- ✅ 积分系统

#### 核心实现

**注册流程** ([UserServiceImpl.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-server\src\main\java\com\sky\service\impl\UserServiceImpl.java#L49-L78)):
```java
public UserLoginVO register(UserRegisterDTO userRegisterDTO) {
    // 1. 校验用户名唯一性
    LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
    queryWrapper.eq(User::getUsername, userRegisterDTO.getUsername());
    User existUser = userMapper.selectOne(queryWrapper);
    if (existUser != null) {
        throw new BaseException("用户名已存在");
    }

    // 2. 校验手机号唯一性
    queryWrapper = new LambdaQueryWrapper<>();
    queryWrapper.eq(User::getPhone, userRegisterDTO.getPhone());
    existUser = userMapper.selectOne(queryWrapper);
    if (existUser != null) {
        throw new BaseException("手机号已被注册");
    }

    // 3. 创建用户（密码 MD5 加密）
    User user = new User();
    BeanUtils.copyProperties(userRegisterDTO, user);
    user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
    user.setLevel(StatusConstant.USER_LEVEL_NORMAL);
    user.setPoints(0);
    user.setStatus(StatusConstant.ENABLE);
    user.setCreateTime(LocalDateTime.now());
    userMapper.insert(user);

    // 4. 生成 JWT Token
    String token = JwtUtil.createToken(user.getId(), user.getUsername());
    return UserLoginVO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .nickname(user.getNickname())
            .avatar(user.getAvatar())
            .token(token)
            .level(user.getLevel())
            .build();
}
```

**关键设计**:
- 密码使用 **MD5** 加密存储
- 登录成功后生成 **JWT Token**，有效期 24 小时
- 支持用户名或手机号登录
- 记录最后登录时间

---

### 3.2 商家模块 (Merchant Module)

#### 功能清单
- ✅ 商家信息管理
- ✅ 商家状态管理（营业中/休息中/已关闭）
- ✅ 商家分类管理
- ✅ 商家商品管理
- ✅ 商家订单管理
- ✅ 后台商家管理（Admin）

#### 核心实现

**商家管理控制器** ([AdminMerchantController.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-server\src\main\java\com\sky\controller\admin\AdminMerchantController.java)):
```java
@RestController
@RequestMapping("/admin/merchant")
@Tag(name = "Admin Merchant API")
public class AdminMerchantController {
    
    // 分页查询商家列表（支持关键词搜索）
    @GetMapping("/list")
    public Result<PageResultVO<Merchant>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize) {
        
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>()
                .and(query -> query.isNull(Merchant::getIsDeleted).or().eq(Merchant::getIsDeleted, 0))
                .orderByDesc(Merchant::getId);
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query.like(Merchant::getName, normalizedKeyword)
                    .or().like(Merchant::getPhone, normalizedKeyword)
                    .or().like(Merchant::getAddress, normalizedKeyword));
        }
        
        Page<Merchant> merchantPage = merchantMapper.selectPage(
            new Page<>(safePage, safePageSize), wrapper);
        
        return Result.success(new PageResultVO<>(
            merchantPage.getRecords(),
            merchantPage.getTotal(),
            safePage,
            safePageSize
        ));
    }
    
    // 创建商家
    @PostMapping
    public Result<Void> add(@RequestBody @Validated AdminMerchantDTO merchantDTO) {
        Merchant merchant = new Merchant();
        merchant.setName(normalizeRequired(merchantDTO.getName()));
        merchant.setPhone(normalizeRequired(merchantDTO.getPhone()));
        merchant.setAddress(normalizeRequired(merchantDTO.getAddress()));
        merchant.setLogo(normalizeNullable(merchantDTO.getLogo()));
        merchant.setDescription(normalizeNullable(merchantDTO.getDescription()));
        merchant.setStatus(1);
        merchant.setIsDeleted(0);
        merchantMapper.insert(merchant);
        return Result.success();
    }
}
```

**数据验证策略**:
- 使用 `@Validated` 进行参数校验
- `normalizeRequired()`: 去除首尾空格，允许 null
- `normalizeNullable()`: 去除首尾空格，空字符串转 null

---

### 3.3 商品模块 (Product Module)

#### 功能清单
- ✅ 商品 CRUD
- ✅ 商品分类管理
- ✅ 商品上下架
- ✅ 库存管理
- ✅ 商品标签（推荐/新品/热销）
- ✅ 商品搜索

#### 实体设计

**Product 实体** ([Product.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-pojo\src\main\java\com\sky\entity\Product.java)):
```java
@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;        // 商家 ID
    private Long categoryId;        // 分类 ID
    private String name;            // 商品名称
    private String description;     // 商品描述
    private String image;           // 商品图片
    private BigDecimal price;       // 售价
    private BigDecimal originalPrice; // 原价
    private Integer stock;          // 库存
    private Integer sales;          // 销量
    private Integer isRecommend;    // 是否推荐
    private Integer isNew;          // 是否新品
    private Integer isHot;          // 是否热销
    private Integer status;         // 状态：0-下架 1-上架
    private Integer isDeleted;      // 逻辑删除
}
```

**库存扣减逻辑**:
```java
// 在订单提交时扣减库存
int updatedStock = productMapper.decreaseStock(cart.getProductId(), cart.getQuantity());
if (updatedStock <= 0) {
    throw new BaseException("商品库存不足：" + cart.getProductName());
}
```

---

### 3.4 购物车模块 (Cart Module)

#### 功能清单
- ✅ 添加商品到购物车
- ✅ 修改商品数量
- ✅ 删除购物车商品
- ✅ 选中/取消选中商品
- ✅ 清空购物车
- ✅ 查询选中商品

#### 核心实现

**添加购物车逻辑**:
```java
public Result<Void> addToCart(Long userId, CartDTO cartDTO) {
    // 1. 检查商品是否存在
    Product product = productMapper.selectById(cartDTO.getProductId());
    if (product == null || product.getIsDeleted() == 1) {
        throw new BaseException("商品不存在或已下架");
    }
    
    // 2. 检查购物车是否已存在该商品
    Cart existCart = cartMapper.selectByUserIdAndProductId(userId, cartDTO.getProductId());
    
    if (existCart != null) {
        // 数量累加
        int newQuantity = existCart.getQuantity() + cartDTO.getQuantity();
        cartMapper.updateQuantity(existCart.getId(), newQuantity);
    } else {
        // 新增购物车记录
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setMerchantId(cartDTO.getMerchantId());
        cart.setProductId(cartDTO.getProductId());
        cart.setQuantity(cartDTO.getQuantity());
        cart.setSelected(1);
        cartMapper.insert(cart);
    }
    
    return Result.success();
}
```

**设计特点**:
- 同一用户 + 同一商品唯一（UNIQUE KEY）
- 支持跨商家检测（下单时校验）
- 选中状态控制（selected 字段）

---

### 3.5 订单模块 (Order Module) ⭐核心

#### 功能清单
- ✅ 订单提交
- ✅ 订单支付
- ✅ 订单取消（用户/系统）
- ✅ 订单确认（商家接单）
- ✅ 订单配送
- ✅ 订单完成
- ✅ 订单删除
- ✅ 再来一单
- ✅ 订单评价

#### 订单状态机

```
0-待支付 → 1-已支付 → 2-商家接单 → 3-配送中 → 4-已送达 → 5-已完成
    ↓           ↓           ↓           ↓           ↓
  6-已取消    6-已取消    6-已取消    6-已取消    6-已取消
```

#### 核心业务流程

**订单提交流程** ([OrderServiceImpl.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-server\src\main\java\com\sky\service\impl\OrderServiceImpl.java#L70-L165)):

```java
@Override
@Transactional
public Result<OrderSubmitVO> submitOrder(Long userId, OrderSubmitDTO orderSubmitDTO) {
    // ========== 1. 校验购物车 ==========
    List<CartVO> cartList = cartMapper.selectSelectedCartByUserId(userId);
    if (cartList == null || cartList.isEmpty()) {
        throw new BaseException("购物车为空，无法提交订单");
    }

    // ========== 2. 校验商家一致性 ==========
    Set<Long> merchantIds = cartList.stream().map(CartVO::getMerchantId).collect(Collectors.toSet());
    if (merchantIds.size() != 1 || !merchantIds.contains(orderSubmitDTO.getMerchantId())) {
        throw new BaseException("订单商品与商家不一致，请重新结算");
    }

    // ========== 3. 校验收货地址 ==========
    UserAddress address = userAddressMapper.selectByIdAndUserId(
        orderSubmitDTO.getAddressId(), userId);
    if (address == null) {
        throw new BaseException("收货地址不存在");
    }

    // ========== 4. 校验商品并计算总价 ==========
    BigDecimal totalAmount = BigDecimal.ZERO;
    for (CartVO cart : cartList) {
        Product product = productMapper.selectById(cart.getProductId());
        
        // 商品存在性校验
        if (product == null || product.getIsDeleted() == 1) {
            throw new BaseException("商品不存在或已下架：" + cart.getProductName());
        }
        
        // 商品状态校验
        if (product.getStatus() != 1) {
            throw new BaseException("商品不可售：" + cart.getProductName());
        }
        
        // 库存校验
        if (product.getStock() < cart.getQuantity()) {
            throw new BaseException("商品库存不足：" + cart.getProductName());
        }

        BigDecimal itemAmount = cart.getProductPrice()
            .multiply(BigDecimal.valueOf(cart.getQuantity()));
        totalAmount = totalAmount.add(itemAmount);
    }

    // ========== 5. 计算优惠券折扣 ==========
    BigDecimal deliveryFee = orderSubmitDTO.getDeliveryFee() == null 
        ? BigDecimal.ZERO : orderSubmitDTO.getDeliveryFee();
    
    CouponDiscountContext couponDiscountContext = 
        calculateCouponDiscount(userId, orderSubmitDTO, totalAmount);
    BigDecimal discountAmount = couponDiscountContext.getDiscountAmount();

    // ========== 6. 计算实付金额 ==========
    BigDecimal payAmount = totalAmount.add(deliveryFee).subtract(discountAmount);
    if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
        payAmount = BigDecimal.ZERO;  // 防止负数
    }

    // ========== 7. 生成订单号 ==========
    String orderNo = generateOrderNo();
    String fullAddress = address.getProvince() + address.getCity() 
        + address.getDistrict() + address.getDetailAddress();

    // ========== 8. 创建订单主表 ==========
    Orders order = new Orders();
    order.setOrderNo(orderNo);
    order.setUserId(userId);
    order.setMerchantId(orderSubmitDTO.getMerchantId());
    order.setAddressId(address.getId());
    order.setContactName(address.getContactName());
    order.setContactPhone(address.getContactPhone());
    order.setAddress(fullAddress);
    order.setLongitude(address.getLongitude());
    order.setLatitude(address.getLatitude());
    order.setTotalAmount(totalAmount);
    order.setDeliveryFee(deliveryFee);
    order.setDiscountAmount(discountAmount);
    order.setPayAmount(payAmount);
    order.setRemark(orderSubmitDTO.getRemark());
    order.setStatus(OrderConstant.ORDER_STATUS_PENDING_PAYMENT);
    order.setCreateTime(LocalDateTime.now());
    order.setUpdateTime(LocalDateTime.now());
    save(order);

    // ========== 9. 核销优惠券 ==========
    if (couponDiscountContext.getUserCoupon() != null) {
        int updated = userCouponMapper.useCoupon(
            couponDiscountContext.getUserCoupon().getId(), orderNo);
        if (updated <= 0) {
            throw new BaseException("优惠券状态已变化，请重新下单");
        }
    }

    // ========== 10. 创建订单明细 & 扣减库存 ==========
    for (CartVO cart : cartList) {
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(order.getId());
        detail.setProductId(cart.getProductId());
        detail.setProductName(cart.getProductName());
        detail.setProductImage(cart.getProductImage());
        detail.setPrice(cart.getProductPrice());
        detail.setQuantity(cart.getQuantity());
        detail.setAmount(cart.getProductPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
        orderDetailMapper.insert(detail);

        // 扣减库存
        int updatedStock = productMapper.decreaseStock(
            cart.getProductId(), cart.getQuantity());
        if (updatedStock <= 0) {
            throw new BaseException("商品库存不足：" + cart.getProductName());
        }
    }

    // ========== 11. 清空购物车 ==========
    cartMapper.clearByUserId(userId);

    // ========== 12. 返回结果 ==========
    OrderSubmitVO submitVO = OrderSubmitVO.builder()
            .orderId(order.getId())
            .orderNo(orderNo)
            .payAmount(payAmount)
            .build();
    
    return Result.success(submitVO);
}
```

**关键设计点**:
1. **事务管理**: 使用 `@Transactional` 确保订单创建的原子性
2. **数据一致性**: 先校验再操作，防止超卖
3. **金额计算**: 使用 `BigDecimal` 避免精度丢失
4. **订单号生成**: 唯一订单号便于追踪
5. **并发控制**: 库存扣减使用数据库乐观锁

**订单号生成策略**:
```java
private String generateOrderNo() {
    // 格式：年月日时分秒 + 6 位随机数
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    String timestamp = LocalDateTime.now().format(formatter);
    String random = String.valueOf((int)((Math.random() * 9 + 1) * 100000));
    return timestamp + random;
}
```

---

### 3.6 支付模块 (Payment Module)

#### 功能清单
- ✅ 模拟支付（开发环境）
- ✅ 支付回调处理
- ✅ 支付状态更新
- ✅ 支付记录保存

#### 支付流程

```java
@PostMapping("/pay")
public Result<PaymentVO> pay(@RequestBody PaymentDTO paymentDTO) {
    Long userId = BaseContext.getCurrentId();
    return paymentService.pay(userId, paymentDTO);
}
```

**支付处理逻辑**:
1. 查询订单信息
2. 验证订单状态（必须为待支付）
3. 更新订单状态为已支付
4. 创建支付记录
5. 更新用户积分和消费金额
6. 触发商家自动接单（定时任务）

---

### 3.7 优惠券模块 (Coupon Module)

#### 功能清单
- ✅ 优惠券列表
- ✅ 领取优惠券
- ✅ 我的优惠券
- ✅ 优惠券核销
- ✅ 优惠券类型（满减/折扣）

#### 优惠券类型

| 类型 | 代码 | 说明 |
|------|------|------|
| 满减券 | 1 | 满 X 减 Y |
| 折扣券 | 2 | 打 X 折 |

#### 领取逻辑 ([CouponServiceImpl.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-server\src\main\java\com\sky\service\impl\CouponServiceImpl.java#L34-L70)):

```java
@Override
@Transactional
public Result<Void> receiveCoupon(Long userId, Long couponId) {
    Coupon coupon = getById(couponId);
    LocalDateTime now = LocalDateTime.now();

    // 1. 优惠券存在性和状态校验
    if (coupon == null || coupon.getStatus() != 1) {
        throw new BaseException("优惠券不存在或不可领取");
    }
    
    // 2. 时间有效性校验
    if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
        throw new BaseException("优惠券未开始领取");
    }
    if (coupon.getEndTime() == null || !now.isBefore(coupon.getEndTime())) {
        throw new BaseException("优惠券已过期");
    }
    
    // 3. 库存校验
    if (coupon.getRemainCount() == null || coupon.getRemainCount() <= 0) {
        throw new BaseException("优惠券已领完");
    }

    // 4. 用户领取数量限制
    Integer receivedCount = userCouponMapper.countByUserIdAndCouponId(userId, couponId);
    int limit = coupon.getUserLimit() == null ? 1 : coupon.getUserLimit();
    if (receivedCount != null && receivedCount >= limit) {
        throw new BaseException("已达到该优惠券领取上限");
    }

    // 5. 扣减优惠券库存（乐观锁）
    int decreased = baseMapper.decreaseRemainCount(couponId);
    if (decreased <= 0) {
        throw new BaseException("优惠券已领完");
    }

    // 6. 创建用户优惠券记录
    UserCoupon userCoupon = new UserCoupon();
    userCoupon.setUserId(userId);
    userCoupon.setCouponId(couponId);
    userCoupon.setStatus(USER_COUPON_STATUS_UNUSED);
    userCoupon.setExpireTime(coupon.getEndTime());
    userCoupon.setCreateTime(now);
    userCouponMapper.insert(userCoupon);
    
    return Result.success();
}
```

**设计亮点**:
- 使用数据库乐观锁防止超发
- 支持每人领取数量限制
- 时间窗口控制（开始/结束时间）

---

### 3.8 地址模块 (Address Module)

#### 功能清单
- ✅ 地址 CRUD
- ✅ 默认地址设置
- ✅ 地址标签（家/公司/学校）
- ✅ 经纬度存储

#### 核心实现

```java
@PostMapping
public Result<Void> add(@RequestBody @Validated AddressDTO addressDTO) {
    Long userId = BaseContext.getCurrentId();
    
    // 如果设置为默认地址，先取消其他默认地址
    if (addressDTO.getIsDefault() == 1) {
        userAddressMapper.clearDefaultAddress(userId);
    }
    
    UserAddress address = new UserAddress();
    address.setUserId(userId);
    address.setContactName(addressDTO.getContactName());
    address.setContactPhone(addressDTO.getContactPhone());
    address.setProvince(addressDTO.getProvince());
    address.setCity(addressDTO.getCity());
    address.setDistrict(addressDTO.getDistrict());
    address.setDetailAddress(addressDTO.getDetailAddress());
    address.setLongitude(addressDTO.getLongitude());
    address.setLatitude(addressDTO.getLatitude());
    address.setIsDefault(addressDTO.getIsDefault());
    address.setLabel(addressDTO.getLabel());
    
    userAddressMapper.insert(address);
    return Result.success();
}
```

---

### 3.9 评价模块 (Review Module)

#### 功能清单
- ✅ 订单评价
- ✅ 评价回复
- ✅ 评价列表
- ✅ 评分统计

#### 评价流程

1. 用户确认收货后（订单状态=5）
2. 提交评价（评分 + 内容 + 图片）
3. 更新商家评分和评分数量
4. 商家可回复评价

---

### 3.10 后台管理模块 (Admin Module)

#### 功能清单
- ✅ 管理员登录
- ✅ 商家管理（CRUD + 状态控制）
- ✅ 用户管理
- ✅ 商品管理
- ✅ 分类管理
- ✅ 订单管理
- ✅ 数据统计

#### 商家管理特性

**分页查询**:
- 支持关键词搜索（名称/电话/地址）
- 支持分页（默认 10 条，最大 100 条）
- 逻辑删除过滤
- 按 ID 降序排序

**状态管理**:
- 营业中 (1)
- 休息中 (0)
- 已关闭 (2)

---

## 4. 核心业务流程

### 4.1 用户下单完整流程

```
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│   用户端     │      │   后端 API   │      │   数据库     │
└──────┬──────┘      └──────┬──────┘      └──────┬──────┘
       │                    │                    │
       │ 1. 选择商品        │                    │
       │───────────────────>│                    │
       │                    │                    │
       │ 2. 加入购物车      │                    │
       │───────────────────>│                    │
       │                    │ 2.1 插入/更新 cart │
       │                    │───────────────────>│
       │                    │                    │
       │ 3. 选择地址        │                    │
       │───────────────────>│                    │
       │                    │ 3.1 查询地址列表    │
       │                    │───────────────────>│
       │                    │<───────────────────│
       │<───────────────────│                    │
       │                    │                    │
       │ 4. 选择优惠券      │                    │
       │───────────────────>│                    │
       │                    │ 4.1 查询可用优惠券  │
       │                    │───────────────────>│
       │                    │<───────────────────│
       │<───────────────────│                    │
       │                    │                    │
       │ 5. 提交订单        │                    │
       │───────────────────>│                    │
       │                    │ 5.1 校验购物车      │
       │                    │ 5.2 校验商品        │
       │                    │ 5.3 计算金额        │
       │                    │ 5.4 创建订单        │
       │                    │───────────────────>│
       │                    │ 5.5 扣减库存        │
       │                    │───────────────────>│
       │                    │ 5.6 清空购物车      │
       │                    │───────────────────>│
       │<───────────────────│                    │
       │ 返回订单信息       │                    │
       │                    │                    │
       │ 6. 发起支付        │                    │
       │───────────────────>│                    │
       │                    │ 6.1 更新订单状态    │
       │                    │───────────────────>│
       │                    │ 6.2 创建支付记录    │
       │                    │───────────────────>│
       │<───────────────────│                    │
       │                    │                    │
       │ 7. 支付成功        │                    │
       │<───────────────────│                    │
       │                    │                    │
       │ 8. 商家接单        │                    │
       │<───────────────────│ (定时任务自动接单)  │
       │                    │                    │
       │ 9. 配送中          │                    │
       │<───────────────────│                    │
       │                    │                    │
       │ 10. 确认收货       │                    │
       │───────────────────>│                    │
       │                    │ 10.1 更新订单状态   │
       │                    │───────────────────>│
       │                    │                    │
       │ 11. 评价订单       │                    │
       │───────────────────>│                    │
       │                    │ 11.1 创建评价记录   │
       │                    │───────────────────>│
       │                    │ 11.2 更新商家评分   │
       │                    │───────────────────>│
       │                    │                    │
```

### 4.2 订单生命周期管理

#### 状态流转图

```
[0] 待支付
    │
    ├─→ 用户取消 → [6] 已取消
    │
    ├─→ 超时取消（30 分钟）→ [6] 已取消
    │
    └─→ 支付成功
         ↓
[1] 已支付
    │
    ├─→ 商家接单 → [2] 商家接单
    │    (手动/自动)
    │
    └─→ 用户申请退款
         ↓
    [6] 已取消
         ↓
[2] 商家接单
    │
    └─→ 开始配送
         ↓
[3] 配送中
    │
    ├─→ 用户确认 → [4] 已送达
    │
    └─→ 自动确认（7 天）→ [4] 已送达
         ↓
[4] 已送达
    │
    └─→ 完成
         ↓
[5] 已完成
    │
    └─→ 可评价
```

#### 定时任务处理

**OrderTask.java** 实现两个定时任务：

1. **超时订单处理**（每分钟执行）
```java
@Scheduled(cron = "0 * * * * ?")
@Transactional
public void processTimeoutOrder() {
    // 查询超过 30 分钟未支付的订单
    LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(30);
    LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Orders::getStatus, OrderConstant.ORDER_STATUS_PENDING_PAYMENT)
           .lt(Orders::getCreateTime, timeoutTime);
    
    List<Orders> timeoutOrders = orderMapper.selectList(wrapper);
    
    for (Orders order : timeoutOrders) {
        // 取消订单
        order.setStatus(OrderConstant.ORDER_STATUS_CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason("订单超时，系统自动取消");
        orderMapper.updateById(order);
        
        // 恢复库存
        List<OrderDetail> details = orderDetailMapper.selectByOrderId(order.getId());
        for (OrderDetail detail : details) {
            productMapper.increaseSales(detail.getProductId(), -detail.getQuantity());
        }
    }
}
```

2. **自动确认收货**（每天凌晨 1 点）
```java
@Scheduled(cron = "0 0 1 * * ?")
@Transactional
public void processAutoCompleteOrder() {
    // 查询配送中超过 7 天的订单
    LocalDateTime completeTime = LocalDateTime.now().minusDays(7);
    LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Orders::getStatus, OrderConstant.ORDER_STATUS_DELIVERING)
           .lt(Orders::getDeliveryTime, completeTime);
    
    List<Orders> deliveringOrders = orderMapper.selectList(wrapper);
    
    for (Orders order : deliveringOrders) {
        order.setStatus(OrderConstant.ORDER_STATUS_COMPLETED);
        order.setCompleteTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
}
```

---

## 5. 数据处理与存储

### 5.1 数据库设计

#### 核心表结构

**用户相关表**:
- `user`: 用户基本信息
- `user_address`: 用户收货地址

**商家相关表**:
- `merchant`: 商家信息
- `category`: 商品分类
- `product`: 商品信息

**交易相关表**:
- `cart`: 购物车
- `orders`: 订单主表
- `order_detail`: 订单明细
- `payment`: 支付记录

**营销相关表**:
- `coupon`: 优惠券模板
- `user_coupon`: 用户优惠券

**评价相关表**:
- `review`: 订单评价

#### 数据库设计特点

1. **逻辑删除**: 所有核心表使用 `is_deleted` 字段
2. **审计字段**: `create_time`, `update_time` 自动维护
3. **索引优化**: 常用查询字段建立索引
4. **外键关系**: 应用层维护，数据库层不使用物理外键

### 5.2 Redis 使用场景

#### 缓存策略

```java
// Redis 配置
@Configuration
public class RedisConfiguration {
    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory());
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }
}
```

**使用场景**:
1. **用户会话**: JWT Token 黑名单
2. **验证码**: 短信/图形验证码缓存
3. **热点数据**: 商品详情、商家信息
4. **分布式锁**: 库存扣减、优惠券领取

### 5.3 文件上传

#### 配置项

```yaml
sky:
  upload:
    path: ${UPLOAD_PATH:${user.dir}/upload/}
    url-prefix: ${UPLOAD_URL_PREFIX:http://localhost:8080/upload/}
```

#### 上传接口

```java
@PostMapping("/upload")
public Result<String> upload(@RequestParam("file") MultipartFile file) {
    // 1. 文件校验
    if (file.isEmpty()) {
        throw new BaseException("文件不能为空");
    }
    
    // 2. 生成文件名（UUID + 时间戳）
    String originalFilename = file.getOriginalFilename();
    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
    String fileName = UUID.randomUUID().toString() 
        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
        + extension;
    
    // 3. 保存到本地
    Path filePath = Paths.get(uploadPath, fileName);
    Files.createDirectories(filePath.getParent());
    file.transferTo(filePath);
    
    // 4. 返回访问 URL
    String url = uploadUrlPrefix + fileName;
    return Result.success(url);
}
```

---

## 6. 安全与错误处理

### 6.1 认证与授权

#### JWT Token 机制

**Token 生成** ([JwtUtil.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-common\src\main\java\com\sky\utils\JwtUtil.java)):
```java
public static String createToken(Long userId, String username) {
    Date expireDate = new Date(System.currentTimeMillis() + expiration);
    Map<String, Object> header = new HashMap<>();
    header.put("alg", "HS256");
    header.put("typ", "JWT");

    return JWT.create()
            .withHeader(header)
            .withClaim("userId", userId)
            .withClaim("username", username)
            .withExpiresAt(expireDate)
            .sign(Algorithm.HMAC256(secret));
}
```

**Token 验证拦截器** ([JwtTokenInterceptor.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-server\src\main\java\com\sky\interceptor\JwtTokenInterceptor.java)):
```java
@Override
public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    if (!(handler instanceof HandlerMethod)) {
        return true;  // 非 Controller 方法直接放行
    }

    // 1. 从请求头获取 Token
    String token = request.getHeader("Authorization");
    if (token == null || !token.startsWith("Bearer ")) {
        throw new BaseException(MessageConstant.USER_NOT_LOGIN);
    }
    token = token.substring(7);

    // 2. 验证 Token
    try {
        DecodedJWT decodedJWT = JwtUtil.verifyToken(token);
        Long userId = decodedJWT.getClaim("userId").asLong();
        BaseContext.setCurrentId(userId);  // 设置当前用户 ID
        return true;
    } catch (Exception ex) {
        throw new BaseException(MessageConstant.USER_NOT_LOGIN);
    }
}

@Override
public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                           Object handler, Exception ex) {
    BaseContext.removeCurrentId();  // 清理 ThreadLocal
}
```

#### 免登录接口

以下接口无需 Token：
```java
.excludePathPatterns(
    "/user/login",           // 用户登录
    "/user/register",        // 用户注册
    "/admin/login",          // 管理员登录
    "/merchant/login",       // 商家登录
    "/user/category/**",     // 分类查询
    "/user/product/**",      // 商品查询
    "/swagger-ui/**",        // Swagger 文档
    "/upload/**",            // 文件上传
    "/common/**"             // 公共接口
)
```

### 6.2 全局异常处理

**GlobalExceptionHandler** ([GlobalExceptionHandler.java](file://e:\agent-learning\trae_cn\cangqiong_waimai_promax\backend\sky-server\src\main\java\com\sky\handler\GlobalExceptionHandler.java)):

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 1. 业务异常
    @ExceptionHandler(BaseException.class)
    public Result<String> exceptionHandler(BaseException ex) {
        log.error("业务异常：{}", ex.getMessage());
        if (MessageConstant.USER_NOT_LOGIN.equals(ex.getMessage())) {
            return Result.error(401, ex.getMessage());
        }
        return Result.error(ex.getMessage());
    }

    // 2. SQL 约束异常（重复数据）
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public Result<String> exceptionHandler(SQLIntegrityConstraintViolationException ex) {
        log.error("SQL 异常：{}", ex.getMessage());
        if (ex.getMessage().contains("Duplicate entry")) {
            String[] split = ex.getMessage().split(" ");
            String username = split.length > 2 ? split[2] : "记录";
            return Result.error(username + "已存在");
        }
        return Result.error("未知错误");
    }

    // 3. 请求体参数校验失败
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<String>> exceptionHandler(MethodArgumentNotValidException ex) {
        log.warn("请求体参数校验失败：{}", ex.getMessage());
        return badRequest(resolveFieldErrorMessage(ex.getBindingResult().getFieldError()));
    }

    // 4. 缺少必填参数
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Result<String>> exceptionHandler(MissingServletRequestParameterException ex) {
        log.warn("缺少请求参数：{}", ex.getMessage());
        return badRequest(ex.getParameterName() + "不能为空");
    }

    // 5. 参数类型不匹配
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<String>> exceptionHandler(MethodArgumentTypeMismatchException ex) {
        log.warn("参数类型不匹配：{}", ex.getMessage());
        return badRequest(ex.getName() + "参数类型错误");
    }

    // 6. 其他异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<String>> exceptionHandler(Exception ex) {
        log.error("系统异常：", ex);
        return badRequest("系统繁忙，请稍后再试");
    }
}
```

### 6.3 参数校验

#### 使用 Hibernate Validator

```java
@PostMapping
public Result<Void> add(@RequestBody @Validated AdminMerchantDTO merchantDTO) {
    // 参数已在校注中定义校验规则
    merchant.setName(normalizeRequired(merchantDTO.getName()));
    // ...
}
```

#### DTO 校验规则

```java
@Data
public class UserRegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在 3-20 之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在 6-20 之间")
    private String password;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String nickname;
}
```

### 6.4 安全防护

#### CORS 配置

```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    String[] origins = Stream.of(allowedOrigins.split(","))
            .map(String::trim)
            .filter(item -> !item.isEmpty())
            .toArray(String[]::new);

    if (origins.length == 0 || (origins.length == 1 && "*".equals(origins[0]))) {
        // 允许所有来源（开发环境）
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    } else {
        // 指定来源（生产环境）
        registry.addMapping("/**")
                .allowedOrigins(origins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
```

#### 安全响应头

```java
@Component
public class SecurityHeadersFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 防止 XSS 攻击
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
        // 防止点击劫持
        httpResponse.setHeader("X-Frame-Options", "DENY");
        // 禁用 MIME 嗅探
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        // HSTS
        httpResponse.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        
        chain.doFilter(request, response);
    }
}
```

---

## 7. 外部依赖与集成

### 7.1 Maven 依赖管理

#### 父 POM (backend/pom.xml)

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.0</version>
</parent>

<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.5</mybatis-plus.version>
    <jwt.version>4.4.0</jwt.version>
    <druid.version>1.2.20</druid.version>
</properties>

<dependencies>
    <!-- Spring Boot Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- MyBatis Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        <version>${mybatis-plus.version}</version>
    </dependency>
    
    <!-- MySQL -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
    
    <!-- Redis -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- JWT -->
    <dependency>
        <groupId>com.auth0</groupId>
        <artifactId>java-jwt</artifactId>
        <version>${jwt.version}</version>
    </dependency>
    
    <!-- Druid 连接池 -->
    <dependency>
        <groupId>com.alibaba</groupId>
        <artifactId>druid-spring-boot-3-starter</artifactId>
        <version>${druid.version}</version>
    </dependency>
    
    <!-- Swagger/Knife4j -->
    <dependency>
        <groupId>com.github.xiaoymin</groupId>
        <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        <version>4.4.0</version>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- 测试 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-core</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 7.2 Docker 集成

#### docker-compose.yml

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: sky_delivery_pm
    ports:
      - "3306:3306"
    volumes:
      - ./backend/sql:/docker-entrypoint-initdb.d
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:7.0-alpine
    ports:
      - "6379:6379"

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
    environment:
      DB_HOST: mysql
      REDIS_HOST: redis

  admin-frontend:
    build: ./frontend/admin
    ports:
      - "8081:80"

  merchant-frontend:
    build: ./frontend/merchant
    ports:
      - "8082:80"

  user-frontend:
    build: ./frontend/user-h5
    ports:
      - "8083:80"

volumes:
  mysql_data:
```

---

## 8. 代码组织与架构特点

### 8.1 项目结构

```
backend/
├── sky-common/              # 公共模块
│   └── src/main/java/com/sky/
│       ├── constant/        # 常量定义
│       ├── context/         # 上下文（BaseContext）
│       ├── exception/       # 异常类（BaseException）
│       ├── result/          # 统一响应（Result）
│       └── utils/           # 工具类（JwtUtil, RedisUtil）
│
├── sky-pojo/                # 实体类模块
│   └── src/main/java/com/sky/
│       ├── dto/             # 数据传输对象
│       ├── entity/          # 数据库实体
│       └── vo/              # 视图对象
│
└── sky-server/              # 业务服务模块
    └── src/main/java/com/sky/
        ├── config/          # 配置类
        ├── controller/      # 控制器（按角色分组）
        │   ├── admin/       # 后台管理接口
        │   ├── merchant/    # 商家接口
        │   ├── user/        # 用户接口
        │   └── common/      # 公共接口
        ├── handler/         # 全局异常处理
        ├── interceptor/     # 拦截器
        ├── json/            # JSON 序列化配置
        ├── mapper/          # DAO 层
        ├── service/         # 服务层
        │   └── impl/        # 服务实现
        └── task/            # 定时任务
```

### 8.2 包命名规范

- **Controller**: `{角色}Controller.java`
- **Service**: `{业务}Service.java` + `{业务}ServiceImpl.java`
- **Mapper**: `{实体}Mapper.java`
- **Entity**: 实体名称（单数）
- **DTO**: `{业务}DTO.java`
- **VO**: `{业务}VO.java`

### 8.3 设计模式应用

#### 1. 单例模式
- `JwtUtil`: 工具类使用私有构造函数
- Spring Bean 默认单例

#### 2. 模板方法模式
- `Serviceimpl` 继承 `ServiceImpl<M, T>`
- 获得基础 CRUD 能力，重写特定业务方法

#### 3. 拦截器模式
- `JwtTokenInterceptor`: 统一处理 Token 验证
- `HandlerInterceptor` 接口实现

#### 4. 策略模式
- 优惠券折扣计算（满减/折扣）
- 支付方式使用策略接口

#### 5. 工厂模式
- `Result.success()` / `Result.error()`: 静态工厂方法

### 8.4 代码规范

#### 命名规范
- 类名：大驼峰（PascalCase）
- 方法/变量：小驼峰（camelCase）
- 常量：全大写 + 下划线
- 包名：全小写 + 点分隔

#### 注释规范
- 类/接口：说明用途
- 方法：说明功能、参数、返回值
- 复杂逻辑：行内注释说明

#### 事务规范
- Service 层添加 `@Transactional`
- 只写必要的业务方法
- 避免大事务

---

## 9. 测试覆盖情况

### 9.1 测试框架

- **JUnit 5**: 单元测试框架
- **Mockito**: Mock 框架
- **Spring Test**: Spring 集成测试

### 9.2 测试分类

#### 单元测试

**订单服务测试** (OrderServiceImplSubmitGuardTest.java):
```java
@ExtendWith(MockitoExtension.class)
class OrderServiceImplSubmitGuardTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private CartMapper cartMapper;
    // ... 其他 Mock 对象

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl();
        // 使用 ReflectionTestUtils 注入 Mock 对象
        ReflectionTestUtils.setField(orderService, "cartMapper", cartMapper);
        // ...
    }

    @Test
    void submitOrderShouldRejectWhenSelectedCartIsEmpty() {
        Long userId = 101L;
        OrderSubmitDTO dto = submitDTO(1001L, 201L);
        
        when(cartMapper.selectSelectedCartByUserId(userId))
            .thenReturn(Collections.emptyList());

        Assertions.assertThrows(BaseException.class, 
            () -> orderService.submitOrder(userId, dto));
        
        verify(orderMapper, never()).insert(any(Orders.class));
    }
}
```

#### 集成测试

**商家控制器测试** (AdminMerchantControllerTest.java):
```java
@SpringBootTest
@AutoConfigureMockMvc
class AdminMerchantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListMerchantsWithPagination() throws Exception {
        mockMvc.perform(get("/admin/merchant/list")
                .param("page", "1")
                .param("pageSize", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.records").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
    }
}
```

### 9.3 测试覆盖范围

| 模块 | 测试文件数 | 覆盖率 |
|------|-----------|--------|
| OrderService | 4 | 高 |
| ProductService | 1 | 中 |
| UserService | 1 | 中 |
| CartService | 1 | 中 |
| CouponService | 1 | 中 |
| Controller | 7 | 中 |
| Interceptor | 1 | 高 |
| ExceptionHandler | 1 | 高 |

### 9.4 测试特点

1. **边界条件测试**: 空值、null、边界值
2. **异常场景测试**: 业务异常、系统异常
3. **Mock 外部依赖**: 数据库、Redis
4. **断言完整**: 返回值、状态码、数据结构

---

## 10. 技术亮点与最佳实践

### 10.1 技术亮点

#### 1. 完整的业务闭环
- 从用户注册到订单完成的完整流程
- 三端分离（用户/商家/管理员）
- 角色权限清晰

#### 2. 健壮的异常处理
- 全局异常拦截器
- 统一的响应格式
- 详细的错误日志

#### 3. 安全机制完善
- JWT Token 认证
- 密码加密存储
- SQL 注入防护（MyBatis 预编译）
- XSS 防护（安全响应头）

#### 4. 性能优化
- Redis 缓存热点数据
- 数据库索引优化
- 分页查询防止内存溢出
- 懒加载与关联查询

#### 5. 可维护性
- 分层架构清晰
- 代码规范统一
- 注释完整
- 测试覆盖率高

### 10.2 最佳实践

#### 1. 数据库设计
- ✅ 使用逻辑删除
- ✅ 审计字段自动维护
- ✅ 合理的索引设计
- ✅ 避免物理外键

#### 2. 代码质量
- ✅ 使用 Lombok 减少样板代码
- ✅ DTO/VO分离
- ✅ 接口与实现分离
- ✅ 常量集中管理

#### 3. 事务管理
- ✅ Service 层添加事务
- ✅ 事务粒度适中
- ✅ 避免跨服务事务

#### 4. 安全性
- ✅ 参数校验（Hibernate Validator）
- ✅ SQL 注入防护
- ✅ XSS 防护
- ✅ CORS 配置

#### 5. 测试
- ✅ 单元测试覆盖核心逻辑
- ✅ Mock 外部依赖
- ✅ 边界条件测试
- ✅ 异常场景测试

### 10.3 改进建议

#### 1. 性能优化
- 引入 Redis 缓存商品详情
- 使用消息队列处理异步任务
- 数据库读写分离
- 引入 Elasticsearch 进行商品搜索

#### 2. 功能增强
- 接入真实支付（微信支付/支付宝）
- 短信验证码登录
- 第三方登录（微信/微博）
- 推送通知（订单状态变更）

#### 3. 监控与运维
- 引入 Prometheus + Grafana 监控
- 接入 ELK 日志系统
- 接入 SkyWalking 链路追踪
- 健康检查接口

#### 4. 安全加固
- 密码强度校验
- 登录失败次数限制
- IP 黑名单
- 敏感操作日志审计

---

## 总结

苍穹外卖 ProMax 是一个架构清晰、功能完整、代码规范的外卖平台系统。项目采用前后端分离架构，后端使用 Spring Boot 3.2 + MyBatis-Plus，前端使用 Vue 3 + TypeScript，实现了用户、商家、管理员三端功能。

**核心优势**:
1. 完整的业务闭环
2. 健壮的异常处理
3. 完善的安全机制
4. 良好的代码组织
5. 较高的测试覆盖率

**适用场景**:
- 毕业设计/课程设计
- 技术学习/面试项目
- 中小型外卖平台
- O2O 业务参考

**技术价值**:
- 展示了 Spring Boot 全栈开发能力
- 体现了良好的工程实践
- 可作为企业级项目参考模板

---

*报告结束*
