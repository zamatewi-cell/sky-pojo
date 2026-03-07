package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 后台订单商品项
 */
@Data
public class BackofficeOrderItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long productId;

    private String productName;

    private String productImage;

    private BigDecimal productPrice;

    private Integer quantity;

    private BigDecimal amount;
}
