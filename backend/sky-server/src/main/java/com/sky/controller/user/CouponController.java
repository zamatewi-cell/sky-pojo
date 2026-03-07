package com.sky.controller.user;

import com.sky.entity.Coupon;
import com.sky.result.Result;
import com.sky.service.CouponService;
import com.sky.vo.UserCouponVO;
import com.sky.context.BaseContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/coupon")
@Tag(name = "优惠券接口")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @GetMapping("/list")
    @Operation(summary = "查询可领取的优惠券列表")
    public Result<List<Coupon>> listActiveCoupons() {
        return couponService.listActiveCoupons();
    }

    @PostMapping("/receive/{couponId}")
    @Operation(summary = "领取优惠券")
    public Result<Void> receiveCoupon(@PathVariable Long couponId) {
        Long userId = BaseContext.getCurrentId();
        return couponService.receiveCoupon(userId, couponId);
    }

    @GetMapping("/my")
    @Operation(summary = "查询我的优惠券")
    public Result<List<UserCouponVO>> listMyCoupons() {
        Long userId = BaseContext.getCurrentId();
        return couponService.listUserCoupons(userId);
    }

    @GetMapping("/my/used")
    @Operation(summary = "查询已使用的优惠券")
    public Result<List<UserCouponVO>> listUsedCoupons() {
        Long userId = BaseContext.getCurrentId();
        return couponService.listUsedCoupons(userId);
    }
}
