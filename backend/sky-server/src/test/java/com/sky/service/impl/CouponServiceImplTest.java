package com.sky.service.impl;

import com.sky.entity.Coupon;
import com.sky.entity.UserCoupon;
import com.sky.exception.BaseException;
import com.sky.mapper.CouponMapper;
import com.sky.mapper.UserCouponMapper;
import com.sky.result.Result;
import com.sky.vo.UserCouponVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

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
    void listActiveCouponsShouldReturnMapperData() {
        Coupon coupon = buildActiveCoupon(1000L, 2, 1);
        when(couponMapper.selectActiveCoupons()).thenReturn(List.of(coupon));

        Result<List<Coupon>> result = couponService.listActiveCoupons();

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals(1000L, result.getData().get(0).getId());
    }

    @Test
    void receiveCouponShouldThrowWhenCouponMissing() {
        when(couponMapper.selectById(1001L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(101L, 1001L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenCouponStatusIsNull() {
        Coupon coupon = buildActiveCoupon(1002L, 1, 1);
        coupon.setStatus(null);
        when(couponMapper.selectById(1002L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(102L, 1002L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenCouponStatusIsDisabled() {
        Coupon coupon = buildActiveCoupon(1003L, 1, 1);
        coupon.setStatus(0);
        when(couponMapper.selectById(1003L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(103L, 1003L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenCouponNotStarted() {
        Coupon coupon = buildActiveCoupon(1004L, 1, 1);
        coupon.setStartTime(LocalDateTime.now().plusMinutes(5));
        when(couponMapper.selectById(1004L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(104L, 1004L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenCouponEndTimeMissing() {
        Coupon coupon = buildActiveCoupon(1005L, 1, 1);
        coupon.setEndTime(null);
        when(couponMapper.selectById(1005L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(105L, 1005L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenCouponExpired() {
        Coupon coupon = buildActiveCoupon(1006L, 1, 1);
        coupon.setEndTime(LocalDateTime.now().minusMinutes(1));
        when(couponMapper.selectById(1006L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(106L, 1006L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenRemainCountIsNull() {
        Coupon coupon = buildActiveCoupon(1007L, 1, 1);
        coupon.setRemainCount(null);
        when(couponMapper.selectById(1007L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(107L, 1007L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenRemainCountIsExhausted() {
        Coupon coupon = buildActiveCoupon(1008L, 0, 1);
        when(couponMapper.selectById(1008L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(108L, 1008L));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldDefaultUserLimitToOneWhenLimitIsNull() {
        Long userId = 109L;
        Long couponId = 1009L;
        Coupon coupon = buildActiveCoupon(couponId, 1, 1);
        coupon.setStartTime(null);
        coupon.setUserLimit(null);

        when(couponMapper.selectById(couponId)).thenReturn(coupon);
        when(userCouponMapper.countByUserIdAndCouponId(userId, couponId)).thenReturn(null);
        when(couponMapper.decreaseRemainCount(couponId)).thenReturn(1);
        when(userCouponMapper.insert(any(UserCoupon.class))).thenReturn(1);

        Result<Void> result = couponService.receiveCoupon(userId, couponId);

        Assertions.assertEquals(200, result.getCode());
        verify(userCouponMapper).insert(any(UserCoupon.class));
    }

    @Test
    void receiveCouponShouldTreatNonPositiveUserLimitAsOne() {
        Long userId = 110L;
        Long couponId = 1010L;
        Coupon coupon = buildActiveCoupon(couponId, 1, 0);

        when(couponMapper.selectById(couponId)).thenReturn(coupon);
        when(userCouponMapper.countByUserIdAndCouponId(userId, couponId)).thenReturn(1);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(userId, couponId));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenUserLimitReached() {
        Long userId = 111L;
        Long couponId = 1011L;
        Coupon coupon = buildActiveCoupon(couponId, 1, 1);

        when(couponMapper.selectById(couponId)).thenReturn(coupon);
        when(userCouponMapper.countByUserIdAndCouponId(userId, couponId)).thenReturn(1);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(userId, couponId));
        verify(couponMapper, never()).decreaseRemainCount(any());
    }

    @Test
    void receiveCouponShouldThrowWhenInventoryDecrementFails() {
        Long userId = 112L;
        Long couponId = 1012L;
        Coupon coupon = buildActiveCoupon(couponId, 2, 2);

        when(couponMapper.selectById(couponId)).thenReturn(coupon);
        when(userCouponMapper.countByUserIdAndCouponId(userId, couponId)).thenReturn(0);
        when(couponMapper.decreaseRemainCount(couponId)).thenReturn(0);

        Assertions.assertThrows(BaseException.class, () -> couponService.receiveCoupon(userId, couponId));
        verify(userCouponMapper, never()).insert(any(UserCoupon.class));
    }

    @Test
    void receiveCouponShouldInsertUserCouponWhenCouponIsValid() {
        Long userId = 113L;
        Long couponId = 1013L;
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
        Assertions.assertNotNull(saved.getCreateTime());
    }

    @Test
    void listUserCouponsShouldReturnMapperData() {
        UserCouponVO userCouponVO = new UserCouponVO();
        userCouponVO.setCouponId(2001L);
        when(userCouponMapper.selectUserCoupons(114L)).thenReturn(List.of(userCouponVO));

        Result<List<UserCouponVO>> result = couponService.listUserCoupons(114L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals(2001L, result.getData().get(0).getCouponId());
    }

    @Test
    void listUsedCouponsShouldReturnMapperData() {
        UserCouponVO userCouponVO = new UserCouponVO();
        userCouponVO.setCouponId(2002L);
        when(userCouponMapper.selectUsedCoupons(115L)).thenReturn(List.of(userCouponVO));

        Result<List<UserCouponVO>> result = couponService.listUsedCoupons(115L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals(2002L, result.getData().get(0).getCouponId());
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
