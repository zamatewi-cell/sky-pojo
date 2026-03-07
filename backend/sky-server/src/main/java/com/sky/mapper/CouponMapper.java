package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 优惠券Mapper
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 查询有效的优惠券列表
     */
    @Select("SELECT * FROM coupon WHERE status = 1 AND is_deleted = 0 AND remain_count > 0 AND start_time <= NOW() AND end_time > NOW() ORDER BY create_time DESC")
    List<Coupon> selectActiveCoupons();

    @Update("UPDATE coupon SET remain_count = remain_count - 1, update_time = NOW() WHERE id = #{couponId} AND remain_count > 0")
    int decreaseRemainCount(Long couponId);
}
