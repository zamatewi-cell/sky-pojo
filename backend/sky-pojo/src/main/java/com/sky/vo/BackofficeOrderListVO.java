package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台订单列表项
 */
@Data
public class BackofficeOrderListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String orderNo;

    private Long merchantId;

    private String merchantName;

    private String contactName;

    private String contactPhone;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    private Integer status;

    private String statusText;

    private LocalDateTime createTime;

    private List<BackofficeOrderItemVO> items;
}
