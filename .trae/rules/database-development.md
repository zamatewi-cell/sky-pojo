---
alwaysApply: true
globs:
  - "**/*.sql"
  - "**/mapper/**/*.java"
  - "**/entity/**/*.java"
  - "**/pojo/**/*.java"
description: "本项目数据库开发规范，适用于 SQL 文件、Mapper 和 Entity 文件"
---

# 苍穹外卖 ProMax - 数据库开发规范

> 适用范围：SQL 文件、Mapper 文件、Entity 实体类  
> 生效方式：始终生效  
> 最后更新：2026-03-11

---

## 1. 数据库设计规范

### 1.1 命名规范

#### 表名命名
- 使用小写字母和下划线（snake_case）
- 使用复数形式
- 加上业务前缀（如 sky_）

**示例：**
```sql
sky_user
sky_order
sky_order_detail
sky_product
sky_category
sky_employee
sky_setmeal
sky_dish
sky_dish_flavor
sky_address_book
sky_shopping_cart
```

#### 字段名命名
- 使用小写字母和下划线（snake_case）
- 使用有意义的名称
- 避免使用拼音
- 避免使用 SQL 关键字

**示例：**
```sql
id
order_number
user_id
status
total_amount
create_time
update_time
create_user
update_user
is_deleted
```

#### 索引命名
- 普通索引：`idx_{表名}_{字段名}`
- 唯一索引：`uk_{表名}_{字段名}`
- 联合索引：`idx_{表名}_{字段1}_{字段2}`

**示例：**
```sql
idx_sky_order_user_id
idx_sky_order_status
uk_sky_order_order_number
idx_sky_order_create_time
```

### 1.2 字段类型选择

| 数据类型 | 适用场景 | 示例 |
|---------|---------|------|
| BIGINT | 主键、ID | `id BIGINT PRIMARY KEY AUTO_INCREMENT` |
| VARCHAR | 字符串、姓名、地址 | `username VARCHAR(32)` |
| TEXT | 长文本、描述 | `remark TEXT` |
| INT | 状态、数量、年龄 | `status INT` |
| DECIMAL | 金额、价格 | `amount DECIMAL(10,2)` |
| DATETIME | 时间 | `create_time DATETIME` |
| TINYINT | 布尔值、状态 | `is_deleted TINYINT DEFAULT 0` |
| JSON | 结构化数据 | `ext JSON` |

### 1.3 必选字段

所有表必须包含以下字段：

```sql
-- 主键
id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',

-- 创建时间
create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

-- 更新时间
update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

-- 创建人
create_user BIGINT COMMENT '创建人',

-- 更新人
update_user BIGINT COMMENT '更新人',

-- 逻辑删除标识
is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除 0未删除 1已删除'
```

### 1.4 表设计示例

```sql
-- 订单表
CREATE TABLE sky_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    order_number VARCHAR(50) NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户id',
    address_book_id BIGINT NOT NULL COMMENT '地址簿id',
    order_status INT NOT NULL DEFAULT 1 COMMENT '订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消',
    pay_status INT NOT NULL DEFAULT 0 COMMENT '支付状态 0未支付 1已支付 2退款',
    pay_method TINYINT COMMENT '支付方式 1微信 2支付宝',
    order_amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    remark VARCHAR(100) COMMENT '备注',
    phone VARCHAR(11) NOT NULL COMMENT '手机号',
    address VARCHAR(200) NOT NULL COMMENT '地址',
    user_name VARCHAR(32) COMMENT '用户名称',
    consignee VARCHAR(32) NOT NULL COMMENT '收货人',
    cancel_reason VARCHAR(100) COMMENT '订单取消原因',
    rejection_reason VARCHAR(100) COMMENT '拒单原因',
    cancel_time DATETIME COMMENT '订单取消时间',
    estimated_delivery_time DATETIME COMMENT '预计送达时间',
    delivery_time DATETIME COMMENT '实际送达时间',
    pack_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '打包费',
    delivery_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '配送费',
    tableware_number INT NOT NULL DEFAULT 1 COMMENT '餐具数量',
    tableware_status TINYINT NOT NULL DEFAULT 1 COMMENT '餐具状态 0否 1是',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    checkout_time DATETIME COMMENT '结账时间',
    pay_time DATETIME COMMENT '支付时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_user BIGINT COMMENT '创建人',
    update_user BIGINT COMMENT '更新人',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除 0未删除 1已删除',
    
    INDEX idx_sky_order_user_id (user_id),
    INDEX idx_sky_order_order_status (order_status),
    INDEX idx_sky_order_create_time (create_time),
    UNIQUE INDEX uk_sky_order_order_number (order_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
```

---

## 2. MyBatis-Plus 使用规范

### 2.1 Entity 实体类规范

```java
package com.sky.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sky_order")
@Schema(description = "订单实体")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键")
    private Long id;

    @TableField("order_number")
    @Schema(description = "订单号")
    private String orderNumber;

    @TableField("user_id")
    @Schema(description = "用户id")
    private Long userId;

    @TableField("order_status")
    @Schema(description = "订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消")
    private Integer orderStatus;

    @TableField("pay_status")
    @Schema(description = "支付状态 0未支付 1已支付 2退款")
    private Integer payStatus;

    @TableField("order_amount")
    @Schema(description = "订单金额")
    private BigDecimal orderAmount;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableField(value = "create_user", fill = FieldFill.INSERT)
    @Schema(description = "创建人")
    private Long createUser;

    @TableField(value = "update_user", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新人")
    private Long updateUser;

    @TableLogic
    @TableField("is_deleted")
    @Schema(description = "是否删除 0未删除 1已删除")
    private Integer isDeleted;
}
```

### 2.2 Mapper 接口规范

