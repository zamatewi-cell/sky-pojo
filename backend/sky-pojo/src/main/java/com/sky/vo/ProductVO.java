package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品VO
 */
@Data
public class ProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long merchantId;

    private Long categoryId;

    private String categoryName;

    private String merchantName;

    private String name;

    private String description;

    private String image;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer sales;

    private Integer isRecommend;

    private Integer isNew;

    private Integer isHot;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
