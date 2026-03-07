package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.dto.PaymentDTO;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.PaymentService;
import com.sky.vo.PaymentVO;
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
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PaymentControllerTest {

    private final PaymentService paymentService = Mockito.mock(PaymentService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        PaymentController controller = new PaymentController();
        ReflectionTestUtils.setField(controller, "paymentService", paymentService);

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
    void mockPaymentShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(99L);
        PaymentVO paymentVO = PaymentVO.builder()
                .orderId(5001L)
                .orderNo("ORD-5001")
                .payAmount(new BigDecimal("88.00"))
                .payType(1)
                .payTypeText("WECHAT")
                .payTime(LocalDateTime.of(2026, 3, 6, 22, 0))
                .status(1)
                .build();
        when(paymentService.mockPayment(eq(99L), any(PaymentDTO.class))).thenReturn(Result.success(paymentVO));

        mockMvc.perform(post("/user/payment/mock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentDto(5001L, 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderId").value(5001))
                .andExpect(jsonPath("$.data.orderNo").value("ORD-5001"))
                .andExpect(jsonPath("$.data.payType").value(1))
                .andExpect(jsonPath("$.data.status").value(1));

        verify(paymentService).mockPayment(eq(99L), any(PaymentDTO.class));
    }

    @Test
    void mockPaymentShouldReturnBadRequestForInvalidPayType() throws Exception {
        BaseContext.setCurrentId(100L);

        mockMvc.perform(post("/user/payment/mock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentDto(5002L, 9))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void mockPaymentShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(101L);
        when(paymentService.mockPayment(eq(101L), any(PaymentDTO.class))).thenThrow(new BaseException("payment rejected"));

        mockMvc.perform(post("/user/payment/mock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentDto(5003L, 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("payment rejected"));
    }

    @Test
    void getPaymentStatusShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(102L);
        PaymentVO paymentVO = PaymentVO.builder()
                .orderId(5004L)
                .orderNo("ORD-5004")
                .payAmount(new BigDecimal("66.00"))
                .payType(2)
                .status(0)
                .build();
        when(paymentService.getPaymentStatus(102L, 5004L)).thenReturn(Result.success(paymentVO));

        mockMvc.perform(get("/user/payment/status/5004"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderId").value(5004))
                .andExpect(jsonPath("$.data.payType").value(2))
                .andExpect(jsonPath("$.data.status").value(0));

        verify(paymentService).getPaymentStatus(102L, 5004L);
    }

    @Test
    void getPaymentStatusShouldReturnBadRequestForInvalidOrderId() throws Exception {
        BaseContext.setCurrentId(103L);

        mockMvc.perform(get("/user/payment/status/invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("orderId格式不正确"));
    }

    private PaymentDTO paymentDto(Long orderId, Integer payType) {
        PaymentDTO dto = new PaymentDTO();
        dto.setOrderId(orderId);
        dto.setPayType(payType);
        return dto;
    }
}
