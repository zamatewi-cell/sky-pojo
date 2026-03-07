package com.sky.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.constant.OrderConstant;
import com.sky.context.BaseContext;
import com.sky.entity.Orders;
import com.sky.entity.Product;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.service.BackofficeOrderService;
import com.sky.vo.BackofficeOrderDetailVO;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/merchant/order")
@Tag(name = "Merchant Order API")
public class MerchantOrderController {

    @Autowired
    private BackofficeOrderService backofficeOrderService;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    @GetMapping("/list")
    @Operation(summary = "List merchant orders")
    public Result<PageResultVO<BackofficeOrderListVO>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        Long merchantId = BaseContext.getCurrentId();
        return Result.success(backofficeOrderService.listMerchantOrders(merchantId, status, keyword, page, pageSize));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get merchant dashboard stats")
    public Result<Map<String, Object>> stats() {
        Long merchantId = BaseContext.getCurrentId();
        List<Orders> todayOrders = listTodayOrders(merchantId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("todayOrderCount", todayOrders.size());
        stats.put("todaySales", calculateTodaySales(todayOrders));
        stats.put("todayUserCount", todayOrders.stream()
                .map(Orders::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .count());
        stats.put("productCount", productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .eq(Product::getIsDeleted, 0)));
        return Result.success(stats);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get merchant order detail")
    public Result<BackofficeOrderDetailVO> detail(@PathVariable Long orderId) {
        Long merchantId = BaseContext.getCurrentId();
        return Result.success(backofficeOrderService.getMerchantOrderDetail(merchantId, orderId));
    }

    @PutMapping("/delivery/{orderId}")
    @Operation(summary = "Start delivery for a merchant order")
    public Result<Void> startDelivery(@PathVariable Long orderId) {
        Long merchantId = BaseContext.getCurrentId();
        backofficeOrderService.startDelivery(merchantId, orderId);
        return Result.success();
    }

    @PutMapping("/complete/{orderId}")
    @Operation(summary = "Complete a merchant order")
    public Result<Void> complete(@PathVariable Long orderId) {
        Long merchantId = BaseContext.getCurrentId();
        backofficeOrderService.completeOrder(merchantId, orderId);
        return Result.success();
    }

    @PutMapping("/reject/{orderId}")
    @Operation(summary = "Reject a merchant order")
    public Result<Void> reject(@PathVariable Long orderId, @RequestParam(required = false) String reason) {
        Long merchantId = BaseContext.getCurrentId();
        backofficeOrderService.rejectOrder(merchantId, orderId, reason);
        return Result.success();
    }

    private List<Orders> listTodayOrders(Long merchantId) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return orderMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getMerchantId, merchantId)
                .ge(Orders::getCreateTime, start)
                .lt(Orders::getCreateTime, end)
                .orderByDesc(Orders::getCreateTime));
    }

    private BigDecimal calculateTodaySales(List<Orders> orders) {
        return orders.stream()
                .filter(this::shouldCountAsSales)
                .map(Orders::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean shouldCountAsSales(Orders order) {
        Integer status = order.getStatus();
        return OrderConstant.ORDER_STATUS_PAID.equals(status)
                || OrderConstant.ORDER_STATUS_DELIVERING.equals(status)
                || OrderConstant.ORDER_STATUS_COMPLETED.equals(status);
    }
}
