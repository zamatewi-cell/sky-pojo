package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.entity.Coupon;
import com.sky.result.Result;
import com.sky.vo.UserCouponVO;

import java.util.List;

/**
 * 优惠券Service
 */
public interface CouponService extends IService<Coupon> {

    /**
     * 查询有效的优惠券列表
     */
    Result<List<Coupon>> listActiveCoupons();

    /**
     * 领取优惠券
     */
    Result<Void> receiveCoupon(Long userId, Long couponId);

    /**
     * 查询用户的优惠券列表
     */
    Result<List<UserCouponVO>> listUserCoupons(Long userId);

    /**
     * 查询用户已使用的优惠券
     */
    Result<List<UserCouponVO>> listUsedCoupons(Long userId);
}
