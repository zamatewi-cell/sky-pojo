package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 订单Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Orders> {

    /**
     * 根据订单号查询订单
     */
    @Select("SELECT * FROM orders WHERE order_no = #{orderNo}")
    Orders selectByOrderNo(String orderNo);

    /**
     * 查询用户订单列表
     */
    @Select("SELECT o.*, m.name as merchant_name, m.logo as merchant_logo " +
            "FROM orders o " +
            "LEFT JOIN merchant m ON o.merchant_id = m.id " +
            "WHERE o.user_id = #{userId} " +
            "ORDER BY o.create_time DESC")
    List<Orders> selectByUserId(Long userId);

    /**
     * 根据状态查询用户订单
     */
    @Select("SELECT o.*, m.name as merchant_name, m.logo as merchant_logo " +
            "FROM orders o " +
            "LEFT JOIN merchant m ON o.merchant_id = m.id " +
            "WHERE o.user_id = #{userId} AND o.status = #{status} " +
            "ORDER BY o.create_time DESC")
    List<Orders> selectByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 更新订单状态
     */
    @Update("UPDATE orders SET status = #{status}, update_time = NOW() WHERE id = #{orderId}")
    void updateStatus(@Param("orderId") Long orderId, @Param("status") Integer status);

    /**
     * 更新支付信息
     */
    @Update("UPDATE orders SET status = 1, pay_type = #{payType}, pay_time = NOW(), update_time = NOW() " +
            "WHERE id = #{orderId}")
    void updatePayInfo(@Param("orderId") Long orderId, @Param("payType") Integer payType);

    /**
     * 取消订单
     */
    @Update("UPDATE orders SET status = 4, cancel_time = NOW(), cancel_reason = #{reason}, update_time = NOW() " +
            "WHERE id = #{orderId}")
    void cancelOrder(@Param("orderId") Long orderId, @Param("reason") String reason);

    /**
     * 确认收货
     */
    @Update("UPDATE orders SET status = 3, complete_time = NOW(), update_time = NOW() WHERE id = #{orderId}")
    void completeOrder(Long orderId);

    /**
     * 开始配送
     */
    @Update("UPDATE orders SET status = 2, delivery_time = NOW(), update_time = NOW() WHERE id = #{orderId}")
    void startDelivery(Long orderId);
}