```java
package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT * FROM sky_order WHERE order_number = #{orderNumber}")
    Order getByOrderNumber(@Param("orderNumber") String orderNumber);

    @Select("SELECT * FROM sky_order WHERE user_id = #{userId} AND order_status = #{status}")
    List<Order> listByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Select("SELECT * FROM sky_order WHERE order_status = #{status} AND order_time < #{time}")
    List<Order> listByStatusAndTimeBefore(@Param("status") Integer status, @Param("time") LocalDateTime time);

    int updateStatusById(@Param("id") Long id, @Param("status") Integer status);

    int statisticsOrderCount(@Param("status") Integer status, 
                              @Param("beginTime") LocalDateTime beginTime,
                              @Param("endTime") LocalDateTime endTime);

    BigDecimal statisticsTurnover(@Param("status") Integer status,
                                   @Param("beginTime") LocalDateTime beginTime,
                                   @Param("endTime") LocalDateTime endTime);
}
```

### 2.3 Mapper XML 规范

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd" >
<mapper namespace="com.sky.mapper.OrderMapper">

    <update id="updateStatusById">
        UPDATE sky_order
        SET order_status = #{status},
            update_time = NOW()
        WHERE id = #{id}
    </update>

    <select id="statisticsOrderCount" resultType="int">
        SELECT COUNT(*)
        FROM sky_order
        <where>
            order_status = #{status}
            <if test="beginTime != null">
                AND order_time &gt;= #{beginTime}
            </if>
            <if test="endTime != null">
                AND order_time &lt;= #{endTime}
            </if>
            AND is_deleted = 0
        </where>
    </select>

    <select id="statisticsTurnover" resultType="java.math.BigDecimal">
        SELECT IFNULL(SUM(order_amount), 0)
        FROM sky_order
        <where>
            order_status = #{status}
            <if test="beginTime != null">
                AND order_time &gt;= #{beginTime}
            </if>
            <if test="endTime != null">
                AND order_time &lt;= #{endTime}
            </if>
            AND is_deleted = 0
        </where>
    </select>

</mapper>
```

---

## 3. MyBatis-Plus 条件构造器使用规范

### 3.1 QueryWrapper 使用

```java
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderMapper orderMapper;
    
    public List<Order> listByUserId(Long userId) {
        return orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getIsDeleted, 0)
                .orderByDesc(Order::getCreateTime)
        );
    }
    
    public Order getByOrderNumber(String orderNumber) {
        return orderMapper.selectOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNumber, orderNumber)
                .eq(Order::getIsDeleted, 0)
        );
    }
    
    public List<Order> listByStatusAndTime(Integer status, LocalDateTime beginTime, LocalDateTime endTime) {
        return orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderStatus, status)
                .between(Order::getCreateTime, beginTime, endTime)
                .eq(Order::getIsDeleted, 0)
                .orderByDesc(Order::getCreateTime)
        );
    }
}
```

### 3.2 UpdateWrapper 使用

```java
public void updateStatus(Long id, Integer status) {
    orderMapper.update(null,
        new LambdaUpdateWrapper<Order>()
            .eq(Order::getId, id)
            .set(Order::getOrderStatus, status)
            .set(Order::getUpdateTime, LocalDateTime.now())
    );
}
```

---

## 4. 禁止使用的 API

| API | 替代方案 | 原因 |
|-----|---------|------|
| 原生 JDBC Statement | MyBatis-Plus | SQL 注入风险 |
| 字符串拼接 SQL | QueryWrapper / XML | SQL 注入风险 |
| `SELECT *` | 明确指定字段 | 性能问题 |
| 物理删除 | 逻辑删除（@TableLogic） | 数据安全 |
| 无索引查询 | 添加合适索引 | 性能问题 |
| 大事务 | 拆分事务 | 并发性能 |

---

## 5. 最佳实践检查清单

### 5.1 数据库设计检查清单
- [ ] 表名使用 snake_case，加业务前缀
- [ ] 字段名使用 snake_case
- [ ] 所有表包含必选字段（id, create_time, update_time, create_user, update_user, is_deleted）
- [ ] 字段类型选择合适
- [ ] 金额字段使用 DECIMAL(10,2)
- [ ] 时间字段使用 DATETIME
- [ ] 添加了合适的索引
- [ ] 索引命名规范
- [ ] 添加了字段注释
- [ ] 使用了逻辑删除
- [ ] 字符集使用 utf8mb4
- [ ] 存储引擎使用 InnoDB

### 5.2 Entity 检查清单
- [ ] 使用了 @TableName 注解
- [ ] 使用了 @TableId 注解
- [ ] 使用了 @TableField 注解
- [ ] 使用了 @TableLogic 注解
- [ ] 使用了 @Schema 注解
- [ ] 使用了 Lombok 注解
- [ ] 字段名与数据库字段映射正确
- [ ] 自动填充字段配置了 FieldFill
- [ ] 实现了 Serializable 接口

### 5.3 Mapper 检查清单
- [ ] 继承了 BaseMapper
- [ ] 使用了 @Mapper 注解
- [ ] 简单查询使用 QueryWrapper
- [ ] 复杂查询使用 XML
- [ ] SQL 使用了参数化查询
- [ ] 没有 SQL 注入风险
- [ ] 查询条件包含 is_deleted = 0
- [ ] 添加了合适的注释

### 5.4 SQL 检查清单
- [ ] 避免使用 SELECT *
- [ ] 使用了合适的索引
- [ ] 没有全表扫描
- [ ] 分页查询使用了 LIMIT
- [ ] 使用了参数化查询
- [ ] 没有 SQL 注入风险
- [ ] 添加了合适的注释
- [ ] 逻辑删除条件正确

---

*本规则自动适用于本项目所有数据库开发*
