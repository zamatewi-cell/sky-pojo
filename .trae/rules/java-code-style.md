---
alwaysApply: true
globs:
  - "**/*.java"
  - "**/*.kt"
description: "本项目后端 Java 代码风格规范，适用于所有 Java 文件"
---

# 苍穹外卖 ProMax - Java 代码风格规范

> 适用范围：所有 Java 源代码文件  
> 生效方式：始终生效  
> 最后更新：2026-03-11

---

## 1. 缩进与格式化

### 1.1 缩进规则
- **必须使用 4 个空格缩进**（禁止使用制表符）
- 类、方法、控制结构内部都需要缩进
- 连续缩进的层级保持一致

### 1.2 代码换行
- 每行代码不超过 120 个字符
- 方法参数较多时，每个参数换行
- 链式调用时，每个调用换行并缩进

### 1.3 大括号风格
- 使用 K&R 风格（左大括号不换行）
- 右大括号单独占一行

**示例：**
```java
public class OrderController {
    
    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@RequestBody OrderSubmitDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("订单信息不能为空");
        }
        return orderService.submitOrder(dto);
    }
}
```

---

## 2. 命名约定

### 2.1 包命名
- 全小写，用点分隔
- 使用公司域名反转 + 项目名 + 模块名
- 禁止使用下划线或驼峰

**示例：**
```java
com.sky.controller
com.sky.service
com.sky.mapper
com.sky.entity
com.sky.dto
com.sky.vo
com.sky.utils
com.sky.config
com.sky.handler
com.sky.interceptor
```

### 2.2 类/接口命名
- 大驼峰命名法（PascalCase）
- 使用名词，避免缩写
- 接口使用形容词或名词

**示例：**
```java
// 类
OrderController
UserService
OrderServiceImpl
OrderMapper

// 接口
UserService
OrderService
Cacheable
Serializable
```

### 2.3 方法命名
- 小驼峰命名法（camelCase）
- 使用动词开头（get, set, is, has, save, update, delete, query, list 等）
- 布尔类型方法使用 is/has/can 前缀

**示例：**
```java
getOrderById()
setUserName()
isActive()
hasPermission()
saveOrder()
updateOrder()
deleteOrder()
listOrders()
queryByStatus()
```

### 2.4 变量/参数命名
- 小驼峰命名法（camelCase）
- 使用有意义的名称，避免单字母（循环变量除外）
- 避免使用拼音

**示例：**
```java
// 好的命名
Long userId;
String userName;
List<Order> orderList;
BigDecimal totalAmount;

// 避免的命名
Long u;
String n;
List<Order> l;
BigDecimal ta;
```

### 2.5 常量命名
- 全大写，下划线分隔（UPPER_SNAKE_CASE）
- 使用 `static final` 修饰
- 接口常量使用枚举替代

**示例：**
```java
public static final int MAX_ORDER_COUNT = 100;
public static final String DEFAULT_STATUS = "PENDING";
public static final BigDecimal DELIVERY_FEE = new BigDecimal("5.00");
```

---

## 3. 注解使用规范

### 3.1 类级别注解
- 按以下顺序排列：
  1. `@RestController` / `@Controller` / `@Service` / `@Component`
  2. `@RequestMapping`
  3. `@Tag` (Swagger)
  4. `@Slf4j` (Lombok)
  5. `@RequiredArgsConstructor` (Lombok)

**示例：**
```java
@RestController
@RequestMapping("/user/order")
@Tag(name = "订单接口")
@Slf4j
@RequiredArgsConstructor
public class OrderController {
    // ...
}
```

### 3.2 方法级别注解
- 按以下顺序排列：
  1. HTTP 方法注解：`@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping`
  2. `@Operation` (Swagger)
  3. `@Transactional`
  4. `@Cacheable` / `@CacheEvict` / `@CachePut`
  5. `@Validated`

**示例：**
```java
@PostMapping("/submit")
@Operation(summary = "提交订单")
@Transactional(rollbackFor = Exception.class)
@CacheEvict(value = "orderCache", allEntries = true)
public Result<OrderSubmitVO> submit(@RequestBody @Validated OrderSubmitDTO dto) {
    // ...
}
```

