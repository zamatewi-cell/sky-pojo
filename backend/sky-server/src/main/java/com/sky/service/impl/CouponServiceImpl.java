package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.entity.Coupon;
import com.sky.entity.UserCoupon;
import com.sky.exception.BaseException;
import com.sky.mapper.CouponMapper;
import com.sky.mapper.UserCouponMapper;
import com.sky.result.Result;
import com.sky.service.CouponService;
import com.sky.vo.UserCouponVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private static final int USER_COUPON_STATUS_UNUSED = 0;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Override
    public Result<List<Coupon>> listActiveCoupons() {
        List<Coupon> list = baseMapper.selectActiveCoupons();
        return Result.success(list);
    }

    @Override
    @Transactional
    public Result<Void> receiveCoupon(Long userId, Long couponId) {
        Coupon coupon = getById(couponId);
        LocalDateTime now = LocalDateTime.now();

        if (coupon == null || coupon.getStatus() == null || coupon.getStatus() != 1) {
            throw new BaseException("优惠券不存在或不可领取");
        }
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new BaseException("优惠券未开始领取");
        }
        if (coupon.getEndTime() == null || !now.isBefore(coupon.getEndTime())) {
            throw new BaseException("优惠券已过期");
        }
        if (coupon.getRemainCount() == null || coupon.getRemainCount() <= 0) {
            throw new BaseException("优惠券已领完");
        }

        Integer receivedCount = userCouponMapper.countByUserIdAndCouponId(userId, couponId);
        int limit = coupon.getUserLimit() == null || coupon.getUserLimit() <= 0 ? 1 : coupon.getUserLimit();
        if (receivedCount != null && receivedCount >= limit) {
            throw new BaseException("已达到该优惠券领取上限");
        }

        int decreased = baseMapper.decreaseRemainCount(couponId);
        if (decreased <= 0) {
            throw new BaseException("优惠券已领完");
        }

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(USER_COUPON_STATUS_UNUSED);
        userCoupon.setExpireTime(coupon.getEndTime());
        userCoupon.setCreateTime(now);
        userCouponMapper.insert(userCoupon);
        return Result.success();
    }

    @Override
    public Result<List<UserCouponVO>> listUserCoupons(Long userId) {
        List<UserCouponVO> list = userCouponMapper.selectUserCoupons(userId);
        return Result.success(list);
    }

    @Override
    public Result<List<UserCouponVO>> listUsedCoupons(Long userId) {
        List<UserCouponVO> list = userCouponMapper.selectUsedCoupons(userId);
        return Result.success(list);
    }
}
