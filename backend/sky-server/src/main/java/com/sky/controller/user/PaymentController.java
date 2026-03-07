package com.sky.controller.user;

import com.sky.dto.PaymentDTO;
import com.sky.result.Result;
import com.sky.service.PaymentService;
import com.sky.vo.PaymentVO;
import com.sky.context.BaseContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/payment")
@Tag(name = "支付接口")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/mock")
    @Operation(summary = "模拟支付")
    public Result<PaymentVO> mockPayment(@RequestBody @Validated PaymentDTO paymentDTO) {
        Long userId = BaseContext.getCurrentId();
        return paymentService.mockPayment(userId, paymentDTO);
    }

    @GetMapping("/status/{orderId}")
    @Operation(summary = "查询支付状态")
    public Result<PaymentVO> getPaymentStatus(@PathVariable Long orderId) {
        Long userId = BaseContext.getCurrentId();
        return paymentService.getPaymentStatus(userId, orderId);
    }
}
