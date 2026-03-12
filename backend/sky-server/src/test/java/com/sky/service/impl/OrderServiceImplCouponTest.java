package com.sky.service.impl;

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
class OrderServiceImplCouponTest {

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
    void submitOrderShouldApplyCouponDiscountWhenCouponIsValid() {
        Long userId = 1L;
        Long merchantId = 10L;
        Long productId = 100L;
        Long addressId = 1000L;
        Long userCouponId = 5001L;

        OrderSubmitDTO dto = new OrderSubmitDTO();
        dto.setAddressId(addressId);
        dto.setMerchantId(merchantId);
        dto.setDeliveryFee(new BigDecimal("5.00"));
        dto.setCouponId(userCouponId);

        CartVO cartVO = new CartVO();
        cartVO.setMerchantId(merchantId);
        cartVO.setProductId(productId);
        cartVO.setProductName("E2E Product");
        cartVO.setProductPrice(new BigDecimal("100.00"));
        cartVO.setQuantity(1);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO));

        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setContactName("Tester");
        address.setContactPhone("13800000000");
        address.setProvince("Shanghai");
        address.setCity("Shanghai");
        address.setDistrict("Pudong");
        address.setDetailAddress("Road 1");
        when(userAddressMapper.selectByIdAndUserId(addressId, userId)).thenReturn(address);

        Product product = new Product();
        product.setId(productId);
        product.setStatus(1);
        product.setStock(10);
        product.setIsDeleted(0);
        when(productMapper.selectById(productId)).thenReturn(product);

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        merchant.setDeliveryFee(new BigDecimal("5.00"));
        merchant.setIsDeleted(0);
        when(merchantMapper.selectById(merchantId)).thenReturn(merchant);

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setId(userCouponId);
        userCoupon.setCouponId(9001L);
        userCoupon.setStatus(0);
        when(userCouponMapper.selectUsableById(userId, userCouponId)).thenReturn(userCoupon);

        Coupon coupon = new Coupon();
        coupon.setId(9001L);
        coupon.setType(1);
        coupon.setAmount(new BigDecimal("10.00"));
        coupon.setMinAmount(new BigDecimal("50.00"));
        coupon.setStatus(1);
        coupon.setStartTime(LocalDateTime.now().minusMinutes(10));
        coupon.setEndTime(LocalDateTime.now().plusMinutes(10));
        when(couponMapper.selectById(9001L)).thenReturn(coupon);

        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(7001L);
            return 1;
        });
        when(orderDetailMapper.insert(any(OrderDetail.class))).thenReturn(1);
        when(productMapper.decreaseStock(productId, 1)).thenReturn(1);
        when(userCouponMapper.useCoupon(eq(userCouponId), anyString())).thenReturn(1);

        Result<OrderSubmitVO> result = orderService.submitOrder(userId, dto);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(7001L, result.getData().getOrderId());
        Assertions.assertEquals(0, result.getData().getPayAmount().compareTo(new BigDecimal("95.00")));

        ArgumentCaptor<Orders> orderCaptor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insert(orderCaptor.capture());
        Orders savedOrder = orderCaptor.getValue();
        Assertions.assertEquals(0, savedOrder.getDiscountAmount().compareTo(new BigDecimal("10.00")));
        Assertions.assertEquals(0, savedOrder.getPayAmount().compareTo(new BigDecimal("95.00")));
        verify(userCouponMapper).useCoupon(eq(userCouponId), anyString());
    }

    @Test
    void submitOrderShouldThrowWhenCouponThresholdIsNotMet() {
        Long userId = 2L;
        Long merchantId = 20L;
        Long productId = 200L;
        Long addressId = 2000L;
        Long userCouponId = 6001L;

        OrderSubmitDTO dto = new OrderSubmitDTO();
        dto.setAddressId(addressId);
        dto.setMerchantId(merchantId);
        dto.setDeliveryFee(new BigDecimal("3.00"));
        dto.setCouponId(userCouponId);

        CartVO cartVO = new CartVO();
        cartVO.setMerchantId(merchantId);
        cartVO.setProductId(productId);
        cartVO.setProductName("Threshold Product");
        cartVO.setProductPrice(new BigDecimal("40.00"));
        cartVO.setQuantity(1);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO));

        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setContactName("Tester");
        address.setContactPhone("13800000001");
        address.setProvince("Shanghai");
        address.setCity("Shanghai");
        address.setDistrict("Pudong");
        address.setDetailAddress("Road 2");
        when(userAddressMapper.selectByIdAndUserId(addressId, userId)).thenReturn(address);

        Product product = new Product();
        product.setId(productId);
        product.setStatus(1);
        product.setStock(10);
        product.setIsDeleted(0);
        when(productMapper.selectById(productId)).thenReturn(product);

        Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        merchant.setDeliveryFee(new BigDecimal("3.00"));
        merchant.setIsDeleted(0);
        when(merchantMapper.selectById(merchantId)).thenReturn(merchant);

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setId(userCouponId);
        userCoupon.setCouponId(9002L);
        when(userCouponMapper.selectUsableById(userId, userCouponId)).thenReturn(userCoupon);

        Coupon coupon = new Coupon();
        coupon.setId(9002L);
        coupon.setType(1);
        coupon.setAmount(new BigDecimal("10.00"));
        coupon.setMinAmount(new BigDecimal("50.00"));
        coupon.setStatus(1);
        coupon.setStartTime(LocalDateTime.now().minusMinutes(10));
        coupon.setEndTime(LocalDateTime.now().plusMinutes(10));
        when(couponMapper.selectById(9002L)).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
        verify(userCouponMapper, never()).useCoupon(anyLong(), anyString());
        verify(productMapper, never()).decreaseStock(anyLong(), anyInt());
    }
}
