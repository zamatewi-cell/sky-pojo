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
class OrderServiceImplCouponEdgeTest {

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
    void submitOrderShouldRejectWhenUserCouponIsNotUsable() {
        Long userId = 201L;
        OrderSubmitDTO dto = baseDto(2201L, 3201L, 4201L);
        stubCartAddressAndProduct(userId, dto, "Unusable Coupon", 1, 1, 10, new BigDecimal("20.00"));
        when(userCouponMapper.selectUsableById(userId, dto.getCouponId())).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(couponMapper, never()).selectById(anyLong());
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectWhenCouponRecordIsDisabled() {
        Long userId = 202L;
        OrderSubmitDTO dto = baseDto(2202L, 3202L, 4202L);
        stubCartAddressAndProduct(userId, dto, "Disabled Coupon", 1, 1, 10, new BigDecimal("20.00"));
        UserCoupon userCoupon = stubUserCoupon(userId, dto.getCouponId(), 5202L);

        Coupon coupon = activeCoupon(5202L, 1, new BigDecimal("5.00"), new BigDecimal("10.00"));
        coupon.setStatus(0);
        when(couponMapper.selectById(userCoupon.getCouponId())).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
        verify(userCouponMapper, never()).useCoupon(anyLong(), anyString());
    }

    @Test
    void submitOrderShouldRejectWhenCouponNotStartedYet() {
        Long userId = 203L;
        OrderSubmitDTO dto = baseDto(2203L, 3203L, 4203L);
        stubCartAddressAndProduct(userId, dto, "Future Coupon", 1, 1, 10, new BigDecimal("20.00"));
        UserCoupon userCoupon = stubUserCoupon(userId, dto.getCouponId(), 5203L);

        Coupon coupon = activeCoupon(5203L, 1, new BigDecimal("5.00"), new BigDecimal("10.00"));
        coupon.setStartTime(LocalDateTime.now().plusMinutes(30));
        when(couponMapper.selectById(userCoupon.getCouponId())).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectWhenCouponExpired() {
        Long userId = 204L;
        OrderSubmitDTO dto = baseDto(2204L, 3204L, 4204L);
        stubCartAddressAndProduct(userId, dto, "Expired Coupon", 1, 1, 10, new BigDecimal("20.00"));
        UserCoupon userCoupon = stubUserCoupon(userId, dto.getCouponId(), 5204L);

        Coupon coupon = activeCoupon(5204L, 1, new BigDecimal("5.00"), new BigDecimal("10.00"));
        coupon.setEndTime(LocalDateTime.now().minusSeconds(1));
        when(couponMapper.selectById(userCoupon.getCouponId())).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldRejectWhenDiscountCouponRateIsInvalid() {
        Long userId = 205L;
        OrderSubmitDTO dto = baseDto(2205L, 3205L, 4205L);
        stubCartAddressAndProduct(userId, dto, "Invalid Discount", 1, 1, 10, new BigDecimal("20.00"));
        UserCoupon userCoupon = stubUserCoupon(userId, dto.getCouponId(), 5205L);

        Coupon coupon = activeCoupon(5205L, 2, new BigDecimal("11.00"), new BigDecimal("10.00"));
        when(couponMapper.selectById(userCoupon.getCouponId())).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
        verify(productMapper, never()).decreaseStock(anyLong(), anyInt());
    }

    @Test
    void submitOrderShouldRejectWhenCouponTypeIsUnsupported() {
        Long userId = 206L;
        OrderSubmitDTO dto = baseDto(2206L, 3206L, 4206L);
        stubCartAddressAndProduct(userId, dto, "Unsupported Type", 1, 1, 10, new BigDecimal("20.00"));
        UserCoupon userCoupon = stubUserCoupon(userId, dto.getCouponId(), 5206L);

        Coupon coupon = activeCoupon(5206L, 9, new BigDecimal("5.00"), new BigDecimal("10.00"));
        when(couponMapper.selectById(userCoupon.getCouponId())).thenReturn(coupon);

        Assertions.assertThrows(BaseException.class, () -> orderService.submitOrder(userId, dto));
        verify(orderMapper, never()).insert(any(Orders.class));
    }

    @Test
    void submitOrderShouldApplyDiscountCouponRate() {
        Long userId = 207L;
        OrderSubmitDTO dto = baseDto(2207L, 3207L, 4207L);
        dto.setDeliveryFee(new BigDecimal("4.00"));
        stubCartAddressAndProduct(userId, dto, "Discount Coupon", 1, 1, 10, new BigDecimal("80.00"));
        UserCoupon userCoupon = stubUserCoupon(userId, dto.getCouponId(), 5207L);

        Coupon coupon = activeCoupon(5207L, 2, new BigDecimal("8.50"), new BigDecimal("50.00"));
        when(couponMapper.selectById(userCoupon.getCouponId())).thenReturn(coupon);

        stubSuccessfulPersistence(9207L, 4207L, 1, userCoupon.getId());

        Result<OrderSubmitVO> result = orderService.submitOrder(userId, dto);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(0, result.getData().getPayAmount().compareTo(new BigDecimal("72.00")));
        ArgumentCaptor<Orders> orderCaptor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insert(orderCaptor.capture());
        Assertions.assertEquals(0, orderCaptor.getValue().getDiscountAmount().compareTo(new BigDecimal("12.00")));
    }

    @Test
    void submitOrderShouldCapCouponDiscountAtTotalAmount() {
        Long userId = 208L;
        OrderSubmitDTO dto = baseDto(2208L, 3208L, 4208L);
        dto.setDeliveryFee(new BigDecimal("3.00"));
        stubCartAddressAndProduct(userId, dto, "Cap Coupon", 1, 1, 10, new BigDecimal("20.00"));
        UserCoupon userCoupon = stubUserCoupon(userId, dto.getCouponId(), 5208L);

        Coupon coupon = activeCoupon(5208L, 1, new BigDecimal("99.00"), new BigDecimal("10.00"));
        when(couponMapper.selectById(userCoupon.getCouponId())).thenReturn(coupon);

        stubSuccessfulPersistence(9208L, 4208L, 1, userCoupon.getId());

        Result<OrderSubmitVO> result = orderService.submitOrder(userId, dto);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(0, result.getData().getPayAmount().compareTo(new BigDecimal("3.00")));
        ArgumentCaptor<Orders> orderCaptor = ArgumentCaptor.forClass(Orders.class);
        verify(orderMapper).insert(orderCaptor.capture());
        Assertions.assertEquals(0, orderCaptor.getValue().getDiscountAmount().compareTo(new BigDecimal("20.00")));
    }

    private OrderSubmitDTO baseDto(Long addressId, Long merchantId, Long couponId) {
        OrderSubmitDTO dto = new OrderSubmitDTO();
        dto.setAddressId(addressId);
        dto.setMerchantId(merchantId);
        dto.setCouponId(couponId);
        dto.setDeliveryFee(new BigDecimal("2.00"));
        return dto;
    }

    private void stubCartAddressAndProduct(Long userId,
                                           OrderSubmitDTO dto,
                                           String productName,
                                           int quantity,
                                           int status,
                                           int stock,
                                           BigDecimal price) {
        CartVO cartVO = new CartVO();
        cartVO.setMerchantId(dto.getMerchantId());
        cartVO.setProductId(dto.getCouponId());
        cartVO.setProductName(productName);
        cartVO.setProductImage(productName + ".png");
        cartVO.setProductPrice(price);
        cartVO.setQuantity(quantity);
        when(cartMapper.selectSelectedCartByUserId(userId)).thenReturn(List.of(cartVO));

        UserAddress address = new UserAddress();
        address.setId(dto.getAddressId());
        address.setContactName("Coupon Tester");
        address.setContactPhone("13800000003");
        address.setProvince("Shanghai");
        address.setCity("Shanghai");
        address.setDistrict("Pudong");
        address.setDetailAddress("Road 4");
        when(userAddressMapper.selectByIdAndUserId(dto.getAddressId(), userId)).thenReturn(address);

        Product product = new Product();
        product.setId(cartVO.getProductId());
        product.setStatus(status);
        product.setStock(stock);
        product.setIsDeleted(0);
        when(productMapper.selectById(cartVO.getProductId())).thenReturn(product);

        Merchant merchant = new Merchant();
        merchant.setId(dto.getMerchantId());
        merchant.setDeliveryFee(dto.getDeliveryFee());
        merchant.setIsDeleted(0);
        when(merchantMapper.selectById(dto.getMerchantId())).thenReturn(merchant);
    }

    private UserCoupon stubUserCoupon(Long userId, Long userCouponId, Long couponRecordId) {
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setId(userCouponId);
        userCoupon.setCouponId(couponRecordId);
        when(userCouponMapper.selectUsableById(userId, userCouponId)).thenReturn(userCoupon);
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

    private void stubSuccessfulPersistence(Long orderId, Long productId, int quantity, Long userCouponId) {
        when(orderMapper.insert(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(orderId);
            return 1;
        });
        when(orderDetailMapper.insert(any(OrderDetail.class))).thenReturn(1);
        when(productMapper.decreaseStock(productId, quantity)).thenReturn(1);
        when(userCouponMapper.useCoupon(eq(userCouponId), anyString())).thenReturn(1);
    }
}
