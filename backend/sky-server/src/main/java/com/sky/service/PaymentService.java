package com.sky.service;

import com.sky.dto.PaymentDTO;
import com.sky.result.Result;
import com.sky.vo.PaymentVO;

/**
 * 支付Service
 */
public interface PaymentService {

    /**
     * 模拟支付
     */
    Result<PaymentVO> mockPayment(Long userId, PaymentDTO paymentDTO);

    /**
     * 查询支付状态
     */
    Result<PaymentVO> getPaymentStatus(Long userId, Long orderId);
}
