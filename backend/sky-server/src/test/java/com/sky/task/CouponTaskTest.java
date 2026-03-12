package com.sky.task;

import com.sky.entity.Coupon;
import com.sky.mapper.CouponMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponTaskTest {

    @Mock
    private CouponMapper couponMapper;

    private CouponTask couponTask;

    @BeforeEach
    void setUp() {
        couponTask = new CouponTask();
        ReflectionTestUtils.setField(couponTask, "couponMapper", couponMapper);
    }

    @Test
    void processExpiredCouponShouldSkipWhenMapperReturnsNull() {
        when(couponMapper.selectList(any())).thenReturn(null);

        couponTask.processExpiredCoupon();

        verify(couponMapper, never()).updateById(any(Coupon.class));
    }

    @Test
    void processExpiredCouponShouldSkipWhenNoExpiredCouponsExist() {
        when(couponMapper.selectList(any())).thenReturn(Collections.emptyList());

        couponTask.processExpiredCoupon();

        verify(couponMapper, never()).updateById(any(Coupon.class));
    }

    @Test
    void processExpiredCouponShouldDisableExpiredCoupons() {
        Coupon firstCoupon = buildCoupon(301L, "Expired 301");
        Coupon secondCoupon = buildCoupon(302L, "Expired 302");
        when(couponMapper.selectList(any())).thenReturn(List.of(firstCoupon, secondCoupon));

        couponTask.processExpiredCoupon();

        ArgumentCaptor<Coupon> captor = ArgumentCaptor.forClass(Coupon.class);
        verify(couponMapper, times(2)).updateById(captor.capture());
        List<Coupon> updatedCoupons = captor.getAllValues();
        Assertions.assertEquals(0, updatedCoupons.get(0).getStatus());
        Assertions.assertNotNull(updatedCoupons.get(0).getUpdateTime());
        Assertions.assertEquals(0, updatedCoupons.get(1).getStatus());
        Assertions.assertNotNull(updatedCoupons.get(1).getUpdateTime());
    }

    private Coupon buildCoupon(Long id, String name) {
        Coupon coupon = new Coupon();
        coupon.setId(id);
        coupon.setName(name);
        coupon.setStatus(1);
        coupon.setEndTime(LocalDateTime.now().minusDays(1));
        return coupon;
    }
}
