# 苍穹外卖 ProMax - 项目规则说明

> 本文档说明本项目的项目规则配置和使用方法

---

## 📋 规则概览

本项目已配置以下项目规则，所有规则仅在本项目范围内生效：

| 规则文件 | 生效方式 | 适用文件 | 说明 |
|---------|---------|---------|------|
| [java-code-style.md](./.trae/rules/java-code-style.md) | 始终生效 | `**/*.java` | Java 代码风格规范 |
| [frontend-code-style.md](./.trae/rules/frontend-code-style.md) | 始终生效 | `**/*.ts, **/*.vue, **/*.js` | 前端代码风格规范 |
| [api-development.md](./.trae/rules/api-development.md) | 始终生效 | `**/controller/**/*.java, **/api/**/*.ts` | API 开发规范 |
| [database-development.md](./.trae/rules/database-development.md) | 始终生效 | `**/*.sql, **/mapper/**/*.java, **/entity/**/*.java` | 数据库开发规范 |

---

## 🎯 核心规范摘要

### Java 开发规范

#### 缩进
- ✅ **4 个空格缩进**（禁止使用制表符）

#### 命名约定
| 类型 | 规范 | 示例 |
|------|------|------|
| 包名 | 全小写，点分隔 | `com.sky.controller` |
| 类名 | 大驼峰（PascalCase） | `OrderController` |
| 方法名 | 小驼峰（camelCase） | `submitOrder()` |
| 变量/参数 | 小驼峰（camelCase） | `userId` |
| 常量 | 全大写下划线分隔 | `MAX_ORDER_COUNT` |

#### 依赖注入
- ✅ 优先使用构造器注入（`@RequiredArgsConstructor`）
- ❌ 禁止使用字段注入（`@Autowired`）

#### 禁止使用的 API
- `System.out.println()` → 使用 `log.info()`
- `Date` / `Calendar` → 使用 `java.time` 包
- `BigDecimal(double)` → 使用 `BigDecimal(String)`
- `@Autowired` 字段注入 → 使用构造器注入

---

### 前端开发规范

#### 缩进
- ✅ **2 个空格缩进**（禁止使用制表符）

#### 命名约定
| 类型 | 规范 | 示例 |
|------|------|------|
| Vue 组件 | 大驼峰（PascalCase） | `OrderList.vue` |
| TS/JS 文件 | 小驼峰（camelCase） | `orderApi.ts` |
| 变量/函数 | 小驼峰（camelCase） | `fetchOrders()` |
| 常量 | 全大写下划线分隔 | `API_BASE_URL` |
| 类型/接口 | 大驼峰（PascalCase） | `Order` |

#### Vue 3 规范
- ✅ 使用 `<script setup>` 语法
- ✅ 使用 Composition API
- ✅ 使用 Pinia 管理状态

#### 禁止使用的 API
- `var` → 使用 `const` / `let`
- `any` → 使用具体类型或 `unknown`
- Options API → 使用 Composition API
- Vuex → 使用 Pinia

---

### API 开发规范

#### RESTful 设计
| HTTP 方法 | 用途 | 示例 |
|-----------|------|------|
| GET | 查询 | `GET /api/v1/orders` |
| POST | 创建 | `POST /api/v1/orders` |
| PUT | 更新 | `PUT /api/v1/orders/{id}` |
| DELETE | 删除 | `DELETE /api/v1/orders/{id}` |

#### 统一响应格式
```json
{
  "code": 1,
  "msg": "success",
  "data": { ... }
}
```

---

### 数据库开发规范

#### 命名约定
| 类型 | 规范 | 示例 |
|------|------|------|
| 表名 | 小写下划线，业务前缀 | `sky_order` |
| 字段名 | 小写下划线 | `order_number` |
| 普通索引 | `idx_{表}_{字段}` | `idx_sky_order_user_id` |
| 唯一索引 | `uk_{表}_{字段}` | `uk_sky_order_order_number` |

#### 必选字段
所有表必须包含：
- `id` - 主键
- `create_time` - 创建时间
- `update_time` - 更新时间
- `create_user` - 创建人
- `update_user` - 更新人
- `is_deleted` - 逻辑删除标识

---

## 📁 目录结构

```
.trae/
└── rules/
    ├── java-code-style.md          # Java 代码风格规范
    ├── frontend-code-style.md      # 前端代码风格规范
    ├── api-development.md          # API 开发规范
    └── database-development.md     # 数据库开发规范
```

---

## 🚀 使用说明

### 如何应用规则

所有规则配置了 `alwaysApply: true`，会在本项目的所有 AI 对话中自动生效。

### 查看规则

点击对话输入框左上角的规则标签，或直接查看 `.trae/rules/` 目录下的规则文件。

### 自定义规则

如需添加或修改规则，编辑 `.trae/rules/` 目录下的对应文件。

---

## 📊 技能配置评估报告

详细的技能配置评估请查看：[SKILLS_EVALUATION_REPORT.md](../SKILLS_EVALUATION_REPORT.md)

---

## 📝 相关文档

- [功能实现分析报告](../FUNCTIONAL_ANALYSIS_REPORT.md)
- [项目总结](../PROJECT_SUMMARY.md)
- [最终测试报告](../FINAL_TEST_REPORT_2026-03-04.md)
- [构建指南](../BUILD_GUIDE.md)

---

*最后更新：2026-03-11*
