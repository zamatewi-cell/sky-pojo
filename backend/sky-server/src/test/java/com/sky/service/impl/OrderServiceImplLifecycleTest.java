package com.sky.service.impl;

import com.sky.constant.OrderConstant;
import com.sky.dto.CartDTO;
import com.sky.entity.Merchant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.mapper.CartMapper;
import com.sky.mapper.CouponMapper;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ProductMapper;
import com.sky.mapper.UserAddressMapper;
import com.sky.mapper.UserCouponMapper;
import com.sky.result.Result;
import com.sky.service.CartService;
import com.sky.vo.OrderListVO;
import com.sky.vo.OrderVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplLifecycleTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderDetailMapper orderDetailMapper;
    @Mock
    private CartMapper cartMapper;
    @Mock
    private UserAddressMapper userAddressMapper;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private MerchantMapper merchantMapper;
    @Mock
    private CouponMapper couponMapper;
    @Mock
    private UserCouponMapper userCouponMapper;
    @Mock
    private CartService cartService;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl();
        ReflectionTestUtils.setField(orderService, "baseMapper", orderMapper);
        ReflectionTestUtils.setField(orderService, "orderDetailMapper", orderDetailMapper);
        ReflectionTestUtils.setField(orderService, "cartMapper", cartMapper);
        ReflectionTestUtils.setField(orderService, "userAddressMapper", userAddressMapper);
        ReflectionTestUtils.setField(orderService, "productMapper", productMapper);
        ReflectionTestUtils.setField(orderService, "merchantMapper", merchantMapper);
        ReflectionTestUtils.setField(orderService, "couponMapper", couponMapper);
        ReflectionTestUtils.setField(orderService, "userCouponMapper", userCouponMapper);
        ReflectionTestUtils.setField(orderService, "cartService", cartService);
    }

    @Test
    void cancelOrderShouldRestoreStockForPendingPaymentOrder() {
        Long userId = 1L;
        Long orderId = 11L;
        Orders order = order(userId, orderId, OrderConstant.ORDER_STATUS_PENDING_PAYMENT, 21L);
        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderDetailMapper.selectByOrderId(orderId)).thenReturn(List.of(detail(orderId, 101L, 2), detail(orderId, 102L, 1)));

        Result<Void> result = orderService.cancelOrder(userId, orderId, "changed mind");

        Assertions.assertEquals(200, result.getCode());
        verify(orderMapper).cancelOrder(orderId, "changed mind");
        verify(productMapper).increaseStock(101L, 2);
        verify(productMapper).increaseStock(102L, 1);
    }

    @Test
    void completeOrderShouldAdvanceDeliveringOrder() {
        Long userId = 2L;
        Long orderId = 12L;
        when(orderMapper.selectById(orderId)).thenReturn(order(userId, orderId, OrderConstant.ORDER_STATUS_DELIVERING, 22L));

        Result<Void> result = orderService.completeOrder(userId, orderId);

        Assertions.assertEquals(200, result.getCode());
        verify(orderMapper).completeOrder(orderId);
    }

    @Test
    void deleteOrderShouldRejectNonTerminalStatus() {
        Long userId = 3L;
        Long orderId = 13L;
        when(orderMapper.selectById(orderId)).thenReturn(order(userId, orderId, OrderConstant.ORDER_STATUS_DELIVERING, 23L));

        Assertions.assertThrows(BaseException.class, () -> orderService.deleteOrder(userId, orderId));
        verify(orderMapper, never()).deleteById(orderId);
    }

    @Test
    void deleteOrderShouldRemoveCompletedOrder() {
        Long userId = 4L;
        Long orderId = 14L;
        when(orderMapper.selectById(orderId)).thenReturn(order(userId, orderId, OrderConstant.ORDER_STATUS_COMPLETED, 24L));
        when(orderMapper.deleteById(orderId)).thenReturn(1);

        Result<Void> result = orderService.deleteOrder(userId, orderId);

        Assertions.assertEquals(200, result.getCode());
        verify(orderMapper).deleteById(orderId);
    }

    @Test
    void reorderShouldReplayEachOrderDetailIntoCartService() {
        Long userId = 5L;
        Long orderId = 15L;
        Long merchantId = 25L;
        when(orderMapper.selectById(orderId)).thenReturn(order(userId, orderId, OrderConstant.ORDER_STATUS_COMPLETED, merchantId));
        when(orderDetailMapper.selectByOrderId(orderId)).thenReturn(List.of(detail(orderId, 201L, 3), detail(orderId, 202L, 1)));

        Result<Void> result = orderService.reorder(userId, orderId);

        Assertions.assertEquals(200, result.getCode());
        ArgumentCaptor<CartDTO> captor = ArgumentCaptor.forClass(CartDTO.class);
        verify(cartService, times(2)).addToCart(eq(userId), captor.capture());

        List<CartDTO> replayedItems = captor.getAllValues();
        Assertions.assertEquals(2, replayedItems.size());
        Assertions.assertEquals(merchantId, replayedItems.get(0).getMerchantId());
        Assertions.assertEquals(201L, replayedItems.get(0).getProductId());
        Assertions.assertEquals(3, replayedItems.get(0).getQuantity());
        Assertions.assertEquals(1, replayedItems.get(0).getSelected());
        Assertions.assertEquals(202L, replayedItems.get(1).getProductId());
    }

    @Test
    void getOrderDetailShouldPopulateMerchantAndDetails() {
        Long userId = 6L;
        Long orderId = 16L;
        Long merchantId = 26L;
        when(orderMapper.selectById(orderId)).thenReturn(order(userId, orderId, OrderConstant.ORDER_STATUS_PENDING_PAYMENT, merchantId));

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        merchant.setName("Lifecycle Merchant");
        merchant.setLogo("merchant.png");
        when(merchantMapper.selectById(merchantId)).thenReturn(merchant);

        OrderDetail firstDetail = detail(orderId, 301L, 1);
        firstDetail.setProductName("Order Detail Product");
        firstDetail.setProductImage("detail.png");
        firstDetail.setPrice(new BigDecimal("18.50"));
        firstDetail.setAmount(new BigDecimal("18.50"));
        when(orderDetailMapper.selectByOrderId(orderId)).thenReturn(List.of(firstDetail));

        Result<OrderVO> result = orderService.getOrderDetail(userId, orderId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals("Lifecycle Merchant", result.getData().getMerchantName());
        Assertions.assertEquals("merchant.png", result.getData().getMerchantLogo());
        Assertions.assertEquals(1, result.getData().getOrderDetails().size());
        Assertions.assertEquals("Order Detail Product", result.getData().getOrderDetails().get(0).getProductName());
    }

    @Test
    void listUserOrdersByStatusShouldTrimDetailsAndMapStatusText() {
        Long userId = 7L;
        Long orderId = 17L;
        Long merchantId = 27L;
        Orders order = order(userId, orderId, OrderConstant.ORDER_STATUS_DELIVERING, merchantId);
        order.setOrderNo("ORDER-17");
        order.setPayAmount(new BigDecimal("66.00"));
        when(orderMapper.selectByUserIdAndStatus(userId, OrderConstant.ORDER_STATUS_DELIVERING)).thenReturn(List.of(order));

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        merchant.setName("Status Merchant");
        merchant.setLogo("status.png");
        when(merchantMapper.selectById(merchantId)).thenReturn(merchant);
        when(orderDetailMapper.selectByOrderId(orderId)).thenReturn(List.of(
                namedDetail(orderId, 401L, "Item A"),
                namedDetail(orderId, 402L, "Item B"),
                namedDetail(orderId, 403L, "Item C")));

        Result<List<OrderListVO>> result = orderService.listUserOrdersByStatus(userId, OrderConstant.ORDER_STATUS_DELIVERING);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(1, result.getData().size());
        OrderListVO orderVO = result.getData().get(0);
        Assertions.assertEquals("Status Merchant", orderVO.getMerchantName());
        Assertions.assertEquals("status.png", orderVO.getMerchantLogo());
        Assertions.assertEquals(2, orderVO.getOrderDetails().size());
        Assertions.assertEquals("Item A", orderVO.getOrderDetails().get(0).getProductName());
        Assertions.assertEquals("Item B", orderVO.getOrderDetails().get(1).getProductName());
        Assertions.assertEquals("\u914d\u9001\u4e2d", orderVO.getStatusText());
    }

    private Orders order(Long userId, Long orderId, Integer status, Long merchantId) {
        Orders order = new Orders();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus(status);
        order.setMerchantId(merchantId);
        return order;
    }

    private OrderDetail detail(Long orderId, Long productId, Integer quantity) {
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(orderId);
        detail.setProductId(productId);
        detail.setQuantity(quantity);
        return detail;
    }

    private OrderDetail namedDetail(Long orderId, Long productId, String productName) {
        OrderDetail detail = detail(orderId, productId, 1);
        detail.setProductName(productName);
        detail.setPrice(new BigDecimal("10.00"));
        detail.setAmount(new BigDecimal("10.00"));
        return detail;
    }
}
