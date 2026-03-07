package com.sky.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付结果VO
 */
@Data
@Builder
public class PaymentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private String orderNo;

    private BigDecimal payAmount;

    private Integer payType;

    private String payTypeText;

    private LocalDateTime payTime;

    private Integer status;
}
