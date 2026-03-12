---
alwaysApply: true
globs:
  - "**/*.ts"
  - "**/*.tsx"
  - "**/*.vue"
  - "**/*.js"
  - "**/*.jsx"
description: "本项目前端 TypeScript/Vue 代码风格规范，适用于所有前端文件"
---

# 苍穹外卖 ProMax - TypeScript/Vue 代码风格规范

> 适用范围：所有前端源代码文件（.ts, .tsx, .vue, .js）  
> 生效方式：始终生效  
> 最后更新：2026-03-11

---

## 1. 缩进与格式化

### 1.1 缩进规则
- **必须使用 2 个空格缩进**（禁止使用制表符）
- 函数、控制结构、对象字面量内部都需要缩进
- 连续缩进的层级保持一致

### 1.2 代码换行
- 每行代码不超过 100 个字符
- 对象属性较多时，每个属性换行
- 函数参数较多时，每个参数换行

### 1.3 大括号风格
- 使用 K&R 风格（左大括号不换行）
- 右大括号单独占一行

**示例：**
```typescript
export const useOrderStore = defineStore('order', () => {
  const orderList = ref<Order[]>([])
  
  const fetchOrders = async () => {
    try {
      const res = await orderApi.list()
      orderList.value = res.data
    } catch (error) {
      console.error('获取订单失败', error)
    }
  }
  
  return {
    orderList,
    fetchOrders
  }
})
```

---

## 2. 命名约定

### 2.1 文件名
- Vue 组件：大驼峰（PascalCase），如 `OrderList.vue`, `UserProfile.vue`
- TypeScript/JavaScript 文件：小驼峰（camelCase），如 `orderApi.ts`, `userStore.ts`
- 工具函数文件：小驼峰，如 `formatUtils.ts`, `validationUtils.ts`
- 类型定义文件：小驼峰，如 `orderTypes.ts`, `userTypes.ts`

### 2.2 组件命名
- Vue 组件：大驼峰（PascalCase）
- 组件名应该是多个单词，避免单个单词

**示例：**
```typescript
// 好的命名
OrderList.vue
UserProfile.vue
ProductCard.vue
ShoppingCart.vue

// 避免的命名
Order.vue
User.vue
Product.vue
Cart.vue
```

### 2.3 变量/函数命名
- 小驼峰命名法（camelCase）
- 使用有意义的名称

**示例：**
```typescript
// 好的命名
const userName = ref('')
const orderList = ref<Order[]>([])
const fetchOrders = async () => { /* ... */ }
const formatDate = (date: Date) => { /* ... */ }

// 避免的命名
const n = ref('')
const l = ref<Order[]>([])
const f = async () => { /* ... */ }
```

### 2.4 常量命名
- 全大写，下划线分隔（UPPER_SNAKE_CASE）
- 使用 `const` 声明

**示例：**
```typescript
export const MAX_ORDER_COUNT = 100
export const DEFAULT_PAGE_SIZE = 10
export const API_BASE_URL = '/api'
export const TOKEN_KEY = 'sky_token'
```

### 2.5 类型/接口命名
- 大驼峰命名法（PascalCase）
- 接口名使用 `I` 前缀（可选，项目统一）

**示例：**
```typescript
export interface Order {
  id: number
  orderNumber: string
  status: OrderStatus
  totalAmount: number
  createTime: string
}

export interface User {
  id: number
  username: string
  phone: string
}

export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'DELIVERING' | 'COMPLETED' | 'CANCELLED'
```

### 2.6 Vue 组件内部命名
- Props：小驼峰
- Emits：小驼峰，动词前缀
- Refs：小驼峰

**示例：**
```vue
<script setup lang="ts">
const props = defineProps<{
  orderId: number
  orderStatus: string
}>()

const emit = defineEmits<{
  (e: 'updateStatus', status: string): void
  (e: 'cancelOrder', orderId: number): void
}>()

const orderFormRef = ref()
</script>
```

---

## 3. Vue 3 组件规范

### 3.1 Composition API 优先
- 使用 `<script setup>` 语法
- 使用 Composition API 而非 Options API

**示例：**
```vue
<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const count = ref(0)
const doubled = computed(() => count.value * 2)

const increment = () => {
  count.value++
}

onMounted(() => {
  console.log('组件已挂载')
})
</script>
```

### 3.2 组件结构顺序
1. `<script setup>` 导入
2. Props 定义
3. Emits 定义
4. 响应式数据
5. 计算属性
6. 方法
7. 生命周期钩子
8. `<template>`
9. `<style>`

**示例：**
```vue
<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// Props
const props = defineProps<{
  orderId: number
}>()

// Emits
const emit = defineEmits<{
  (e: 'refresh'): void
}>()

// 响应式数据
const orderDetail = ref<Order | null>(null)
const loading = ref(false)

// 计算属性
const canCancel = computed(() => {
  return orderDetail.value?.status === 'PENDING'
})

// 方法
const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await orderApi.getDetail(props.orderId)
    orderDetail.value = res.data
  } catch (error) {
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

const cancelOrder = async () => {
  try {
    await orderApi.cancel(props.orderId)
    ElMessage.success('订单已取消')
    emit('refresh')
  } catch (error) {
    ElMessage.error('取消订单失败')
  }
}

// 生命周期
onMounted(() => {
  fetchDetail()
})
</script>

<template>
  <div v-loading="loading">
    <!-- 模板内容 -->
  </div>
</template>

<style scoped lang="scss">
/* 样式 */
</style>
```

