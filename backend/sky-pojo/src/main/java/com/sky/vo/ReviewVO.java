package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价VO
 */
@Data
public class ReviewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long orderId;

    private Long userId;

    private String nickname;

    private String avatar;

    private Long merchantId;

    private String merchantName;

    private Long productId;

    private Integer rating;

    private String content;

    private String images;

    private List<String> imageList;

    private LocalDateTime createTime;
}
