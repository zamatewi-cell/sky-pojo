package com.sky.constant;

/**
 * Redis缓存常量
 */
public class RedisConstant {

    // 缓存前缀
    public static final String CACHE_PREFIX = "sky:";

    // 用户缓存
    public static final String USER_CACHE_KEY = CACHE_PREFIX + "user:";
    public static final Long USER_CACHE_TTL = 30L; // 30分钟

    // 商品缓存
    public static final String PRODUCT_CACHE_KEY = CACHE_PREFIX + "product:";
    public static final String PRODUCT_LIST_CACHE_KEY = CACHE_PREFIX + "product:list:";
    public static final Long PRODUCT_CACHE_TTL = 60L; // 60分钟

    // 分类缓存
    public static final String CATEGORY_CACHE_KEY = CACHE_PREFIX + "category:";
    public static final String CATEGORY_LIST_CACHE_KEY = CACHE_PREFIX + "category:list:";
    public static final Long CATEGORY_CACHE_TTL = 120L; // 120分钟

    // 购物车缓存
    public static final String CART_CACHE_KEY = CACHE_PREFIX + "cart:";
    public static final Long CART_CACHE_TTL = 1440L; // 24小时

    // 订单缓存
    public static final String ORDER_CACHE_KEY = CACHE_PREFIX + "order:";
    public static final Long ORDER_CACHE_TTL = 30L; // 30分钟

    // 商家缓存
    public static final String MERCHANT_CACHE_KEY = CACHE_PREFIX + "merchant:";
    public static final Long MERCHANT_CACHE_TTL = 60L; // 60分钟

    // 验证码缓存
    public static final String VERIFY_CODE_CACHE_KEY = CACHE_PREFIX + "verify:code:";
    public static final Long VERIFY_CODE_CACHE_TTL = 5L; // 5分钟

    // Token缓存
    public static final String TOKEN_CACHE_KEY = CACHE_PREFIX + "token:";
    public static final Long TOKEN_CACHE_TTL = 1440L; // 24小时
    // 认证失败与锁定
    public static final String AUTH_FAILURE_CACHE_KEY = CACHE_PREFIX + "auth:failure:";
    public static final String AUTH_LOCK_CACHE_KEY = CACHE_PREFIX + "auth:lock:";
}