### 3.3 模板规范
- 使用 kebab-case 的组件名
- 使用缩写语法（`:`, `@`, `#`）
- 避免复杂表达式，使用计算属性

**示例：**
```vue
<template>
  <div class="order-list">
    <order-card
      v-for="order in orderList"
      :key="order.id"
      :order="order"
      @view="viewOrder"
    />
    
    <el-pagination
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="total"
      @current-change="handlePageChange"
    />
  </div>
</template>
```

---

## 4. Pinia Store 规范

### 4.1 Store 命名
- 使用 `use{业务}Store` 格式
- Store ID 使用小驼峰

**示例：**
```typescript
// stores/order.ts
export const useOrderStore = defineStore('order', () => {
  // ...
})

// stores/user.ts
export const useUserStore = defineStore('user', () => {
  // ...
})

// stores/cart.ts
export const useCartStore = defineStore('cart', () => {
  // ...
})
```

### 4.2 Store 结构
- 响应式状态
- 计算属性
- 方法
- 返回所有需要导出的内容

**示例：**
```typescript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import orderApi from '@/api/order'

export const useOrderStore = defineStore('order', () => {
  const orderList = ref<Order[]>([])
  const currentOrder = ref<Order | null>(null)
  const loading = ref(false)

  const totalCount = computed(() => orderList.value.length)
  const pendingOrders = computed(() => 
    orderList.value.filter(order => order.status === 'PENDING')
  )

  const fetchOrders = async () => {
    loading.value = true
    try {
      const res = await orderApi.list()
      orderList.value = res.data
    } catch (error) {
      console.error('获取订单失败', error)
    } finally {
      loading.value = false
    }
  }

  const setCurrentOrder = (order: Order) => {
    currentOrder.value = order
  }

  const clearCurrentOrder = () => {
    currentOrder.value = null
  }

  return {
    orderList,
    currentOrder,
    loading,
    totalCount,
    pendingOrders,
    fetchOrders,
    setCurrentOrder,
    clearCurrentOrder
  }
})
```

---

## 5. API 请求规范

### 5.1 API 模块结构
- 按业务模块划分 API 文件
- 使用 TypeScript 定义请求和响应类型

**示例：**
```typescript
// api/order.ts
import request from '@/utils/request'

export interface OrderSubmitDTO {
  addressBookId: number
  remark?: string
}

export interface OrderSubmitVO {
  id: number
  orderNumber: string
  orderAmount: number
}

export interface OrderListVO {
  id: number
  number: string
  status: number
  orderTime: string
  phone: string
  address: string
  userName: string
  consignee: string
  cancelReason?: string
  rejectionReason?: string
  cancelTime?: string
  estimatedDeliveryTime?: string
  deliveryTime?: string
  packAmount: number
  deliveryAmount: number
  tablewareNumber: number
  tablewareStatus: number
  amount: number
}

export interface OrderVO extends OrderListVO {
  orderDetailList: OrderDetail[]
}

export interface OrderDetail {
  id: number
  name: string
  image: string
  orderId: number
  dishId: number
  setmealId: number
  dishFlavor: string
  number: number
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
  },

  complete(id: number) {
    return request.put(`/user/order/complete/${id}`)
  },

  delete(id: number) {
    return request.delete(`/user/order/${id}`)
  },

  reorder(id: number) {
    return request.post(`/user/order/reorder/${id}`)
  }
}

export default orderApi
```

### 5.2 请求工具封装
```typescript
// utils/request.ts
import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000
})

request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = userStore.token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    if (res.code === 1) {
      return res
    } else {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
  },
  (error) => {
    if (error.response?.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      const userStore = useUserStore()
      userStore.logout()
      window.location.href = '/login'
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request
```

---

## 6. 禁止使用的 API

| API | 替代方案 | 原因 |
|-----|---------|------|
| `var` | 使用 `const` / `let` | 作用域混乱，易出错 |
| `any` | 使用具体类型或 `unknown` | 失去 TypeScript 类型安全 |
| `@ts-ignore` | 使用 `@ts-expect-error` 或修复类型 | 隐藏真实错误 |
| `eval()` | 避免使用 | 安全隐患，性能问题 |
| `document.write()` | 使用 DOM API | 性能问题，XSS 风险 |
| Options API | 使用 Composition API | 代码组织更好，类型安全 |
| Vuex | 使用 Pinia | 更简洁，更好的 TypeScript 支持 |
| Moment.js | 使用 date-fns / day.js | 包体积大，不再维护 |

---

## 7. 最佳实践检查清单

### 7.1 代码提交前检查
- [ ] 代码格式化完成
- [ ] 所有命名符合规范
- [ ] 没有使用禁止的 API
- [ ] TypeScript 类型定义完整
- [ ] 没有 `any` 类型
- [ ] 没有 `@ts-ignore`
- [ ] 组件使用 Composition API
- [ ] 使用 Pinia 管理状态
- [ ] 没有 ESLint 警告

### 7.2 Code Review 检查清单
- [ ] 代码风格符合规范
- [ ] 类型安全完整
- [ ] 响应式数据使用正确
- [ ] 组件职责单一
- [ ] API 封装合理
- [ ] 错误处理完善
- [ ] 用户体验良好
- [ ] 性能优化考虑

---

*本规则自动适用于本项目所有前端文件*
