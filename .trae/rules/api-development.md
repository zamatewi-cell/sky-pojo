---
alwaysApply: true
globs:
  - "**/controller/**/*.java"
  - "**/Controller.java"
  - "**/api/**/*.ts"
  - "**/api.ts"
description: "本项目 API 开发规范，适用于所有控制器和 API 文件"
---

# 苍穹外卖 ProMax - API 开发规范

> 适用范围：后端 Controller 和前端 API 模块  
> 生效方式：始终生效  
> 最后更新：2026-03-11

---

## 1. RESTful API 设计原则

### 1.1 URL 路径规范
- 使用名词复数形式
- 使用小写字母和连字符（kebab-case）
- 层级不超过 3 层
- 版本号放在路径前缀

**示例：**
```
✅ 好的设计
/api/v1/users
/api/v1/orders
/api/v1/orders/{id}
/api/v1/orders/{id}/items
/api/v1/products
/api/v1/categories

❌ 避免的设计
/api/v1/getUsers
/api/v1/orderList
/api/v1/orders/create
/api/v1/user/1/order/2/item/3
```

### 1.2 HTTP 方法使用

| 方法 | 用途 | 示例 |
|------|------|------|
| GET | 查询资源 | `GET /api/v1/orders` `GET /api/v1/orders/{id}` |
| POST | 创建资源 | `POST /api/v1/orders` |
| PUT | 完整更新资源 | `PUT /api/v1/orders/{id}` |
| PATCH | 部分更新资源 | `PATCH /api/v1/orders/{id}/status` |
| DELETE | 删除资源 | `DELETE /api/v1/orders/{id}` |

### 1.3 路径参数 vs 查询参数
- **路径参数**：资源标识（ID）
- **查询参数**：过滤、排序、分页

**示例：**
```java
// 路径参数：资源标识
@GetMapping("/orders/{id}")
public Result<OrderVO> getById(@PathVariable Long id) { }

// 查询参数：过滤、分页
@GetMapping("/orders")
public Result<PageResult<OrderVO>> list(
    @RequestParam(required = false) Integer status,
    @RequestParam(defaultValue = "1") Integer page,
    @RequestParam(defaultValue = "10") Integer pageSize
) { }
```

---

## 2. 统一响应格式

### 2.1 后端响应结构
所有 API 响应必须使用统一的 `Result` 包装类。

**Result 类定义：**
```java
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Result<T> {
    
    @Schema(description = "状态码：1成功，0和其它数字为失败")
    private Integer code;
    
    @Schema(description = "提示信息")
    private String msg;
    
    @Schema(description = "数据")
    private T data;
    
    public static <T> Result<T> success() {
        return Result.<T>builder()
            .code(1)
            .msg("success")
            .build();
    }
    
    public static <T> Result<T> success(T data) {
        return Result.<T>builder()
            .code(1)
            .msg("success")
            .data(data)
            .build();
    }
    
    public static <T> Result<T> success(String msg, T data) {
        return Result.<T>builder()
            .code(1)
            .msg(msg)
            .data(data)
            .build();
    }
    
    public static <T> Result<T> error(String msg) {
        return Result.<T>builder()
            .code(0)
            .msg(msg)
            .build();
    }
    
    public static <T> Result<T> error(Integer code, String msg) {
        return Result.<T>builder()
            .code(code)
            .msg(msg)
            .build();
    }
}
```

### 2.2 响应示例

**成功响应：**
```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "id": 1,
    "orderNumber": "202403110001",
    "status": 1
  }
}
```

**列表响应：**
```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "total": 100,
    "records": [
      { "id": 1, "name": "..." },
      { "id": 2, "name": "..." }
    ]
  }
}
```

**错误响应：**
```json
{
  "code": 0,
  "msg": "订单不存在",
  "data": null
}
```

### 2.3 分页响应结构
```java
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PageResult<T> {
    
    @Schema(description = "总记录数")
    private Long total;
    
    @Schema(description = "当前页数据")
    private List<T> records;
}
```

---

## 3. Controller 开发规范