### 3.3 字段注解
- 按以下顺序排列：
  1. `@Autowired` / `@Resource` / `@Inject`（优先使用构造器注入）
  2. `@Schema` (Swagger)
  3. `@TableField` (MyBatis-Plus)
  4. `@NotNull` / `@NotBlank` / `@NotEmpty` (Validation)

**示例：**
```java
@Schema(description = "订单ID")
@TableId(value = "id", type = IdType.AUTO)
private Long id;

@Schema(description = "订单号")
@NotBlank(message = "订单号不能为空")
@TableField("order_number")
private String orderNumber;
```

---

## 4. 依赖注入规范

### 4.1 优先使用构造器注入
- 使用 Lombok 的 `@RequiredArgsConstructor` 简化代码
- 避免使用字段注入（`@Autowired`）

**示例：**
```java
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    // ...
}
```

### 4.2 避免字段注入
```java
// ❌ 不推荐
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    // ...
}
```

---

## 5. 异常处理规范

### 5.1 使用统一异常
- 抛出业务异常使用 `BusinessException`
- 抛出参数异常使用 `IllegalArgumentException`
- 所有异常在 `GlobalExceptionHandler` 中统一处理

**示例：**
```java
if (order == null) {
    throw new BusinessException("订单不存在");
}

if (userId == null) {
    throw new IllegalArgumentException("用户ID不能为空");
}
```

### 5.2 事务管理
- 需要事务的方法使用 `@Transactional(rollbackFor = Exception.class)`
- 确保所有异常都能触发回滚

**示例：**
```java
@Transactional(rollbackFor = Exception.class)
public void submitOrder(OrderSubmitDTO dto) {
    // 操作 1
    // 操作 2
    // 操作 3
}
```

---

## 6. 日志规范

### 6.1 使用 Lombok @Slf4j
- 在类上添加 `@Slf4j` 注解
- 避免使用 `System.out.println`

**示例：**
```java
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    
    public void submitOrder(OrderSubmitDTO dto) {
        log.info("开始提交订单，用户ID: {}", dto.getUserId());
        try {
            // ...
            log.info("订单提交成功，订单号: {}", orderNumber);
        } catch (Exception e) {
            log.error("订单提交失败", e);
            throw e;
        }
    }
}
```

### 6.2 日志级别使用
- `error`: 错误日志，系统故障
- `warn`: 警告日志，不影响主流程
- `info`: 关键业务流程
- `debug`: 调试信息，开发阶段

---

## 7. 禁止使用的 API

| API | 替代方案 | 原因 |
|-----|---------|------|
| `System.out.println()` | 使用 `log.info()` / `log.debug()` | 不利于日志管理 |
| `Date` / `Calendar` | 使用 `java.time` 包下的类（`LocalDateTime`, `LocalDate`） | 线程不安全，API 设计差 |
| `BigDecimal(double)` | 使用 `BigDecimal(String)` | 精度丢失问题 |
| `StringBuffer` | 使用 `StringBuilder` | 不需要线程安全时性能更好 |
| `Vector` / `Hashtable` | 使用 `ArrayList` / `HashMap` | 不需要线程安全时性能更好 |
| `@Autowired` 字段注入 | 使用构造器注入（`@RequiredArgsConstructor`） | 不利于测试和依赖管理 |
| 原生 `JDBC` | 使用 `MyBatis-Plus` | 代码重复，易出错 |
| `JSON.parseObject()` 无类型参数 | 使用带类型参数的方法 | 类型不安全 |

---

## 8. 最佳实践检查清单

### 8.1 代码提交前检查
- [ ] 代码格式化完成
- [ ] 所有命名符合规范
- [ ] 没有使用禁止的 API
- [ ] 添加了必要的日志
- [ ] 添加了必要的注解
- [ ] 异常处理完善
- [ ] 事务配置正确
- [ ] 依赖注入使用构造器方式
- [ ] 没有编译警告

### 8.2 Code Review 检查清单
- [ ] 代码风格符合规范
- [ ] 没有安全漏洞
- [ ] SQL 注入防护
- [ ] XSS 攻击防护
- [ ] 敏感数据加密
- [ ] 业务逻辑正确
- [ ] 边界条件处理
- [ ] 错误处理完善
- [ ] 测试覆盖充分

---

*本规则自动适用于本项目所有 Java 文件*
