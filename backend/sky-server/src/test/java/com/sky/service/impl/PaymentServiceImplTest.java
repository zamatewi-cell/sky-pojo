package com.sky.service.impl;

import com.sky.constant.OrderConstant;
import com.sky.dto.PaymentDTO;
import com.sky.entity.Orders;
import com.sky.entity.Payment;
import com.sky.exception.BaseException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.PaymentMapper;
import com.sky.result.Result;
import com.sky.vo.PaymentVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private PaymentMapper paymentMapper;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceImpl();
        ReflectionTestUtils.setField(paymentService, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(paymentService, "paymentMapper", paymentMapper);
    }

    @Test
    void mockPaymentShouldInsertPaymentAndAdvanceOrderWhenPendingPayment() {
        Long userId = 101L;
        Long orderId = 9001L;
        Orders order = buildOrder(orderId, userId, OrderConstant.ORDER_STATUS_PENDING_PAYMENT);

        PaymentDTO paymentDTO = new PaymentDTO();
        paymentDTO.setOrderId(orderId);
        paymentDTO.setPayType(OrderConstant.PAY_TYPE_WECHAT);

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(paymentMapper.insert(any(Payment.class))).thenReturn(1);

        Result<PaymentVO> result = paymentService.mockPayment(userId, paymentDTO);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(orderId, result.getData().getOrderId());
        Assertions.assertEquals(order.getOrderNo(), result.getData().getOrderNo());
        Assertions.assertEquals(OrderConstant.PAY_TYPE_WECHAT, result.getData().getPayType());
        Assertions.assertEquals(OrderConstant.ORDER_STATUS_DELIVERING, result.getData().getStatus());
        Assertions.assertEquals(order.getPayAmount(), result.getData().getPayAmount());
        Assertions.assertNotNull(result.getData().getPayTime());

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentMapper).insert(paymentCaptor.capture());
        Payment savedPayment = paymentCaptor.getValue();
        Assertions.assertEquals(order.getOrderNo(), savedPayment.getOrderNo());
        Assertions.assertEquals(userId, savedPayment.getUserId());
        Assertions.assertEquals(OrderConstant.PAY_TYPE_WECHAT, savedPayment.getPayType());
        Assertions.assertEquals(order.getPayAmount(), savedPayment.getAmount());
        Assertions.assertEquals(1, savedPayment.getStatus());
        Assertions.assertTrue(savedPayment.getTransactionId().startsWith("TXN"));
        Assertions.assertNotNull(savedPayment.getPayTime());

        verify(orderMapper).updatePayInfo(orderId, OrderConstant.PAY_TYPE_WECHAT);
        verify(orderMapper).startDelivery(orderId);
    }

    @Test
    void mockPaymentShouldThrowWhenOrderDoesNotBelongToUser() {
        Long orderId = 9002L;
        Orders order = buildOrder(orderId, 202L, OrderConstant.ORDER_STATUS_PENDING_PAYMENT);

        PaymentDTO paymentDTO = new PaymentDTO();
        paymentDTO.setOrderId(orderId);
        paymentDTO.setPayType(OrderConstant.PAY_TYPE_ALIPAY);

        when(orderMapper.selectById(orderId)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> paymentService.mockPayment(101L, paymentDTO));
        verify(paymentMapper, never()).insert(any(Payment.class));
        verify(orderMapper, never()).updatePayInfo(orderId, OrderConstant.PAY_TYPE_ALIPAY);
        verify(orderMapper, never()).startDelivery(orderId);
    }

    @Test
    void mockPaymentShouldThrowWhenOrderMissing() {
        Long userId = 101L;
        Long orderId = 90021L;

        PaymentDTO paymentDTO = new PaymentDTO();
        paymentDTO.setOrderId(orderId);
        paymentDTO.setPayType(OrderConstant.PAY_TYPE_ALIPAY);

        when(orderMapper.selectById(orderId)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> paymentService.mockPayment(userId, paymentDTO));
        verify(paymentMapper, never()).insert(any(Payment.class));
        verify(orderMapper, never()).updatePayInfo(orderId, OrderConstant.PAY_TYPE_ALIPAY);
        verify(orderMapper, never()).startDelivery(orderId);
    }

    @Test
    void mockPaymentShouldThrowWhenOrderStatusIsNotPendingPayment() {
        Long userId = 101L;
        Long orderId = 9003L;
        Orders order = buildOrder(orderId, userId, OrderConstant.ORDER_STATUS_COMPLETED);

        PaymentDTO paymentDTO = new PaymentDTO();
        paymentDTO.setOrderId(orderId);
        paymentDTO.setPayType(OrderConstant.PAY_TYPE_BALANCE);

        when(orderMapper.selectById(orderId)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> paymentService.mockPayment(userId, paymentDTO));
        verify(paymentMapper, never()).insert(any(Payment.class));
        verify(orderMapper, never()).updatePayInfo(orderId, OrderConstant.PAY_TYPE_BALANCE);
        verify(orderMapper, never()).startDelivery(orderId);
    }

    @Test
    void mockPaymentShouldReturnBalancePayTypeText() {
        Long userId = 102L;
        Long orderId = 90031L;
        Orders order = buildOrder(orderId, userId, OrderConstant.ORDER_STATUS_PENDING_PAYMENT);

        PaymentDTO paymentDTO = new PaymentDTO();
        paymentDTO.setOrderId(orderId);
        paymentDTO.setPayType(OrderConstant.PAY_TYPE_BALANCE);

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(paymentMapper.insert(any(Payment.class))).thenReturn(1);

        Result<PaymentVO> result = paymentService.mockPayment(userId, paymentDTO);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(OrderConstant.PAY_TYPE_BALANCE, result.getData().getPayType());
        Assertions.assertEquals("余额支付", result.getData().getPayTypeText());
    }

    @Test
    void getPaymentStatusShouldReturnOrderSnapshot() {
        Long userId = 301L;
        Long orderId = 9004L;
        Orders order = buildOrder(orderId, userId, OrderConstant.ORDER_STATUS_PAID);
        order.setPayType(OrderConstant.PAY_TYPE_ALIPAY);
        order.setPayTime(LocalDateTime.now().minusMinutes(5));

        when(orderMapper.selectById(orderId)).thenReturn(order);

        Result<PaymentVO> result = paymentService.getPaymentStatus(userId, orderId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(orderId, result.getData().getOrderId());
        Assertions.assertEquals(order.getOrderNo(), result.getData().getOrderNo());
        Assertions.assertEquals(order.getPayAmount(), result.getData().getPayAmount());
        Assertions.assertEquals(OrderConstant.PAY_TYPE_ALIPAY, result.getData().getPayType());
        Assertions.assertEquals(order.getPayTime(), result.getData().getPayTime());
        Assertions.assertEquals(OrderConstant.ORDER_STATUS_PAID, result.getData().getStatus());
    }

    @Test
    void getPaymentStatusShouldThrowWhenOrderMissing() {
        Long userId = 302L;
        Long orderId = 90041L;

        when(orderMapper.selectById(orderId)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> paymentService.getPaymentStatus(userId, orderId));
    }

    @Test
    void getPaymentStatusShouldThrowWhenOrderDoesNotBelongToUser() {
        Long orderId = 9005L;
        Orders order = buildOrder(orderId, 401L, OrderConstant.ORDER_STATUS_PAID);
        when(orderMapper.selectById(orderId)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> paymentService.getPaymentStatus(402L, orderId));
    }

    @Test
    void getPaymentStatusShouldReturnUnknownPayTypeTextWhenUnsupportedType() {
        Long userId = 303L;
        Long orderId = 90051L;
        Orders order = buildOrder(orderId, userId, OrderConstant.ORDER_STATUS_PAID);
        order.setPayType(99);

        when(orderMapper.selectById(orderId)).thenReturn(order);

        Result<PaymentVO> result = paymentService.getPaymentStatus(userId, orderId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals("未知", result.getData().getPayTypeText());
    }

    @Test
    void getPaymentStatusShouldReturnNullPayTypeTextWhenPayTypeMissing() {
        Long userId = 304L;
        Long orderId = 90052L;
        Orders order = buildOrder(orderId, userId, OrderConstant.ORDER_STATUS_PAID);
        order.setPayType(null);

        when(orderMapper.selectById(orderId)).thenReturn(order);

        Result<PaymentVO> result = paymentService.getPaymentStatus(userId, orderId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertNull(result.getData().getPayTypeText());
    }

    private Orders buildOrder(Long orderId, Long userId, Integer status) {
        Orders order = new Orders();
        order.setId(orderId);
        order.setOrderNo("ORDER-" + orderId);
        order.setUserId(userId);
        order.setPayAmount(new BigDecimal("58.80"));
        order.setStatus(status);
        return order;
    }
}
