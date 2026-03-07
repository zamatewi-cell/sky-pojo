package com.sky.constant;

/**
 * 订单相关常量
 */
public class OrderConstant {

    // 订单状态
    public static final Integer ORDER_STATUS_PENDING_PAYMENT = 0;      // 待付款
    public static final Integer ORDER_STATUS_PAID = 1;                 // 已付款/待发货
    public static final Integer ORDER_STATUS_DELIVERING = 2;           // 配送中
    public static final Integer ORDER_STATUS_COMPLETED = 3;            // 已完成
    public static final Integer ORDER_STATUS_CANCELLED = 4;            // 已取消
    public static final Integer ORDER_STATUS_REFUNDING = 5;            // 退款中
    public static final Integer ORDER_STATUS_REFUNDED = 6;             // 已退款

    // 支付方式
    public static final Integer PAY_TYPE_WECHAT = 1;                   // 微信支付
    public static final Integer PAY_TYPE_ALIPAY = 2;                   // 支付宝
    public static final Integer PAY_TYPE_BALANCE = 3;                  // 余额支付

    // 订单超时时间（分钟）
    public static final Integer ORDER_TIMEOUT_MINUTES = 30;
}
