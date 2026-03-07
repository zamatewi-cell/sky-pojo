package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单列表VO（简化版）
 */
@Data
public class OrderListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String orderNo;

    private Long merchantId;

    private String merchantName;

    private String merchantLogo;

    private BigDecimal payAmount;

    private Integer status;

    private String statusText;

    private LocalDateTime createTime;

    private List<OrderDetailVO> orderDetails;
}
