package com.sky.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long userId;

    private Long merchantId;

    private Long productId;

    private Integer rating;

    private String content;

    private String images;

    private String tags;

    private Integer isAnonymous;

    private String merchantReply;

    private LocalDateTime replyTime;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
