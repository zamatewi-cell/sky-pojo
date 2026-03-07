package com.sky.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.constant.MessageConstant;
import com.sky.constant.OrderConstant;
import com.sky.entity.Merchant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.service.BackofficeOrderService;
import com.sky.vo.BackofficeOrderDetailVO;
import com.sky.vo.BackofficeOrderItemVO;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商家端/管理端订单实现
 */
@Service
public class BackofficeOrderServiceImpl implements BackofficeOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public PageResultVO<BackofficeOrderListVO> listAdminOrders(Integer status, String keyword, Long page, Long pageSize) {
        Page<Orders> orderPage = queryOrders(status, keyword, null, page, pageSize);
        List<BackofficeOrderListVO> list = convertToListVO(orderPage.getRecords(), true);
        return new PageResultVO<>(list, orderPage.getTotal(), orderPage.getCurrent(), orderPage.getSize());
    }

    @Override
    public BackofficeOrderDetailVO getAdminOrderDetail(Long orderId) {
        Orders order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        return convertToDetailVO(order);
    }

    @Override
    public PageResultVO<BackofficeOrderListVO> listMerchantOrders(
            Long merchantId,
            Integer status,
            String keyword,
            Long page,
            Long pageSize
    ) {
        Page<Orders> orderPage = queryOrders(status, keyword, merchantId, page, pageSize);
        List<BackofficeOrderListVO> list = convertToListVO(orderPage.getRecords(), true);
        return new PageResultVO<>(list, orderPage.getTotal(), orderPage.getCurrent(), orderPage.getSize());
    }

    @Override
    public BackofficeOrderDetailVO getMerchantOrderDetail(Long merchantId, Long orderId) {
        Orders order = assertMerchantOrder(merchantId, orderId);
        return convertToDetailVO(order);
    }

    @Override
    public void startDelivery(Long merchantId, Long orderId) {
        Orders order = assertMerchantOrder(merchantId, orderId);
        if (!OrderConstant.ORDER_STATUS_PAID.equals(order.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }
        orderMapper.startDelivery(orderId);
    }

    @Override
    public void completeOrder(Long merchantId, Long orderId) {
        Orders order = assertMerchantOrder(merchantId, orderId);
        if (!OrderConstant.ORDER_STATUS_DELIVERING.equals(order.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }
        orderMapper.completeOrder(orderId);
    }

    @Override
    public void rejectOrder(Long merchantId, Long orderId, String reason) {
        Orders order = assertMerchantOrder(merchantId, orderId);
        if (!OrderConstant.ORDER_STATUS_PAID.equals(order.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }

        String cancelReason = StringUtils.hasText(reason) ? reason : "商家拒单";
        orderMapper.cancelOrder(orderId, cancelReason);
    }

    private Page<Orders> queryOrders(Integer status, String keyword, Long merchantId, Long page, Long pageSize) {
        long safePage = page == null || page < 1 ? 1 : page;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);

        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, Orders::getStatus, status)
                .eq(merchantId != null, Orders::getMerchantId, merchantId)
                .and(
                        StringUtils.hasText(keyword),
                        query -> query.like(Orders::getOrderNo, keyword)
                                .or()
                                .like(Orders::getContactName, keyword)
                                .or()
                                .like(Orders::getContactPhone, keyword)
                )
                .orderByDesc(Orders::getCreateTime);

        Page<Orders> pageQuery = new Page<>(safePage, safePageSize);
        return orderMapper.selectPage(pageQuery, wrapper);
    }

    private List<BackofficeOrderListVO> convertToListVO(List<Orders> records, boolean includeItems) {
        if (records == null || records.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, String> merchantNameCache = new HashMap<>();
        return records.stream().map(order -> {
            BackofficeOrderListVO vo = new BackofficeOrderListVO();
            BeanUtils.copyProperties(order, vo);
            vo.setStatusText(getStatusText(order.getStatus()));
            vo.setMerchantName(resolveMerchantName(order.getMerchantId(), merchantNameCache));
            if (includeItems) {
                List<BackofficeOrderItemVO> items = loadOrderItems(order.getId());
                vo.setItems(items.stream().limit(2).collect(Collectors.toList()));
            } else {
                vo.setItems(new ArrayList<>());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    private BackofficeOrderDetailVO convertToDetailVO(Orders order) {
        BackofficeOrderDetailVO vo = new BackofficeOrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(getStatusText(order.getStatus()));
        vo.setMerchantName(resolveMerchantName(order.getMerchantId(), new HashMap<>()));
        vo.setItems(loadOrderItems(order.getId()));
        return vo;
    }

    private List<BackofficeOrderItemVO> loadOrderItems(Long orderId) {
        List<OrderDetail> details = orderDetailMapper.selectByOrderId(orderId);
        if (details == null || details.isEmpty()) {
            return new ArrayList<>();
        }

        return details.stream().map(item -> {
            BackofficeOrderItemVO vo = new BackofficeOrderItemVO();
            vo.setId(item.getId());
            vo.setProductId(item.getProductId());
            vo.setProductName(item.getProductName());
            vo.setProductImage(item.getProductImage());
            vo.setProductPrice(item.getPrice());
            vo.setQuantity(item.getQuantity());
            vo.setAmount(item.getAmount());
            return vo;
        }).collect(Collectors.toList());
    }

    private String resolveMerchantName(Long merchantId, Map<Long, String> merchantNameCache) {
        if (merchantId == null) {
            return "";
        }
        if (merchantNameCache.containsKey(merchantId)) {
            return merchantNameCache.get(merchantId);
        }

        Merchant merchant = merchantMapper.selectById(merchantId);
        String merchantName = merchant == null ? "" : merchant.getName();
        merchantNameCache.put(merchantId, merchantName);
        return merchantName;
    }

    private Orders assertMerchantOrder(Long merchantId, Long orderId) {
        Orders order = orderMapper.selectById(orderId);
        if (order == null || order.getMerchantId() == null || merchantId == null || !order.getMerchantId().equals(merchantId)) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        return order;
    }

    static String getStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }

        switch (status) {
            case 0:
                return "待付款";
            case 1:
                return "待处理";
            case 2:
                return "配送中";
            case 3:
                return "已完成";
            case 4:
                return "已取消";
            case 5:
                return "退款中";
            case 6:
                return "已退款";
            default:
                return "未知";
        }
    }
}
