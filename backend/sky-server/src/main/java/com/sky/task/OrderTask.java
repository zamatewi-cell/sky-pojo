package com.sky.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.constant.OrderConstant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务
 */
@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 处理超时订单（每分钟执行一次）
     * 超过30分钟未支付的订单自动取消
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional
    public void processTimeoutOrder() {
        log.info("处理超时订单，当前时间：{}", LocalDateTime.now());

        // 查询超时订单（待付款状态且创建时间超过30分钟）
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(OrderConstant.ORDER_TIMEOUT_MINUTES);
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getStatus, OrderConstant.ORDER_STATUS_PENDING_PAYMENT)
                .lt(Orders::getCreateTime, timeoutTime);

        List<Orders> timeoutOrders = orderMapper.selectList(wrapper);

        if (timeoutOrders != null && !timeoutOrders.isEmpty()) {
            for (Orders order : timeoutOrders) {
                log.info("取消超时订单：{}，创建时间：{}", order.getOrderNo(), order.getCreateTime());
                
                // 取消订单
                order.setStatus(OrderConstant.ORDER_STATUS_CANCELLED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason("订单超时，系统自动取消");
                order.setUpdateTime(LocalDateTime.now());
                orderMapper.updateById(order);

                // 恢复库存
                List<OrderDetail> details = orderDetailMapper.selectByOrderId(order.getId());
                for (OrderDetail detail : details) {
                    productMapper.increaseSales(detail.getProductId(), -detail.getQuantity());
                }
            }
            
            log.info("本次共处理{}个超时订单", timeoutOrders.size());
        }
    }

    /**
     * 处理自动确认收货的订单（每天凌晨1点执行）
     * 配送中超过7天的订单自动确认收货
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void processAutoCompleteOrder() {
        log.info("处理自动确认收货订单，当前时间：{}", LocalDateTime.now());

        // 查询配送中且配送时间超过7天的订单
        LocalDateTime completeTime = LocalDateTime.now().minusDays(7);
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getStatus, OrderConstant.ORDER_STATUS_DELIVERING)
                .lt(Orders::getDeliveryTime, completeTime);

        List<Orders> deliveringOrders = orderMapper.selectList(wrapper);

        if (deliveringOrders != null && !deliveringOrders.isEmpty()) {
            for (Orders order : deliveringOrders) {
                log.info("自动确认收货订单：{}", order.getOrderNo());
                
                order.setStatus(OrderConstant.ORDER_STATUS_COMPLETED);
                order.setCompleteTime(LocalDateTime.now());
                order.setUpdateTime(LocalDateTime.now());
                orderMapper.updateById(order);
            }
            
            log.info("本次共处理{}个自动确认收货订单", deliveringOrders.size());
        }
    }
}
