package com.sky.service;

import com.sky.vo.BackofficeOrderDetailVO;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;

/**
 * 商家端/管理端订单服务
 */
public interface BackofficeOrderService {

    /**
     * 管理端订单列表
     */
    PageResultVO<BackofficeOrderListVO> listAdminOrders(Integer status, String keyword, Long page, Long pageSize);

    /**
     * 管理端订单详情
     */
    BackofficeOrderDetailVO getAdminOrderDetail(Long orderId);

    /**
     * 商家端订单列表
     */
    PageResultVO<BackofficeOrderListVO> listMerchantOrders(Long merchantId, Integer status, String keyword, Long page, Long pageSize);

    /**
     * 商家端订单详情
     */
    BackofficeOrderDetailVO getMerchantOrderDetail(Long merchantId, Long orderId);

    /**
     * 商家接单并开始配送
     */
    void startDelivery(Long merchantId, Long orderId);

    /**
     * 商家完成配送
     */
    void completeOrder(Long merchantId, Long orderId);

    /**
     * 商家拒单
     */
    void rejectOrder(Long merchantId, Long orderId, String reason);
}
