package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.constant.OrderConstant;
import com.sky.dto.CartDTO;
import com.sky.dto.OrderSubmitDTO;
import com.sky.entity.Coupon;
import com.sky.entity.Merchant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.Product;
import com.sky.entity.UserAddress;
import com.sky.entity.UserCoupon;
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
import com.sky.vo.CartVO;
import com.sky.vo.OrderListVO;
import com.sky.vo.OrderSubmitVO;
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
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplCoverageTest {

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
    void submitOrderShouldRejectWhenSelectedCartIsNull() {
        OrderSubmitDTO dto = submitDto(1001L, 2001L, null);
        when(cartMapper.selectSelectedCartByUserId(101L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(101L, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectWhenCartContainsMultipleMerchants() {
        OrderSubmitDTO dto = submitDto(1002L, 2002L, null);
        when(cartMapper.selectSelectedCartByUserId(102L)).thenReturn(List.of(
                cartVO(2002L, 3002L, "A", 1, new BigDecimal("20.00")),
                cartVO(2003L, 3003L, "B", 1, new BigDecimal("10.00"))
        ));

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(102L, dto));
        verify(userAddressMapper, never()).selectByIdAndUserId(anyLong(), anyLong());
    }

    @Test
    void submitOrderShouldRejectWhenProductMissing() {
        Long userId = 103L;
        OrderSubmitDTO dto = submitDto(1003L, 2003L, null);
        stubCartAndAddress(userId, dto, 3003L, new BigDecimal("20.00"), 1);
        when(productMapper.selectById(3003L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(merchantMapper, never()).selectById(dto.getMerchantId());
    }

    @Test
    void submitOrderShouldRejectWhenMerchantRecordMissing() {
        Long userId = 104L;
        OrderSubmitDTO dto = submitDto(1004L, 2004L, null);
        stubCartAndAddress(userId, dto, 3004L, new BigDecimal("20.00"), 1);
        when(productMapper.selectById(3004L)).thenReturn(product(3004L, 1, 10));
        when(merchantMapper.selectById(2004L)).thenReturn(null);

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));

        Assertions.assertEquals(MessageConstant.MERCHANT_NOT_FOUND, exception.getMessage());
    }

    @Test
    void submitOrderShouldRejectWhenMerchantIsDeleted() {
        Long userId = 1041L;
        OrderSubmitDTO dto = submitDto(10041L, 20041L, null);
        stubCartAndAddress(userId, dto, 30041L, new BigDecimal("20.00"), 1);
        when(productMapper.selectById(30041L)).thenReturn(product(30041L, 1, 10));

        Merchant merchant = merchant(20041L, new BigDecimal("5.00"));
        merchant.setIsDeleted(1);
        when(merchantMapper.selectById(20041L)).thenReturn(merchant);

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));

        Assertions.assertEquals(MessageConstant.MERCHANT_NOT_FOUND, exception.getMessage());
    }

    @Test
    void submitOrderShouldUseMerchantDeliveryFeeInsteadOfClientProvidedValue() {
        Long userId = 105L;
        OrderSubmitDTO dto = submitDto(1005L, 2005L, null);
        dto.setDeliveryFee(new BigDecimal("-99.00"));
        stubCartAndAddress(userId, dto, 3005L, new BigDecimal("20.00"), 1);
        when(productMapper.selectById(3005L)).thenReturn(product(3005L, 1, 10));
        when(merchantMapper.selectById(2005L)).thenReturn(merchant(2005L, new BigDecimal("6.50")));
        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(9005L);
            return 1;
        });
        when(orderDetailMapper.insert(any(OrderDetail.class))).thenReturn(1);
        when(productMapper.decreaseStock(3005L, 1)).thenReturn(1);

        Result<OrderSubmitVO> result = orderService.submitOrder(userId, dto);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(0, result.getData().getPayAmount().compareTo(new BigDecimal("26.50")));

        ArgumentCaptor<Orders> orderCaptor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insert(orderCaptor.capture());
        Assertions.assertEquals(0, orderCaptor.getValue().getDeliveryFee().compareTo(new BigDecimal("6.50")));
        Assertions.assertEquals(0, orderCaptor.getValue().getPayAmount().compareTo(new BigDecimal("26.50")));
    }

    @Test
    void submitOrderShouldDefaultNullMerchantDeliveryFeeToZero() {
        Long userId = 1051L;
        OrderSubmitDTO dto = submitDto(10051L, 20051L, null);
        stubCartAndAddress(userId, dto, 30051L, new BigDecimal("20.00"), 1);
        when(productMapper.selectById(30051L)).thenReturn(product(30051L, 1, 10));

        Merchant merchant = merchant(20051L, null);
        merchant.setIsDeleted(null);
        when(merchantMapper.selectById(20051L)).thenReturn(merchant);

        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(9051L);
            return 1;
        });
        when(orderDetailMapper.insert(any(OrderDetail.class))).thenReturn(1);
        when(productMapper.decreaseStock(30051L, 1)).thenReturn(1);

        Result<OrderSubmitVO> result = orderService.submitOrder(userId, dto);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(0, result.getData().getPayAmount().compareTo(new BigDecimal("20.00")));
    }

    @Test
    void submitOrderShouldRejectWhenCouponRecordMissing() {
        Long userId = 106L;
        OrderSubmitDTO dto = submitDto(1006L, 2006L, 4006L);
        stubCartAddressProductAndMerchant(userId, dto, new BigDecimal("20.00"), new BigDecimal("2.00"));
        UserCoupon userCoupon = usableUserCoupon(4006L, 5006L);
        when(userCouponMapper.selectUsableById(userId, 4006L)).thenReturn(userCoupon);
        when(couponMapper.selectById(5006L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectWhenCouponStatusIsNull() {
        Long userId = 107L;
        OrderSubmitDTO dto = submitDto(1007L, 2007L, 4007L);
        stubCartAddressProductAndMerchant(userId, dto, new BigDecimal("20.00"), new BigDecimal("2.00"));
        UserCoupon userCoupon = usableUserCoupon(4007L, 5007L);
        Coupon coupon = activeCoupon(5007L, 1, new BigDecimal("5.00"), new BigDecimal("10.00"));
        coupon.setStatus(null);
        when(userCouponMapper.selectUsableById(userId, 4007L)).thenReturn(userCoupon);
        when(couponMapper.selectById(5007L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
    }

    @Test
    void submitOrderShouldRejectWhenCouponEndTimeIsMissing() {
        Long userId = 108L;
        OrderSubmitDTO dto = submitDto(1008L, 2008L, 4008L);
        stubCartAddressProductAndMerchant(userId, dto, new BigDecimal("20.00"), new BigDecimal("2.00"));
        UserCoupon userCoupon = usableUserCoupon(4008L, 5008L);
        Coupon coupon = activeCoupon(5008L, 1, new BigDecimal("5.00"), new BigDecimal("10.00"));
        coupon.setEndTime(null);
        when(userCouponMapper.selectUsableById(userId, 4008L)).thenReturn(userCoupon);
        when(couponMapper.selectById(5008L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
    }

    @Test
    void submitOrderShouldApplyNullTypeAndNullAmountCouponAsZeroDiscount() {
        Long userId = 109L;
        OrderSubmitDTO dto = submitDto(1009L, 2009L, 4009L);
        stubCartAddressProductAndMerchant(userId, dto, new BigDecimal("15.00"), new BigDecimal("2.00"));
        UserCoupon userCoupon = usableUserCoupon(4009L, 5009L);
        Coupon coupon = activeCoupon(5009L, null, null, null);
        coupon.setStartTime(null);
        when(userCouponMapper.selectUsableById(userId, 4009L)).thenReturn(userCoupon);
        when(couponMapper.selectById(5009L)).thenReturn(coupon);
        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(9009L);
            return 1;
        });
        when(orderDetailMapper.insert(any(OrderDetail.class))).thenReturn(1);
        when(productMapper.decreaseStock(3009L, 1)).thenReturn(1);
        when(userCouponMapper.useCoupon(eq(4009L), any(String.class))).thenReturn(1);

        Result<OrderSubmitVO> result = orderService.submitOrder(userId, dto);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(0, result.getData().getPayAmount().compareTo(new BigDecimal("17.00")));
    }

    @Test
    void submitOrderShouldRejectWhenDiscountCouponAmountIsZero() {
        Long userId = 110L;
        OrderSubmitDTO dto = submitDto(1010L, 2010L, 4010L);
        stubCartAddressProductAndMerchant(userId, dto, new BigDecimal("15.00"), new BigDecimal("2.00"));
        UserCoupon userCoupon = usableUserCoupon(4010L, 5010L);
        Coupon coupon = activeCoupon(5010L, 2, BigDecimal.ZERO, BigDecimal.ZERO);
        when(userCouponMapper.selectUsableById(userId, 4010L)).thenReturn(userCoupon);
        when(couponMapper.selectById(5010L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
    }

    @Test
    void getOrderDetailShouldThrowWhenOrderMissing() {
        when(orderMapper.selectById(6001L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.getOrderDetail(111L, 6001L));
    }

    @Test
    void getOrderDetailShouldThrowWhenOrderBelongsToAnotherUser() {
        when(orderMapper.selectById(6002L)).thenReturn(order(999L, 6002L, OrderConstant.ORDER_STATUS_PENDING_PAYMENT, 7002L));

        Assertions.assertThrows(BaseException.class, () -> orderService.getOrderDetail(112L, 6002L));
    }

    @Test
    void getOrderDetailShouldHandleMissingMerchantAndNullStatus() {
        Orders order = order(113L, 6003L, null, 7003L);
        when(orderMapper.selectById(6003L)).thenReturn(order);
        when(merchantMapper.selectById(7003L)).thenReturn(null);
        when(orderDetailMapper.selectByOrderId(6003L)).thenReturn(List.of(namedDetail(6003L, 8003L, "Only Detail")));

        Result<OrderVO> result = orderService.getOrderDetail(113L, 6003L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals("未知状态", result.getData().getStatusText());
        Assertions.assertNull(result.getData().getMerchantName());
        Assertions.assertEquals(1, result.getData().getOrderDetails().size());
    }

    @Test
    void listUserOrdersShouldMapRemainingStatusTextsAndHandleMissingMerchant() {
        Long userId = 114L;
        when(orderMapper.selectByUserId(userId)).thenReturn(List.of(
                order(userId, 6101L, 1, 7101L),
                order(userId, 6102L, 3, 7102L),
                order(userId, 6103L, 4, 7103L),
                order(userId, 6104L, 5, 7104L),
                order(userId, 6105L, 6, 7105L),
                order(userId, 6106L, 99, 7106L)
        ));
        when(merchantMapper.selectById(anyLong())).thenReturn(null);
        when(orderDetailMapper.selectByOrderId(anyLong())).thenReturn(Collections.emptyList());

        Result<List<OrderListVO>> result = orderService.listUserOrders(userId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(List.of("待接单", "已完成", "已取消", "已退款", "已删除", "未知状态"),
                result.getData().stream().map(OrderListVO::getStatusText).toList());
    }

    @Test
    void cancelOrderShouldThrowWhenOrderMissing() {
        when(orderMapper.selectById(6201L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.cancelOrder(115L, 6201L, "x"));
    }

    @Test
    void cancelOrderShouldThrowWhenOrderBelongsToAnotherUser() {
        when(orderMapper.selectById(6202L)).thenReturn(order(999L, 6202L, OrderConstant.ORDER_STATUS_PENDING_PAYMENT, 7202L));

        Assertions.assertThrows(BaseException.class, () -> orderService.cancelOrder(116L, 6202L, "x"));
    }

    @Test
    void cancelOrderShouldThrowWhenStatusIsNotPendingPayment() {
        when(orderMapper.selectById(6203L)).thenReturn(order(117L, 6203L, OrderConstant.ORDER_STATUS_DELIVERING, 7203L));

        Assertions.assertThrows(BaseException.class, () -> orderService.cancelOrder(117L, 6203L, "x"));
        verify(orderMapper, never()).cancelOrder(anyLong(), any(String.class));
    }

    @Test
    void completeOrderShouldThrowWhenOrderMissing() {
        when(orderMapper.selectById(6301L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.completeOrder(118L, 6301L));
    }

    @Test
    void completeOrderShouldThrowWhenOrderBelongsToAnotherUser() {
        when(orderMapper.selectById(6302L)).thenReturn(order(999L, 6302L, OrderConstant.ORDER_STATUS_DELIVERING, 7302L));

        Assertions.assertThrows(BaseException.class, () -> orderService.completeOrder(119L, 6302L));
    }

    @Test
    void completeOrderShouldThrowWhenStatusIsNotDelivering() {
        when(orderMapper.selectById(6303L)).thenReturn(order(120L, 6303L, OrderConstant.ORDER_STATUS_PENDING_PAYMENT, 7303L));

        Assertions.assertThrows(BaseException.class, () -> orderService.completeOrder(120L, 6303L));
        verify(orderMapper, never()).completeOrder(anyLong());
    }

    @Test
    void deleteOrderShouldThrowWhenOrderMissing() {
        when(orderMapper.selectById(6401L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.deleteOrder(121L, 6401L));
    }

    @Test
    void deleteOrderShouldThrowWhenOrderBelongsToAnotherUser() {
        when(orderMapper.selectById(6402L)).thenReturn(order(999L, 6402L, OrderConstant.ORDER_STATUS_COMPLETED, 7402L));

        Assertions.assertThrows(BaseException.class, () -> orderService.deleteOrder(122L, 6402L));
    }

    @Test
    void deleteOrderShouldRemoveCancelledOrder() {
        when(orderMapper.selectById(6403L)).thenReturn(order(123L, 6403L, OrderConstant.ORDER_STATUS_CANCELLED, 7403L));
        when(orderMapper.deleteById(6403L)).thenReturn(1);

        Result<Void> result = orderService.deleteOrder(123L, 6403L);

        Assertions.assertEquals(200, result.getCode());
        verify(orderMapper).deleteById(6403L);
    }

    @Test
    void reorderShouldThrowWhenOrderMissing() {
        when(orderMapper.selectById(6501L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.reorder(124L, 6501L));
    }

    @Test
    void reorderShouldThrowWhenOrderBelongsToAnotherUser() {
        when(orderMapper.selectById(6502L)).thenReturn(order(999L, 6502L, OrderConstant.ORDER_STATUS_COMPLETED, 7502L));

        Assertions.assertThrows(BaseException.class, () -> orderService.reorder(125L, 6502L));
        verify(cartService, never()).addToCart(eq(125L), any(CartDTO.class));
    }

    private void stubCartAndAddress(Long userId, OrderSubmitDTO dto, Long productId, BigDecimal price, int quantity) {
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO(dto.getMerchantId(), productId, "Submit Product", quantity, price)));
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(address(dto.getAddressId()));
    }

    private void stubCartAddressProductAndMerchant(Long userId, OrderSubmitDTO dto, BigDecimal price, BigDecimal deliveryFee) {
        Long productId = dto.getCouponId() - 1000;
        stubCartAndAddress(userId, dto, productId, price, 1);
        when(productMapper.selectById(productId)).thenReturn(product(productId, 1, 10));
        when(merchantMapper.selectById(dto.getMerchantId())).thenReturn(merchant(dto.getMerchantId(), deliveryFee));
    }

    private OrderSubmitDTO submitDto(Long addressId, Long merchantId, Long couponId) {
        OrderSubmitDTO dto = new OrderSubmitDTO();
        dto.setAddressId(addressId);
        dto.setMerchantId(merchantId);
        dto.setCouponId(couponId);
        dto.setDeliveryFee(new BigDecimal("1.00"));
        return dto;
    }

    private CartVO cartVO(Long merchantId, Long productId, String productName, int quantity, BigDecimal price) {
        CartVO cartVO = new CartVO();
        cartVO.setMerchantId(merchantId);
        cartVO.setProductId(productId);
        cartVO.setProductName(productName);
        cartVO.setProductImage(productName + ".png");
        cartVO.setProductPrice(price);
        cartVO.setQuantity(quantity);
        return cartVO;
    }

    private UserAddress address(Long addressId) {
        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setContactName("Coverage Tester");
        address.setContactPhone("13800000009");
        address.setProvince("Shanghai");
        address.setCity("Shanghai");
        address.setDistrict("Pudong");
        address.setDetailAddress("Road 9");
        return address;
    }

    private Product product(Long productId, Integer status, Integer stock) {
        Product product = new Product();
        product.setId(productId);
        product.setStatus(status);
        product.setStock(stock);
        product.setIsDeleted(0);
        return product;
    }

    private Merchant merchant(Long merchantId, BigDecimal deliveryFee) {
        Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        merchant.setDeliveryFee(deliveryFee);
        merchant.setIsDeleted(0);
        return merchant;
    }

    private UserCoupon usableUserCoupon(Long userCouponId, Long couponId) {
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setId(userCouponId);
        userCoupon.setCouponId(couponId);
        return userCoupon;
    }

    private Coupon activeCoupon(Long couponId, Integer type, BigDecimal amount, BigDecimal minAmount) {
        Coupon coupon = new Coupon();
        coupon.setId(couponId);
        coupon.setType(type);
        coupon.setAmount(amount);
        coupon.setMinAmount(minAmount);
        coupon.setStatus(1);
        coupon.setStartTime(LocalDateTime.now().minusMinutes(10));
        coupon.setEndTime(LocalDateTime.now().plusMinutes(10));
        return coupon;
    }

    private Orders order(Long userId, Long orderId, Integer status, Long merchantId) {
        Orders order = new Orders();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus(status);
        order.setMerchantId(merchantId);
        return order;
    }

    private OrderDetail namedDetail(Long orderId, Long productId, String productName) {
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(orderId);
        detail.setProductId(productId);
        detail.setQuantity(1);
        detail.setProductName(productName);
        detail.setPrice(new BigDecimal("10.00"));
        detail.setAmount(new BigDecimal("10.00"));
        return detail;
    }
}
