package com.sky.dto;

import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单提交DTO
 */
@Data
public class OrderSubmitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "地址ID不能为空")
    private Long addressId;

    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    private String remark;

    @DecimalMin(value = "0.00", message = "配送费不能小于0")
    private BigDecimal deliveryFee;

    @DecimalMin(value = "0.00", message = "优惠金额不能小于0")
    private BigDecimal discountAmount;

    @Min(value = 1, message = "优惠券ID无效")
    private Long couponId;
}
