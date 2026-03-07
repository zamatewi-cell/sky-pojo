package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.UserCoupon;
import com.sky.vo.UserCouponVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    @Select("SELECT uc.id, uc.user_id, uc.coupon_id, uc.status, uc.order_no, uc.use_time, uc.expire_time, uc.create_time, " +
            "c.name, c.type, c.amount, c.amount AS discount_amount, c.min_amount, c.start_time, c.end_time " +
            "FROM user_coupon uc " +
            "LEFT JOIN coupon c ON uc.coupon_id = c.id " +
            "WHERE uc.user_id = #{userId} AND uc.status = 0 AND uc.expire_time > NOW() AND c.status = 1 AND c.is_deleted = 0 " +
            "ORDER BY uc.create_time DESC")
    List<UserCouponVO> selectUserCoupons(Long userId);

    @Select("SELECT uc.id, uc.user_id, uc.coupon_id, uc.status, uc.order_no, uc.use_time, uc.expire_time, uc.create_time, " +
            "c.name, c.type, c.amount, c.amount AS discount_amount, c.min_amount, c.start_time, c.end_time " +
            "FROM user_coupon uc " +
            "LEFT JOIN coupon c ON uc.coupon_id = c.id " +
            "WHERE uc.user_id = #{userId} AND uc.status = 1 " +
            "ORDER BY uc.use_time DESC")
    List<UserCouponVO> selectUsedCoupons(Long userId);

    @Select("SELECT * FROM user_coupon WHERE user_id = #{userId} AND coupon_id = #{couponId} LIMIT 1")
    UserCoupon selectByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);

    @Select("SELECT COUNT(1) FROM user_coupon WHERE user_id = #{userId} AND coupon_id = #{couponId}")
    Integer countByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);

    @Select("SELECT * FROM user_coupon WHERE id = #{userCouponId} AND user_id = #{userId} AND status = 0 AND expire_time > NOW() LIMIT 1")
    UserCoupon selectUsableById(@Param("userId") Long userId, @Param("userCouponId") Long userCouponId);

    @Update("UPDATE user_coupon SET status = 1, use_time = NOW(), order_no = #{orderNo} WHERE id = #{userCouponId} AND status = 0")
    int useCoupon(@Param("userCouponId") Long userCouponId, @Param("orderNo") String orderNo);
}
