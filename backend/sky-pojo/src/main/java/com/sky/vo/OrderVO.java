package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单VO
 */
@Data
public class OrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String orderNo;

    private Long userId;

    private Long merchantId;

    private String merchantName;

    private String merchantLogo;

    private Long addressId;

    private String contactName;

    private String contactPhone;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private BigDecimal totalAmount;

    private BigDecimal deliveryFee;

    private BigDecimal discountAmount;

    private BigDecimal payAmount;

    private String remark;

    private Integer status;

    private String statusText;

    private Integer payType;

    private LocalDateTime payTime;

    private LocalDateTime deliveryTime;

    private LocalDateTime completeTime;

    private LocalDateTime cancelTime;

    private String cancelReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private List<OrderDetailVO> orderDetails;
}