### 3.1 Controller 分层
按用户角色划分 Controller 包：
- `com.sky.controller.admin` - 管理端接口
- `com.sky.controller.merchant` - 商家端接口
- `com.sky.controller.user` - 用户端接口

### 3.2 Controller 注解规范

**示例：**
```java
@RestController
@RequestMapping("/user/order")
@Tag(name = "订单接口")
@Slf4j
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    @PostMapping("/submit")
    @Operation(summary = "提交订单")
    public Result<OrderSubmitVO> submit(@RequestBody @Validated OrderSubmitDTO orderSubmitDTO) {
        Long userId = BaseContext.getCurrentId();
        log.info("用户{}提交订单: {}", userId, orderSubmitDTO);
        return orderService.submitOrder(userId, orderSubmitDTO);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "查询订单详情")
    public Result<OrderVO> getById(@PathVariable Long id) {
        Long userId = BaseContext.getCurrentId();
        return orderService.getOrderDetail(userId, id);
    }
    
    @GetMapping("/list")
    @Operation(summary = "查询订单列表")
    public Result<List<OrderListVO>> list() {
        Long userId = BaseContext.getCurrentId();
        return orderService.listUserOrders(userId);
    }
    
    @PutMapping("/cancel/{id}")
    @Operation(summary = "取消订单")
    public Result<Void> cancel(
        @PathVariable Long id,
        @RequestParam(required = false) String reason
    ) {
        Long userId = BaseContext.getCurrentId();
        return orderService.cancelOrder(userId, id, reason);
    }
}
```

### 3.3 Controller 职责
- ✅ 参数校验
- ✅ 调用 Service 层
- ✅ 日志记录
- ✅ 返回统一响应
- ❌ 不包含业务逻辑
- ❌ 不直接操作数据库

---

## 4. DTO/VO 规范

### 4.1 DTO (Data Transfer Object)
用于接收请求参数

**示例：**
```java
@Data
@Schema(description = "订单提交DTO")
public class OrderSubmitDTO {
    
    @Schema(description = "地址簿id")
    @NotNull(message = "地址簿id不能为空")
    private Long addressBookId;
    
    @Schema(description = "支付方式")
    @NotNull(message = "支付方式不能为空")
    private Integer payMethod;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "淘口令")
    private String淘口令;
}
```

### 4.2 VO (View Object)
用于返回响应数据

**示例：**
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单提交VO")
public class OrderSubmitVO {
    
    @Schema(description = "订单id")
    private Long id;
    
    @Schema(description = "订单号")
    private String orderNumber;
    
    @Schema(description = "订单金额")
    private BigDecimal orderAmount;
    
    @Schema(description = "下单时间")
    private LocalDateTime orderTime;
}
```

### 4.3 校验注解使用
```java
@NotNull      // 不能为 null
@NotBlank     // 字符串不能为 null 且必须有内容
@NotEmpty     // 集合/数组不能为 null 且必须有元素
@Min          // 数字最小值
@Max          // 数字最大值
@Size         // 字符串/集合大小
@Pattern      // 正则匹配
@Email        // 邮箱格式
```

---

## 5. 错误码规范

### 5.1 错误码定义

| 范围 | 说明 | 示例 |
|------|------|------|
| 1 | 成功 | 1 |
| 0 | 通用错误 | 0 |
| 1xxxx | 用户相关错误 | 10001 - 用户不存在 |
| 2xxxx | 订单相关错误 | 20001 - 订单不存在 |
| 3xxxx | 商品相关错误 | 30001 - 商品不存在 |
| 4xxxx | 支付相关错误 | 40001 - 支付失败 |
| 5xxxx | 系统错误 | 50000 - 服务器内部错误 |

### 5.2 业务异常使用
```java
public class BusinessException extends RuntimeException {
    
    private Integer code;
    
    public BusinessException(String message) {
        super(message);
        this.code = 0;
    }
    
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}

// 使用示例
if (order == null) {
    throw new BusinessException(20001, "订单不存在");
}
```

---

## 6. 前端 API 调用规范

### 6.1 API 模块封装
按业务模块划分 API 文件，使用 TypeScript 定义类型。

**示例：**
```typescript
// api/order.ts
import request from '@/utils/request'

