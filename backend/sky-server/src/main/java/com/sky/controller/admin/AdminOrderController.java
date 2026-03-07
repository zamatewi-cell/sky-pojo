package com.sky.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.constant.OrderConstant;
import com.sky.entity.Merchant;
import com.sky.entity.Orders;
import com.sky.entity.User;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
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
@RequestMapping("/admin/order")
@Tag(name = "Admin Order API")
public class AdminOrderController {

    @Autowired
    private BackofficeOrderService backofficeOrderService;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @GetMapping("/list")
    @Operation(summary = "List admin orders")
    public Result<PageResultVO<BackofficeOrderListVO>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        return Result.success(backofficeOrderService.listAdminOrders(status, keyword, page, pageSize));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get admin dashboard stats")
    public Result<Map<String, Object>> stats() {
        List<Orders> todayOrders = listTodayOrders();

        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getIsDeleted, 0)));
        stats.put("merchantCount", merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getIsDeleted, 0)));
        stats.put("todayOrderCount", todayOrders.size());
        stats.put("todaySales", calculateTodaySales(todayOrders));
        return Result.success(stats);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get admin order detail")
    public Result<BackofficeOrderDetailVO> detail(@PathVariable Long orderId) {
        return Result.success(backofficeOrderService.getAdminOrderDetail(orderId));
    }

    private List<Orders> listTodayOrders() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return orderMapper.selectList(new LambdaQueryWrapper<Orders>()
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
