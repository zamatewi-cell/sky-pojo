package com.sky.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.entity.Coupon;
import com.sky.mapper.CouponMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券定时任务
 */
@Component
@Slf4j
public class CouponTask {

    @Autowired
    private CouponMapper couponMapper;

    /**
     * 处理过期优惠券（每小时执行一次）
     * 将已过期的优惠券状态更新为失效
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void processExpiredCoupon() {
        log.info("处理过期优惠券，当前时间：{}", LocalDateTime.now());

        // 查询已过期但状态仍为有效的优惠券
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getStatus, 1)
                .lt(Coupon::getEndTime, LocalDateTime.now());

        List<Coupon> expiredCoupons = couponMapper.selectList(wrapper);

        if (expiredCoupons != null && !expiredCoupons.isEmpty()) {
            for (Coupon coupon : expiredCoupons) {
                log.info("优惠券已过期：{}，结束时间：{}", coupon.getName(), coupon.getEndTime());
                
                coupon.setStatus(0);
                coupon.setUpdateTime(LocalDateTime.now());
                couponMapper.updateById(coupon);
            }
            
            log.info("本次共处理{}个过期优惠券", expiredCoupons.size());
        }
    }
}
