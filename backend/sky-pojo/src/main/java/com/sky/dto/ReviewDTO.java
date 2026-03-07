package com.sky.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 评价DTO
 */
@Data
public class ReviewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    private Long productId;

    @NotNull(message = "评分不能为空")
    private Integer rating;

    @NotBlank(message = "评价内容不能为空")
    private String content;

    private String images;
}
