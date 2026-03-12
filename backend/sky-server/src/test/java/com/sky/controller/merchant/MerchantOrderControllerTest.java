package com.sky.controller.merchant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ProductMapper;
import com.sky.service.BackofficeOrderService;
import com.sky.vo.BackofficeOrderDetailVO;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MerchantOrderControllerTest {

    private final BackofficeOrderService backofficeOrderService = Mockito.mock(BackofficeOrderService.class);
    private final OrderMapper orderMapper = Mockito.mock(OrderMapper.class);
    private final ProductMapper productMapper = Mockito.mock(ProductMapper.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MerchantOrderController controller = new MerchantOrderController();
        ReflectionTestUtils.setField(controller, "backofficeOrderService", backofficeOrderService);
        ReflectionTestUtils.setField(controller, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(controller, "productMapper", productMapper);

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
    void listShouldDelegateFiltersAndPaging() throws Exception {
        BaseContext.setCurrentId(1001L);
        when(backofficeOrderService.listMerchantOrders(1001L, 2, "ORD", 2L, 5L))
                .thenReturn(new PageResultVO<>(List.of(orderListVo(1L, "ORD-1")), 1L, 2L, 5L));

        mockMvc.perform(get("/merchant/order/list")
                        .param("status", "2")
                        .param("keyword", "ORD")
                        .param("page", "2")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("ORD-1"));

        verify(backofficeOrderService).listMerchantOrders(1001L, 2, "ORD", 2L, 5L);
    }

    @Test
    void statsShouldReturnMerchantDashboardMetrics() throws Exception {
        BaseContext.setCurrentId(1001L);
        when(orderMapper.selectList(any())).thenReturn(Arrays.asList(
                todayOrder(1001L, 7001L, new BigDecimal("20.00"), 1),
                todayOrder(1001L, 7001L, new BigDecimal("30.00"), 4),
                todayOrder(1001L, 7002L, new BigDecimal("15.00"), 3),
                todayOrder(1001L, 7003L, new BigDecimal("18.00"), 2)
        ));
        when(productMapper.selectCount(any())).thenReturn(6L);

        mockMvc.perform(get("/merchant/order/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.todayOrderCount").value(4))
                .andExpect(jsonPath("$.data.todaySales").value(53))
                .andExpect(jsonPath("$.data.todayUserCount").value(3))
                .andExpect(jsonPath("$.data.productCount").value(6));
    }

    @Test
    void listShouldReturnBadRequestForInvalidPageType() throws Exception {
        BaseContext.setCurrentId(1001L);

        mockMvc.perform(get("/merchant/order/list").param("page", "bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("page\u683c\u5f0f\u4e0d\u6b63\u786e"));
    }

    @Test
    void detailShouldReturnCurrentOrder() throws Exception {
        BaseContext.setCurrentId(1002L);
        when(backofficeOrderService.getMerchantOrderDetail(1002L, 3002L)).thenReturn(orderDetailVo(3002L, "ORD-3002"));

        mockMvc.perform(get("/merchant/order/3002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(3002))
                .andExpect(jsonPath("$.data.orderNo").value("ORD-3002"));
    }

    @Test
    void startDeliveryShouldDelegateWithCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(1003L);

        mockMvc.perform(put("/merchant/order/delivery/3003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(backofficeOrderService).startDelivery(1003L, 3003L);
    }

    @Test
    void completeShouldDelegateWithCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(1004L);

        mockMvc.perform(put("/merchant/order/complete/3004"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(backofficeOrderService).completeOrder(1004L, 3004L);
    }

    @Test
    void rejectShouldDelegateWithCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(1005L);

        mockMvc.perform(put("/merchant/order/reject/3005").param("reason", "late"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(backofficeOrderService).rejectOrder(1005L, 3005L, "late");
    }

    @Test
    void rejectShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(1005L);
        doThrow(new BaseException("cannot reject shipped order"))
                .when(backofficeOrderService)
                .rejectOrder(1005L, 3005L, "late");

        mockMvc.perform(put("/merchant/order/reject/3005").param("reason", "late"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("cannot reject shipped order"));
    }

    private BackofficeOrderListVO orderListVo(Long id, String orderNo) {
        BackofficeOrderListVO vo = new BackofficeOrderListVO();
        vo.setId(id);
        vo.setOrderNo(orderNo);
        vo.setMerchantId(1001L);
        vo.setContactName("buyer");
        vo.setPayAmount(new BigDecimal("28.00"));
        vo.setStatus(2);
        return vo;
    }

    private BackofficeOrderDetailVO orderDetailVo(Long id, String orderNo) {
        BackofficeOrderDetailVO vo = new BackofficeOrderDetailVO();
        vo.setId(id);
        vo.setOrderNo(orderNo);
        vo.setMerchantId(1002L);
        vo.setContactName("buyer");
        vo.setAddress("road 2");
        vo.setPayAmount(new BigDecimal("39.00"));
        vo.setStatus(3);
        return vo;
    }

    private Orders todayOrder(Long merchantId, Long userId, BigDecimal payAmount, Integer status) {
        Orders order = new Orders();
        order.setMerchantId(merchantId);
        order.setUserId(userId);
        order.setPayAmount(payAmount);
        order.setStatus(status);
        return order;
    }
}
