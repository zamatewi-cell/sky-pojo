package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券VO
 */
@Data
public class UserCouponVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long couponId;

    private String name;

    private Integer type;

    private BigDecimal amount;

    /**
     * 兼容前端历史字段，值与 amount 一致。
     */
    private BigDecimal discountAmount;

    private BigDecimal minAmount;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    private LocalDateTime useTime;

    private String orderNo;

    private LocalDateTime expireTime;

    private LocalDateTime createTime;
}
