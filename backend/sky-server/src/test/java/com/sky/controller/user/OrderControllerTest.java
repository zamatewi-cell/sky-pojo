package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.dto.OrderSubmitDTO;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderListVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderControllerTest {

    private final OrderService orderService = Mockito.mock(OrderService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        OrderController controller = new OrderController();
        ReflectionTestUtils.setField(controller, "orderService", orderService);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
        validator.close();
    }

    @Test
    void submitShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(301L);
        OrderSubmitVO submitVO = OrderSubmitVO.builder()
                .orderId(9001L)
                .orderNo("ORD-9001")
                .payAmount(new BigDecimal("45.00"))
                .build();
        when(orderService.submitOrder(eq(301L), any(OrderSubmitDTO.class))).thenReturn(Result.success(submitVO));

        mockMvc.perform(post("/user/order/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submitDto(4001L, 5001L, 6001L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderId").value(9001))
                .andExpect(jsonPath("$.data.orderNo").value("ORD-9001"))
                .andExpect(jsonPath("$.data.payAmount").value(45.00));

        verify(orderService).submitOrder(eq(301L), any(OrderSubmitDTO.class));
    }

    @Test
    void submitShouldReturnBadRequestForInvalidPayload() throws Exception {
        BaseContext.setCurrentId(302L);

        mockMvc.perform(post("/user/order/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submitDto(null, 5002L, 0L))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void getByIdShouldReturnOrderDetail() throws Exception {
        BaseContext.setCurrentId(303L);
        OrderVO orderVO = new OrderVO();
        orderVO.setId(9003L);
        orderVO.setOrderNo("ORD-9003");
        orderVO.setStatus(2);
        when(orderService.getOrderDetail(303L, 9003L)).thenReturn(Result.success(orderVO));

        mockMvc.perform(get("/user/order/9003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(9003))
                .andExpect(jsonPath("$.data.orderNo").value("ORD-9003"));
    }

    @Test
    void listShouldReturnOrders() throws Exception {
        BaseContext.setCurrentId(304L);
        OrderListVO order = new OrderListVO();
        order.setId(9004L);
        order.setOrderNo("ORD-9004");
        order.setStatus(1);
        when(orderService.listUserOrders(304L)).thenReturn(Result.success(List.of(order)));

        mockMvc.perform(get("/user/order/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(9004))
                .andExpect(jsonPath("$.data[0].orderNo").value("ORD-9004"));
    }

    @Test
    void listByStatusShouldDelegateStatusFilter() throws Exception {
        BaseContext.setCurrentId(305L);
        OrderListVO order = new OrderListVO();
        order.setId(9005L);
        order.setStatus(3);
        when(orderService.listUserOrdersByStatus(305L, 3)).thenReturn(Result.success(List.of(order)));

        mockMvc.perform(get("/user/order/list/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].status").value(3));

        verify(orderService).listUserOrdersByStatus(305L, 3);
    }

    @Test
    void cancelShouldPassOptionalReason() throws Exception {
        BaseContext.setCurrentId(306L);
        when(orderService.cancelOrder(306L, 9006L, "timeout")).thenReturn(Result.success());

        mockMvc.perform(put("/user/order/cancel/9006").param("reason", "timeout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(orderService).cancelOrder(306L, 9006L, "timeout");
    }

    @Test
    void completeShouldDelegate() throws Exception {
        BaseContext.setCurrentId(307L);
        when(orderService.completeOrder(307L, 9007L)).thenReturn(Result.success());

        mockMvc.perform(put("/user/order/complete/9007"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(orderService).completeOrder(307L, 9007L);
    }

    @Test
    void completeShouldMapBusinessException() throws Exception {
        BaseContext.setCurrentId(310L);
        when(orderService.completeOrder(310L, 9010L)).thenThrow(new BaseException("cannot complete"));

        mockMvc.perform(put("/user/order/complete/9010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("cannot complete"));
    }

    @Test
    void deleteShouldDelegate() throws Exception {
        BaseContext.setCurrentId(308L);
        when(orderService.deleteOrder(308L, 9008L)).thenReturn(Result.success());

        mockMvc.perform(delete("/user/order/9008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(orderService).deleteOrder(308L, 9008L);
    }

    @Test
    void reorderShouldDelegate() throws Exception {
        BaseContext.setCurrentId(309L);
        when(orderService.reorder(309L, 9009L)).thenReturn(Result.success());

        mockMvc.perform(post("/user/order/reorder/9009"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(orderService).reorder(309L, 9009L);
    }

    private OrderSubmitDTO submitDto(Long addressId, Long merchantId, Long couponId) {
        OrderSubmitDTO dto = new OrderSubmitDTO();
        dto.setAddressId(addressId);
        dto.setMerchantId(merchantId);
        dto.setCouponId(couponId);
        dto.setDeliveryFee(new BigDecimal("3.00"));
        dto.setRemark("test");
        return dto;
    }
}
