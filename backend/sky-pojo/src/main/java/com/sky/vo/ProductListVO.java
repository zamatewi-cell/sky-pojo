package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品列表VO（简化版）
 */
@Data
public class ProductListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String image;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer sales;

    private Integer isRecommend;

    private Integer isNew;

    private Integer isHot;
}
