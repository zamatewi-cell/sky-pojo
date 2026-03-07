package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.ReviewDTO;
import com.sky.entity.Review;
import com.sky.result.Result;
import com.sky.vo.ReviewVO;

import java.util.List;

/**
 * 评价Service
 */
public interface ReviewService extends IService<Review> {

    /**
     * 提交评价
     */
    Result<Void> submitReview(Long userId, ReviewDTO reviewDTO);

    /**
     * 根据订单ID查询评价
     */
    Result<ReviewVO> getReviewByOrderId(Long orderId);

    /**
     * 根据商品ID查询评价列表
     */
    Result<List<ReviewVO>> listByProductId(Long productId);

    /**
     * 查询用户的评价列表
     */
    Result<List<ReviewVO>> listUserReviews(Long userId);
}