export interface OrderSubmitDTO {
  addressBookId: number
  payMethod: number
  remark?: string
}

export interface OrderSubmitVO {
  id: number
  orderNumber: string
  orderAmount: number
  orderTime: string
}

export interface OrderListVO {
  id: number
  number: string
  status: number
  orderTime: string
  amount: number
}

const orderApi = {
  submit(data: OrderSubmitDTO) {
    return request.post<OrderSubmitVO>('/user/order/submit', data)
  },

  getDetail(id: number) {
    return request.get<OrderVO>(`/user/order/${id}`)
  },

  list() {
    return request.get<OrderListVO[]>('/user/order/list')
  },

  listByStatus(status: number) {
    return request.get<OrderListVO[]>(`/user/order/list/${status}`)
  },

  cancel(id: number, reason?: string) {
    return request.put(`/user/order/cancel/${id}`, null, { params: { reason } })
  }
}

export default orderApi
```

### 6.2 组件中使用
```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import orderApi from '@/api/order'
import type { OrderListVO } from '@/api/order'

const orderList = ref<OrderListVO[]>([])
const loading = ref(false)

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.list()
    orderList.value = res.data
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleCancel = async (orderId: number, reason: string) => {
  try {
    await orderApi.cancel(orderId, reason)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    ElMessage.error('取消订单失败')
  }
}

onMounted(() => {
  fetchOrders()
})
</script>
```

---

## 7. Swagger/OpenAPI 注解规范

### 7.1 类级别注解
```java
@Tag(name = "订单接口", description = "订单相关接口")
public class OrderController { }
```

### 7.2 方法级别注解
```java
@Operation(
    summary = "提交订单",
    description = "用户提交订单，生成订单号，计算金额"
)
public Result<OrderSubmitVO> submit() { }
```

### 7.3 参数级别注解
```java
@Parameter(description = "订单ID", required = true)
@PathVariable Long id

@Parameter(description = "订单状态，1待付款 2待接单 3已接单 4派送中 5已完成 6已取消")
@RequestParam Integer status
```

### 7.4 DTO/VO 注解
```java
@Schema(description = "订单提交DTO")
public class OrderSubmitDTO {
    
    @Schema(description = "地址簿id", required = true)
    @NotNull(message = "地址簿id不能为空")
    private Long addressBookId;
}
```

---

## 8. 安全规范

### 8.1 认证
- 使用 JWT Token 认证
- Token 放在 Authorization Header 中
- 敏感接口必须登录才能访问

### 8.2 授权
- 基于角色的访问控制（RBAC）
- 用户只能操作自己的数据
- 管理端接口需要管理员权限

### 8.3 数据校验
- 所有输入参数必须校验
- 使用 @Validated 注解
- 防止 SQL 注入（使用 MyBatis-Plus）
- 防止 XSS 攻击（前端转义）

### 8.4 敏感数据
- 密码使用 MD5 加密存储
- 手机号、身份证号脱敏展示
- 不记录敏感信息到日志

---

## 9. 最佳实践检查清单

### 9.1 后端 API 检查清单
- [ ] URL 设计符合 RESTful 规范
- [ ] HTTP 方法使用正确
- [ ] 统一使用 Result 包装响应
- [ ] 使用 DTO 接收请求参数
- [ ] 使用 VO 返回响应数据
- [ ] 参数校验注解完整
- [ ] Swagger 注解完整
- [ ] Controller 不包含业务逻辑
- [ ] 异常处理完善
- [ ] 日志记录完整
- [ ] 权限控制正确
- [ ] 没有安全漏洞

### 9.2 前端 API 检查清单
- [ ] API 模块按业务划分
- [ ] TypeScript 类型定义完整
- [ ] 请求拦截器添加 Token
- [ ] 响应拦截器统一处理
- [ ] 错误提示友好
- [ ] Loading 状态处理
- [ ] 没有 any 类型

---

*本规则自动适用于本项目所有 API 开发*
