package com.sky.service.impl;

import com.sky.constant.OrderConstant;
import com.sky.dto.OrderSubmitDTO;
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
import com.sky.vo.OrderSubmitVO;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplSubmitGuardTest {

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
    void submitOrderShouldRejectWhenSelectedCartIsEmpty() {
        Long userId = 101L;
        OrderSubmitDTO dto = submitDTO(1001L, 201L);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(Collections.emptyList());

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
        verify(orderDetailMapper, never()).insert(any(OrderDetail.class));
    }

    @Test
    void submitOrderShouldRejectWhenMerchantDoesNotMatchCart() {
        Long userId = 102L;
        Long productId = 302L;
        OrderSubmitDTO dto = submitDTO(1002L, 202L);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO(999L, productId, "Mismatch Product", 1)));

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(userAddressMapper, never()).selectByIdAndUserId(anyLong(), anyLong());
    }

    @Test
    void submitOrderShouldRejectWhenAddressDoesNotExist() {
        Long userId = 103L;
        Long merchantId = 203L;
        Long productId = 303L;
        OrderSubmitDTO dto = submitDTO(1003L, merchantId);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO(merchantId, productId, "Address Product", 1)));
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(productMapper, never()).selectById(anyLong());
    }

    @Test
    void submitOrderShouldRejectWhenProductIsDeleted() {
        Long userId = 104L;
        Long merchantId = 204L;
        Long productId = 304L;
        OrderSubmitDTO dto = submitDTO(1004L, merchantId);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO(merchantId, productId, "Deleted Product", 1)));
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(address(dto.getAddressId()));

        Product product = product(productId, 1, 10);
        product.setIsDeleted(1);
        when(productMapper.selectById(productId)).thenReturn(product);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectWhenProductStatusIsDisabled() {
        Long userId = 105L;
        Long merchantId = 205L;
        Long productId = 305L;
        OrderSubmitDTO dto = submitDTO(1005L, merchantId);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO(merchantId, productId, "Disabled Product", 1)));
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(address(dto.getAddressId()));
        when(productMapper.selectById(productId)).thenReturn(product(productId, 0, 10));

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectWhenProductStockIsInsufficientBeforeSave() {
        Long userId = 106L;
        Long merchantId = 206L;
        Long productId = 306L;
        OrderSubmitDTO dto = submitDTO(1006L, merchantId);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO(merchantId, productId, "Low Stock Product", 3)));
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(address(dto.getAddressId()));
        when(productMapper.selectById(productId)).thenReturn(product(productId, 1, 2));

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
        verify(productMapper, never()).decreaseStock(anyLong(), anyInt());
    }

    @Test
    void submitOrderShouldSucceedWithoutCouponAndDefaultDeliveryFeeToZero() {
        Long userId = 107L;
        Long merchantId = 207L;
        Long productId = 307L;
        OrderSubmitDTO dto = submitDTO(1007L, merchantId);
        dto.setDeliveryFee(null);

        CartVO cartVO = cartVO(merchantId, productId, "Plain Product", 2);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO));
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(address(dto.getAddressId()));
        when(productMapper.selectById(productId)).thenReturn(product(productId, 1, 10));
        when(merchantMapper.selectById(merchantId)).thenReturn(merchant(merchantId, BigDecimal.ZERO));
        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(8001L);
            return 1;
        });
        when(orderDetailMapper.insert(any(OrderDetail.class))).thenReturn(1);
        when(productMapper.decreaseStock(productId, 2)).thenReturn(1);

        Result<OrderSubmitVO> result = orderService.submitOrder(userId, dto);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(8001L, result.getData().getOrderId());
        Assertions.assertEquals(0, result.getData().getPayAmount().compareTo(new BigDecimal("40.00")));

        ArgumentCaptor<Orders> orderCaptor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insert(orderCaptor.capture());
        Orders savedOrder = orderCaptor.getValue();
        Assertions.assertEquals(OrderConstant.ORDER_STATUS_PENDING_PAYMENT, savedOrder.getStatus());
        Assertions.assertEquals(0, savedOrder.getDeliveryFee().compareTo(BigDecimal.ZERO));
        Assertions.assertEquals(0, savedOrder.getDiscountAmount().compareTo(BigDecimal.ZERO));
        verify(userCouponMapper, never()).useCoupon(anyLong(), anyString());
        verify(cartMapper).clearByUserId(userId);
    }

    @Test
    void submitOrderShouldRejectWhenCouponUseStatusChangesAfterOrderSave() {
        Long userId = 108L;
        Long merchantId = 208L;
        Long productId = 308L;
        Long couponId = 9008L;
        OrderSubmitDTO dto = submitDTO(1008L, merchantId);
        dto.setCouponId(couponId);

        stubValidCouponSubmit(userId, dto, merchantId, productId, couponId);
        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(8002L);
            return 1;
        });
        when(userCouponMapper.useCoupon(eq(couponId), anyString())).thenReturn(0);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderDetailMapper, never()).insert(any(OrderDetail.class));
        verify(cartMapper, never()).clearByUserId(anyLong());
    }

    @Test
    void submitOrderShouldRejectWhenStockDecreaseFailsAfterDetailInsert() {
        Long userId = 109L;
        Long merchantId = 209L;
        Long productId = 309L;
        Long couponId = 9009L;
        OrderSubmitDTO dto = submitDTO(1009L, merchantId);
        dto.setCouponId(couponId);

        stubValidCouponSubmit(userId, dto, merchantId, productId, couponId);
        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(8003L);
            return 1;
        });
        when(userCouponMapper.useCoupon(eq(couponId), anyString())).thenReturn(1);
        when(orderDetailMapper.insert(any(OrderDetail.class))).thenReturn(1);
        when(productMapper.decreaseStock(productId, 1)).thenReturn(0);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderDetailMapper).insert(any(OrderDetail.class));
        verify(cartMapper, never()).clearByUserId(anyLong());
    }

    private void stubValidCouponSubmit(Long userId, OrderSubmitDTO dto, Long merchantId, Long productId, Long couponId) {
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO(merchantId, productId, "Coupon Product", 1)));
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(address(dto.getAddressId()));
        when(productMapper.selectById(productId)).thenReturn(product(productId, 1, 10));
        when(merchantMapper.selectById(merchantId)).thenReturn(merchant(merchantId, dto.getDeliveryFee()));

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setId(couponId);
        userCoupon.setCouponId(couponId + 1000);
        when(userCouponMapper.selectUsableById(userId, couponId)).thenReturn(userCoupon);

        com.sky.entity.Coupon coupon = new com.sky.entity.Coupon();
        coupon.setId(couponId + 1000);
        coupon.setType(1);
        coupon.setAmount(new BigDecimal("5.00"));
        coupon.setMinAmount(new BigDecimal("10.00"));
        coupon.setStatus(1);
        coupon.setStartTime(LocalDateTime.now().minusMinutes(10));
        coupon.setEndTime(LocalDateTime.now().plusMinutes(10));
        when(couponMapper.selectById(couponId + 1000)).thenReturn(coupon);
    }

    private OrderSubmitDTO submitDTO(Long addressId, Long merchantId) {
        OrderSubmitDTO dto = new OrderSubmitDTO();
        dto.setAddressId(addressId);
        dto.setMerchantId(merchantId);
        dto.setDeliveryFee(new BigDecimal("3.00"));
        return dto;
    }

    private CartVO cartVO(Long merchantId, Long productId, String productName, int quantity) {
        CartVO cartVO = new CartVO();
        cartVO.setMerchantId(merchantId);
        cartVO.setProductId(productId);
        cartVO.setProductName(productName);
        cartVO.setProductPrice(new BigDecimal("20.00"));
        cartVO.setQuantity(quantity);
        cartVO.setProductImage(productName + ".png");
        return cartVO;
    }

    private UserAddress address(Long addressId) {
        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setContactName("Submit Tester");
        address.setContactPhone("13800000002");
        address.setProvince("Shanghai");
        address.setCity("Shanghai");
        address.setDistrict("Pudong");
        address.setDetailAddress("Road 3");
        address.setLongitude(new BigDecimal("121.50"));
        address.setLatitude(new BigDecimal("31.23"));
        return address;
    }

    private Merchant merchant(Long merchantId, BigDecimal deliveryFee) {
        Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        merchant.setDeliveryFee(deliveryFee);
        merchant.setIsDeleted(0);
        return merchant;
    }

    private Product product(Long productId, Integer status, Integer stock) {
        Product product = new Product();
        product.setId(productId);
        product.setStatus(status);
        product.setStock(stock);
        product.setIsDeleted(0);
        return product;
    }
}
