package com.sky.controller.user;

import com.sky.dto.OrderSubmitDTO;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderListVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.context.BaseContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/order")
@Tag(name = "订单接口")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/submit")
    @Operation(summary = "提交订单")
    public Result<OrderSubmitVO> submit(@RequestBody @Validated OrderSubmitDTO orderSubmitDTO) {
        Long userId = BaseContext.getCurrentId();
        return orderService.submitOrder(userId, orderSubmitDTO);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "查询订单详情")
    public Result<OrderVO> getById(@PathVariable Long orderId) {
        Long userId = BaseContext.getCurrentId();
        return orderService.getOrderDetail(userId, orderId);
    }

    @GetMapping("/list")
    @Operation(summary = "查询用户订单列表")
    public Result<List<OrderListVO>> list() {
        Long userId = BaseContext.getCurrentId();
        return orderService.listUserOrders(userId);
    }

    @GetMapping("/list/{status}")
    @Operation(summary = "根据状态查询订单")
    public Result<List<OrderListVO>> listByStatus(@PathVariable Integer status) {
        Long userId = BaseContext.getCurrentId();
        return orderService.listUserOrdersByStatus(userId, status);
    }

    @PutMapping("/cancel/{orderId}")
    @Operation(summary = "取消订单")
    public Result<Void> cancel(@PathVariable Long orderId, @RequestParam(required = false) String reason) {
        Long userId = BaseContext.getCurrentId();
        return orderService.cancelOrder(userId, orderId, reason);
    }

    @PutMapping("/complete/{orderId}")
    @Operation(summary = "确认收货")
    public Result<Void> complete(@PathVariable Long orderId) {
        Long userId = BaseContext.getCurrentId();
        return orderService.completeOrder(userId, orderId);
    }

    @DeleteMapping("/{orderId}")
    @Operation(summary = "删除订单")
    public Result<Void> delete(@PathVariable Long orderId) {
        Long userId = BaseContext.getCurrentId();
        return orderService.deleteOrder(userId, orderId);
    }

    @PostMapping("/reorder/{orderId}")
    @Operation(summary = "再来一单")
    public Result<Void> reorder(@PathVariable Long orderId) {
        Long userId = BaseContext.getCurrentId();
        return orderService.reorder(userId, orderId);
    }
}
