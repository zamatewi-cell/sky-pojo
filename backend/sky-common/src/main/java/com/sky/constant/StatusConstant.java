package com.sky.constant;

/**
 * 状态常量
 */
public class StatusConstant {

    // 启用
    public static final Integer ENABLE = 1;

    // 禁用
    public static final Integer DISABLE = 0;

    // 订单状态
    public static final Integer ORDER_PENDING_PAYMENT = 0;
    public static final Integer ORDER_PAID = 1;
    public static final Integer ORDER_ACCEPTED = 2;
    public static final Integer ORDER_DELIVERING = 3;
    public static final Integer ORDER_DELIVERED = 4;
    public static final Integer ORDER_COMPLETED = 5;
    public static final Integer ORDER_CANCELLED = 6;

    // 支付状态
    public static final Integer PAYMENT_PENDING = 0;
    public static final Integer PAYMENT_SUCCESS = 1;
    public static final Integer PAYMENT_FAILED = 2;
    public static final Integer PAYMENT_REFUNDED = 3;

    // 用户等级
    public static final Integer USER_LEVEL_NORMAL = 1;
    public static final Integer USER_LEVEL_GOLD = 2;
    public static final Integer USER_LEVEL_PLATINUM = 3;
    public static final Integer USER_LEVEL_DIAMOND = 4;
}
