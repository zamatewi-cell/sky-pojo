package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.OrderConstant;
import com.sky.dto.ReviewDTO;
import com.sky.entity.Orders;
import com.sky.entity.Review;
import com.sky.exception.BaseException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ReviewMapper;
import com.sky.result.Result;
import com.sky.service.ReviewService;
import com.sky.vo.ReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 评价Service实现
 */
@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    @Transactional
    public Result<Void> submitReview(Long userId, ReviewDTO reviewDTO) {
        // 查询订单
        Orders order = orderMapper.selectById(reviewDTO.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }

        // 只能评价已完成的订单
        if (order.getStatus() != OrderConstant.ORDER_STATUS_COMPLETED) {
            throw new BaseException("只能评价已完成的订单");
        }

        // 检查是否已评价
        ReviewVO existReview = baseMapper.selectByOrderId(reviewDTO.getOrderId());
        if (existReview != null) {
            throw new BaseException("该订单已评价");
        }

        // 创建评价
        Review review = new Review();
        review.setOrderId(reviewDTO.getOrderId());
        review.setUserId(userId);
        review.setMerchantId(reviewDTO.getMerchantId());
        review.setProductId(reviewDTO.getProductId());
        review.setRating(reviewDTO.getRating());
        review.setContent(reviewDTO.getContent());
        review.setImages(reviewDTO.getImages());
        review.setCreateTime(LocalDateTime.now());

        save(review);
        return Result.success();
    }

    @Override
    public Result<ReviewVO> getReviewByOrderId(Long orderId) {
        ReviewVO review = baseMapper.selectByOrderId(orderId);
        if (review != null && review.getImages() != null) {
            review.setImageList(Arrays.asList(review.getImages().split(",")));
        }
        return Result.success(review);
    }

    @Override
    public Result<List<ReviewVO>> listByProductId(Long productId) {
        List<ReviewVO> list = baseMapper.selectByProductId(productId);
        for (ReviewVO review : list) {
            if (review.getImages() != null) {
                review.setImageList(Arrays.asList(review.getImages().split(",")));
            }
        }
        return Result.success(list);
    }

    @Override
    public Result<List<ReviewVO>> listUserReviews(Long userId) {
        List<ReviewVO> list = baseMapper.selectByUserId(userId);
        for (ReviewVO review : list) {
            if (review.getImages() != null) {
                review.setImageList(Arrays.asList(review.getImages().split(",")));
            }
        }
        return Result.success(list);
    }
}
