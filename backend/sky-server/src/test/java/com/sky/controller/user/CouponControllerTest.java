package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.entity.Coupon;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.CouponService;
import com.sky.vo.UserCouponVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CouponControllerTest {

    private final CouponService couponService = Mockito.mock(CouponService.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CouponController controller = new CouponController();
        ReflectionTestUtils.setField(controller, "couponService", couponService);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
    }

    @Test
    void listActiveCouponsShouldReturnCurrentCampaigns() throws Exception {
        when(couponService.listActiveCoupons()).thenReturn(Result.success(List.of(coupon(5001L, "满20减5"))));

        mockMvc.perform(get("/user/coupon/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(5001))
                .andExpect(jsonPath("$.data[0].name").value("满20减5"));
    }

    @Test
    void receiveCouponShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(501L);
        when(couponService.receiveCoupon(501L, 5002L)).thenReturn(Result.success());

        mockMvc.perform(post("/user/coupon/receive/5002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(couponService).receiveCoupon(501L, 5002L);
    }

    @Test
    void listMyCouponsShouldReturnOwnedCoupons() throws Exception {
        BaseContext.setCurrentId(502L);
        when(couponService.listUserCoupons(502L)).thenReturn(Result.success(List.of(userCoupon(6001L, "新人券", 0))));

        mockMvc.perform(get("/user/coupon/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(6001))
                .andExpect(jsonPath("$.data[0].name").value("新人券"))
                .andExpect(jsonPath("$.data[0].status").value(0));
    }

    @Test
    void listUsedCouponsShouldReturnUsedCoupons() throws Exception {
        BaseContext.setCurrentId(503L);
        when(couponService.listUsedCoupons(503L)).thenReturn(Result.success(List.of(userCoupon(6002L, "used coupon", 1))));

        mockMvc.perform(get("/user/coupon/my/used"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(6002))
                .andExpect(jsonPath("$.data[0].status").value(1));

        verify(couponService).listUsedCoupons(503L);
    }

    @Test
    void listUsedCouponsShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(504L);
        when(couponService.listUsedCoupons(504L)).thenThrow(new BaseException("coupon history unavailable"));

        mockMvc.perform(get("/user/coupon/my/used"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("coupon history unavailable"));
    }

    private Coupon coupon(Long id, String name) {
        Coupon coupon = new Coupon();
        coupon.setId(id);
        coupon.setMerchantId(7001L);
        coupon.setName(name);
        coupon.setType(1);
        coupon.setAmount(new BigDecimal("5.00"));
        coupon.setMinAmount(new BigDecimal("20.00"));
        coupon.setStatus(1);
        coupon.setStartTime(LocalDateTime.of(2026, 3, 1, 0, 0));
        coupon.setEndTime(LocalDateTime.of(2026, 3, 31, 23, 59));
        return coupon;
    }

    private UserCouponVO userCoupon(Long id, String name, Integer status) {
        UserCouponVO vo = new UserCouponVO();
        vo.setId(id);
        vo.setCouponId(8001L);
        vo.setName(name);
        vo.setType(1);
        vo.setAmount(new BigDecimal("8.00"));
        vo.setDiscountAmount(new BigDecimal("8.00"));
        vo.setMinAmount(new BigDecimal("40.00"));
        vo.setStatus(status);
        return vo;
    }
}
