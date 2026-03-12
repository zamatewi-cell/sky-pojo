package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
import com.sky.service.OrderService;
import com.sky.vo.CartVO;
import com.sky.vo.OrderDetailVO;
import com.sky.vo.OrderListVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    private static final int COUPON_TYPE_FULL_REDUCTION = 1;
    private static final int COUPON_TYPE_DISCOUNT = 2;
    private static final int USER_COUPON_STATUS_UNUSED = 0;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private CartService cartService;

    @Override
    @Transactional
    public Result<OrderSubmitVO> submitOrder(Long userId, OrderSubmitDTO orderSubmitDTO) {
        List<CartVO> cartList = cartMapper.selectSelectedCartByUserId(userId);
        if (cartList == null || cartList.isEmpty()) {
            throw new BaseException("购物车为空，无法提交订单");
        }

        Set<Long> merchantIds = cartList.stream().map(CartVO::getMerchantId).collect(Collectors.toSet());
        if (merchantIds.size() != 1 || !merchantIds.contains(orderSubmitDTO.getMerchantId())) {
            throw new BaseException("订单商品与商家不一致，请重新结算");
        }

        UserAddress address = userAddressMapper.selectByIdAndUserId(orderSubmitDTO.getAddressId(), userId);
        if (address == null) {
            throw new BaseException("收货地址不存在");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartVO cart : cartList) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getIsDeleted() == 1) {
                throw new BaseException("商品不存在或已下架: " + cart.getProductName());
            }
            if (product.getStatus() != 1) {
                throw new BaseException("商品不可售: " + cart.getProductName());
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new BaseException("商品库存不足: " + cart.getProductName());
            }

            BigDecimal itemAmount = cart.getProductPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);
        }

        Merchant deliveryMerchant = merchantMapper.selectById(orderSubmitDTO.getMerchantId());
        if (deliveryMerchant == null || (deliveryMerchant.getIsDeleted() != null && deliveryMerchant.getIsDeleted() == 1)) {
            throw new BaseException(MessageConstant.MERCHANT_NOT_FOUND);
        }

        BigDecimal deliveryFee = deliveryMerchant.getDeliveryFee() == null
                ? BigDecimal.ZERO
                : deliveryMerchant.getDeliveryFee().max(BigDecimal.ZERO);
        CouponDiscountContext couponDiscountContext = calculateCouponDiscount(userId, orderSubmitDTO, totalAmount);
        BigDecimal discountAmount = couponDiscountContext.getDiscountAmount();

        BigDecimal payAmount = totalAmount.add(deliveryFee).subtract(discountAmount);

        String orderNo = generateOrderNo();
        String fullAddress = address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress();

        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMerchantId(orderSubmitDTO.getMerchantId());
        order.setAddressId(address.getId());
        order.setContactName(address.getContactName());
        order.setContactPhone(address.getContactPhone());
        order.setAddress(fullAddress);
        order.setLongitude(address.getLongitude());
        order.setLatitude(address.getLatitude());
        order.setTotalAmount(totalAmount);
        order.setDeliveryFee(deliveryFee);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        order.setRemark(orderSubmitDTO.getRemark());
        order.setStatus(OrderConstant.ORDER_STATUS_PENDING_PAYMENT);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        save(order);

        if (couponDiscountContext.getUserCoupon() != null) {
            int updated = userCouponMapper.useCoupon(couponDiscountContext.getUserCoupon().getId(), orderNo);
            if (updated <= 0) {
                throw new BaseException("优惠券状态已变化，请重新下单");
            }
        }

        for (CartVO cart : cartList) {
            OrderDetail detail = new OrderDetail();
            detail.setOrderId(order.getId());
            detail.setProductId(cart.getProductId());
            detail.setProductName(cart.getProductName());
            detail.setProductImage(cart.getProductImage());
            detail.setPrice(cart.getProductPrice());
            detail.setQuantity(cart.getQuantity());
            detail.setAmount(cart.getProductPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
            orderDetailMapper.insert(detail);

            int updatedStock = productMapper.decreaseStock(cart.getProductId(), cart.getQuantity());
            if (updatedStock <= 0) {
                throw new BaseException("商品库存不足: " + cart.getProductName());
            }
        }

        cartMapper.clearByUserId(userId);

        OrderSubmitVO submitVO = OrderSubmitVO.builder()
                .orderId(order.getId())
                .orderNo(orderNo)
                .payAmount(payAmount)
                .build();
        return Result.success(submitVO);
    }

    @Override
    public Result<OrderVO> getOrderDetail(Long userId, Long orderId) {
        Orders order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }

        OrderVO orderVO = convertToOrderVO(order);
        List<OrderDetail> details = orderDetailMapper.selectByOrderId(orderId);
        List<OrderDetailVO> detailVOs = details.stream().map(detail -> {
            OrderDetailVO vo = new OrderDetailVO();
            BeanUtils.copyProperties(detail, vo);
            return vo;
        }).collect(Collectors.toList());
        orderVO.setOrderDetails(detailVOs);
        return Result.success(orderVO);
    }

    @Override
    public Result<List<OrderListVO>> listUserOrders(Long userId) {
        List<Orders> orders = baseMapper.selectByUserId(userId);
        List<OrderListVO> voList = orders.stream().map(this::convertToOrderListVO).collect(Collectors.toList());
        return Result.success(voList);
    }

    @Override
    public Result<List<OrderListVO>> listUserOrdersByStatus(Long userId, Integer status) {
        List<Orders> orders = baseMapper.selectByUserIdAndStatus(userId, status);
        List<OrderListVO> voList = orders.stream().map(this::convertToOrderListVO).collect(Collectors.toList());
        return Result.success(voList);
    }

    @Override
    @Transactional
    public Result<Void> cancelOrder(Long userId, Long orderId, String reason) {
        Orders order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }
        if (order.getStatus() != OrderConstant.ORDER_STATUS_PENDING_PAYMENT) {
            throw new BaseException("当前订单状态不可取消");
        }

        baseMapper.cancelOrder(orderId, reason);

        List<OrderDetail> details = orderDetailMapper.selectByOrderId(orderId);
        for (OrderDetail detail : details) {
            productMapper.increaseStock(detail.getProductId(), detail.getQuantity());
        }
        return Result.success();
    }

    @Override
    public Result<Void> completeOrder(Long userId, Long orderId) {
        Orders order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }
        if (order.getStatus() != OrderConstant.ORDER_STATUS_DELIVERING) {
            throw new BaseException("当前订单不可确认收货");
        }

        baseMapper.completeOrder(orderId);
        return Result.success();
    }

    @Override
    public Result<Void> deleteOrder(Long userId, Long orderId) {
        Orders order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }
        if (order.getStatus() != OrderConstant.ORDER_STATUS_COMPLETED
                && order.getStatus() != OrderConstant.ORDER_STATUS_CANCELLED) {
            throw new BaseException("仅已完成或已取消订单可删除");
        }

        removeById(orderId);
        return Result.success();
    }

    @Override
    public Result<Void> reorder(Long userId, Long orderId) {
        Orders order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BaseException("订单不存在");
        }

        List<OrderDetail> details = orderDetailMapper.selectByOrderId(orderId);
        for (OrderDetail detail : details) {
            CartDTO cartDTO = new CartDTO();
            cartDTO.setMerchantId(order.getMerchantId());
            cartDTO.setProductId(detail.getProductId());
            cartDTO.setQuantity(detail.getQuantity());
            cartDTO.setSelected(1);
            cartService.addToCart(userId, cartDTO);
        }
        return Result.success();
    }

    private CouponDiscountContext calculateCouponDiscount(Long userId, OrderSubmitDTO orderSubmitDTO, BigDecimal totalAmount) {
        if (orderSubmitDTO.getCouponId() == null) {
            return new CouponDiscountContext(BigDecimal.ZERO, null);
        }

        UserCoupon userCoupon = userCouponMapper.selectUsableById(userId, orderSubmitDTO.getCouponId());
        if (userCoupon == null) {
            throw new BaseException("优惠券不可用或已过期");
        }

        Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
        if (coupon == null || coupon.getStatus() == null || coupon.getStatus() != 1) {
            throw new BaseException("优惠券不存在或不可用");
        }

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new BaseException("优惠券尚未生效");
        }
        if (coupon.getEndTime() == null || !now.isBefore(coupon.getEndTime())) {
            throw new BaseException("优惠券已过期");
        }

        BigDecimal minAmount = coupon.getMinAmount() == null ? BigDecimal.ZERO : coupon.getMinAmount();
        if (totalAmount.compareTo(minAmount) < 0) {
            throw new BaseException("未达到优惠券使用门槛");
        }

        BigDecimal expectedDiscount = calculateExpectedCouponDiscount(coupon, totalAmount);
        BigDecimal roundedDiscount = expectedDiscount.setScale(2, RoundingMode.HALF_UP);
        if (roundedDiscount.compareTo(totalAmount) > 0) {
            roundedDiscount = totalAmount;
        }

        return new CouponDiscountContext(roundedDiscount, userCoupon);
    }

    private BigDecimal calculateExpectedCouponDiscount(Coupon coupon, BigDecimal totalAmount) {
        BigDecimal amount = coupon.getAmount() == null ? BigDecimal.ZERO : coupon.getAmount();
        if (coupon.getType() == null || coupon.getType() == COUPON_TYPE_FULL_REDUCTION) {
            return amount.max(BigDecimal.ZERO);
        }

        if (coupon.getType() == COUPON_TYPE_DISCOUNT) {
            if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.compareTo(BigDecimal.TEN) > 0) {
                throw new BaseException("优惠券折扣配置异常");
            }
            BigDecimal rate = amount.divide(BigDecimal.TEN, 4, RoundingMode.HALF_UP);
            return totalAmount.multiply(BigDecimal.ONE.subtract(rate));
        }

        throw new BaseException("不支持的优惠券类型");
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return timestamp + random;
    }

    private OrderVO convertToOrderVO(Orders order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(getStatusText(order.getStatus()));

        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            vo.setMerchantName(merchant.getName());
            vo.setMerchantLogo(merchant.getLogo());
        }
        return vo;
    }

    private OrderListVO convertToOrderListVO(Orders order) {
        OrderListVO vo = new OrderListVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(getStatusText(order.getStatus()));

        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            vo.setMerchantName(merchant.getName());
            vo.setMerchantLogo(merchant.getLogo());
        }

        List<OrderDetail> details = orderDetailMapper.selectByOrderId(order.getId());
        List<OrderDetailVO> detailVOs = details.stream().limit(2).map(detail -> {
            OrderDetailVO detailVO = new OrderDetailVO();
            BeanUtils.copyProperties(detail, detailVO);
            return detailVO;
        }).collect(Collectors.toList());
        vo.setOrderDetails(detailVOs);
        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) {
            return "未知状态";
        }
        switch (status) {
            case 0:
                return "待支付";
            case 1:
                return "待接单";
            case 2:
                return "配送中";
            case 3:
                return "已完成";
            case 4:
                return "已取消";
            case 5:
                return "已退款";
            case 6:
                return "已删除";
            default:
                return "未知状态";
        }
    }

    private static final class CouponDiscountContext {
        private final BigDecimal discountAmount;
        private final UserCoupon userCoupon;

        private CouponDiscountContext(BigDecimal discountAmount, UserCoupon userCoupon) {
            this.discountAmount = discountAmount;
            this.userCoupon = userCoupon;
        }

        private BigDecimal getDiscountAmount() {
            return discountAmount;
        }

        private UserCoupon getUserCoupon() {
            return userCoupon;
        }
    }
}
