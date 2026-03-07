package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.OrderSubmitDTO;
import com.sky.entity.Orders;
import com.sky.result.Result;
import com.sky.vo.OrderListVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

import java.util.List;

/**
 * 订单Service
 */
public interface OrderService extends IService<Orders> {

    /**
     * 用户下单
     */
    Result<OrderSubmitVO> submitOrder(Long userId, OrderSubmitDTO orderSubmitDTO);

    /**
     * 查询订单详情
     */
    Result<OrderVO> getOrderDetail(Long userId, Long orderId);

    /**
     * 查询用户订单列表
     */
    Result<List<OrderListVO>> listUserOrders(Long userId);

    /**
     * 根据状态查询订单
     */
    Result<List<OrderListVO>> listUserOrdersByStatus(Long userId, Integer status);

    /**
     * 取消订单
     */
    Result<Void> cancelOrder(Long userId, Long orderId, String reason);

    /**
     * 确认收货
     */
    Result<Void> completeOrder(Long userId, Long orderId);

    /**
     * 删除订单
     */
    Result<Void> deleteOrder(Long userId, Long orderId);

    /**
     * 再来一单
     */
    Result<Void> reorder(Long userId, Long orderId);
}
