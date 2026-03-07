package com.sky.service.impl;

import com.sky.entity.Coupon;
import com.sky.entity.UserCoupon;
import com.sky.exception.BaseException;
import com.sky.mapper.CouponMapper;
import com.sky.mapper.UserCouponMapper;
import com.sky.result.Result;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceImplTest {

    @Mock
    private CouponMapper couponMapper;

    @Mock
    private UserCouponMapper userCouponMapper;

    private CouponServiceImpl couponService;

    @BeforeEach
    void setUp() {
        couponService = new CouponServiceImpl();
        ReflectionTestUtils.setField(couponService, "baseMapper", couponMapper);
        ReflectionTestUtils.setField(couponService, "userCouponMapper", userCouponMapper);
    }

    @Test
    void receiveCouponShouldInsertUserCouponWhenCouponIsValid() {
        Long userId = 101L;
        Long couponId = 1001L;
        Coupon coupon = buildActiveCoupon(couponId, 1, 5);

        when(couponMapper.selectById(couponId)).thenReturn(coupon);
        when(userCouponMapper.countByUserIdAndCouponId(userId, couponId)).thenReturn(0);
        when(couponMapper.decreaseRemainCount(couponId)).thenReturn(1);
        when(userCouponMapper.insert(any(UserCoupon.class))).thenReturn(1);

        Result<Void> result = couponService.receiveCoupon(userId, couponId);

        Assertions.assertEquals(200, result.getCode());
        ArgumentCaptor<UserCoupon> captor = ArgumentCaptor.forClass(UserCoupon.class);
        verify(userCouponMapper).insert(captor.capture());
        UserCoupon saved = captor.getValue();
        Assertions.assertEquals(userId, saved.getUserId());
        Assertions.assertEquals(couponId, saved.getCouponId());
        Assertions.assertEquals(0, saved.getStatus());
        Assertions.assertEquals(coupon.getEndTime(), saved.getExpireTime());
    }

    @Test
    void receiveCouponShouldThrowWhenUserLimitReached() {
        Long userId = 102L;
        Long couponId = 1002L;
        Coupon coupon = buildActiveCoupon(couponId, 1, 1);

        when(couponMapper.selectById(couponId)).thenReturn(coupon);
        when(userCouponMapper.countByUserIdAndCouponId(userId, couponId)).thenReturn(1);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(userId, couponId));
        verify(couponMapper, never()).decreaseRemainCount(any());
        verify(userCouponMapper, never()).insert(any(UserCoupon.class));
    }

    @Test
    void receiveCouponShouldThrowWhenCouponExpired() {
        Long userId = 103L;
        Long couponId = 1003L;
        Coupon coupon = buildActiveCoupon(couponId, 2, 1);
        coupon.setEndTime(LocalDateTime.now().minusMinutes(1));

        when(couponMapper.selectById(couponId)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(userId, couponId));
        verify(couponMapper, never()).decreaseRemainCount(any());
        verify(userCouponMapper, never()).insert(any(UserCoupon.class));
    }

    private Coupon buildActiveCoupon(Long couponId, int remainCount, int userLimit) {
        Coupon coupon = new Coupon();
        coupon.setId(couponId);
        coupon.setStatus(1);
        coupon.setRemainCount(remainCount);
        coupon.setUserLimit(userLimit);
        coupon.setStartTime(LocalDateTime.now().minusMinutes(10));
        coupon.setEndTime(LocalDateTime.now().plusMinutes(10));
        return coupon;
    }
}
