package com.sky.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.BackofficeOrderService;
import com.sky.vo.BackofficeOrderDetailVO;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminOrderControllerTest {

    private final BackofficeOrderService backofficeOrderService = Mockito.mock(BackofficeOrderService.class);
    private final OrderMapper orderMapper = Mockito.mock(OrderMapper.class);
    private final UserMapper userMapper = Mockito.mock(UserMapper.class);
    private final MerchantMapper merchantMapper = Mockito.mock(MerchantMapper.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AdminOrderController controller = new AdminOrderController();
        ReflectionTestUtils.setField(controller, "backofficeOrderService", backofficeOrderService);
        ReflectionTestUtils.setField(controller, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(controller, "userMapper", userMapper);
        ReflectionTestUtils.setField(controller, "merchantMapper", merchantMapper);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void listShouldDelegateExplicitFiltersAndPaging() throws Exception {
        when(backofficeOrderService.listAdminOrders(2, "ORD", 3L, 7L))
                .thenReturn(new PageResultVO<>(List.of(orderListVo(3101L, "ORD-3101")), 1L, 3L, 7L));

        mockMvc.perform(get("/admin/order/list")
                        .param("status", "2")
                        .param("keyword", "ORD")
                        .param("page", "3")
                        .param("pageSize", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.page").value(3))
                .andExpect(jsonPath("$.data.pageSize").value(7))
                .andExpect(jsonPath("$.data.list[0].orderNo").value("ORD-3101"));

        verify(backofficeOrderService).listAdminOrders(2, "ORD", 3L, 7L);
    }

    @Test
    void listShouldUseDefaultPagingValues() throws Exception {
        when(backofficeOrderService.listAdminOrders(null, null, 1L, 10L))
                .thenReturn(new PageResultVO<>(List.of(orderListVo(3201L, "ORD-3201")), 1L, 1L, 10L));

        mockMvc.perform(get("/admin/order/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(10));

        verify(backofficeOrderService).listAdminOrders(null, null, 1L, 10L);
    }

    @Test
    void listShouldReturnBadRequestForInvalidPageType() throws Exception {
        mockMvc.perform(get("/admin/order/list").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("page\u683c\u5f0f\u4e0d\u6b63\u786e"));
    }

    @Test
    void statsShouldReturnDashboardMetrics() throws Exception {
        when(orderMapper.selectList(any())).thenReturn(List.of(
                todayOrder(new BigDecimal("20.00"), 1),
                todayOrder(new BigDecimal("30.00"), 4),
                todayOrder(new BigDecimal("40.00"), 2),
                todayOrder(new BigDecimal("15.00"), 3)
        ));
        when(userMapper.selectCount(any())).thenReturn(12L);
        when(merchantMapper.selectCount(any())).thenReturn(4L);

        mockMvc.perform(get("/admin/order/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.userCount").value(12))
                .andExpect(jsonPath("$.data.merchantCount").value(4))
                .andExpect(jsonPath("$.data.todayOrderCount").value(4))
                .andExpect(jsonPath("$.data.todaySales").value(75));
    }

    @Test
    void detailShouldReturnWrappedOrderDetail() throws Exception {
        when(backofficeOrderService.getAdminOrderDetail(3301L)).thenReturn(orderDetailVo(3301L, "ORD-3301"));

        mockMvc.perform(get("/admin/order/3301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(3301))
                .andExpect(jsonPath("$.data.orderNo").value("ORD-3301"))
                .andExpect(jsonPath("$.data.address").value("Road 33"));
    }

    @Test
    void detailShouldMapBusinessExceptionThroughAdvice() throws Exception {
        when(backofficeOrderService.getAdminOrderDetail(3401L)).thenThrow(new BaseException("order missing"));

        mockMvc.perform(get("/admin/order/3401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("order missing"))
                .andExpect(jsonPath("$.msg").value("order missing"));
    }

    private BackofficeOrderListVO orderListVo(Long id, String orderNo) {
        BackofficeOrderListVO vo = new BackofficeOrderListVO();
        vo.setId(id);
        vo.setOrderNo(orderNo);
        vo.setMerchantId(31L);
        vo.setContactName("buyer");
        vo.setPayAmount(new BigDecimal("52.00"));
        vo.setStatus(2);
        return vo;
    }

    private BackofficeOrderDetailVO orderDetailVo(Long id, String orderNo) {
        BackofficeOrderDetailVO vo = new BackofficeOrderDetailVO();
        vo.setId(id);
        vo.setOrderNo(orderNo);
        vo.setMerchantId(33L);
        vo.setContactName("buyer");
        vo.setAddress("Road 33");
        vo.setPayAmount(new BigDecimal("66.00"));
        vo.setStatus(3);
        return vo;
    }

    private Orders todayOrder(BigDecimal payAmount, Integer status) {
        Orders order = new Orders();
        order.setPayAmount(payAmount);
        order.setStatus(status);
        return order;
    }
}
