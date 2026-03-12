package com.sky.task;

import com.sky.constant.OrderConstant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ProductMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderTaskTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderDetailMapper orderDetailMapper;

    @Mock
    private ProductMapper productMapper;

    private OrderTask orderTask;

    @BeforeEach
    void setUp() {
        orderTask = new OrderTask();
        ReflectionTestUtils.setField(orderTask, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(orderTask, "orderDetailMapper", orderDetailMapper);
        ReflectionTestUtils.setField(orderTask, "productMapper", productMapper);
    }

    @Test
    void processTimeoutOrderShouldSkipWhenMapperReturnsNull() {
        when(orderMapper.selectList(any())).thenReturn(null);

        orderTask.processTimeoutOrder();

        verify(orderMapper, never()).updateById(any(Orders.class));
        verifyNoInteractions(orderDetailMapper, productMapper);
    }

    @Test
    void processTimeoutOrderShouldSkipWhenNoExpiredOrdersExist() {
        when(orderMapper.selectList(any())).thenReturn(Collections.emptyList());

        orderTask.processTimeoutOrder();

        verify(orderMapper, never()).updateById(any(Orders.class));
        verifyNoInteractions(orderDetailMapper, productMapper);
    }

    @Test
    void processTimeoutOrderShouldCancelExpiredOrdersAndRollbackSales() {
        Orders order = buildPendingOrder(101L, "T-101");
        OrderDetail firstDetail = buildDetail(101L, 1001L, 2);
        OrderDetail secondDetail = buildDetail(101L, 1002L, 1);

        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderDetailMapper.selectByOrderId(101L)).thenReturn(List.of(firstDetail, secondDetail));

        orderTask.processTimeoutOrder();

        ArgumentCaptor<Orders> captor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).updateById(captor.capture());
        Orders updatedOrder = captor.getValue();
        Assertions.assertEquals(OrderConstant.ORDER_STATUS_CANCELLED, updatedOrder.getStatus());
        Assertions.assertNotNull(updatedOrder.getCancelTime());
        Assertions.assertNotNull(updatedOrder.getUpdateTime());
        Assertions.assertNotNull(updatedOrder.getCancelReason());

        verify(orderDetailMapper).selectByOrderId(101L);
        verify(productMapper).increaseSales(1001L, -2);
        verify(productMapper).increaseSales(1002L, -1);
    }

    @Test
    void processAutoCompleteOrderShouldSkipWhenMapperReturnsNull() {
        when(orderMapper.selectList(any())).thenReturn(null);

        orderTask.processAutoCompleteOrder();

        verify(orderMapper, never()).updateById(any(Orders.class));
        verifyNoInteractions(orderDetailMapper, productMapper);
    }

    @Test
    void processAutoCompleteOrderShouldSkipWhenNoDeliveringOrdersNeedCompletion() {
        when(orderMapper.selectList(any())).thenReturn(Collections.emptyList());

        orderTask.processAutoCompleteOrder();

        verify(orderMapper, never()).updateById(any(Orders.class));
        verifyNoInteractions(orderDetailMapper, productMapper);
    }

    @Test
    void processAutoCompleteOrderShouldCompleteDeliveringOrders() {
        Orders firstOrder = buildDeliveringOrder(201L, "D-201");
        Orders secondOrder = buildDeliveringOrder(202L, "D-202");
        when(orderMapper.selectList(any())).thenReturn(List.of(firstOrder, secondOrder));

        orderTask.processAutoCompleteOrder();

        ArgumentCaptor<Orders> captor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper, times(2)).updateById(captor.capture());
        List<Orders> updatedOrders = captor.getAllValues();
        Assertions.assertEquals(2, updatedOrders.size());
        Assertions.assertEquals(OrderConstant.ORDER_STATUS_COMPLETED, updatedOrders.get(0).getStatus());
        Assertions.assertNotNull(updatedOrders.get(0).getCompleteTime());
        Assertions.assertNotNull(updatedOrders.get(0).getUpdateTime());
        Assertions.assertEquals(OrderConstant.ORDER_STATUS_COMPLETED, updatedOrders.get(1).getStatus());
        Assertions.assertNotNull(updatedOrders.get(1).getCompleteTime());
        Assertions.assertNotNull(updatedOrders.get(1).getUpdateTime());
        verifyNoInteractions(orderDetailMapper, productMapper);
    }

    private Orders buildPendingOrder(Long id, String orderNo) {
        Orders order = new Orders();
        order.setId(id);
        order.setOrderNo(orderNo);
        order.setStatus(OrderConstant.ORDER_STATUS_PENDING_PAYMENT);
        order.setCreateTime(LocalDateTime.now().minusHours(1));
        return order;
    }

    private Orders buildDeliveringOrder(Long id, String orderNo) {
        Orders order = new Orders();
        order.setId(id);
        order.setOrderNo(orderNo);
        order.setStatus(OrderConstant.ORDER_STATUS_DELIVERING);
        order.setDeliveryTime(LocalDateTime.now().minusDays(8));
        return order;
    }

    private OrderDetail buildDetail(Long orderId, Long productId, Integer quantity) {
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(orderId);
        detail.setProductId(productId);
        detail.setQuantity(quantity);
        return detail;
    }
}
