package com.sky.service.impl;

import com.sky.constant.OrderConstant;
import com.sky.dto.PaymentDTO;
import com.sky.entity.Orders;
import com.sky.entity.Payment;
import com.sky.exception.BaseException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.PaymentMapper;
import com.sky.result.Result;
import com.sky.service.PaymentService;
import com.sky.vo.PaymentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Override
    @Transactional
    public Result<PaymentVO> mockPayment(Long userId, PaymentDTO paymentDTO) {
        Orders order = orderMapper.selectById(paymentDTO.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }

        if (order.getStatus() != OrderConstant.ORDER_STATUS_PENDING_PAYMENT) {
            throw new BaseException("订单状态不正确，无法支付");
        }

        String transactionId = generateTransactionId();

        Payment payment = new Payment();
        payment.setOrderNo(order.getOrderNo());
        payment.setUserId(userId);
        payment.setTransactionId(transactionId);
        payment.setAmount(order.getPayAmount());
        payment.setPayType(paymentDTO.getPayType());
        payment.setStatus(1);
        payment.setPayTime(LocalDateTime.now());
        payment.setCreateTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());
        paymentMapper.insert(payment);

        orderMapper.updatePayInfo(order.getId(), paymentDTO.getPayType());
        // Demo flow: auto transition to delivering after mock payment.
        orderMapper.startDelivery(order.getId());
        order.setStatus(OrderConstant.ORDER_STATUS_DELIVERING);

        PaymentVO paymentVO = PaymentVO.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .payAmount(order.getPayAmount())
                .payType(paymentDTO.getPayType())
                .payTypeText(getPayTypeText(paymentDTO.getPayType()))
                .payTime(payment.getPayTime())
                .status(order.getStatus())
                .build();

        return Result.success(paymentVO);
    }

    @Override
    public Result<PaymentVO> getPaymentStatus(Long userId, Long orderId) {
        Orders order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }

        PaymentVO paymentVO = PaymentVO.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .payAmount(order.getPayAmount())
                .payType(order.getPayType())
                .payTypeText(getPayTypeText(order.getPayType()))
                .payTime(order.getPayTime())
                .status(order.getStatus())
                .build();

        return Result.success(paymentVO);
    }

    private String generateTransactionId() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", (int) (Math.random() * 1000000));
        return "TXN" + timestamp + random;
    }

    private String getPayTypeText(Integer payType) {
        if (payType == null) {
            return null;
        }
        switch (payType) {
            case 1:
                return "微信支付";
            case 2:
                return "支付宝";
            case 3:
                return "余额支付";
            default:
                return "未知";
        }
    }
}
