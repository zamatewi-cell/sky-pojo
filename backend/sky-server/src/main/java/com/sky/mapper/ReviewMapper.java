package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Review;
import com.sky.vo.ReviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评价Mapper
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 根据订单ID查询评价
     */
    @Select("SELECT r.*, u.nickname, u.avatar " +
            "FROM review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.order_id = #{orderId} LIMIT 1")
    ReviewVO selectByOrderId(Long orderId);

    /**
     * 根据商品ID查询评价列表
     */
    @Select("SELECT r.*, u.nickname, u.avatar " +
            "FROM review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.product_id = #{productId} " +
            "ORDER BY r.create_time DESC")
    List<ReviewVO> selectByProductId(Long productId);

    /**
     * 根据商家ID查询评价列表
     */
    @Select("SELECT r.*, u.nickname, u.avatar " +
            "FROM review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.merchant_id = #{merchantId} " +
            "ORDER BY r.create_time DESC " +
            "LIMIT #{limit}")
    List<ReviewVO> selectByMerchantId(@Param("merchantId") Long merchantId, @Param("limit") Integer limit);

    /**
     * 查询用户的评价列表
     */
    @Select("SELECT r.*, m.name as merchant_name " +
            "FROM review r " +
            "LEFT JOIN merchant m ON r.merchant_id = m.id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.create_time DESC")
    List<ReviewVO> selectByUserId(Long userId);

    /**
     * 查询商品平均评分
     */
    @Select("SELECT COALESCE(AVG(rating), 5.0) FROM review WHERE product_id = #{productId}")
    Double selectAverageRatingByProductId(Long productId);

    /**
     * 查询商家平均评分
     */
    @Select("SELECT COALESCE(AVG(rating), 5.0) FROM review WHERE merchant_id = #{merchantId}")
    Double selectAverageRatingByMerchantId(Long merchantId);
}
